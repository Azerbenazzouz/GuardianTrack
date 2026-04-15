package com.guardian.track.service

import com.guardian.track.data.local.entity.IncidentEntity
import com.guardian.track.data.remote.NetworkResult

interface ExportService {
    suspend fun exportIncidentsAsCSV(incidents: List<IncidentEntity>): NetworkResult<String>
    suspend fun exportIncidentsAsTXT(incidents: List<IncidentEntity>): NetworkResult<String>
}
