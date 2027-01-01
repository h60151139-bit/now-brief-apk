package com.example.data.model

import androidx.compose.runtime.Immutable

enum class BriefTimePeriod(val label: String) {
  MORNING("Morning"),
  AFTERNOON("Afternoon"),
  EVENING("Evening"),
  NIGHT("Night"),
}

/**
 * Canonical shared time-block schedule evaluated in the active timezone.
 * Controls the main app header, pastel background gradient, dynamic cards, and 2x1 pill widget.
 */
enum class BriefTimeBlock(
  val label: String,
  val period: BriefTimePeriod,
) {
  TIME_TO_SHINE("Time to shine", BriefTimePeriod.MORNING),       // 03:00 – 04:59
  MORNING_BRIEF("Morning brief", BriefTimePeriod.MORNING),       // 05:00 – 11:29
  MIDDAY_BRIEF("Midday brief", BriefTimePeriod.AFTERNOON),       // 11:30 – 12:59
  GOOD_AFTERNOON("Good Afternoon", BriefTimePeriod.AFTERNOON),   // 13:00 – 14:59
  AFTERNOON_ENERGY("Afternoon energy", BriefTimePeriod.AFTERNOON), // 15:00 – 17:59
  EVENING_BRIEF("Evening brief", BriefTimePeriod.EVENING),       // 18:00 – 20:59
  LATE_NIGHT_RECAP("Late night recap", BriefTimePeriod.NIGHT);   // 21:00 – 02:59

  companion object {
    fun fromPeriod(period: BriefTimePeriod): BriefTimeBlock =
      when (period) {
        BriefTimePeriod.MORNING -> MORNING_BRIEF
        BriefTimePeriod.AFTERNOON -> GOOD_AFTERNOON
        BriefTimePeriod.EVENING -> EVENING_BRIEF
        BriefTimePeriod.NIGHT -> LATE_NIGHT_RECAP
      }
  }
}

enum class SpecialBriefMode {
  STANDARD,
  WEEKEND_WAKEUP,
  MIDDAY,
  WEEKEND_NIGHTCAP,
  END_OF_DAY;

  val isDarkMode: Boolean
    get() = false
}

enum class TemperatureUnit(val symbol: String) {
  CELSIUS("°C"),
  FAHRENHEIT("°F");

  fun convert(celsius: Double): Double =
    when (this) {
      CELSIUS -> celsius
      FAHRENHEIT -> celsius * 9.0 / 5.0 + 32.0
    }

  fun formatShort(celsius: Double, includeUnitLetter: Boolean = false): String {
    val value = Math.round(convert(celsius)).toInt()
    return if (includeUnitLetter) "$value$symbol" else "$value°"
  }
}

enum class WindUnit(val label: String) {
  KMH("km/h"),
  MPH("mph");

  fun format(kmh: Double): String {
    val value = if (this == KMH) kmh else kmh * 0.621371
    return "${Math.round(value).toInt()} $label"
  }
}

enum class ThemeOverride(val label: String) {
  AUTO("Auto"),
  MORNING("Morning"),
  AFTERNOON("Afternoon"),
  EVENING("Evening"),
  NIGHT("Night"),
}

enum class ClockFormat(val label: String) {
  H12("12-hour"),
  H24("24-hour"),
}

enum class WeatherGlyph {
  SUNNY,
  PARTLY_CLOUDY_DAY,
  CLOUDY,
  RAIN_DAY,
  HEAVY_RAIN,
  STORM,
  FOG_DAY,
  SNOW,
  CLEAR_NIGHT,
  CLEAR_NIGHT_STARS,
  PARTLY_CLOUDY_NIGHT,
  RAIN_NIGHT,
  FOG_NIGHT,
}

