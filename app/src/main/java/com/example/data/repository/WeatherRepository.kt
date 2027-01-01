package com.example.data.repository

import com.example.data.local.BriefEventEntity
import com.example.data.local.CachedWeatherEntity
import com.example.data.local.SavedLocationEntity
import com.example.data.local.WeatherDao
import com.example.data.model.BriefEvent
import com.example.data.model.DailyOutlook
import com.example.data.model.HourlyPoint
import com.example.data.model.LocationInfo
import com.example.data.model.WeatherAlertInfo
import com.example.data.model.WeatherForecast
import com.example.data.remote.MetNoAlertsApi
import com.example.data.remote.NetworkClient
import com.example.data.remote.NwsAlertsApi
import com.example.data.remote.OpenMeteoAirQualityApi
import com.example.data.remote.OpenMeteoForecastApi
import com.example.data.remote.OpenMeteoForecastResponse
import com.example.data.remote.OpenMeteoGeocodingApi
import com.example.data.remote.WmoAlertsApi
import com.example.domain.WeatherAlertsResolver
import com.example.domain.WeatherCodeMapper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

class WeatherRepository(
  private val weatherDao: WeatherDao,
  private val forecastApi: OpenMeteoForecastApi = NetworkClient.forecastApi,
  private val airQualityApi: OpenMeteoAirQualityApi = NetworkClient.airQualityApi,
  private val geocodingApi: OpenMeteoGeocodingApi = NetworkClient.geocodingApi,
  private val nwsAlertsApi: NwsAlertsApi = NetworkClient.nwsAlertsApi,
  private val metNoAlertsApi: MetNoAlertsApi = NetworkClient.metNoAlertsApi,
  private val wmoAlertsApi: WmoAlertsApi = NetworkClient.wmoAlertsApi,
) {
  private val forecastAdapter =
    NetworkClient.moshi.adapter(OpenMeteoForecastResponse::class.java)

  val savedLocations: Flow<List<LocationInfo>> =
    weatherDao.observeSavedLocations().map { list -> list.map { it.toDomain() } }

  val events: Flow<List<BriefEvent>> =
    weatherDao.observeEvents().map { list ->
      list.map { BriefEvent(id = it.id, title = it.title, timeLabel = it.timeLabel) }
    }

  suspend fun addEvent(title: String, timeLabel: String) =
    withContext(Dispatchers.IO) {
      weatherDao.insertEvent(
        BriefEventEntity(
          title = title,
          timeLabel = timeLabel,
          createdAtEpochMs = System.currentTimeMillis(),
        )
      )
    }

  suspend fun deleteEvent(id: Long) =
    withContext(Dispatchers.IO) { weatherDao.deleteEvent(id) }

  suspend fun ensureDefaultLocationSeeded() =
    withContext(Dispatchers.IO) {
      if (weatherDao.countSavedLocations() == 0) {
        saveLocation(LocationInfo.DefaultMuscat)
      }
    }

  suspend fun getLocationById(id: String): LocationInfo? =
    withContext(Dispatchers.IO) { weatherDao.getLocationById(id)?.toDomain() }

  suspend fun saveLocation(location: LocationInfo) =
    withContext(Dispatchers.IO) {
      weatherDao.upsertSavedLocation(
        SavedLocationEntity(
          id = location.id,
          name = location.name,
          country = location.country,
          admin1 = location.admin1,
          latitude = location.latitude,
          longitude = location.longitude,
          isGps = location.isGps,
          addedAtEpochMs = System.currentTimeMillis(),
        )
      )
    }

  suspend fun removeLocation(id: String) =
    withContext(Dispatchers.IO) { weatherDao.deleteSavedLocation(id) }

  suspend fun clearWeatherCache() =
    withContext(Dispatchers.IO) { weatherDao.clearAllWeatherCache() }

  suspend fun getCachedForecast(location: LocationInfo): WeatherForecast? =
    withContext(Dispatchers.IO) {
      val cached = weatherDao.getCachedWeather(location.id) ?: return@withContext null
      val parsed =
        runCatching { forecastAdapter.fromJson(cached.responseJson) }.getOrNull()
          ?: return@withContext null
      mapToDomain(
        response = parsed,
        location = location,
        fetchedAtEpochMs = cached.fetchedAtEpochMs,
        isFromCache = true,
      )
    }

  suspend fun fetchAndCacheForecast(location: LocationInfo): Result<WeatherForecast> =
    withContext(Dispatchers.IO) {
      runCatching {
        val pollenDeferred =
          async {
            withTimeoutOrNull(3500) {
              runCatching {
                airQualityApi.getPollen(
                  latitude = location.latitude,
                  longitude = location.longitude,
                ).current
              }.getOrNull()
            }
          }
        val response =
          forecastApi.getForecast(
            latitude = location.latitude,
            longitude = location.longitude,
          )
        val pollen = pollenDeferred.await()
        val now = System.currentTimeMillis()
        val json = forecastAdapter.toJson(response)
        weatherDao.upsertCachedWeather(
          CachedWeatherEntity(
            locationId = location.id,
            cityName = location.name,
            country = location.country,
            latitude = location.latitude,
            longitude = location.longitude,
            responseJson = json,
            fetchedAtEpochMs = now,
          )
        )
        mapToDomain(
          response = response,
          location = location,
          fetchedAtEpochMs = now,
          isFromCache = false,
          pollenTree = listOfNotNull(pollen?.alderPollen, pollen?.birchPollen).maxOrNull(),
          pollenGrass = pollen?.grassPollen,
          pollenRagweed = pollen?.ragweedPollen,
        )
      }
    }

  suspend fun fetchActiveAlerts(
    location: LocationInfo,
    forecast: WeatherForecast,
  ): List<WeatherAlertInfo> =
    withContext(Dispatchers.IO) {
      val lat = location.latitude
      val lon = location.longitude
      val pointStr = String.format(Locale.US, "%.4f,%.4f", lat, lon)

      val nwsDeferred =
        async {
          if (lat in 18.0..72.0 && lon in -180.0..-64.0) {
            withTimeoutOrNull(4500) {
              runCatching { nwsAlertsApi.getActiveAlerts(point = pointStr) }
                .getOrNull()
                ?.features
                ?.mapNotNull { feature ->
                  feature.properties?.let { props ->
                    WeatherAlertsResolver.fromNws(props, feature.id, forecast)
                  }
                }
                .orEmpty()
            }.orEmpty()
          } else {
            emptyList()
          }
        }

      val metNoDeferred =
        async {
          if (lat in 53.0..81.5 && lon in -12.0..35.0) {
            withTimeoutOrNull(4500) {
              runCatching { metNoAlertsApi.getAlerts(lat = lat, lon = lon) }
                .getOrNull()
                ?.features
                ?.mapNotNull { feature ->
                  feature.properties?.let { props ->
                    WeatherAlertsResolver.fromMetNo(props, forecast)
                  }
                }
                .orEmpty()
            }.orEmpty()
          } else {
            emptyList()
          }
        }

      val wmoDeferred =
        async {
          withTimeoutOrNull(5000) {
            runCatching { wmoAlertsApi.getGlobalAlerts() }
              .getOrNull()
              ?.items
              ?.let { WeatherAlertsResolver.matchingWmoAlerts(it, location, forecast) }
              .orEmpty()
          }.orEmpty()
        }

      val capAlerts = nwsDeferred.await() + metNoDeferred.await() + wmoDeferred.await()
      val conditionAlerts = WeatherAlertsResolver.evaluateOpenMeteoSevereConditions(forecast)
      WeatherAlertsResolver.mergeAndDeduplicate(
        officialCapAlerts = capAlerts,
        liveConditionAlerts = conditionAlerts,
      )
    }

  suspend fun searchCities(query: String): Result<List<LocationInfo>> =
    withContext(Dispatchers.IO) {
      val trimmed = query.trim()
      if (trimmed.length < 2) return@withContext Result.success(emptyList())
      runCatching {
        val response = geocodingApi.searchCity(name = trimmed)
        response.results.orEmpty().map { r ->
          LocationInfo(
            id = "city_${r.id}",
            name = r.name,
            country = r.country.orEmpty(),
            admin1 = r.admin1,
            latitude = r.latitude,
            longitude = r.longitude,
            isGps = false,
          )
        }
      }
    }

  private fun mapToDomain(
    response: OpenMeteoForecastResponse,
    location: LocationInfo,
    fetchedAtEpochMs: Long,
    isFromCache: Boolean,
    pollenTree: Double? = null,
    pollenGrass: Double? = null,
    pollenRagweed: Double? = null,
  ): WeatherForecast {
    val current = response.current
    val currentIso = current?.time.orEmpty()
    val (localHour, localMinute) = parseHourMinute(currentIso)

    val hourlyBlock = response.hourly
    val hourlyPoints =
      if (hourlyBlock != null) {
        hourlyBlock.time.mapIndexed { index, iso ->
          val code = hourlyBlock.weatherCode.getOrNull(index) ?: 0
          val isDay = (hourlyBlock.isDay.getOrNull(index) ?: 1) == 1
          val (hour, _) = parseHourMinute(iso)
          HourlyPoint(
            isoTime = iso,
            hourOfDay = hour,
            temperatureC = hourlyBlock.temperature2m.getOrNull(index) ?: 0.0,
            apparentTempC = hourlyBlock.apparentTemperature.getOrNull(index) ?: 0.0,
            humidityPercent = hourlyBlock.relativeHumidity2m.getOrNull(index) ?: 0,
            precipitationProbability = hourlyBlock.precipitationProbability.getOrNull(index) ?: 0,
            windSpeedKmh = hourlyBlock.windSpeed10m.getOrNull(index) ?: 0.0,
            windGustsKmh = hourlyBlock.windGusts10m.getOrNull(index) ?: 0.0,
            precipitationMm = hourlyBlock.precipitation.getOrNull(index) ?: 0.0,
            visibilityM = hourlyBlock.visibility.getOrNull(index),
            weatherCode = code,
            isDay = isDay,
            glyph = WeatherCodeMapper.mapToGlyph(code, isDay, hour),
            conditionLabel = WeatherCodeMapper.mapToLabel(code, isDay),
          )
        }
      } else {
        emptyList()
      }

    val dailyBlock = response.daily
    val currentDate = currentIso.take(10) // "YYYY-MM-DD"
    var yesterdayHighC: Double? = null
    val dailyPoints = mutableListOf<DailyOutlook>()

    if (dailyBlock != null) {
      val todayIdx =
        if (currentDate.length == 10) {
          dailyBlock.time.indexOfFirst { it >= currentDate }.takeIf { it >= 0 } ?: 0
        } else {
          0
        }
      if (todayIdx > 0) {
        yesterdayHighC = dailyBlock.temperature2mMax.getOrNull(todayIdx - 1)
      }
      for (i in todayIdx until dailyBlock.time.size) {
        val dateIso = dailyBlock.time[i]
        val code = dailyBlock.weatherCode.getOrNull(i) ?: 0
        val fallbackDay = formatDayName(dateIso)
        dailyPoints.add(
          DailyOutlook(
            dateIso = dateIso,
            dayLabel =
              if (i == todayIdx) (if (com.example.domain.AppLocale.isArabic()) "اليوم" else "Today")
              else fallbackDay,
            weatherCode = code,
            maxTempC = dailyBlock.temperature2mMax.getOrNull(i) ?: 0.0,
            minTempC = dailyBlock.temperature2mMin.getOrNull(i) ?: 0.0,
            precipitationProbabilityMax = dailyBlock.precipitationProbabilityMax.getOrNull(i) ?: 0,
            uvIndexMax = dailyBlock.uvIndexMax.getOrNull(i) ?: 0.0,
            sunriseIso = dailyBlock.sunrise.getOrNull(i).orEmpty(),
            sunsetIso = dailyBlock.sunset.getOrNull(i).orEmpty(),
            glyph = WeatherCodeMapper.mapToGlyph(code, isDay = true, hourOfDay = 12),
            conditionLabel = WeatherCodeMapper.mapToLabel(code, isDay = true),
          )
        )
      }
    }

    val currentHourKey = currentIso.take(13)
    val pressureTrendDelta =
      if (hourlyBlock != null && currentHourKey.length == 13) {
        val currIdx = hourlyBlock.time.indexOfFirst { it.take(13) == currentHourKey }
        val nowP = current?.pressureMsl ?: hourlyBlock.pressureMsl.getOrNull(currIdx)
        val prevP = if (currIdx >= 3) hourlyBlock.pressureMsl.getOrNull(currIdx - 3) else null
        if (nowP != null && prevP != null) nowP - prevP else null
      } else {
        null
      }

    return WeatherForecast(
      location = location,
      timezoneId = response.timezone,
      utcOffsetSeconds = response.utcOffsetSeconds,
      currentTempC = current?.temperature2m ?: 0.0,
      currentApparentTempC = current?.apparentTemperature ?: 0.0,
      currentHumidityPercent = current?.relativeHumidity2m ?: 0,
      currentWindSpeedKmh = current?.windSpeed10m ?: 0.0,
      currentWindGustsKmh = current?.windGusts10m ?: 0.0,
      currentPrecipitationMm = current?.precipitation ?: 0.0,
      currentVisibilityM = current?.visibility,
      currentDewPointC = current?.dewPoint2m,
      currentPressureMslHpa = current?.pressureMsl,
      pressureTrendDeltaHpa = pressureTrendDelta,
      pollenTree = pollenTree,
      pollenGrass = pollenGrass,
      pollenRagweed = pollenRagweed,
      currentWeatherCode = current?.weatherCode ?: 0,
      currentIsDay = (current?.isDay ?: 1) == 1,
      currentLocalIsoTime = currentIso,
      currentLocalHour = localHour,
      currentLocalMinute = localMinute,
      yesterdayHighC = yesterdayHighC,
      hourly = hourlyPoints,
      daily = dailyPoints,
      fetchedAtEpochMs = fetchedAtEpochMs,
      isFromCache = isFromCache,
    )
  }

  private fun parseHourMinute(iso: String): Pair<Int, Int> {
    val tIdx = iso.indexOf('T')
    if (tIdx < 0 || iso.length < tIdx + 3) return 12 to 0
    val hour = iso.substring(tIdx + 1, tIdx + 3).toIntOrNull() ?: 12
    val minute =
      if (iso.length >= tIdx + 6) iso.substring(tIdx + 4, tIdx + 6).toIntOrNull() ?: 0 else 0
    return hour to minute
  }

  private fun formatDayName(dateIso: String): String {
    return runCatching {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val parsed = parser.parse(dateIso) ?: return@runCatching dateIso
        val cal = Calendar.getInstance().apply { time = parsed }
        val displayLocale = com.example.domain.AppLocale.displayLocale()
        SimpleDateFormat("EEE", displayLocale).format(cal.time)
      }
      .getOrDefault(dateIso)
  }

  private fun SavedLocationEntity.toDomain(): LocationInfo =
    LocationInfo(
      id = id,
      name = name,
      country = country,
      admin1 = admin1,
      latitude = latitude,
      longitude = longitude,
      isGps = isGps,
    )
}
