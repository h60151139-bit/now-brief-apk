package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

// ==================== NOAA / NWS Alerts (United States) ====================

@JsonClass(generateAdapter = true)
data class NwsAlertsResponse(
  val features: List<NwsFeature> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class NwsFeature(
  val id: String = "",
  val properties: NwsAlertProperties? = null,
)

@JsonClass(generateAdapter = true)
data class NwsAlertProperties(
  val event: String? = null,
  val severity: String? = null,
  val headline: String? = null,
  val description: String? = null,
  val instruction: String? = null,
  val onset: String? = null,
  val effective: String? = null,
  val ends: String? = null,
  val expires: String? = null,
  val areaDesc: String? = null,
  val senderName: String? = null,
)

interface NwsAlertsApi {
  @GET("alerts/active")
  suspend fun getActiveAlerts(
    @Query("point") point: String,
    @Header("User-Agent") userAgent: String = "NowBriefWeatherApp/1.0 (contact@nowbrief.app)",
    @Header("Accept") accept: String = "application/geo+json",
  ): NwsAlertsResponse
}

// ==================== MET Norway Metalerts 2.0 ====================

@JsonClass(generateAdapter = true)
data class MetNoAlertsResponse(
  val features: List<MetNoFeature> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class MetNoFeature(
  val properties: MetNoAlertProperties? = null,
)

@JsonClass(generateAdapter = true)
data class MetNoAlertProperties(
  val id: String? = null,
  val event: String? = null,
  val severity: String? = null,
  val riskMatrixColor: String? = null,
  val headline: String? = null,
  val description: String? = null,
  val instruction: String? = null,
  val effective: String? = null,
  val onset: String? = null,
  val expires: String? = null,
  val areaDesc: String? = null,
  val contact: String? = null,
)

interface MetNoAlertsApi {
  @GET("weatherapi/metalerts/2.0/current.json")
  suspend fun getAlerts(
    @Query("lat") lat: Double,
    @Query("lon") lon: Double,
    @Header("User-Agent") userAgent: String = "NowBriefWeatherApp/1.0 (contact@nowbrief.app)",
  ): MetNoAlertsResponse
}

// ==================== WMO Severe Weather Information Centre ====================

@JsonClass(generateAdapter = true)
data class WmoAlertsResponse(
  val items: List<WmoAlertItem> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class WmoAlertItem(
  val id: String = "",
  val event: String = "",
  val headline: String = "",
  val sent: String = "",
  val effective: String = "",
  val expires: String = "",
  val areaDesc: String = "",
  val mid: String = "",
  val s: Int = 0, // severity code (1=Minor, 2=Moderate, 3=Severe, 4=Extreme)
  val u: Int = 0,
  val c: Int = 0,
  val url: String = "",
  @Json(name = "ra") val regionArea: String = "",
)

interface WmoAlertsApi {
  @GET("json/wmo_all.json")
  suspend fun getGlobalAlerts(): WmoAlertsResponse
}
