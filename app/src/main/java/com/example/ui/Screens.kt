package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ProfileEntity
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

enum class AstroScreen {
    ONBOARDING, FEED, MATCHES, CHAT_ROOM, PROFILE
}

// Global visual style constants
val DeepSpaceBackground = Color(0xFF0D0B14)
val OrbitPurple = Color(0xFF1A1625)
val SpaceVoid = Color(0xFF0B0812)
val NeonPurpleAccent = Color(0xFF6A4E9B)
val SoftPurpleAccent = Color(0xFF6A4E9B)
val NeonCyanAccent = Color(0xFF00D2FF)
val StarYellow = Color(0xFFFFEB3B)
val SkipRed = Color(0xFFEF4444)
val SuccessGreen = Color(0xFF00E676)

@Composable
fun AtmosphericBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    // Elegant background with subtle star twinkle
    val infiniteTransition = rememberInfiniteTransition(label = "stars")
    val alphaAnim by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteTransitionSpec(),
        label = "twinkle"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(DeepSpaceBackground, OrbitPurple, SpaceVoid)
                )
            )
            .drawBehind {
                // Draw 15 tiny twinkling sky stars
                val randOutputs = listOf(
                    Offset(0.1f, 0.15f), Offset(0.35f, 0.08f), Offset(0.85f, 0.12f),
                    Offset(0.2f, 0.32f), Offset(0.75f, 0.28f), Offset(0.9f, 0.45f),
                    Offset(0.08f, 0.6f), Offset(0.42f, 0.55f), Offset(0.65f, 0.65f),
                    Offset(0.3f, 0.8f), Offset(0.85f, 0.78f), Offset(0.15f, 0.9f),
                    Offset(0.55f, 0.22f), Offset(0.48f, 0.88f), Offset(0.72f, 0.05f)
                )
                randOutputs.forEachIndexed { index, percentOffset ->
                    val x = size.width * percentOffset.x
                    val y = size.height * percentOffset.y
                    val finalAlpha = if (index % 2 == 0) alphaAnim else (1.3f - alphaAnim)
                    drawCircle(
                        color = Color.White.copy(alpha = finalAlpha.coerceIn(0.1f, 1f)),
                        radius = if (index % 3 == 0) 3f else 2f,
                        center = Offset(x, y)
                    )
                }
            }
    ) {
        content()
    }
}

@Composable
fun infiniteTransitionSpec() = infiniteRepeatable<Float>(
    animation = twinSpec(),
    repeatMode = RepeatMode.Reverse
)

private fun twinSpec() = tween<Float>(
    durationMillis = 1800,
    easing = FastOutSlowInEasing
)

// Main Frame that handles screen routing and navigation bars
@Composable
fun AstroMatchAppFrame(
    viewModel: AstroViewModel,
    modifier: Modifier = Modifier
) {
    val myProfileState by viewModel.myProfile.collectAsState()
    
    // Determine screen routing based on login & profile state
    var currentScreen by remember { mutableStateOf(AstroScreen.ONBOARDING) }
    
    LaunchedEffect(myProfileState) {
        val me = myProfileState
        if (me != null && me.isProfileComplete) {
            if (currentScreen == AstroScreen.ONBOARDING) {
                currentScreen = AstroScreen.FEED
            }
        } else {
            currentScreen = AstroScreen.ONBOARDING
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            if (currentScreen != AstroScreen.ONBOARDING && currentScreen != AstroScreen.CHAT_ROOM) {
                AstroBottomNavigationBar(
                    selectedScreen = currentScreen,
                    onNavigate = { currentScreen = it }
                )
            }
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AtmosphericBackground {
                when (currentScreen) {
                    AstroScreen.ONBOARDING -> {
                        OnboardingScreen(
                            viewModel = viewModel,
                            onComplete = {
                                currentScreen = AstroScreen.FEED
                            }
                        )
                    }
                    AstroScreen.FEED -> {
                        FeedScreen(
                            viewModel = viewModel,
                            onOpenConversations = {
                                currentScreen = AstroScreen.MATCHES
                            },
                            onGoToProfile = {
                                currentScreen = AstroScreen.PROFILE
                            }
                        )
                    }
                    AstroScreen.MATCHES -> {
                        MatchesListScreen(
                            viewModel = viewModel,
                            onOpenChat = { matchId, profile ->
                                viewModel.openChatRoom(matchId, profile)
                                currentScreen = AstroScreen.CHAT_ROOM
                            }
                        )
                    }
                    AstroScreen.CHAT_ROOM -> {
                        ChatRoomScreen(
                            viewModel = viewModel,
                            onBack = {
                                viewModel.closeChatRoom()
                                currentScreen = AstroScreen.MATCHES
                            }
                        )
                    }
                    AstroScreen.PROFILE -> {
                        ProfileSettingsScreen(
                            viewModel = viewModel,
                            onLogout = {
                                currentScreen = AstroScreen.ONBOARDING
                            }
                        )
                    }
                }

                // Global Match Dialog Congratulations Modal overlay!
                val newMatch by viewModel.matchedProfile
                if (newMatch != null) {
                    NewMatchDialog(
                        matchedWith = newMatch!!,
                        myAvatarId = myProfileState?.avatarId ?: 8,
                        onClose = {
                            viewModel.matchedProfile.value = null
                        },
                        onStartChat = {
                            val target = newMatch!!
                            viewModel.matchedProfile.value = null
                            val myId = "my_user_session"
                            val matchId = if (myId < target.uid) "${myId}_${target.uid}" else "${target.uid}_${myId}"
                            viewModel.openChatRoom(matchId, target)
                            currentScreen = AstroScreen.CHAT_ROOM
                        }
                    )
                }

                // Global paywall modal
                val isPaywallShowing by viewModel.showPaywall
                if (isPaywallShowing) {
                    PremiumPaywallPopup(
                        onDismiss = { viewModel.showPaywall.value = false },
                        onPurchase = { viewModel.purchasePremium() }
                    )
                }
            }
        }
    }
}

