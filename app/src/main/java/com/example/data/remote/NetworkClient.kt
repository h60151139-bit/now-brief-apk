package com.example.data.remote

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

object NetworkClient {
  private const val FORECAST_BASE_URL = "https://api.open-meteo.com/"
  private const val AIR_QUALITY_BASE_URL = "https://air-quality-api.open-meteo.com/"
  private const val GEOCODING_BASE_URL = "https://geocoding-api.open-meteo.com/"
  private const val NWS_ALERTS_BASE_URL = "https://api.weather.gov/"
  private const val MET_NO_ALERTS_BASE_URL = "https://api.met.no/"
  private const val WMO_ALERTS_BASE_URL = "https://severeweather.wmo.int/"

  val moshi: Moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

  val okHttpClient: OkHttpClient by lazy {
    OkHttpClient.Builder()
      .connectTimeout(12, TimeUnit.SECONDS)
      .readTimeout(15, TimeUnit.SECONDS)
      .writeTimeout(12, TimeUnit.SECONDS)
      .addInterceptor(
        HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
      )
      .build()
  }

  val forecastApi: OpenMeteoForecastApi by lazy {
    Retrofit.Builder()
      .baseUrl(FORECAST_BASE_URL)
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(OpenMeteoForecastApi::class.java)
  }

  val airQualityApi: OpenMeteoAirQualityApi by lazy {
    Retrofit.Builder()
      .baseUrl(AIR_QUALITY_BASE_URL)
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(OpenMeteoAirQualityApi::class.java)
  }

  val geocodingApi: OpenMeteoGeocodingApi by lazy {
    Retrofit.Builder()
      .baseUrl(GEOCODING_BASE_URL)
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(OpenMeteoGeocodingApi::class.java)
  }

  val nwsAlertsApi: NwsAlertsApi by lazy {
    Retrofit.Builder()
      .baseUrl(NWS_ALERTS_BASE_URL)
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(NwsAlertsApi::class.java)
  }

  val metNoAlertsApi: MetNoAlertsApi by lazy {
    Retrofit.Builder()
      .baseUrl(MET_NO_ALERTS_BASE_URL)
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(MetNoAlertsApi::class.java)
  }

  val wmoAlertsApi: WmoAlertsApi by lazy {
    Retrofit.Builder()
      .baseUrl(WMO_ALERTS_BASE_URL)
      .client(okHttpClient)
      .addConverterFactory(MoshiConverterFactory.create(moshi))
      .build()
      .create(WmoAlertsApi::class.java)
  }
}
