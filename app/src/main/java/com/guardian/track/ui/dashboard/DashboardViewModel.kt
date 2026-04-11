package com.guardian.track.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.guardian.track.data.local.entity.IncidentEntity
import com.guardian.track.data.repository.IncidentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val isServiceRunning: Boolean = true,
    val batteryLevel: Int = 100,
    val gpsEnabled: Boolean = false,
    val lastIncidentTime: Long? = null
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val incidentRepository: IncidentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        observeIncidents()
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
