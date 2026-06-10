package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AstroDao {

    // Me/Profiles
    @Query("SELECT * FROM profiles WHERE isMe = 1 LIMIT 1")
    fun getMyProfileFlow(): Flow<ProfileEntity?>

    @Query("SELECT * FROM profiles WHERE isMe = 1 LIMIT 1")
    suspend fun getMyProfile(): ProfileEntity?

    @Query("SELECT * FROM profiles WHERE uid = :uid LIMIT 1")
    suspend fun getProfileByUid(uid: String): ProfileEntity?

    @Query("SELECT * FROM profiles WHERE isMe = 0")
    fun getAllOtherProfilesFlow(): Flow<List<ProfileEntity>>

    @Query("SELECT * FROM profiles WHERE isMe = 0")
    suspend fun getAllOtherProfiles(): List<ProfileEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ProfileEntity)

    // Likes/Swipes
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLike(like: LikeEntity)

    @Query("SELECT * FROM likes WHERE fromUid = :fromUid")
    fun getLikesFromUserFlow(fromUid: String): Flow<List<LikeEntity>>

    @Query("SELECT * FROM likes WHERE fromUid = :fromUid AND toUid = :toUid LIMIT 1")
    suspend fun getLikeBetweenUsers(fromUid: String, toUid: String): LikeEntity?

    @Query("SELECT * FROM likes WHERE toUid = :toUid AND status = 'like'")
    fun getLikesTargetedToMeFlow(toUid: String): Flow<List<LikeEntity>>

    @Query("SELECT * FROM likes WHERE fromUid = :fromUid")
    suspend fun getLikesFromUser(fromUid: String): List<LikeEntity>

    // Matches
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: MatchEntity)

    @Update
    suspend fun updateMatch(match: MatchEntity)

    @Query("SELECT * FROM matches WHERE user1Id = :uid OR user2Id = :uid ORDER BY lastMessageTimestamp DESC, timestamp DESC")
    fun getMatchesForUserFlow(uid: String): Flow<List<MatchEntity>>

    @Query("SELECT * FROM matches WHERE matchId = :matchId LIMIT 1")
    suspend fun getMatchById(matchId: String): MatchEntity?

    @Query("DELETE FROM matches WHERE matchId = :matchId")
    suspend fun deleteMatchById(matchId: String)

    // Messages
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Query("SELECT * FROM messages WHERE matchId = :matchId ORDER BY timestamp ASC")
    fun getMessagesForMatchFlow(matchId: String): Flow<List<MessageEntity>>

    @Query("UPDATE matches SET lastMessage = :text, lastMessageTimestamp = :timestamp WHERE matchId = :matchId")
    suspend fun updateMatchLastMessage(matchId: String, text: String, timestamp: Long)

    @Query("DELETE FROM messages WHERE matchId = :matchId")
    suspend fun deleteMessagesForMatch(matchId: String)

    // Core Reset Actions
    @Query("DELETE FROM likes")
    suspend fun deleteAllLikes()

    @Query("DELETE FROM matches")
    suspend fun deleteAllMatches()

    @Query("DELETE FROM messages")
    suspend fun deleteAllMessages()

    @Query("DELETE FROM profiles WHERE isMe = 0")
    suspend fun deleteOtherProfiles()
}
