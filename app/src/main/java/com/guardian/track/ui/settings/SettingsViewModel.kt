package com.guardian.track.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.guardian.track.data.local.datastore.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val threshold: Float = 15.0f,
    val simulationMode: Boolean = true,
    val darkMode: Boolean = true,
    val emergencyNumber: String = "+21656793609"
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesManager.sensitivityThreshold.collect {
                _uiState.value = _uiState.value.copy(threshold = it)
            }
        }
        viewModelScope.launch {
            preferencesManager.smsSimulationMode.collect {
                _uiState.value = _uiState.value.copy(simulationMode = it)
            }
        }
        viewModelScope.launch {
            preferencesManager.darkMode.collect {
                _uiState.value = _uiState.value.copy(darkMode = it)
            }
        }
        viewModelScope.launch {
            preferencesManager.emergencyNumber.collect {
                _uiState.value = _uiState.value.copy(emergencyNumber = it)
            }
        }
    }

    fun setSimulationMode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setSmsSimulationMode(enabled)
        }
    }

    fun setThreshold(threshold: Float) {
        viewModelScope.launch {
            preferencesManager.setSensitivityThreshold(threshold)
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setDarkMode(enabled)
        }
    }

    fun setEmergencyNumber(number: String) {
        viewModelScope.launch {
            preferencesManager.setEmergencyNumber(number)
        }
    }
}

