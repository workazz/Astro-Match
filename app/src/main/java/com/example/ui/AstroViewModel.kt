package com.example.ui

import android.app.Application
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

data class MatchWithProfile(
    val match: MatchEntity,
    val profile: ProfileEntity
)

class AstroViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AstroDatabase.getDatabase(application)
    private val repository = AstroRepository(database.astroDao())

    // App state
    val myProfile = repository.getMyProfileFlow().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    // Onboarding navigation steps: 
    // 0: Auth/Register, 1: Nickname & Birthdate, 2: Gender & Interests choice, 3: Companion Preferences
    val onboardingStep = mutableStateOf(0)
    
    // Auth inputs
    val authEmail = mutableStateOf("")
    val authPassword = mutableStateOf("")
    val authPhone = mutableStateOf("")
    val authMethod = mutableStateOf("email") // "email" or "phone"
    val isAuthModeLogin = mutableStateOf(true)

    // Onboarding form state
    val profileName = mutableStateOf("")
    val profileBirthDate = mutableStateOf("2000-01-01")
    val profileGender = mutableStateOf("Wanita")
    val profileInterestedIn = mutableStateOf("Semua")
    val profileBio = mutableStateOf("")
    val selectedAvatarId = mutableStateOf(1)
    val selectedTags = mutableStateOf<Set<String>>(emptySet())
    
    val prefMinAge = mutableStateOf(18)
    val prefMaxAge = mutableStateOf(40)
    val prefDistance = mutableStateOf(30)
    
    // Feed Swipe profiles
    private val _likesHistory = MutableStateFlow<Set<String>>(emptySet())
    val feedProfiles: StateFlow<List<ProfileEntity>> = combine(
        repository.getAllOtherProfilesFlow(),
        myProfile,
        _likesHistory
    ) { allProfiles, me, likes ->
        if (me == null || !me.isProfileComplete) {
            emptyList()
        } else {
            allProfiles.filter { profile ->
                // Do not show already swiped profiles
                !likes.contains(profile.uid) &&
                // Gender preference filter
                (me.interestedIn == "Semua" || profile.gender == me.interestedIn) &&
                // Profile completed filtering
                profile.age >= me.ageRangeMin && profile.age <= me.ageRangeMax &&
                (!me.showDistance || profile.distanceKm <= me.maxDistance)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Swipe statistics and limitations
    val dailyLikesUsed = mutableStateOf(0)
    val maxDailyLikes = 30
    val showPaywall = mutableStateOf(false)

    // Current swipe visual cards state
    val currentCardProfile = derivedStateOf {
        feedProfiles.value.firstOrNull()
    }

    // Congratulations Match Modal state
    val matchedProfile = mutableStateOf<ProfileEntity?>(null)

    // Matches List flow representation
    val matchesList: StateFlow<List<MatchWithProfile>> = combine(
        repository.getAllOtherProfilesFlow(),
        myProfile
    ) { _, me ->
        if (me == null) "" else me.uid
    }.flatMapLatest { myId ->
        if (myId.isEmpty()) {
            flowOf(emptyList())
        } else {
            combine(
                repository.getMatchesForUserFlow(myId),
                repository.getAllOtherProfilesFlow()
            ) { matches, otherProfiles ->
                matches.mapNotNull { match ->
                    val otherId = if (match.user1Id == myId) match.user2Id else match.user1Id
                    val otherProfile = otherProfiles.find { it.uid == otherId }
                    if (otherProfile != null) {
                        MatchWithProfile(match, otherProfile)
                    } else {
                        null
                    }
                }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Chat Room state
    val activeMatchId = MutableStateFlow<String?>(null)
    val activeMatchProfile = mutableStateOf<ProfileEntity?>(null)
    val isRecipientTyping = mutableStateOf(false)

    val activeMessages: StateFlow<List<MessageEntity>> = activeMatchId.asStateFlow()
        .flatMapLatest { matchId ->
            if (matchId == null) {
                flowOf(emptyList())
            } else {
                repository.getMessagesForMatchFlow(matchId)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Init: populate mock profiles
    init {
        viewModelScope.launch {
            DatabaseInitializer.initialize(repository)
            // Load liked profile lists to avoid re-swiping
            val me = repository.getMyProfile()
            if (me != null) {
                val pastLikes = repository.getLikesFromUser(me.uid)
                _likesHistory.value = pastLikes.map { it.toUid }.toSet()
            }
        }
    }

    // Complete Onboarding & Save Profile
    fun completeOnboarding() {
        viewModelScope.launch {
            val myId = "my_user_session"
            // Compute calculated Age
            val currentYear = 2026 // App context is fixed relative to 2026 UTC
            val birthYear = profileBirthDate.value.split("-").firstOrNull()?.toIntOrNull() ?: 2000
            val computedAge = (currentYear - birthYear).coerceAtLeast(18)

            val profile = ProfileEntity(
                uid = myId,
                displayName = profileName.value.ifBlank { "Celestial Voyager" },
                age = computedAge,
                birthDate = profileBirthDate.value,
                gender = profileGender.value,
                interestedIn = profileInterestedIn.value,
                bio = profileBio.value.ifBlank { "Menatap rasi bintang yang indah." },
                avatarId = selectedAvatarId.value,
                tags = selectedTags.value.joinToString(","),
                distanceKm = 0,
                isMe = true,
                isProfileComplete = true,
                maxDistance = prefDistance.value,
                ageRangeMin = prefMinAge.value,
                ageRangeMax = prefMaxAge.value
            )
            repository.saveProfile(profile)
            
            // Reload likes history
            val pastLikes = repository.getLikesFromUser(myId)
            _likesHistory.value = pastLikes.map { it.toUid }.toSet()
            
            // Go to Feed
            onboardingStep.value = 4
        }
    }

    // Fast swipe operations
    fun handleSwipe(targetUid: String, loved: Boolean) {
        viewModelScope.launch {
            val me = repository.getMyProfile() ?: return@launch
            val fromId = me.uid
            
            // Record Swipe Action
            val status = if (loved) "like" else "skip"
            val likeRecord = LikeEntity(fromUid = fromId, toUid = targetUid, status = status)
            repository.insertLike(likeRecord)
            
            // Update internal state to pop card from list
            _likesHistory.value = _likesHistory.value + targetUid

            if (loved) {
                dailyLikesUsed.value += 1
                if (dailyLikesUsed.value > maxDailyLikes && !me.isPremium) {
                    showPaywall.value = true
                    // Keep swipe but restrict matches
                    return@launch
                }

                // Check for reciprocal Match (Simulate 70% rate for mock profiles)
                // In actual db, check if target already liked us (there is no direct target swiping, so we simulate a match trigger)
                val isReciprocal = Random.nextFloat() < 0.75f
                if (isReciprocal) {
                    val targetProfile = repository.getProfileByUid(targetUid)
                    if (targetProfile != null) {
                        // Create Match
                        val matchId = if (fromId < targetUid) "${fromId}_${targetUid}" else "${targetUid}_${fromId}"
                        val matchRecord = MatchEntity(
                            matchId = matchId,
                            user1Id = fromId,
                            user2Id = targetUid,
                            lastMessage = "Hore! Kita saling menyukai ✨",
                            lastMessageTimestamp = System.currentTimeMillis()
                        )
                        repository.insertMatch(matchRecord)

                        // Trigger visual dialog popup!
                        matchedProfile.value = targetProfile

                        // Send welcome message automatically
                        delay(500)
                        val introText = getWelcomeMessage(targetProfile.displayName)
                        val introMsg = MessageEntity(
                            matchId = matchId,
                            senderId = targetUid,
                            text = introText,
                            timestamp = System.currentTimeMillis()
                        )
                        repository.insertMessage(introMsg)
                    }
                }
            }
        }
    }

    // Standard simulated messages based on character
    private fun getWelcomeMessage(name: String): String {
        return when (name) {
            "Aria Stella" -> "Halo traveler! Aku sedang mengamati rasi bintang Andromeda dari teleskopku. Kelihatannya rasi bintang kita sepertinya meluncur di orbit yang sama malam ini! ✨🪐 Apa rasi zodiakmu?"
            "Leo Orion" -> "Hei petualang antariksa! Baru selesai hunting foto galaksi bersih nih. Senang bisa terhubung, apakah kamu juga menyukai malam hari yang tenang bertabur bintang? 🌌📸"
            "Nova Cosmic" -> "Halo! Frekuensi kita kelihatannya sinkron sempurna di alam semesta yang luas ini. Musik synthesizer/ambient apa yang biasanya menemanimu bermimpi di malam hari? 🎛️🛸"
            "Lyra Vega" -> "Hai! Aku baru selesai mutar piringan hitam jazz favoritku sambil menyeduh kopi. Senang sekali bisa match dengan kamu. Lagu apa yang paling sering mengorbit di pikiranmu belakangan ini? 🌸🎧"
            "Draco Star" -> "Halo! Ahli astrofisika di sini sedang memasak pasta hangat di lab dapur. Aku bisa meramal zodiakmu tapi sepertinya kecocokan Astro Match kita lebih akurat dibanding ramalan bintang konvensional, haha! 🪐🍳"
            "Cassiopeia" -> "Hai! Aku sedang menggambar lukisan langit nebula bertemakan fantasi kucing. Senang sekali bisa match! Kamu tim kucing bumi biasa atau makhluk angkasa misterius nih? 🐱🎨"
            "Sirius Alpha" -> "Yo co-pilot! Sedang asyik main game eksplorasi luar angkasa nih. Kebetulan sekali match bareng kamu, mau mabar bareng atau lebih suka membicarakan teori konspirasi dunia lain? 🎮🚀"
            else -> "Halo bintang terang! Senang bisa terhubung di Astro Match ini. Mari kita mengorbit bersama! 🌌✨"
        }
    }

    // Trigger normal active communications
    fun openChatRoom(matchId: String, otherProfile: ProfileEntity) {
        activeMatchId.value = matchId
        activeMatchProfile.value = otherProfile
    }

    fun closeChatRoom() {
        activeMatchId.value = null
        activeMatchProfile.value = null
    }

    fun sendUserChatMessage(text: String) {
        val mId = activeMatchId.value ?: return
        val profile = activeMatchProfile.value ?: return
        viewModelScope.launch {
            val me = repository.getMyProfile() ?: return@launch
            val userMsg = MessageEntity(
                matchId = mId,
                senderId = me.uid,
                text = text,
                timestamp = System.currentTimeMillis()
            )
            repository.insertMessage(userMsg)

            // Trigger simulated typing & automated response matching character bio
            isRecipientTyping.value = true
            delay(2000 + Random.nextLong(2000)) // delay to simulate typing
            
            val responseText = getSimulatedReply(profile.displayName, text)
            val botMsg = MessageEntity(
                matchId = mId,
                senderId = profile.uid,
                text = responseText,
                timestamp = System.currentTimeMillis()
            )
            repository.insertMessage(botMsg)
            isRecipientTyping.value = false
        }
    }

    private fun getSimulatedReply(name: String, userText: String): String {
        val lower = userText.lowercase()
        return when (name) {
            "Aria Stella" -> {
                if (lower.contains("kopi") || lower.contains("minum") || lower.contains("cafe") || lower.contains("kafe")) {
                    "Wah, aku sangat suka jenis kopi latte tanpa pemanis buatan, rasanya lumer di mulut kayak nebula berkilau! Kapan-kapan mari duduk mengorbit kafe estetik ✨☕"
                } else if (lower.contains("zodiak") || lower.contains("bintang") || lower.contains("astro") || lower.contains("ramal")) {
                    "Rasi bintang itu layaknya peta takdir. Kalau dipikir-pikir, interaksi kita malam ini seperti ditarik gaya gravitasi superkuat! 🪐🌌"
                } else {
                    "Menarik mendengarnya! Kadang di dunia yang cepat ini kita butuh ruang untuk sekadar menatap langit dan bernapas pelan. Menurutmu bagaimana?"
                }
            }
            "Leo Orion" -> {
                if (lower.contains("foto") || lower.contains("kamera") || lower.contains("gambar")) {
                    "Aku pakai kamera mirrorless dengan lensa wide-aperture biar taburan bintangnya terekam jelas banget. Mau kulihatkan beberapa karya galaksiku? 🌌📸"
                } else if (lower.contains("jalan") || lower.contains("pergi") || lower.contains("ketemu") || lower.contains("date")) {
                    "Tentu! Aku tahu daerah bukit tinggi yang sepi polusi cahaya, cocok banget buat piknik malam sembari menikmati rasi bintang Orion Belt. Kamu mau ikut?"
                } else {
                    "Hahaha benar sekali. Kadang petualangan terkecil pun bisa terasa sangat mengesankan jika dinikmati bersama frekuensi orang yang tepat. ✨"
                }
            }
            "Nova Cosmic" -> {
                if (lower.contains("musik") || lower.contains("lagu") || lower.contains("synth") || lower.contains("genre")) {
                    "Ah! Aku suka gabungan retro-synthwave dengan ketukan lo-fi santai. Sangat pas didengar sambil melayang di imajinasi luar angkasa! 🎛️🛸"
                } else {
                    "Sinyalmu tertangkap berkelas sekali! Aku rasa semesta ini sengaja mempertemukan kita untuk berkolaborasi menciptakan ritme baru."
                }
            }
            "Lyra Vega" -> {
                if (lower.contains("makan") || lower.contains("kuliner") || lower.contains("resep")) {
                    "Suka banget kulineran masakan manis! Rasanya seperti bintang jatuh yang meleleh di mulut kita. Kamu suka pedas atau manis?"
                } else {
                    "Komentar yang cerdas! Sungguh menyenangkan menemukan seseorang yang asyik diajak berbicara santai di tengah hiruk-pikuk kosmos ini. 🎙️🌸"
                }
            }
            "Cassiopeia" -> {
                "Meow! Gambar kucing angkasaku sudah hampir selesai. Kalau kamu melihat komet malam ini, buat permohonan ya, siapa tahu takdir kita makin deket! 🐱✨"
            }
            "Sirius Alpha" -> {
                if (lower.contains("game") || lower.contains("mabar") || lower.contains("play")) {
                    "Kuy mabar! Aku biasanya main game survival antariksa atau RPG fantasi. Siapkan headset handalmu co-pilot! 🎮🚀"
                } else {
                    "Sangat mantap! Obrolan yang tidak rumit tapi menyenangkan ini yang selalu kucari di aplikasi kencan biasa tapi jarang kutemukan."
                }
            }
            else -> "Itu luar biasa! Aku sangat senang bisa terus bertukar pesan denganmu di semesta Astro Match ini. ✨🌌"
        }
    }

    // Unmatch & Delete Conversation
    fun unmatchUser(matchId: String) {
        viewModelScope.launch {
            repository.deleteMatch(matchId)
            closeChatRoom()
        }
    }

    // Safety Reports & Blocking
    fun sendReport(reportedUid: String, reason: String) {
        viewModelScope.launch {
            // Simulate reporting and block/remove from timeline immediately
            val me = repository.getMyProfile() ?: return@launch
            val likeRecord = LikeEntity(fromUid = me.uid, toUid = reportedUid, status = "skip")
            repository.insertLike(likeRecord)
            _likesHistory.value = _likesHistory.value + reportedUid
            
            // Delete match if any
            val matchId = if (me.uid < reportedUid) "${me.uid}_${reportedUid}" else "${reportedUid}_${me.uid}"
            repository.deleteMatch(matchId)
            
            closeChatRoom()
        }
    }

    // Reset Swipes & Recommendation (re-swipe all)
    fun resetMatchesAndFeed() {
        viewModelScope.launch {
            repository.resetLikesAndMatches()
            _likesHistory.value = emptySet()
            dailyLikesUsed.value = 0
            
            // Re-populate mock profiles
            repository.recreateMockProfiles(DatabaseInitializer.mockProfiles)
            
            // If user is logged in, reload my preferences
            val me = repository.getMyProfile()
            if (me != null) {
                // Ensure preferences flow is retriggered
                repository.saveProfile(me.copy(lastActive = System.currentTimeMillis()))
            }
        }
    }

    // Update settings preferences
    fun updatePreferences(
        displayName: String,
        bio: String,
        interestsStr: String,
        gender: String,
        interestedIn: String,
        minAge: Int,
        maxAge: Int,
        maxDist: Int,
        showDist: Boolean,
        incognito: Boolean,
        premium: Boolean
    ) {
        viewModelScope.launch {
            val me = repository.getMyProfile() ?: return@launch
            val updated = me.copy(
                displayName = displayName,
                bio = bio,
                tags = interestsStr,
                gender = gender,
                interestedIn = interestedIn,
                ageRangeMin = minAge,
                ageRangeMax = maxAge,
                maxDistance = maxDist,
                showDistance = showDist,
                isIncognito = incognito,
                isPremium = premium,
                lastActive = System.currentTimeMillis()
            )
            repository.saveProfile(updated)
        }
    }

    // Simulate Premium Purchase
    fun purchasePremium() {
        viewModelScope.launch {
            val me = repository.getMyProfile() ?: return@launch
            repository.saveProfile(me.copy(isPremium = true))
            showPaywall.value = false
        }
    }

    // Sign out & Clear all
    fun logout() {
        viewModelScope.launch {
            // Delete current self profile isMe = true
            val db = AstroDatabase.getDatabase(getApplication())
            db.clearAllTables()
            onboardingStep.value = 0
            // Re-trigger initialize
            DatabaseInitializer.initialize(repository)
        }
    }
}