@Composable
fun AstroBottomNavigationBar(
    selectedScreen: AstroScreen,
    onNavigate: (AstroScreen) -> Unit
) {
    NavigationBar(
        containerColor = OrbitPurple,
        tonalElevation = 8.dp,
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .border(width = 1.dp, color = Color.White.copy(alpha = 0.05f), shape = RectangleShape)
    ) {
        val activeColor = NeonCyanAccent
        val inactiveColor = Color(0xFF938F99)
        
        NavigationBarItem(
            selected = selectedScreen == AstroScreen.FEED,
            onClick = { onNavigate(AstroScreen.FEED) },
            icon = { Icon(Icons.Filled.Explore, contentDescription = "Feed") },
            label = { Text("Explore") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = activeColor,
                selectedTextColor = activeColor,
                indicatorColor = Color.Transparent,
                unselectedIconColor = inactiveColor,
                unselectedTextColor = inactiveColor
            ),
            modifier = Modifier.testTag("nav_feed_button")
        )
        NavigationBarItem(
            selected = selectedScreen == AstroScreen.MATCHES || selectedScreen == AstroScreen.CHAT_ROOM,
            onClick = { onNavigate(AstroScreen.MATCHES) },
            icon = { Icon(Icons.Filled.Forum, contentDescription = "Chats") },
            label = { Text("Chats") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = activeColor,
                selectedTextColor = activeColor,
                indicatorColor = Color.Transparent,
                unselectedIconColor = inactiveColor,
                unselectedTextColor = inactiveColor
            ),
            modifier = Modifier.testTag("nav_chats_button")
        )
        NavigationBarItem(
            selected = selectedScreen == AstroScreen.PROFILE,
            onClick = { onNavigate(AstroScreen.PROFILE) },
            icon = { Icon(Icons.Filled.AutoAwesome, contentDescription = "Orbit") },
            label = { Text("Orbit") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = activeColor,
                selectedTextColor = activeColor,
                indicatorColor = Color.Transparent,
                unselectedIconColor = inactiveColor,
                unselectedTextColor = inactiveColor
            ),
            modifier = Modifier.testTag("nav_profile_button")
        )
    }
}

