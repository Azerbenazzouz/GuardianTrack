package com.guardian.track.ui.history

import androidx.lifecycle.ViewModel
import com.guardian.track.data.local.entity.IncidentEntity
import com.guardian.track.data.repository.IncidentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import androidx.lifecycle.viewModelScope
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    repository: IncidentRepository
) : ViewModel() {

    val incidents: StateFlow<List<IncidentEntity>> = repository.getAllIncidents()
        .map { it.take(30) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
