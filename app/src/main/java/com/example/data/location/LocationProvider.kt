package com.example.data.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import com.example.data.model.LocationInfo
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import java.util.Locale
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

class LocationProvider(private val context: Context) {

  private val fusedClient = LocationServices.getFusedLocationProviderClient(context)

  @SuppressLint("MissingPermission")
  suspend fun getCurrentLocation(): LocationInfo? {
    val coords = fetchCoordinates() ?: return null
    val (lat, lon) = coords
    val place = reverseGeocode(lat, lon)
    val cityName =
      place?.locality
        ?: place?.subAdminArea
        ?: place?.adminArea
        ?: String.format(Locale.US, "%.2f°, %.2f°", lat, lon)
    val countryName = place?.countryName ?: ""
    return LocationInfo(
      id = "gps_current",
      name = cityName,
      country = countryName,
      admin1 = place?.adminArea,
      latitude = lat,
      longitude = lon,
      isGps = true,
    )
  }

  @SuppressLint("MissingPermission")
  private suspend fun fetchCoordinates(): Pair<Double, Double>? {
    val fresh =
      suspendCancellableCoroutine<Pair<Double, Double>?> { cont ->
        val cts = CancellationTokenSource()
        cont.invokeOnCancellation { cts.cancel() }
        fusedClient
          .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
          .addOnSuccessListener { location ->
            if (location != null) {
              cont.resume(location.latitude to location.longitude)
            } else {
              cont.resume(null)
            }
          }
          .addOnFailureListener { cont.resume(null) }
      }
    if (fresh != null) return fresh

    return suspendCancellableCoroutine { cont ->
      fusedClient.lastLocation
        .addOnSuccessListener { location ->
          if (location != null) {
            cont.resume(location.latitude to location.longitude)
          } else {
            cont.resume(null)
          }
        }
        .addOnFailureListener { cont.resume(null) }
    }
  }

  private suspend fun reverseGeocode(latitude: Double, longitude: Double): Address? =
    withContext(Dispatchers.IO) {
      if (!Geocoder.isPresent()) return@withContext null
      runCatching {
          val geocoder = Geocoder(context, Locale.getDefault())
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { cont ->
              geocoder.getFromLocation(
                latitude,
                longitude,
                1,
                object : Geocoder.GeocodeListener {
                  override fun onGeocode(addresses: MutableList<Address>) {
                    cont.resume(addresses.firstOrNull())
                  }

                  override fun onError(errorMessage: String?) {
                    cont.resume(null)
                  }
                },
              )
            }
          } else {
            @Suppress("DEPRECATION")
            geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
          }
        }
        .getOrNull()
    }
}
