package com.guardian.track.ui.dashboard

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorManager
import android.location.LocationManager
import android.os.BatteryManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.guardian.track.data.local.entity.IncidentEntity
import com.guardian.track.data.repository.IncidentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val isServiceRunning: Boolean = true,
    val accelerometerAvailable: Boolean = false,
    val gyroscopeAvailable: Boolean = false,
    val batteryLevel: Int = -1,
    val gpsEnabled: Boolean = false,
    val lastIncidentTime: Long? = null
)

private data class DeviceStatus(
    val accelerometerAvailable: Boolean,
    val gyroscopeAvailable: Boolean,
    val batteryLevel: Int,
    val gpsEnabled: Boolean
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val incidentRepository: IncidentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        observeDeviceStatus()
        observeIncidents()
    }

    private fun observeDeviceStatus() {
        viewModelScope.launch {
            systemStatusFlow().collect { status ->
                _uiState.update { currentState ->
                    currentState.copy(
                        accelerometerAvailable = status.accelerometerAvailable,
                        gyroscopeAvailable = status.gyroscopeAvailable,
                        batteryLevel = status.batteryLevel,
                        gpsEnabled = status.gpsEnabled
                    )
                }
            }
        }
    }

    private fun observeIncidents() {
        viewModelScope.launch {
            incidentRepository.getAllIncidents().collect { incidents ->
                _uiState.update { state ->
                    state.copy(lastIncidentTime = incidents.firstOrNull()?.timestamp)
                }
            }
        }
    }

    private fun systemStatusFlow() = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                trySend(readDeviceStatus())
            }
        }

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(LocationManager.PROVIDERS_CHANGED_ACTION)
        }

        context.registerReceiver(receiver, filter)
        trySend(readDeviceStatus())

        awaitClose {
            context.unregisterReceiver(receiver)
        }
    }

    private fun readDeviceStatus(): DeviceStatus {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))

        val batteryLevel = batteryIntent?.let { intent ->
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            if (level >= 0 && scale > 0) {
                (level * 100) / scale
            } else {
                -1
            }
        } ?: -1

        return DeviceStatus(
            accelerometerAvailable = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null,
            gyroscopeAvailable = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE) != null,
            batteryLevel = batteryLevel,
            gpsEnabled = runCatching { locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) }
                .getOrDefault(false)
        )
    }

    fun triggerManualAlert() {
        viewModelScope.launch {
            incidentRepository.insertIncident(
                IncidentEntity(
                    timestamp = System.currentTimeMillis(),
                    type = "MANUAL",
                    latitude = 0.0,
                    longitude = 0.0,
                    isSynced = false
                )
            )
        }
    }
}
