package com.guardian.track.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.guardian.track.databinding.FragmentDashboardBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

@AndroidEntryPoint
class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DashboardViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupUI()
        observeState()
    }

    private fun setupUI() {
        binding.btnManualAlert.setOnClickListener {
            viewModel.triggerManualAlert()
        }
    }

    private fun formatSensorState(state: DashboardUiState): String {
        val accelerometerState = if (state.accelerometerAvailable) {
            "accéléromètre OK"
        } else {
            "accéléromètre indisponible"
        }

        val gyroscopeState = if (state.gyroscopeAvailable) {
            "gyroscope OK"
        } else {
            "gyroscope indisponible"
        }

        return "$accelerometerState, $gyroscopeState"
    }

    private fun formatBatteryState(state: DashboardUiState): String {
        return if (state.batteryLevel >= 0) {
            "${state.batteryLevel}%"
        } else {
            "Indisponible"
        }
    }

    private fun formatGpsState(state: DashboardUiState): String {
        return if (state.gpsEnabled) {
            "Actif"
        } else {
            "Inactif"
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.tvServiceState.text = if (state.isServiceRunning) {
                        getString(com.guardian.track.R.string.service_on)
                    } else {
                        getString(com.guardian.track.R.string.service_off)
                    }
                    binding.tvSensorsState.text = formatSensorState(state)
                    binding.tvBatteryState.text = formatBatteryState(state)
                    binding.tvGpsState.text = formatGpsState(state)
                    binding.tvLastIncident.text = state.lastIncidentTime?.let {
                        DateFormat.getDateTimeInstance().format(Date(it))
                    } ?: getString(com.guardian.track.R.string.no_incident)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
