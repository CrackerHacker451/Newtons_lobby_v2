package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 0")
    fun getUserProfileFlow(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 0")
    suspend fun getUserProfile(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: UserProfileEntity)

    @Update
    suspend fun updateProfile(profile: UserProfileEntity)

    @Query("UPDATE user_profile SET tokens = :newBalance WHERE id = 0")
    suspend fun updateTokens(newBalance: Int)
}

@Dao
interface HiringListingsDao {
    @Query("SELECT * FROM hiring_listings WHERE isHireMeActive = 1 ORDER BY rating DESC")
    fun getAllActiveListings(): Flow<List<HiringListingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListing(listing: HiringListingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllListings(listings: List<HiringListingEntity>)

    @Query("UPDATE hiring_listings SET isHireMeActive = :active WHERE studentId = :studentId")
    suspend fun updateActiveStatus(studentId: String, active: Boolean)
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE lobbyId = :lobbyId ORDER BY timestamp ASC")
    fun getMessagesForLobby(lobbyId: String): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Query("DELETE FROM messages WHERE lobbyId = :lobbyId")
    suspend fun deleteMessagesForLobby(lobbyId: String)
}
