package com.guardian.track.data.repository

import android.util.Log
import com.guardian.track.data.local.database.IncidentDao
import com.guardian.track.data.local.datastore.PreferencesManager
import com.guardian.track.data.local.entity.IncidentEntity
import com.guardian.track.data.remote.NetworkResult
import com.guardian.track.data.remote.api.GuardianApiService
import com.guardian.track.data.remote.dto.IncidentDto
import com.guardian.track.service.EmergencySmsService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IncidentRepository @Inject constructor(
    private val incidentDao: IncidentDao,
    private val apiService: GuardianApiService,
    private val emergencySmsService: EmergencySmsService,
    private val preferencesManager: PreferencesManager
) {

    fun getAllIncidents(): Flow<List<IncidentEntity>> = incidentDao.getAllIncidents()

    suspend fun insertIncident(incident: IncidentEntity): Long {
        val id = incidentDao.insertIncident(incident)
        val savedIncident = incident.copy(id = id)
        
        // Trigger emergency SMS for critical incidents
        if (incident.type == "FALL" || incident.type == "BATTERY") {
            triggerEmergencySms(incident)
        }

        // Best-effort immediate sync; if it fails, worker retries later from local DB.
        when (val syncResult = syncIncident(savedIncident)) {
            is NetworkResult.Success -> {
                Log.d("incident", "Incident synced immediately (id=$id)")
            }

            is NetworkResult.Error -> {
                Log.w("incident", "Immediate sync failed for id=$id: ${syncResult.message}")
            }

            is NetworkResult.Loading -> Unit
        }
        
        return id
    }

    private suspend fun triggerEmergencySms(incident: IncidentEntity) {
        try {
            val emergencyNumber = preferencesManager.emergencyNumber.first()
            val simulationMode = preferencesManager.smsSimulationMode.first()
            
            val message = buildSmsMessage(incident)
            emergencySmsService.sendSms(emergencyNumber, message, simulationMode)

            Log.d("incident","Emergency SMS triggered for ${incident.type}")
        } catch (e: Exception) {
            Log.w("incident","Failed to trigger emergency SMS : " + e.message)
        }
    }

    private fun buildSmsMessage(incident: IncidentEntity): String {
        val typeLabel = when (incident.type) {
            "FALL" -> "Fall"
            "BATTERY" -> "Battery Critical"
            else -> incident.type
        }
        
        return "ALERT: $typeLabel detected at ${java.text.SimpleDateFormat("HH:mm:ss").format(java.util.Date(incident.timestamp))}. " +
               "Location: ${incident.latitude}, ${incident.longitude}. GuardianTrack"
    }

    suspend fun syncIncident(incident: IncidentEntity): NetworkResult<Unit> {
        return try {
            val dto = IncidentDto(
                timestamp = incident.timestamp,
                type = incident.type,
                latitude = incident.latitude,
                longitude = incident.longitude
            )

            val response = apiService.sendIncident(dto)
            if (response.isSuccessful) {
                incidentDao.markAsSynced(incident.id)
                NetworkResult.Success(Unit)
            } else {
                NetworkResult.Error("Sync failed: ${response.code()}", response.code())
            }
        } catch (e: Exception) {
            NetworkResult.Error(e.message ?: "Unknown error")
        }
    }

    suspend fun getUnsyncedIncidents(): List<IncidentEntity> = incidentDao.getUnsyncedIncidents()

    suspend fun deleteIncident(incident: IncidentEntity) {
        incidentDao.deleteIncident(incident)
    }
}
