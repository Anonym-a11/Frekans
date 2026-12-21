package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StationDao {

    @Query("SELECT * FROM saved_stations WHERE isFavorite = 1 ORDER BY addedAt DESC")
    fun observeFavorites(): Flow<List<SavedStationEntity>>

    @Query("SELECT id FROM saved_stations WHERE isFavorite = 1")
    fun observeFavoriteIds(): Flow<List<String>>

    @Query("SELECT * FROM saved_stations WHERE lastPlayedAt > 0 ORDER BY lastPlayedAt DESC LIMIT 20")
    fun observeRecentHistory(): Flow<List<SavedStationEntity>>

    @Query("SELECT * FROM saved_stations WHERE isCustom = 1 ORDER BY addedAt DESC")
    fun observeCustomStations(): Flow<List<SavedStationEntity>>

    @Query("SELECT * FROM saved_stations WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): SavedStationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: SavedStationEntity)

    @Query("UPDATE saved_stations SET isFavorite = :isFavorite, addedAt = :addedAt WHERE id = :id")
    suspend fun updateFavoriteStatus(id: String, isFavorite: Boolean, addedAt: Long)

    @Query("UPDATE saved_stations SET lastPlayedAt = :lastPlayedAt WHERE id = :id")
    suspend fun updateLastPlayed(id: String, lastPlayedAt: Long)

    @Query("DELETE FROM saved_stations WHERE id = :id AND isCustom = 1")
    suspend fun deleteCustomStation(id: String)

    @Query("DELETE FROM saved_stations WHERE isFavorite = 0 AND isCustom = 0 AND lastPlayedAt < :threshold")
    suspend fun pruneOldHistory(threshold: Long)
}