// 1. Onboarding Screen
@Composable
fun OnboardingScreen(
    viewModel: AstroViewModel,
    onComplete: () -> Unit
) {
    val step by viewModel.onboardingStep
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (step == 0) {
            // Title Graphic Banner
            Spacer(modifier = Modifier.height(30.dp))
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .background(
                        brush = Brush.radialGradient(
                            listOf(Color(0xFF00D2FF), Color.Transparent)
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = "Cosmic Logo",
                    tint = Color.White,
                    modifier = Modifier.size(60.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "ASTRO MATCH",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("onboarding_title")
            )
            
            Text(
                text = "Cari Rasi Bintang Takdir Cintamu",
                color = NeonCyanAccent,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 32.dp)
            )

            // Auth Selector: Email or Phone
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OrbitPurple, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                val isEmail = viewModel.authMethod.value == "email"
                Button(
                    onClick = { viewModel.authMethod.value = "email" },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isEmail) SoftPurpleAccent else Color.Transparent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Email")
                }
                Button(
                    onClick = { viewModel.authMethod.value = "phone" },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!isEmail) SoftPurpleAccent else Color.Transparent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Telepon (OTP)")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Text Inputs
            if (viewModel.authMethod.value == "email") {
                OutlinedTextField(
                    value = viewModel.authEmail.value,
                    onValueChange = { viewModel.authEmail.value = it },
                    label = { Text("Alamat Email", color = Color.Gray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyanAccent,
                        unfocusedBorderColor = Color.Gray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_email_input"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = viewModel.authPassword.value,
                    onValueChange = { viewModel.authPassword.value = it },
                    label = { Text("Password", color = Color.Gray) },
                    visualTransformation = PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyanAccent,
                        unfocusedBorderColor = Color.Gray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_password_input")
                )
            } else {
                OutlinedTextField(
                    value = viewModel.authPhone.value,
                    onValueChange = { viewModel.authPhone.value = it },
                    label = { Text("Nomor Telepon (misal: +628...)", color = Color.Gray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyanAccent,
                        unfocusedBorderColor = Color.Gray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_phone_input"),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "SMS OTP simulasi akan langsung memverifikasi otomatis.",
                    fontSize = 11.sp,
                    color = Color.LightGray.copy(alpha = 0.5f),
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    // Simple simulation - proceed to Onboarding Info Profile setup
                    viewModel.onboardingStep.value = 1
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = SoftPurpleAccent
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("auth_action_button")
            ) {
                Text(
                    text = "Daftar / Masuk",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(40.dp))
        } else if (step == 1) {
            // STEP 1: Nickname & birth year + 18 age validation
            Text(
                text = "Data Kosmos Anda",
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Lengkapi nama panggilan dan tanggal lahir Anda, minimal usia 18 tahun untuk berselancar di galaksi ini.",
                color = Color.LightGray,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 12.dp)
            )

            OutlinedTextField(
                value = viewModel.profileName.value,
                onValueChange = { viewModel.profileName.value = it },
                label = { Text("Nama Panggil / Nickname", color = Color.Gray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyanAccent,
                    unfocusedBorderColor = Color.Gray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboard_name_input")
            )

            Spacer(modifier = Modifier.height(16.dp))

            var ageErrorText by remember { mutableStateOf<String?>(null) }

            OutlinedTextField(
                value = viewModel.profileBirthDate.value,
                onValueChange = { 
                    viewModel.profileBirthDate.value = it 
                    ageErrorText = null
                },
                label = { Text("Tanggal Lahir (Format: YYYY-MM-DD)", color = Color.Gray) },
                placeholder = { Text("2000-01-01", color = Color.DarkGray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyanAccent,
                    unfocusedBorderColor = Color.Gray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboard_dob_input")
            )

            if (ageErrorText != null) {
                Text(
                    text = ageErrorText!!,
                    color = SkipRed,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .align(Alignment.Start)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = viewModel.profileBio.value,
                onValueChange = { if (it.length <= 150) viewModel.profileBio.value = it },
                label = { Text("Bio Singkat (Maks 150 karakter)", color = Color.Gray) },
                supportingText = { Text("${viewModel.profileBio.value.length}/150", color = Color.Gray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyanAccent,
                    unfocusedBorderColor = Color.Gray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboard_bio_input")
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val dob = viewModel.profileBirthDate.value
                    val year = dob.split("-").firstOrNull()?.toIntOrNull()
                    if (year == null || year < 1920 || year > 2026) {
                        ageErrorText = "Silakan masukkan format YYYY-MM-DD yang valid (misal: 1999-05-18)"
                        return@Button
                    }
                    val age = 2026 - year
                    if (age < 18) {
                        ageErrorText = "Perhatian: Anda harus berusia minimal 18 tahun!"
                    } else if (viewModel.profileName.value.isBlank()) {
                        ageErrorText = "Silakan isi Nama panggilan Anda!"
                    } else {
                        viewModel.onboardingStep.value = 2
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SoftPurpleAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("onboard_step1_next")
            ) {
                Text("Lanjutkan ✨", color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        } else if (step == 2) {
            // STEP 2: Avatar & Gender & Interests Choice
            Text(
                text = "Kostum & Fitur Kosmos",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            
            Text(
                text = "Pilih Identitas Visual & Minat Anda di semesta ini:",
                color = Color.LightGray,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Select Avatar Row
            Text(
                text = "Pilih Avatar Planet Pelindungmu:",
                color = Color.White,
                fontSize = 14.sp,
                modifier = Modifier
                    .alpha(0.8f)
                    .align(Alignment.Start)
            )
            
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items((1..7).toList()) { avatarId ->
                    val isSelected = viewModel.selectedAvatarId.value == avatarId
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .border(
                                width = if (isSelected) 3.dp else 0.dp,
                                color = if (isSelected) NeonCyanAccent else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable { viewModel.selectedAvatarId.value = avatarId },
                        contentAlignment = Alignment.Center
                    ) {
                        CosmicAvatar(avatarId = avatarId, sizeDp = 64.dp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Choose Gender
            Text(
                text = "Jenis Kelamin Anda:",
                color = Color.White,
                fontSize = 14.sp,
                modifier = Modifier
                    .alpha(0.8f)
                    .align(Alignment.Start)
            )
            
            // Gender Dropdown substitution
            val genders = listOf("Pria", "Wanita", "Non-binary", "Prefer not to say")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                genders.forEach { g ->
                    val isSelected = viewModel.profileGender.value == g
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.profileGender.value = g },
                        label = { Text(g) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonCyanAccent.copy(alpha = 0.3f),
                            selectedLabelColor = NeonCyanAccent,
                            containerColor = OrbitPurple,
                            labelColor = Color.LightGray
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Select Interests Custom Tags (max 5)
            val interestList = listOf(
                "Musik", "Game", "Kopi", "Sains", "Fotografi",
                "Traveling", "Kuliner", "Film", "Yoga", "Kucing", "Olahraga", "Seni"
            )
            Text(
                text = "Pilih Minat Anda (Maksimal 5 tag):",
                color = Color.White,
                fontSize = 14.sp,
                modifier = Modifier
                    .alpha(0.8f)
                    .align(Alignment.Start)
            )

            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                interestList.forEach { tag ->
                    val isSelected = viewModel.selectedTags.value.contains(tag)
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            val current = viewModel.selectedTags.value.toMutableSet()
                            if (isSelected) {
                                current.remove(tag)
                            } else {
                                if (current.size < 5) current.add(tag)
                            }
                            viewModel.selectedTags.value = current
                        },
                        label = { Text(tag) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonPurpleAccent.copy(alpha = 0.4f),
                            selectedLabelColor = Color.White,
                            containerColor = OrbitPurple,
                            labelColor = Color.LightGray
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { viewModel.onboardingStep.value = 3 },
                colors = ButtonDefaults.buttonColors(containerColor = SoftPurpleAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("onboard_step2_next")
            ) {
                Text("Lanjutkan Preferences ✨", color = Color.White)
            }
        } else if (step == 3) {
            // STEP 3: Companion Preferences
            Text(
                text = "Target Saringan Orbit",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Tentukan kriteria rasi bintang yang ingin kamu temui:",
                color = Color.LightGray,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 20.dp)
            )

            // Interested in
            Text(
                text = "Mencari rasi bintang jenis:",
                color = Color.White,
                fontSize = 14.sp,
                modifier = Modifier
                    .alpha(0.8f)
                    .align(Alignment.Start)
            )
            
            val targetGenders = listOf("Pria", "Wanita", "Semua")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                targetGenders.forEach { t ->
                    val isSelected = viewModel.profileInterestedIn.value == t
                    Button(
                        onClick = { viewModel.profileInterestedIn.value = t },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) NeonCyanAccent else OrbitPurple,
                            contentColor = if (isSelected) SpaceVoid else Color.LightGray
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(t)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Min and Max Age slider representation
            Text(
                text = "Rentang Usia: ${viewModel.prefMinAge.value} - ${viewModel.prefMaxAge.value} tahun",
                color = Color.White,
                fontSize = 14.sp,
                modifier = Modifier
                    .alpha(0.8f)
                    .align(Alignment.Start)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("min", color = Color.Gray, fontSize = 11.sp)
                Slider(
                    value = viewModel.prefMinAge.value.toFloat(),
                    onValueChange = { viewModel.prefMinAge.value = it.toInt() },
                    valueRange = 18f..35f,
                    colors = SliderDefaults.colors(
                        thumbColor = NeonCyanAccent,
                        activeTrackColor = NeonCyanAccent
                    ),
                    modifier = Modifier.weight(1f)
                )
                Text("max", color = Color.Gray, fontSize = 11.sp)
                Slider(
                    value = viewModel.prefMaxAge.value.toFloat(),
                    onValueChange = { viewModel.prefMaxAge.value = it.toInt() },
                    valueRange = 30f..60f,
                    colors = SliderDefaults.colors(
                        thumbColor = NeonCyanAccent,
                        activeTrackColor = NeonCyanAccent
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Max Distance range slider representation
            Text(
                text = "Jarak Maksimal: ${viewModel.prefDistance.value} km",
                color = Color.White,
                fontSize = 14.sp,
                modifier = Modifier
                    .alpha(0.8f)
                    .align(Alignment.Start)
            )
            Slider(
                value = viewModel.prefDistance.value.toFloat(),
                onValueChange = { viewModel.prefDistance.value = it.toInt() },
                valueRange = 5f..150f,
                colors = SliderDefaults.colors(
                    thumbColor = NeonCyanAccent,
                    activeTrackColor = NeonCyanAccent
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = { 
                    viewModel.completeOnboarding()
                    onComplete()
                },
                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("onboard_complete_button")
            ) {
                Text("Buka Orbit Astro Match! 🚀", color = SpaceVoid, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// Minimal FlowRow implementation since native FlowRow requires special experimental setups in older Compose
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable () -> Unit
) {
    // Basic Custom layout to stack chips cleanly on multiple rows
    Box(modifier = modifier) {
        Column(verticalArrangement = verticalArrangement) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = horizontalArrangement,
                verticalAlignment = Alignment.CenterVertically
            ) {
                content()
            }
        }
    }
}

// 2. Feed Swipe Screen
@Composable
fun FeedScreen(
    viewModel: AstroViewModel,
    onOpenConversations: () -> Unit,
    onGoToProfile: () -> Unit
) {
    val currentCard by viewModel.currentCardProfile
    val card = currentCard
    val remainingLikes = viewModel.maxDailyLikes - viewModel.dailyLikesUsed.value
    val progressFraction = (remainingLikes.toFloat() / viewModel.maxDailyLikes).coerceIn(0f, 1f)
    
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top appbar info (Elegant Dark Header)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            brush = Brush.sweepGradient(
                                colors = listOf(SoftPurpleAccent, NeonCyanAccent, SoftPurpleAccent)
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = "Cosmic Emblem Logo",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "ASTRO MATCH",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
            
            // Progress Bar of Remaining Likes (Tailwind layout replication)
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$remainingLikes/${viewModel.maxDailyLikes} DAILY LIKES REMAINING",
                    color = Color(0xFF938F99),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .width(110.dp)
                        .height(5.dp)
                        .background(OrbitPurple, CircleShape)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progressFraction)
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(SoftPurpleAccent, NeonCyanAccent)
                                ),
                                shape = CircleShape
                            )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Main Feed Stack representation (Glassmorphism layout card with floating action controls)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (card != null) {
                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 8.dp)
                            .testTag("profile_swipe_card"),
                        shape = RoundedCornerShape(32.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = OrbitPurple.copy(alpha = 0.90f)
                        ),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Drawing dynamic custom cosmic illustration avatar
                            Box(
                                modifier = Modifier
                                    .weight(1.1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                CosmicAvatar(
                                    avatarId = card.avatarId,
                                    sizeDp = 180.dp,
                                    modifier = Modifier.blur(if (card.isIncognito) 16.dp else 0.dp)
                                )
                                if (card.isIncognito) {
                                    Box(
                                        modifier = Modifier
                                            .background(SpaceVoid.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                            .padding(8.dp)
                                    ) {
                                        Text("Mode Incognito Aktif", color = Color.White, fontSize = 12.sp)
                                    }
                                }
                            }

                            // Profile details with floating layout accents
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Start,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${card.displayName}, ${card.age}",
                                        color = Color.White,
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .background(Color(0xFF4ADE80), CircleShape)
                                            .border(1.dp, DeepSpaceBackground, CircleShape)
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = if (card.showDistance) "📍 ${card.distanceKm} km away — ~ Nebula District" else "📍 5.0 km away — ~ Nebula District",
                                    color = Color(0xFF938F99),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Custom scrollable bio with high readability matching #CAC4D0
                                Text(
                                    text = card.bio,
                                    color = Color(0xFFCAC4D0),
                                    fontSize = 14.sp,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                    lineHeight = 20.sp
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Display Interest Chips tags (Backdrop-blur aesthetic replication)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    card.tags.split(",").forEach { tag ->
                                        if (tag.isNotBlank()) {
                                            val trimmed = tag.trim()
                                            val tagText = if (!trimmed.startsWith("🔭") && !trimmed.startsWith("🛸") && !trimmed.startsWith("☕")) {
                                                "✨ $trimmed"
                                            } else {
                                                trimmed
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .background(
                                                        Color.White.copy(alpha = 0.10f),
                                                        RoundedCornerShape(20.dp)
                                                    )
                                                    .border(
                                                        1.dp,
                                                        Color.White.copy(alpha = 0.10f),
                                                        RoundedCornerShape(20.dp)
                                                    )
                                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                Text(
                                                    text = tagText,
                                                    color = Color.White,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Floating Vertical Action buttons overlay matching exact CSS placement
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(bottom = 28.dp, end = 20.dp)
                            .width(60.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // SKIP BUTTON
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.handleSwipe(card.uid, loved = false)
                            },
                            modifier = Modifier
                                .size(52.dp)
                                .background(OrbitPurple, CircleShape)
                                .border(1.dp, Color(0x30EF4444), CircleShape)
                                .testTag("skip_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Skip",
                                tint = SkipRed,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        // LIKE BUTTON
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.handleSwipe(card.uid, loved = true)
                            },
                            modifier = Modifier
                                .size(52.dp)
                                .background(
                                    brush = Brush.sweepGradient(
                                        colors = listOf(SoftPurpleAccent, NeonCyanAccent, SoftPurpleAccent)
                                    ),
                                    shape = CircleShape
                                )
                                .testTag("like_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = "Like",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            } else {
                // Empty state
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = "No more matches",
                        tint = NeonCyanAccent,
                        modifier = Modifier
                            .size(100.dp)
                            .graphicsLayer {
                                rotationZ = 15f
                            }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Nebula Kosong!",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Belum ada rasi bintang baru yang sinkron dengan orbit usiamu. Coba perluas preferensi saringan atau tekan Atur Ulang.",
                        color = Color.LightGray,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.resetMatchesAndFeed() },
                        colors = ButtonDefaults.buttonColors(containerColor = SoftPurpleAccent),
                        modifier = Modifier.testTag("reset_feed_button")
                    ) {
                        Text("Atur Ulang Orbit & Like ✨")
                    }
                }
            }
        }
    }
}

// 3. New Match Dialog Modal representation
@Composable
fun NewMatchDialog(
    matchedWith: ProfileEntity,
    myAvatarId: Int,
    onClose: () -> Unit,
    onStartChat: () -> Unit
) {
    // Beautiful full-screen celestial burst animation
    val infiniteTransition = rememberInfiniteTransition(label = "ring_rotate")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceVoid.copy(alpha = 0.95f))
            .clickable(onClick = onClose), // dismiss on outside touch
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth()
                .clickable(enabled = false) { }, // consume click inside
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "ASTRO MATCH!",
                color = NeonCyanAccent,
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("match_congrats_heading")
            )
            
            Text(
                text = "Rasi bintang kalian bertumpukan di orbit cinta! ✨🛸",
                color = Color.White,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 32.dp)
            )

            // Double overlapping planetary avatars with neon circle spinning ring
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .drawBehind {
                        // Drawing neon concentric stellar rings
                        drawCircle(
                            color = NeonPurpleAccent.copy(alpha = 0.3f),
                            radius = size.width * 0.44f,
                            style = Stroke(width = 2f)
                        )
                        drawCircle(
                            color = NeonCyanAccent.copy(alpha = 0.3f),
                            radius = size.width * 0.48f,
                            style = Stroke(width = 1f)
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                // Rotating Ring Canvas orbit representation
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val angleRad = Math.toRadians(rotation.toDouble())
                    val r = size.width * 0.38f
                    val orbX = (size.width / 2f) + r * cos(angleRad).toFloat()
                    val orbY = (size.height / 2f) + r * sin(angleRad).toFloat()
                    
                    drawCircle(
                        color = NeonCyanAccent,
                        radius = 12f,
                        center = Offset(orbX, orbY)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy((-30).dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CosmicAvatar(
                        avatarId = myAvatarId,
                        sizeDp = 96.dp,
                        modifier = Modifier.border(3.dp, Color.White, CircleShape)
                    )
                    CosmicAvatar(
                        avatarId = matchedWith.avatarId,
                        sizeDp = 96.dp,
                        modifier = Modifier.border(3.dp, NeonCyanAccent, CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = "Kamu dan ${matchedWith.displayName} saling menyukai!",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onStartChat,
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyanAccent),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("match_chat_now")
            ) {
                Text("Mulai Mengirim Sinyal Pesan 🪐", color = SpaceVoid, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onClose,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Teruskan Berburu Rasi Bintang")
            }
        }
    }
}

// 4. Matches & Conversations List Screen
@Composable
fun MatchesListScreen(
    viewModel: AstroViewModel,
    onOpenChat: (String, ProfileEntity) -> Unit
) {
    val matches by viewModel.matchesList.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp)
    ) {
        Text(
            text = "Koneksi Rasi Bintang",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Who Liked Me mock section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = OrbitPurple.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Visibility,
                        contentDescription = "Who Liked Me",
                        tint = NeonCyanAccent,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Siapa yang Menyukaiku?", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("Tonton iklan gratis untuk membuka", color = Color.LightGray, fontSize = 11.sp)
                    }
                }
                TextButton(
                    onClick = { viewModel.showPaywall.value = true },
                    colors = ButtonDefaults.textButtonColors(contentColor = NeonCyanAccent)
                ) {
                    Text("Buka ✨")
                }
            }
        }

        if (matches.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Filled.Forum,
                    contentDescription = "No chats",
                    tint = SoftPurpleAccent,
                    modifier = Modifier.size(72.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Belum Ada Sambungan Sinyal",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = "Ayo swipe kanan ❤️ pada rasi bintang yang cocok untuk memicu obrolan baru!",
                    color = Color.LightGray,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(matches) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenChat(item.match.matchId, item.profile) }
                            .testTag("match_item_card"),
                        colors = CardDefaults.cardColors(containerColor = OrbitPurple.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.1f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CosmicAvatar(avatarId = item.profile.avatarId, sizeDp = 52.dp)
                            
                            Spacer(modifier = Modifier.width(12.dp))
                            
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = item.profile.displayName,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                    Text(
                                        text = "Online",
                                        color = NeonCyanAccent,
                                        fontSize = 10.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.match.lastMessage.ifBlank { "Mulai obrolan takdir bintang..." },
                                    color = Color.LightGray,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// 5. Active Chat Room Screen
@Composable
fun ChatRoomScreen(
    viewModel: AstroViewModel,
    onBack: () -> Unit
) {
    val recipient = viewModel.activeMatchProfile.value ?: return
    val matchId = viewModel.activeMatchId.value ?: return
    val messages by viewModel.activeMessages.collectAsState()
    val isTyping by viewModel.isRecipientTyping
    
    var userMessageText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Scroll to bottom when messages list updates
    LaunchedEffect(messages.size, isTyping) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    var showOptionsDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // Chat room top header appbar
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SpaceVoid.copy(alpha = 0.9f)),
            shape = RectangleShape
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                    }
                    CosmicAvatar(avatarId = recipient.avatarId, sizeDp = 40.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = recipient.displayName,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = if (isTyping) "sedang mengirim sinyal... 🛰️" else "aktif di orbit",
                            color = if (isTyping) NeonCyanAccent else Color.LightGray.copy(alpha = 0.7f),
                            fontSize = 11.sp
                        )
                    }
                }

                // Options control block/unmatch
                Box {
                    IconButton(onClick = { showOptionsDialog = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu Opsi", tint = Color.LightGray)
                    }

                    DropdownMenu(
                        expanded = showOptionsDialog,
                        onDismissRequest = { showOptionsDialog = false },
                        modifier = Modifier.background(DeepSpaceBackground)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Hapus Match (Unmatch)", color = SkipRed) },
                            onClick = {
                                showOptionsDialog = false
                                viewModel.unmatchUser(matchId)
                                onBack()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Laporkan Pengguna", color = Color.White) },
                            onClick = {
                                showOptionsDialog = false
                                showReportDialog = true
                            }
                        )
                    }
                }
            }
        }

        // Chat bubble stream list
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { msg ->
                val isMe = msg.senderId == "my_user_session"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                ) {
                    Card(
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (isMe) 16.dp else 2.dp,
                            bottomEnd = if (isMe) 2.dp else 16.dp
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isMe) NeonPurpleAccent.copy(alpha = 0.8f) else OrbitPurple.copy(alpha = 0.8f)
                        ),
                        border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.1f)),
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = msg.text,
                                color = Color.White,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }

        // Dynamic typing representation
        if (isTyping) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${recipient.displayName} sedang mengetik...",
                    color = NeonCyanAccent,
                    fontSize = 11.sp
                )
            }
        }

        // Message input bar bottom with Rocket shape button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SpaceVoid.copy(alpha = 0.95f))
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = userMessageText,
                onValueChange = { userMessageText = it },
                placeholder = { Text("Ketik pesan antariksa...", color = Color.Gray) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonCyanAccent,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_field"),
                maxLines = 3
            )
            
            Spacer(modifier = Modifier.width(10.dp))

            IconButton(
                onClick = {
                    if (userMessageText.isNotBlank()) {
                        viewModel.sendUserChatMessage(userMessageText)
                        userMessageText = ""
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .background(NeonCyanAccent, CircleShape)
                    .testTag("chat_send_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Kirim",
                    tint = SpaceVoid
                )
            }
        }
    }

    // Report Safety Dialog
    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            containerColor = DeepSpaceBackground,
            title = { Text("Laporkan ${recipient.displayName}", color = Color.White) },
            text = {
                Column {
                    Text(
                        "Kenapa Anda melaporkan sinyal pengguna ini? Kami akan menindaklanjutinya secepat mungkin.",
                        color = Color.LightGray,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = reportReason,
                        onValueChange = { reportReason = it },
                        placeholder = { Text("misal: Pelanggaran, Spam, Kasar", color = Color.Gray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyanAccent,
                            unfocusedBorderColor = Color.Gray,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.sendReport(recipient.uid, reportReason)
                        showReportDialog = false
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SkipRed)
                ) {
                    Text("Kirim Laporan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) {
                    Text("Batal", color = Color.White)
                }
            }
        )
    }
}

// 6. Settings Screen
@Composable
fun ProfileSettingsScreen(
    viewModel: AstroViewModel,
    onLogout: () -> Unit
) {
    val me by viewModel.myProfile.collectAsState()
    
    // Inputs state
    var editName by remember(me) { mutableStateOf(me?.displayName ?: "") }
    var editBio by remember(me) { mutableStateOf(me?.bio ?: "") }
    var editGender by remember(me) { mutableStateOf(me?.gender ?: "Pria") }
    var editInterestedIn by remember(me) { mutableStateOf(me?.interestedIn ?: "Semua") }
    
    var prefMinAge by remember(me) { mutableStateOf(me?.ageRangeMin ?: 18) }
    var prefMaxAge by remember(me) { mutableStateOf(me?.ageRangeMax ?: 40) }
    var prefDistance by remember(me) { mutableStateOf(me?.maxDistance ?: 50) }
    
    var showDistance by remember(me) { mutableStateOf(me?.showDistance ?: true) }
    var isIncognito by remember(me) { mutableStateOf(me?.isIncognito ?: false) }
    
    val interestsList = me?.tags?.split(",")?.filter { it.isNotBlank() } ?: emptyList()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Text(
            text = "Pusat Orbit Pengguna",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Large Preview Avatar Card with rings
        Box(
            modifier = Modifier.size(130.dp),
            contentAlignment = Alignment.Center
        ) {
            CosmicAvatar(
                avatarId = me?.avatarId ?: 1,
                sizeDp = 100.dp,
                modifier = Modifier.border(3.dp, NeonCyanAccent, CircleShape)
            )
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = "Cosmic power",
                tint = StarYellow,
                modifier = Modifier
                    .size(28.dp)
                    .align(Alignment.TopEnd)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Usiamu: ${me?.age ?: 20} Tahun",
            color = Color.LightGray,
            fontSize = 14.sp
        )

        if (me?.isPremium == true) {
            Box(
                modifier = Modifier
                    .background(Brush.horizontalGradient(listOf(NeonCyanAccent, NeonPurpleAccent)), RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
                    .padding(top = 4.dp)
            ) {
                Text("ASTRO PREMIUM AKTIF", color = SpaceVoid, fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Fields Edit Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = OrbitPurple.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Edit Profil", color = NeonCyanAccent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = editName,
                    onValueChange = { editName = it },
                    label = { Text("Display Name", color = Color.Gray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyanAccent,
                        unfocusedBorderColor = Color.Gray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = editBio,
                    onValueChange = { if (it.length <= 150) editBio = it },
                    label = { Text("Bio Singkat", color = Color.Gray) },
                    supportingText = { Text("${editBio.length}/150", color = Color.Gray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyanAccent,
                        unfocusedBorderColor = Color.Gray,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Privacy Controls Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = OrbitPurple.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Privasi & Keamanan", color = NeonCyanAccent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(10.dp))

                // Tampilkan Jarak
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Tampilkan Jarak", color = Color.White, fontSize = 14.sp)
                        Text("Sembunyikan data jarak presisi Anda", color = Color.Gray, fontSize = 11.sp)
                    }
                    Switch(
                        checked = showDistance,
                        onCheckedChange = { showDistance = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = NeonCyanAccent)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Mode Incognito (Premium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Mode Incognito", color = Color.White, fontSize = 14.sp)
                            Icon(Icons.Filled.Lock, contentDescription = "Premium", tint = StarYellow, modifier = Modifier.size(14.dp).padding(start = 4.dp))
                        }
                        Text("Profil hanya terlihat setelah Anda menyukai mereka terlebih dahulu", color = Color.Gray, fontSize = 11.sp)
                    }
                    Switch(
                        checked = isIncognito,
                        onCheckedChange = { 
                            if (me?.isPremium == true) {
                                isIncognito = it
                            } else {
                                viewModel.showPaywall.value = true
                            }
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = NeonCyanAccent)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Preferences Slide Controls
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = OrbitPurple.copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Preferensi Pencarian", color = NeonCyanAccent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Mencari rasi bintang:", color = Color.White, fontSize = 13.sp)
                    Text(editInterestedIn, color = NeonCyanAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Pria", "Wanita", "Semua").forEach { target ->
                        val isSel = editInterestedIn == target
                        FilterChip(
                            selected = isSel,
                            onClick = { editInterestedIn = target },
                            label = { Text(target) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonCyanAccent.copy(alpha = 0.2f),
                                selectedLabelColor = NeonCyanAccent
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Umur Pencarian: $prefMinAge - $prefMaxAge tahun",
                    color = Color.White,
                    fontSize = 13.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Slider(
                        value = prefMinAge.toFloat(),
                        onValueChange = { prefMinAge = it.toInt() },
                        valueRange = 18f..35f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(thumbColor = NeonCyanAccent)
                    )
                    Slider(
                        value = prefMaxAge.toFloat(),
                        onValueChange = { prefMaxAge = it.toInt() },
                        valueRange = 30f..60f,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(thumbColor = NeonCyanAccent)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Jarak Temu Maksimal: $prefDistance km",
                    color = Color.White,
                    fontSize = 13.sp
                )
                Slider(
                    value = prefDistance.toFloat(),
                    onValueChange = { prefDistance = it.toInt() },
                    valueRange = 5f..150f,
                    colors = SliderDefaults.colors(thumbColor = NeonCyanAccent)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Confirm Updates Button
        Button(
            onClick = {
                viewModel.updatePreferences(
                    displayName = editName,
                    bio = editBio,
                    interestsStr = me?.tags ?: "",
                    gender = editGender,
                    interestedIn = editInterestedIn,
                    minAge = prefMinAge,
                    maxAge = prefMaxAge,
                    maxDist = prefDistance,
                    showDist = showDistance,
                    incognito = isIncognito,
                    premium = me?.isPremium ?: false
                )
            },
            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("apply_preferences_button")
        ) {
            Text("Simpan Sinyal Orbit Baru", color = SpaceVoid, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Reset Recommendations Feature (requested in prompt)
        OutlinedButton(
            onClick = { viewModel.resetMatchesAndFeed() },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("settings_reset_likes_button")
        ) {
            Text("Atur Ulang Like & Match")
        }

        if (me?.isPremium == false) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { viewModel.showPaywall.value = true },
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyanAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Bergabung Astro Premium 🚀", color = SpaceVoid)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(
            onClick = {
                viewModel.logout()
                onLogout()
            },
            colors = ButtonDefaults.textButtonColors(contentColor = SkipRed),
            modifier = Modifier.testTag("signout_button")
        ) {
            Text("Hapus Sesi Akun (GDPR) & Keluar")
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

// 7. Simulated Paywall Popup Dialog
@Composable
fun PremiumPaywallPopup(
    onDismiss: () -> Unit,
    onPurchase: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OrbitPurple,
        icon = { Icon(Icons.Filled.Stars, contentDescription = "Premium", tint = StarYellow, modifier = Modifier.size(48.dp)) },
        title = {
            Text(
                text = "Buka Galaksi Premium!",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Dapatkan akses tak tebatas ke rasi bintang dengan fitur-fitur super:",
                    color = Color.LightGray,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                val points = listOf(
                    "❤️ Jumlah Like Sepuasnya Tanpa Batas Harian!",
                    "🔒 Mode Incognito (Profil hanya terlihat untuk orang yang disukai)",
                    "🌠 Lihat Siapa Saja yang Menyukai Anda",
                    "🚀 Mengorbit prioritas di feed orang lain"
                )
                points.forEach { pt ->
                    Text(
                        text = pt,
                        color = Color.White,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Start,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onPurchase()
                },
                colors = ButtonDefaults.buttonColors(containerColor = StarYellow, contentColor = SpaceVoid)
            ) {
                Text("Uji Coba Premium 🚀", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Nanti Dulu", color = Color.White)
            }
        }
    )
}
