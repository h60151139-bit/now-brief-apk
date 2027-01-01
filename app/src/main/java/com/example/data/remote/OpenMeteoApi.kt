package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class OpenMeteoForecastResponse(
  val latitude: Double,
  val longitude: Double,
  val timezone: String = "UTC",
  @Json(name = "utc_offset_seconds") val utcOffsetSeconds: Int = 0,
  val current: CurrentBlock? = null,
  val hourly: HourlyBlock? = null,
  val daily: DailyBlock? = null,
)

@JsonClass(generateAdapter = true)
data class CurrentBlock(
  val time: String = "",
  @Json(name = "temperature_2m") val temperature2m: Double = 0.0,
  @Json(name = "relative_humidity_2m") val relativeHumidity2m: Int = 0,
  @Json(name = "apparent_temperature") val apparentTemperature: Double = 0.0,
  @Json(name = "is_day") val isDay: Int = 1,
  @Json(name = "weather_code") val weatherCode: Int = 0,
  @Json(name = "wind_speed_10m") val windSpeed10m: Double = 0.0,
  @Json(name = "wind_gusts_10m") val windGusts10m: Double = 0.0,
  val precipitation: Double = 0.0,
  val visibility: Double? = null,
  @Json(name = "dew_point_2m") val dewPoint2m: Double? = null,
  @Json(name = "pressure_msl") val pressureMsl: Double? = null,
)

@JsonClass(generateAdapter = true)
data class HourlyBlock(
  val time: List<String> = emptyList(),
  @Json(name = "temperature_2m") val temperature2m: List<Double?> = emptyList(),
  @Json(name = "relative_humidity_2m") val relativeHumidity2m: List<Int?> = emptyList(),
  @Json(name = "apparent_temperature") val apparentTemperature: List<Double?> = emptyList(),
  @Json(name = "precipitation_probability") val precipitationProbability: List<Int?> = emptyList(),
  val precipitation: List<Double?> = emptyList(),
  @Json(name = "weather_code") val weatherCode: List<Int?> = emptyList(),
  @Json(name = "wind_speed_10m") val windSpeed10m: List<Double?> = emptyList(),
  @Json(name = "wind_gusts_10m") val windGusts10m: List<Double?> = emptyList(),
  val visibility: List<Double?> = emptyList(),
  @Json(name = "pressure_msl") val pressureMsl: List<Double?> = emptyList(),
  @Json(name = "is_day") val isDay: List<Int?> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class DailyBlock(
  val time: List<String> = emptyList(),
  @Json(name = "weather_code") val weatherCode: List<Int?> = emptyList(),
  @Json(name = "temperature_2m_max") val temperature2mMax: List<Double?> = emptyList(),
  @Json(name = "temperature_2m_min") val temperature2mMin: List<Double?> = emptyList(),
  val sunrise: List<String?> = emptyList(),
  val sunset: List<String?> = emptyList(),
  @Json(name = "uv_index_max") val uvIndexMax: List<Double?> = emptyList(),
  @Json(name = "precipitation_probability_max") val precipitationProbabilityMax: List<Int?> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class GeocodingResponse(
  val results: List<GeocodingResult>? = null,
)

@JsonClass(generateAdapter = true)
data class GeocodingResult(
  val id: Long = 0,
  val name: String = "",
  val latitude: Double = 0.0,
  val longitude: Double = 0.0,
  val country: String? = null,
  val admin1: String? = null,
  val timezone: String? = null,
)

interface OpenMeteoForecastApi {
  @GET("v1/forecast")
  suspend fun getForecast(
    @Query("latitude") latitude: Double,
    @Query("longitude") longitude: Double,
    @Query("current")
    current: String =
      "temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,wind_speed_10m,wind_gusts_10m,precipitation,visibility,dew_point_2m,pressure_msl",
    @Query("hourly")
    hourly: String =
      "temperature_2m,relative_humidity_2m,apparent_temperature,precipitation_probability,precipitation,weather_code,wind_speed_10m,wind_gusts_10m,visibility,pressure_msl,is_day",
    @Query("daily")
    daily: String =
      "weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset,uv_index_max,precipitation_probability_max",
    @Query("timezone") timezone: String = "auto",
    @Query("past_days") pastDays: Int = 1,
    @Query("forecast_days") forecastDays: Int = 7,
  ): OpenMeteoForecastResponse
}

interface OpenMeteoGeocodingApi {
  @GET("v1/search")
  suspend fun searchCity(
    @Query("name") name: String,
    @Query("count") count: Int = 10,
    @Query("language") language: String = "en",
    @Query("format") format: String = "json",
  ): GeocodingResponse
}

@JsonClass(generateAdapter = true)
data class OpenMeteoAirQualityResponse(
  val current: AirQualityCurrent? = null,
)

@JsonClass(generateAdapter = true)
data class AirQualityCurrent(
  @Json(name = "alder_pollen") val alderPollen: Double? = null,
  @Json(name = "birch_pollen") val birchPollen: Double? = null,
  @Json(name = "grass_pollen") val grassPollen: Double? = null,
  @Json(name = "ragweed_pollen") val ragweedPollen: Double? = null,
)

interface OpenMeteoAirQualityApi {
  @GET("v1/air-quality")
  suspend fun getPollen(
    @Query("latitude") latitude: Double,
    @Query("longitude") longitude: Double,
    @Query("current") current: String = "alder_pollen,birch_pollen,grass_pollen,ragweed_pollen",
    @Query("timezone") timezone: String = "auto",
  ): OpenMeteoAirQualityResponse
}
