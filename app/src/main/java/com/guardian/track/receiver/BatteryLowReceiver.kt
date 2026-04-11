package com.guardian.track.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.guardian.track.data.local.entity.IncidentEntity
import com.guardian.track.data.repository.IncidentRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BatteryLowReceiver : BroadcastReceiver() {

    @Inject
    lateinit var incidentRepository: IncidentRepository

    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BATTERY_LOW) {
            CoroutineScope(Dispatchers.IO).launch {
                val incident = IncidentEntity(
                    timestamp = System.currentTimeMillis(),
                    type = "BATTERY",
                    latitude = 0.0,
                    longitude = 0.0,
                    isSynced = false
                )
                incidentRepository.insertIncident(incident)
            }
        }
    }
}
