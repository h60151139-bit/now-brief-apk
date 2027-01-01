package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ClockFormat
import com.example.data.model.CustomBriefCard
import com.example.data.model.CustomCardCodec
import com.example.data.model.LocationInfo
import com.example.data.model.MAX_CUSTOM_CARDS
import com.example.data.model.TemperatureUnit
import com.example.data.model.ThemeOverride
import com.example.data.model.UserPreferences
import com.example.data.model.WindUnit
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.nowBriefDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "now_brief_preferences")

class PreferencesRepository(private val context: Context) {

  private object Keys {
    val HAS_SEEN_STARTER = booleanPreferencesKey("has_seen_starter")
    val USER_NAME = stringPreferencesKey("user_name")
    val TEMPERATURE_UNIT = stringPreferencesKey("temperature_unit")
    val WIND_UNIT = stringPreferencesKey("wind_unit")
    val THEME_OVERRIDE = stringPreferencesKey("theme_override")
    val CLOCK_FORMAT = stringPreferencesKey("clock_format")
    val SHOW_PRIMARY_TIP = booleanPreferencesKey("show_primary_tip")
    val SHOW_TEMP_TREND_TIP = booleanPreferencesKey("show_temp_trend_tip")
    val SHOW_HOURLY_DETAIL_ON_TAP = booleanPreferencesKey("show_hourly_detail_on_tap")
    val SHOW_LOCATION_PIN = booleanPreferencesKey("show_location_pin")
    val SHOW_MORNING_ALARM_CARD = booleanPreferencesKey("show_morning_alarm_card")
    val MORNING_ALARM_ENABLED = booleanPreferencesKey("morning_alarm_enabled")
    val MORNING_ALARM_HOUR = intPreferencesKey("morning_alarm_hour")
    val MORNING_ALARM_MINUTE = intPreferencesKey("morning_alarm_minute")
    val ACTIVE_LOCATION_ID = stringPreferencesKey("active_location_id")
    val MEMORY_PHOTO_URI = stringPreferencesKey("memory_photo_uri")
    val SHOW_AUDIO_BRIEF_BUTTON = booleanPreferencesKey("show_audio_brief_button")
    val EXPAND_WITHOUT_UNLOCKING = booleanPreferencesKey("expand_without_unlocking")
    val ALLOW_HEALTH_DATA = booleanPreferencesKey("allow_health_data")
    val CUSTOM_CARDS_JSON = stringPreferencesKey("custom_cards_json")
    val SHOW_WEATHER_CARD = booleanPreferencesKey("show_weather_card")
    val SHOW_SEVERE_ALERTS = booleanPreferencesKey("show_severe_alerts")
    val SHOW_POLLEN_OUTLOOK = booleanPreferencesKey("show_pollen_outlook")
    val SHOW_ENERGY_SCORE = booleanPreferencesKey("show_energy_score")
    val SHOW_SLEEP_SCORE = booleanPreferencesKey("show_sleep_score")
    val SHOW_WEEKLY_WORKOUT = booleanPreferencesKey("show_weekly_workout")
    val SHOW_HYDRATION_TRACKER = booleanPreferencesKey("show_hydration_tracker")
    val SHOW_CALENDAR_EVENTS = booleanPreferencesKey("show_calendar_events")
    val SHOW_PARKING_SPOT = booleanPreferencesKey("show_parking_spot")
    val SHOW_SLEEP_ENVIRONMENT = booleanPreferencesKey("show_sleep_environment")
    val SHOW_HOME_SECURITY = booleanPreferencesKey("show_home_security")
    val SHOW_MEMORIES = booleanPreferencesKey("show_memories")
    val SHOW_NEWS_CARD = booleanPreferencesKey("show_news_card")
    val WATER_GLASSES = intPreferencesKey("water_glasses")
    val WATER_RESET_DAY_KEY = stringPreferencesKey("water_reset_day_key")
    val ENERGY_SCORE = intPreferencesKey("energy_score")
    val ENERGY_DELTA = intPreferencesKey("energy_delta")
    val SLEEP_SCORE = intPreferencesKey("sleep_score")
    val SLEEP_DELTA = intPreferencesKey("sleep_delta")
    val SLEEP_BEDTIME = stringPreferencesKey("sleep_bedtime")
    val SLEEP_WAKE_TIME = stringPreferencesKey("sleep_wake_time")
    val SLEEP_DURATION_TEXT = stringPreferencesKey("sleep_duration_text")
    val WORKOUT_SESSIONS = intPreferencesKey("workout_sessions")
    val WORKOUT_CALORIES = intPreferencesKey("workout_calories")
    val WORKOUT_DURATION_MINUTES = intPreferencesKey("workout_duration_minutes")
    val WORKOUT_PRIMARY_NAME = stringPreferencesKey("workout_primary_name")
    val DRIVING_TRIPS = intPreferencesKey("driving_trips")
    val DRIVING_DISTANCE_KM = doublePreferencesKey("driving_distance_km")
    val DRIVING_DURATION_MINUTES = intPreferencesKey("driving_duration_minutes")
    val DRIVING_STYLE = stringPreferencesKey("driving_style")
    val PARKING_LABEL = stringPreferencesKey("parking_label")
    val PARKING_LAT = doublePreferencesKey("parking_lat")
    val PARKING_LNG = doublePreferencesKey("parking_lng")
    val PARKING_SAVED_AT_MS = longPreferencesKey("parking_saved_at_ms")
  }

