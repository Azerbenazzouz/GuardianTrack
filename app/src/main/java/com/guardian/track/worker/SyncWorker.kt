package com.guardian.track.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.guardian.track.data.repository.IncidentRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val incidentRepository: IncidentRepository
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val unsyncedIncidents = incidentRepository.getUnsyncedIncidents()
            unsyncedIncidents.forEach { incident ->
                incidentRepository.syncIncident(incident)
            }
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
