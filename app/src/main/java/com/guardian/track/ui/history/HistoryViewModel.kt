package com.guardian.track.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.guardian.track.data.local.entity.IncidentEntity
import com.guardian.track.data.repository.IncidentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HistoryUiState(
    val incidents: List<IncidentEntity> = emptyList(),
    val currentPage: Int = 0,
    val totalCount: Int = 0,
    val isLoading: Boolean = false,
    val pageSize: Int = 15
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repository: IncidentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    init {
        loadFirstPage()
    }

    fun loadFirstPage() {
        _uiState.update { it.copy(currentPage = 0, incidents = emptyList()) }
        loadPage(0)
    }

    fun loadNextPage() {
        val currentPage = _uiState.value.currentPage
        val pageSize = _uiState.value.pageSize
        val totalCount = _uiState.value.totalCount
        val nextPage = currentPage + 1
        val offset = nextPage * pageSize

        if (offset < totalCount) {
            loadPage(nextPage)
        }
    }

    private fun loadPage(page: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val pageSize = _uiState.value.pageSize
            val allIncidents = repository.getAllIncidents().first()
            val totalCount = allIncidents.size
            val fromIndex = (page * pageSize).coerceAtMost(totalCount)
            val toIndex = (fromIndex + pageSize).coerceAtMost(totalCount)
            val incidentsPage = allIncidents.subList(fromIndex, toIndex)

            _uiState.update { state ->
                state.copy(
                    incidents = if (page == 0) incidentsPage else (state.incidents + incidentsPage),
                    currentPage = page,
                    totalCount = totalCount,
                    isLoading = false
                )
            }
        }
    }

    fun deleteIncident(incident: IncidentEntity) {
        viewModelScope.launch {
            repository.deleteIncident(incident)
            _uiState.update { state ->
                state.copy(
                    incidents = state.incidents.filter { it.id != incident.id },
                    totalCount = (state.totalCount - 1).coerceAtLeast(0)
                )
            }
        }
    }
}