  val preferences: Flow<UserPreferences> =
    context.nowBriefDataStore.data
      .catch { exception ->
        if (exception is IOException) {
          emit(emptyPreferences())
        } else {
          throw exception
        }
      }
      .map { prefs ->
        UserPreferences(
          hasSeenStarter = prefs[Keys.HAS_SEEN_STARTER] ?: false,
          userName = prefs[Keys.USER_NAME].orEmpty(),
          temperatureUnit =
            prefs[Keys.TEMPERATURE_UNIT]?.let { name ->
              TemperatureUnit.entries.firstOrNull { it.name == name }
            } ?: TemperatureUnit.CELSIUS,
          windUnit =
            prefs[Keys.WIND_UNIT]?.let { name -> WindUnit.entries.firstOrNull { it.name == name } }
              ?: WindUnit.KMH,
          themeOverride =
            prefs[Keys.THEME_OVERRIDE]?.let { name ->
              ThemeOverride.entries.firstOrNull { it.name == name }
            } ?: ThemeOverride.AUTO,
          clockFormat =
            prefs[Keys.CLOCK_FORMAT]?.let { name ->
              ClockFormat.entries.firstOrNull { it.name == name }
            } ?: ClockFormat.H12,
          showPrimaryTip = prefs[Keys.SHOW_PRIMARY_TIP] ?: true,
          showTempTrendTip = prefs[Keys.SHOW_TEMP_TREND_TIP] ?: true,
          showHourlyDetailOnTap = prefs[Keys.SHOW_HOURLY_DETAIL_ON_TAP] ?: true,
          showLocationPin = prefs[Keys.SHOW_LOCATION_PIN] ?: true,
          showMorningAlarmCard = prefs[Keys.SHOW_MORNING_ALARM_CARD] ?: true,
          morningAlarmEnabled = prefs[Keys.MORNING_ALARM_ENABLED] ?: false,
          morningAlarmHour = (prefs[Keys.MORNING_ALARM_HOUR] ?: 7).coerceIn(0, 23),
          morningAlarmMinute = (prefs[Keys.MORNING_ALARM_MINUTE] ?: 0).coerceIn(0, 59),
          activeLocationId = prefs[Keys.ACTIVE_LOCATION_ID] ?: LocationInfo.DefaultMutrah.id,
          memoryPhotoUri = prefs[Keys.MEMORY_PHOTO_URI].orEmpty(),
          showAudioBriefButton = prefs[Keys.SHOW_AUDIO_BRIEF_BUTTON] ?: true,
          expandWithoutUnlocking = prefs[Keys.EXPAND_WITHOUT_UNLOCKING] ?: true,
          allowHealthData = prefs[Keys.ALLOW_HEALTH_DATA] ?: false,
          showWeatherCard = prefs[Keys.SHOW_WEATHER_CARD] ?: true,
          showSevereAlerts = prefs[Keys.SHOW_SEVERE_ALERTS] ?: true,
          showPollenOutlook = prefs[Keys.SHOW_POLLEN_OUTLOOK] ?: true,
          showEnergyScore = prefs[Keys.SHOW_ENERGY_SCORE] ?: true,
          showSleepScore = prefs[Keys.SHOW_SLEEP_SCORE] ?: true,
          showWeeklyWorkout = prefs[Keys.SHOW_WEEKLY_WORKOUT] ?: true,
          showHydrationTracker = prefs[Keys.SHOW_HYDRATION_TRACKER] ?: true,
          showCalendarEvents = prefs[Keys.SHOW_CALENDAR_EVENTS] ?: true,
          showParkingSpot = prefs[Keys.SHOW_PARKING_SPOT] ?: false,
          showSleepEnvironment = prefs[Keys.SHOW_SLEEP_ENVIRONMENT] ?: true,
          showHomeSecurity = prefs[Keys.SHOW_HOME_SECURITY] ?: true,
          showMemories = prefs[Keys.SHOW_MEMORIES] ?: true,
          showNewsCard = prefs[Keys.SHOW_NEWS_CARD] ?: true,
          waterGlasses = (prefs[Keys.WATER_GLASSES] ?: 0).coerceIn(0, 12),
          waterResetDayKey = prefs[Keys.WATER_RESET_DAY_KEY].orEmpty(),
          energyScore = prefs[Keys.ENERGY_SCORE],
          energyDelta = prefs[Keys.ENERGY_DELTA] ?: 0,
          sleepScore = prefs[Keys.SLEEP_SCORE],
          sleepDelta = prefs[Keys.SLEEP_DELTA] ?: 0,
          sleepBedtime = prefs[Keys.SLEEP_BEDTIME].orEmpty(),
          sleepWakeTime = prefs[Keys.SLEEP_WAKE_TIME].orEmpty(),
          sleepDurationText = prefs[Keys.SLEEP_DURATION_TEXT].orEmpty(),
          workoutSessions = prefs[Keys.WORKOUT_SESSIONS] ?: 0,
          workoutCalories = prefs[Keys.WORKOUT_CALORIES] ?: 0,
          workoutDurationMinutes = prefs[Keys.WORKOUT_DURATION_MINUTES] ?: 0,
          workoutPrimaryName = prefs[Keys.WORKOUT_PRIMARY_NAME].orEmpty(),
          drivingTrips = prefs[Keys.DRIVING_TRIPS] ?: 0,
          drivingDistanceKm = prefs[Keys.DRIVING_DISTANCE_KM] ?: 0.0,
          drivingDurationMinutes = prefs[Keys.DRIVING_DURATION_MINUTES] ?: 0,
          drivingStyle = prefs[Keys.DRIVING_STYLE].orEmpty(),
          parkingLabel = prefs[Keys.PARKING_LABEL].orEmpty(),
          parkingLat = prefs[Keys.PARKING_LAT] ?: 0.0,
          parkingLng = prefs[Keys.PARKING_LNG] ?: 0.0,
          parkingSavedAtMs = prefs[Keys.PARKING_SAVED_AT_MS] ?: 0L,
        )
      }

