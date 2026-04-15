package com.guardian.track.receiver

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.guardian.track.GuardianTrackApplication
import com.guardian.track.R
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

    @Inject
    lateinit var notificationManager: NotificationManager

    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BATTERY_LOW && context != null) {
            CoroutineScope(Dispatchers.IO).launch {
                // Record incident
                val incident = IncidentEntity(
                    timestamp = System.currentTimeMillis(),
                    type = "BATTERY",
                    latitude = 0.0,
                    longitude = 0.0,
                    isSynced = false
                )
                incidentRepository.insertIncident(incident)

                // Show last resort notification
                showBatteryLowNotification(context)
            }
        }
    }

    private fun showBatteryLowNotification(context: Context) {
        val notification = NotificationCompat.Builder(context, GuardianTrackApplication.NOTIFICATION_CHANNEL_ID)
            .setContentTitle("Battery Critical")
            .setContentText("Battery level is critically low. GuardianTrack alert recorded.")
            .setSmallIcon(R.drawable.ic_notification)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        notificationManager.notify(
            BATTERY_NOTIFICATION_ID,
            notification
        )
    }

    companion object {
        private const val BATTERY_NOTIFICATION_ID = 1001
    }
}
