package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [CachedWeatherEntity::class, SavedLocationEntity::class, BriefEventEntity::class],
  version = 2,
  exportSchema = false,
)
abstract class WeatherDatabase : RoomDatabase() {
  abstract fun weatherDao(): WeatherDao

  companion object {
    @Volatile private var instance: WeatherDatabase? = null

    fun getInstance(context: Context): WeatherDatabase {
      return instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                WeatherDatabase::class.java,
                "now_brief_weather.db",
              )
              .fallbackToDestructiveMigration(dropAllTables = true)
              .build()
              .also { instance = it }
        }
    }
  }
}
