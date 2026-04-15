package com.guardian.track.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.guardian.track.databinding.FragmentSettingsBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SettingsViewModel by viewModels()
    private var isUpdatingUi = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        observeState()
    }

    private fun setupListeners() {
        // Sensitivity threshold seekbar
        binding.seekbarThreshold.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    val threshold = progress.toFloat()
                    binding.tvThreshold.text = String.format("%.1f", threshold)
                    viewModel.setThreshold(threshold)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Dark mode toggle
        binding.switchDarkMode.setOnCheckedChangeListener { buttonView, isChecked ->
            if (isUpdatingUi || buttonView?.isPressed != true) return@setOnCheckedChangeListener

            viewModel.setDarkMode(isChecked)
            val mode = if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            if (AppCompatDelegate.getDefaultNightMode() != mode) {
                AppCompatDelegate.setDefaultNightMode(mode)
            }
        }

        // Emergency number input
        binding.etEmergencyNumber.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                val number = binding.etEmergencyNumber.text.toString()
                if (number.isNotEmpty()) {
                    viewModel.setEmergencyNumber(number)
                    Toast.makeText(requireContext(), "Emergency number saved", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // SMS Simulation mode toggle
        binding.switchSimulation.setOnCheckedChangeListener { buttonView, isChecked ->
            if (isUpdatingUi || buttonView?.isPressed != true) return@setOnCheckedChangeListener

            viewModel.setSimulationMode(isChecked)
            Toast.makeText(
                requireContext(),
                if (isChecked) "SMS Simulation Mode ON" else "SMS Real Mode ON",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    isUpdatingUi = true
                    binding.apply {
                        seekbarThreshold.progress = state.threshold.toInt()
                        tvThreshold.text = String.format("%.1f", state.threshold)
                        if (switchDarkMode.isChecked != state.darkMode) {
                            switchDarkMode.isChecked = state.darkMode
                        }
                        if (switchSimulation.isChecked != state.simulationMode) {
                            switchSimulation.isChecked = state.simulationMode
                        }
                        if (etEmergencyNumber.text.toString() != state.emergencyNumber) {
                            etEmergencyNumber.setText(state.emergencyNumber)
                        }
                    }
                    isUpdatingUi = false
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

