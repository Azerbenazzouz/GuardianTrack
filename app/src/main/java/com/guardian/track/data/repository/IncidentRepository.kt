package com.guardian.track.data.repository

import com.guardian.track.data.local.database.IncidentDao
import com.guardian.track.data.local.entity.IncidentEntity
import com.guardian.track.data.remote.NetworkResult
import com.guardian.track.data.remote.api.GuardianApiService
import com.guardian.track.data.remote.dto.IncidentDto
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IncidentRepository @Inject constructor(
    private val incidentDao: IncidentDao,
    private val apiService: GuardianApiService
) {

    fun getAllIncidents(): Flow<List<IncidentEntity>> = incidentDao.getAllIncidents()

    suspend fun insertIncident(incident: IncidentEntity): Long = incidentDao.insertIncident(incident)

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