@Immutable
data class LocationInfo(
  val id: String,
  val name: String,
  val country: String,
  val admin1: String? = null,
  val latitude: Double,
  val longitude: Double,
  val isGps: Boolean = false,
) {
  val displayLabel: String
    get() =
      listOfNotNull(
          name.takeIf { it.isNotBlank() },
          admin1?.takeIf {
            it.isNotBlank() &&
              !it.equals(name, ignoreCase = true) &&
              !it.equals(country, ignoreCase = true)
          },
          country.takeIf { it.isNotBlank() },
        )
        .joinToString(", ")

  companion object {
    val DefaultMutrah =
      LocationInfo(
        id = "mutrah_muscat_oman",
        name = "Mutrah",
        admin1 = "Muscat",
        country = "Oman",
        latitude = 23.6139,
        longitude = 58.5628,
      )

    // Alias kept for convenience
    val DefaultMuscat = DefaultMutrah

    val SuggestedCities =
      listOf(
        DefaultMutrah,
        LocationInfo("muscat_oman", "Muscat", "Oman", latitude = 23.5880, longitude = 58.3829),
        LocationInfo("dubai_ae", "Dubai", "United Arab Emirates", latitude = 25.2048, longitude = 55.2708),
        LocationInfo("london_uk", "London", "United Kingdom", latitude = 51.5072, longitude = -0.1276),
        LocationInfo("new_york_us", "New York", "United States", latitude = 40.7128, longitude = -74.0060),
        LocationInfo("tokyo_jp", "Tokyo", "Japan", latitude = 35.6762, longitude = 139.6503),
      )
  }
}

@Immutable
data class HourlyPoint(
  val isoTime: String,
  val hourOfDay: Int,
  val temperatureC: Double,
  val apparentTempC: Double,
  val humidityPercent: Int,
  val precipitationProbability: Int,
  val windSpeedKmh: Double,
  val windGustsKmh: Double = 0.0,
  val precipitationMm: Double = 0.0,
  val visibilityM: Double? = null,
  val weatherCode: Int,
  val isDay: Boolean,
  val glyph: WeatherGlyph,
  val conditionLabel: String,
)

@Immutable
data class DailyOutlook(
  val dateIso: String,
  val dayLabel: String,
  val weatherCode: Int,
  val maxTempC: Double,
  val minTempC: Double,
  val precipitationProbabilityMax: Int,
  val uvIndexMax: Double,
  val sunriseIso: String,
  val sunsetIso: String,
  val glyph: WeatherGlyph,
  val conditionLabel: String,
)

@Immutable
data class WeatherForecast(
  val location: LocationInfo,
  val timezoneId: String,
  val utcOffsetSeconds: Int,
  val currentTempC: Double,
  val currentApparentTempC: Double,
  val currentHumidityPercent: Int,
  val currentWindSpeedKmh: Double,
  val currentWindGustsKmh: Double = 0.0,
  val currentPrecipitationMm: Double = 0.0,
  val currentVisibilityM: Double? = null,
  val currentDewPointC: Double? = null,
  val currentPressureMslHpa: Double? = null,
  val pressureTrendDeltaHpa: Double? = null,
  val pollenTree: Double? = null,
  val pollenGrass: Double? = null,
  val pollenRagweed: Double? = null,
  val currentWeatherCode: Int,
  val currentIsDay: Boolean,
  val currentLocalIsoTime: String,
  val currentLocalHour: Int,
  val currentLocalMinute: Int,
  val yesterdayHighC: Double?,
  val hourly: List<HourlyPoint>,
  val daily: List<DailyOutlook>,
  val fetchedAtEpochMs: Long,
  val isFromCache: Boolean = false,
)

enum class AlertSeverity(val label: String) {
  ADVISORY("Advisory"),
  MODERATE("Moderate"),
  SEVERE("Severe"),
  EXTREME("Extreme"),
}

@Immutable
data class WeatherAlertInfo(
  val id: String,
  val title: String,
  val severity: AlertSeverity,
  val summaryHeadline: String,
  val description: String,
  val instruction: String? = null,
  val source: String,
)

@Immutable
data class BriefTip(
  val title: String,
  val body: String,
)

@Immutable
data class ComposedBrief(
  val period: BriefTimePeriod,
  val timeBlock: BriefTimeBlock = BriefTimeBlock.fromPeriod(period),
  val specialMode: SpecialBriefMode = SpecialBriefMode.STANDARD,
  val isRaining: Boolean = false,
  val isStorming: Boolean = false,
  val greeting: String,
  val subtitle: String,
  val summary: String,
  val timelineHours: List<HourlyPoint>,
  val primaryTip: BriefTip,
  val secondaryTip: BriefTip,
  val localTimeFormatted: String,
)

