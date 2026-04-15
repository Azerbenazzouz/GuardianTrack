package com.guardian.track.service

import com.guardian.track.data.remote.NetworkResult

interface EmergencySmsService {
    suspend fun sendSms(phoneNumber: String, message: String, simulationMode: Boolean): NetworkResult<Unit>
}
