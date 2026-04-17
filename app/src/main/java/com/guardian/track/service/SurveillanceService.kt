package com.guardian.track.service

import android.app.Notification
import android.app.Service
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.guardian.track.GuardianTrackApplication
import com.guardian.track.R
import com.guardian.track.data.local.datastore.PreferencesManager
import com.guardian.track.data.local.entity.IncidentEntity
import com.guardian.track.data.remote.NetworkResult
import com.guardian.track.data.repository.IncidentRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.sqrt

@AndroidEntryPoint
class SurveillanceService : Service(), SensorEventListener {

    @Inject
    lateinit var incidentRepository: IncidentRepository

    @Inject
    lateinit var preferencesManager: PreferencesManager

    @Inject
    lateinit var locationProvider: LocationProvider

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    private val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    private var isInFreeFall = false
    private var freeFallStartTime = 0L
    private var threshold = 15.0f

    override fun onCreate() {
        super.onCreate()
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        serviceScope.launch {
            threshold = preferencesManager.sensitivityThreshold.first()
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(1, createNotification())

        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }

        return START_STICKY
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            val ax = event.values[0]
            val ay = event.values[1]
            val az = event.values[2]
            val magnitude = sqrt(ax * ax + ay * ay + az * az)
            detectFall(magnitude)
        }
    }

    private fun detectFall(magnitude: Float) {
        val currentTime = System.currentTimeMillis()

        if (magnitude < 3.0f && !isInFreeFall) {
            isInFreeFall = true
            freeFallStartTime = currentTime
        }

        if (isInFreeFall && magnitude > threshold) {
            val duration = currentTime - freeFallStartTime
            if (duration > 100) {
                onFallDetected()
                isInFreeFall = false
            }
        }

        if (isInFreeFall && (currentTime - freeFallStartTime) > 500) {
            isInFreeFall = false
        }
    }

    private fun onFallDetected() {
        serviceScope.launch {
            // Try to get current location
            val location = locationProvider.getCurrentLocation()
            
            val (latitude, longitude) = when (location) {
                is NetworkResult.Success -> {
                    Pair(location.data.latitude, location.data.longitude)
                }

                is NetworkResult.Error -> {
                    Log.w("SurveillanceService","Could not obtain location: ${location.message}, using fallback 0.0/0.0")
                    Pair(0.0, 0.0)
                }

                is NetworkResult.Loading -> {
                    Pair(0.0, 0.0)
                }
            }

            val incident = IncidentEntity(
                timestamp = System.currentTimeMillis(),
                type = "FALL",
                latitude = latitude,
                longitude = longitude,
                isSynced = false
            )
            incidentRepository.insertIncident(incident)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    override fun onDestroy() {
        super.onDestroy()
        sensorManager.unregisterListener(this)
        serviceScope.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, GuardianTrackApplication.NOTIFICATION_CHANNEL_ID)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(getString(R.string.notification_text))
            .setSmallIcon(R.drawable.ic_notification)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }
}