  val customCards: Flow<List<CustomBriefCard>> =
    context.nowBriefDataStore.data
      .catch { exception ->
        if (exception is IOException) emit(emptyPreferences()) else throw exception
      }
      .map { prefs -> CustomCardCodec.decode(prefs[Keys.CUSTOM_CARDS_JSON].orEmpty()) }

  suspend fun saveCustomCard(card: CustomBriefCard) {
    context.nowBriefDataStore.edit { prefs ->
      val current = CustomCardCodec.decode(prefs[Keys.CUSTOM_CARDS_JSON].orEmpty()).toMutableList()
      val existingIdx = current.indexOfFirst { it.id == card.id }
      if (existingIdx >= 0) {
        current[existingIdx] = card
      } else if (current.size < MAX_CUSTOM_CARDS) {
        current.add(card)
      }
      prefs[Keys.CUSTOM_CARDS_JSON] = CustomCardCodec.encode(current.take(MAX_CUSTOM_CARDS))
    }
  }

  suspend fun deleteCustomCard(cardId: String) {
    context.nowBriefDataStore.edit { prefs ->
      val updated =
        CustomCardCodec.decode(prefs[Keys.CUSTOM_CARDS_JSON].orEmpty()).filterNot { it.id == cardId }
      prefs[Keys.CUSTOM_CARDS_JSON] = CustomCardCodec.encode(updated)
    }
  }