@Immutable
data class BriefEvent(
  val id: Long = 0,
  val title: String,
  val timeLabel: String = "",
  val beginEpochMs: Long = 0L,
  val endEpochMs: Long = 0L,
  val isAllDay: Boolean = false,
  val isToday: Boolean = true,
  val location: String = "",
  val calendarName: String = "",
  val accentColorArgb: Int? = null,
)

@Immutable
data class MorningAlarmInfo(
  val enabled: Boolean,
  val hour: Int,
  val minute: Int,
  val triggerEpochMs: Long,
  val isToday: Boolean,
  val fromSystemClock: Boolean,
  val nonMorningSystemAlarmLabel: String? = null,
)

@Immutable
data class UserPreferences(
  val hasSeenStarter: Boolean = false,
  val userName: String = "",
  val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
  val windUnit: WindUnit = WindUnit.KMH,
  val themeOverride: ThemeOverride = ThemeOverride.AUTO,
  val clockFormat: ClockFormat = ClockFormat.H12,
  val showPrimaryTip: Boolean = true,
  val showTempTrendTip: Boolean = true,
  val showHourlyDetailOnTap: Boolean = true,
  val showLocationPin: Boolean = true,
  val showMorningAlarmCard: Boolean = true,
  val morningAlarmEnabled: Boolean = false,
  val morningAlarmHour: Int = 7,
  val morningAlarmMinute: Int = 0,
  val activeLocationId: String = LocationInfo.DefaultMutrah.id,
  val memoryPhotoUri: String = "",
  val showAudioBriefButton: Boolean = true,
  val expandWithoutUnlocking: Boolean = true,
  val allowHealthData: Boolean = false,
  // Content to include (5 grouped One UI sections)
  val showWeatherCard: Boolean = true,
  val showSevereAlerts: Boolean = true,
  val showPollenOutlook: Boolean = true,
  val showEnergyScore: Boolean = true,
  val showSleepScore: Boolean = true,
  val showWeeklyWorkout: Boolean = true,
  val showHydrationTracker: Boolean = true,
  val showCalendarEvents: Boolean = true,
  val showParkingSpot: Boolean = false,
  val showSleepEnvironment: Boolean = true,
  val showHomeSecurity: Boolean = true,
  val showMemories: Boolean = true,
  val showNewsCard: Boolean = true,
  // Hydration tracker (persisted, resets to 0 / 8 at 05:00 local time)
  val waterGlasses: Int = 0,
  val waterResetDayKey: String = "",
  // Optional user-logged Health & Wellness metrics (no fabricated telemetry)
  val energyScore: Int? = null,
  val energyDelta: Int = 0,
  val sleepScore: Int? = null,
  val sleepDelta: Int = 0,
  val sleepBedtime: String = "",
  val sleepWakeTime: String = "",
  val sleepDurationText: String = "",
  val workoutSessions: Int = 0,
  val workoutCalories: Int = 0,
  val workoutDurationMinutes: Int = 0,
  val workoutPrimaryName: String = "",
  // Optional user-logged weekly driving report (no fabricated telemetry)
  val drivingTrips: Int = 0,
  val drivingDistanceKm: Double = 0.0,
  val drivingDurationMinutes: Int = 0,
  val drivingStyle: String = "",
  // Saved parking spot (shown only when saved)
  val parkingLabel: String = "",
  val parkingLat: Double = 0.0,
  val parkingLng: Double = 0.0,
  val parkingSavedAtMs: Long = 0L,
)

sealed interface WeatherUiState {
  data object Loading : WeatherUiState

  data class Ready(
    val forecast: WeatherForecast,
    val brief: ComposedBrief,
    val isRefreshing: Boolean = false,
    val noticeMessage: String? = null,
  ) : WeatherUiState

  data class Error(
    val message: String,
    val location: LocationInfo,
  ) : WeatherUiState
}
