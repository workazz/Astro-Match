package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AstroRepository(private val astroDao: AstroDao) {

    fun getMyProfileFlow(): Flow<ProfileEntity?> = astroDao.getMyProfileFlow()

    suspend fun getMyProfile(): ProfileEntity? = withContext(Dispatchers.IO) {
        astroDao.getMyProfile()
    }

    suspend fun getProfileByUid(uid: String): ProfileEntity? = withContext(Dispatchers.IO) {
        astroDao.getProfileByUid(uid)
    }

    fun getAllOtherProfilesFlow(): Flow<List<ProfileEntity>> = astroDao.getAllOtherProfilesFlow()

    suspend fun getAllOtherProfiles(): List<ProfileEntity> = withContext(Dispatchers.IO) {
        astroDao.getAllOtherProfiles()
    }

    suspend fun saveProfile(profile: ProfileEntity) = withContext(Dispatchers.IO) {
        astroDao.insertProfile(profile)
    }

    // Likes
    suspend fun insertLike(like: LikeEntity) = withContext(Dispatchers.IO) {
        astroDao.insertLike(like)
    }

    suspend fun getLikeBetweenUsers(fromUid: String, toUid: String): LikeEntity? = withContext(Dispatchers.IO) {
        astroDao.getLikeBetweenUsers(fromUid, toUid)
    }

    fun getLikesFromUserFlow(fromUid: String): Flow<List<LikeEntity>> = astroDao.getLikesFromUserFlow(fromUid)

    fun getLikesTargetedToMeFlow(toUid: String): Flow<List<LikeEntity>> = astroDao.getLikesTargetedToMeFlow(toUid)

    suspend fun getLikesFromUser(fromUid: String): List<LikeEntity> = withContext(Dispatchers.IO) {
        astroDao.getLikesFromUser(fromUid)
    }

    // Matches
    suspend fun insertMatch(match: MatchEntity) = withContext(Dispatchers.IO) {
        astroDao.insertMatch(match)
    }

    fun getMatchesForUserFlow(uid: String): Flow<List<MatchEntity>> = astroDao.getMatchesForUserFlow(uid)

    suspend fun getMatchById(matchId: String): MatchEntity? = withContext(Dispatchers.IO) {
        astroDao.getMatchById(matchId)
    }

    suspend fun deleteMatch(matchId: String) = withContext(Dispatchers.IO) {
        astroDao.deleteMessagesForMatch(matchId)
        astroDao.deleteMatchById(matchId)
    }

    // Messages
    suspend fun insertMessage(message: MessageEntity) = withContext(Dispatchers.IO) {
        astroDao.insertMessage(message)
        astroDao.updateMatchLastMessage(message.matchId, message.text, message.timestamp)
    }

    fun getMessagesForMatchFlow(matchId: String): Flow<List<MessageEntity>> = astroDao.getMessagesForMatchFlow(matchId)

    // Reset Data
    suspend fun resetLikesAndMatches() = withContext(Dispatchers.IO) {
        astroDao.deleteAllLikes()
        astroDao.deleteAllMatches()
        astroDao.deleteAllMessages()
    }

    suspend fun recreateMockProfiles(mockProfiles: List<ProfileEntity>) = withContext(Dispatchers.IO) {
        astroDao.deleteOtherProfiles()
        for (profile in mockProfiles) {
            astroDao.insertProfile(profile)
        }
    }
}