  suspend fun setHasSeenStarter(seen: Boolean) {
    context.nowBriefDataStore.edit { it[Keys.HAS_SEEN_STARTER] = seen }
  }

  suspend fun setUserName(name: String) {
    context.nowBriefDataStore.edit { it[Keys.USER_NAME] = name.trim() }
  }

  suspend fun setTemperatureUnit(unit: TemperatureUnit) {
    context.nowBriefDataStore.edit { it[Keys.TEMPERATURE_UNIT] = unit.name }
  }

  suspend fun setWindUnit(unit: WindUnit) {
    context.nowBriefDataStore.edit { it[Keys.WIND_UNIT] = unit.name }
  }

  suspend fun setThemeOverride(mode: ThemeOverride) {
    context.nowBriefDataStore.edit { it[Keys.THEME_OVERRIDE] = mode.name }
  }

  suspend fun setClockFormat(format: ClockFormat) {
    context.nowBriefDataStore.edit { it[Keys.CLOCK_FORMAT] = format.name }
  }

  suspend fun setShowPrimaryTip(enabled: Boolean) {
    context.nowBriefDataStore.edit { it[Keys.SHOW_PRIMARY_TIP] = enabled }
  }

  suspend fun setShowTempTrendTip(enabled: Boolean) {
    context.nowBriefDataStore.edit { it[Keys.SHOW_TEMP_TREND_TIP] = enabled }
  }

  suspend fun setShowHourlyDetailOnTap(enabled: Boolean) {
    context.nowBriefDataStore.edit { it[Keys.SHOW_HOURLY_DETAIL_ON_TAP] = enabled }
  }

  suspend fun setShowLocationPin(enabled: Boolean) {
    context.nowBriefDataStore.edit { it[Keys.SHOW_LOCATION_PIN] = enabled }
  }

  suspend fun setShowMorningAlarmCard(enabled: Boolean) {
    context.nowBriefDataStore.edit { it[Keys.SHOW_MORNING_ALARM_CARD] = enabled }
  }

  suspend fun setMorningAlarm(enabled: Boolean, hour: Int, minute: Int) {
    context.nowBriefDataStore.edit {
      it[Keys.MORNING_ALARM_ENABLED] = enabled
      it[Keys.MORNING_ALARM_HOUR] = hour.coerceIn(0, 23)
      it[Keys.MORNING_ALARM_MINUTE] = minute.coerceIn(0, 59)
    }
  }

  suspend fun setMorningAlarmEnabled(enabled: Boolean) {
    context.nowBriefDataStore.edit { it[Keys.MORNING_ALARM_ENABLED] = enabled }
  }

  suspend fun setActiveLocationId(locationId: String) {
    context.nowBriefDataStore.edit { it[Keys.ACTIVE_LOCATION_ID] = locationId }
  }

  suspend fun setMemoryPhotoUri(uri: String) {
    context.nowBriefDataStore.edit { it[Keys.MEMORY_PHOTO_URI] = uri }
  }

  suspend fun setShowAudioBriefButton(enabled: Boolean) {
    context.nowBriefDataStore.edit { it[Keys.SHOW_AUDIO_BRIEF_BUTTON] = enabled }
  }

  suspend fun setExpandWithoutUnlocking(enabled: Boolean) {
    context.nowBriefDataStore.edit { it[Keys.EXPAND_WITHOUT_UNLOCKING] = enabled }
  }

  suspend fun setAllowHealthData(enabled: Boolean) {
    context.nowBriefDataStore.edit { it[Keys.ALLOW_HEALTH_DATA] = enabled }
  }

