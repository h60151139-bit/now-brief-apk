package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherDao {
  @Query("SELECT * FROM cached_weather WHERE locationId = :locationId LIMIT 1")
  fun observeCachedWeather(locationId: String): Flow<CachedWeatherEntity?>

  @Query("SELECT * FROM cached_weather WHERE locationId = :locationId LIMIT 1")
  suspend fun getCachedWeather(locationId: String): CachedWeatherEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertCachedWeather(entity: CachedWeatherEntity)

  @Query("DELETE FROM cached_weather")
  suspend fun clearAllWeatherCache()

  @Query("SELECT * FROM saved_locations ORDER BY isGps DESC, addedAtEpochMs ASC")
  fun observeSavedLocations(): Flow<List<SavedLocationEntity>>

  @Query("SELECT * FROM saved_locations WHERE id = :id LIMIT 1")
  suspend fun getLocationById(id: String): SavedLocationEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertSavedLocation(location: SavedLocationEntity)

  @Query("DELETE FROM saved_locations WHERE id = :id")
  suspend fun deleteSavedLocation(id: String)

  @Query("SELECT COUNT(*) FROM saved_locations")
  suspend fun countSavedLocations(): Int

  @Query("SELECT * FROM brief_events ORDER BY createdAtEpochMs ASC")
  fun observeEvents(): Flow<List<BriefEventEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertEvent(event: BriefEventEntity)

  @Query("DELETE FROM brief_events WHERE id = :id")
  suspend fun deleteEvent(id: Long)
}
