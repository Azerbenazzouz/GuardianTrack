package com.guardian.track.service

import android.location.Location
import com.guardian.track.data.remote.NetworkResult

interface LocationProvider {
    suspend fun getCurrentLocation(): NetworkResult<Location>
}