  suspend fun setContentToggle(keyName: String, enabled: Boolean) {
    val key =
      when (keyName.removePrefix("show_")) {
        "weather_card" -> Keys.SHOW_WEATHER_CARD
        "severe_alerts" -> Keys.SHOW_SEVERE_ALERTS
        "pollen_outlook" -> Keys.SHOW_POLLEN_OUTLOOK
        "energy_score" -> Keys.SHOW_ENERGY_SCORE
        "sleep_score" -> Keys.SHOW_SLEEP_SCORE
        "weekly_workout" -> Keys.SHOW_WEEKLY_WORKOUT
        "hydration_tracker" -> Keys.SHOW_HYDRATION_TRACKER
        "calendar_events" -> Keys.SHOW_CALENDAR_EVENTS
        "parking_spot" -> Keys.SHOW_PARKING_SPOT
        "sleep_environment" -> Keys.SHOW_SLEEP_ENVIRONMENT
        "home_security" -> Keys.SHOW_HOME_SECURITY
        "memories" -> Keys.SHOW_MEMORIES
        "news_card" -> Keys.SHOW_NEWS_CARD
        else -> return
      }
    context.nowBriefDataStore.edit { it[key] = enabled }
  }

  suspend fun setWaterGlasses(glasses: Int, dayKey: String) {
    context.nowBriefDataStore.edit {
      it[Keys.WATER_GLASSES] = glasses.coerceIn(0, 12)
      it[Keys.WATER_RESET_DAY_KEY] = dayKey
    }
  }

  suspend fun saveEnergyScore(score: Int, delta: Int) {
    context.nowBriefDataStore.edit {
      it[Keys.ENERGY_SCORE] = score.coerceIn(0, 100)
      it[Keys.ENERGY_DELTA] = delta
    }
  }

  suspend fun saveSleepLog(
    score: Int,
    delta: Int,
    bedtime: String,
    wakeTime: String,
    durationText: String,
  ) {
    context.nowBriefDataStore.edit {
      it[Keys.SLEEP_SCORE] = score.coerceIn(0, 100)
      it[Keys.SLEEP_DELTA] = delta
      it[Keys.SLEEP_BEDTIME] = bedtime.trim()
      it[Keys.SLEEP_WAKE_TIME] = wakeTime.trim()
      it[Keys.SLEEP_DURATION_TEXT] = durationText.trim()
    }
  }

  suspend fun saveWorkoutLog(
    sessions: Int,
    calories: Int,
    durationMinutes: Int,
    primaryName: String,
  ) {
    context.nowBriefDataStore.edit {
      it[Keys.WORKOUT_SESSIONS] = sessions.coerceAtLeast(0)
      it[Keys.WORKOUT_CALORIES] = calories.coerceAtLeast(0)
      it[Keys.WORKOUT_DURATION_MINUTES] = durationMinutes.coerceAtLeast(0)
      it[Keys.WORKOUT_PRIMARY_NAME] = primaryName.trim()
    }
  }

  suspend fun saveDrivingReport(
    trips: Int,
    distanceKm: Double,
    durationMinutes: Int,
    style: String,
  ) {
    context.nowBriefDataStore.edit {
      it[Keys.DRIVING_TRIPS] = trips.coerceAtLeast(0)
      it[Keys.DRIVING_DISTANCE_KM] = distanceKm.coerceAtLeast(0.0)
      it[Keys.DRIVING_DURATION_MINUTES] = durationMinutes.coerceAtLeast(0)
      it[Keys.DRIVING_STYLE] = style.trim()
    }
  }

  suspend fun saveParkingSpot(label: String, lat: Double, lng: Double, savedAtMs: Long) {
    context.nowBriefDataStore.edit {
      it[Keys.PARKING_LABEL] = label.trim()
      it[Keys.PARKING_LAT] = lat
      it[Keys.PARKING_LNG] = lng
      it[Keys.PARKING_SAVED_AT_MS] = savedAtMs
      it[Keys.SHOW_PARKING_SPOT] = true
    }
  }

  suspend fun clearParkingSpot() {
    context.nowBriefDataStore.edit {
      it.remove(Keys.PARKING_LABEL)
      it.remove(Keys.PARKING_LAT)
      it.remove(Keys.PARKING_LNG)
      it.remove(Keys.PARKING_SAVED_AT_MS)
      it[Keys.SHOW_PARKING_SPOT] = false
    }
  }
}
