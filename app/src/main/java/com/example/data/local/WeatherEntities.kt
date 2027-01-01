package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_weather")
data class CachedWeatherEntity(
  @PrimaryKey val locationId: String,
  val cityName: String,
  val country: String,
  val latitude: Double,
  val longitude: Double,
  val responseJson: String,
  val fetchedAtEpochMs: Long,
)

@Entity(tableName = "saved_locations")
data class SavedLocationEntity(
  @PrimaryKey val id: String,
  val name: String,
  val country: String,
  val admin1: String?,
  val latitude: Double,
  val longitude: Double,
  val isGps: Boolean,
  val addedAtEpochMs: Long,
)

@Entity(tableName = "brief_events")
data class BriefEventEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val title: String,
  val timeLabel: String,
  val createdAtEpochMs: Long,
)
