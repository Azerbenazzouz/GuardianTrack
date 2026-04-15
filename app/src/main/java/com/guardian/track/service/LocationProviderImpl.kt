package com.guardian.track.service

import android.content.Context
import android.location.Location
import android.os.Looper
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.Priority
import com.guardian.track.data.remote.NetworkResult
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class LocationProviderImpl(
    private val context: Context,
    private val fusedLocationClient: FusedLocationProviderClient
) : LocationProvider {

    override suspend fun getCurrentLocation(): NetworkResult<Location> {
        return suspendCancellableCoroutine { continuation ->
            try {
                val locationRequest = LocationRequest.Builder(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    5000L // 5 seconds timeout
                ).build()

                val locationCallback = object : LocationCallback() {
                    override fun onLocationResult(result: LocationResult) {
                        fusedLocationClient.removeLocationUpdates(this)
                        val location = result.lastLocation
                        if (location != null) {
                            continuation.resume(NetworkResult.Success(location))
                        } else {
                            continuation.resume(
                                NetworkResult.Error("Location unavailable")
                            )
                        }
                    }
                }

                fusedLocationClient.requestLocationUpdates(
                    locationRequest,
                    locationCallback,
                    Looper.getMainLooper()
                )

                // Fallback timeout
                continuation.invokeOnCancellation {
                    fusedLocationClient.removeLocationUpdates(locationCallback)
                }
            } catch (e: SecurityException) {
                continuation.resume(
                    NetworkResult.Error("Location permission denied: ${e.message}")
                )
            } catch (e: Exception) {
                continuation.resume(
                    NetworkResult.Error("Location error: ${e.message}")
                )
            }
        }
    }
}
