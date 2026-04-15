package com.guardian.track.ui.history

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.guardian.track.databinding.FragmentHistoryBinding
import com.guardian.track.data.local.entity.IncidentEntity
import com.guardian.track.data.remote.NetworkResult
import com.guardian.track.service.ExportService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HistoryViewModel by viewModels()

    @Inject
    lateinit var exportService: ExportService

    private lateinit var adapter: IncidentAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        setupExportButton()
        observeIncidents()
    }

    private fun setupRecyclerView() {
        adapter = IncidentAdapter(
            onDeleteClick = { incident ->
                viewModel.deleteIncident(incident)
                Toast.makeText(requireContext(), "Incident deleted", Toast.LENGTH_SHORT).show()
            }
        )
        
        binding.rvIncidents.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@HistoryFragment.adapter
        }
    }

    private fun setupExportButton() {
        binding.btnExportCsv.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                viewModel.incidents.collect { incidents ->
                    if (incidents.isEmpty()) {
                        Toast.makeText(requireContext(), "No incidents to export", Toast.LENGTH_SHORT).show()
                    } else {
                        exportIncidents(incidents)
                    }
                }
            }
        }
    }

    private fun exportIncidents(incidents: List<IncidentEntity>) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val result = exportService.exportIncidentsAsCSV(incidents)
                when (result) {
                    is NetworkResult.Success -> {
                        Timber.d("CSV export successful: ${result.data}")
                        Toast.makeText(
                            requireContext(),
                            "Incidents exported successfully",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    is NetworkResult.Error -> {
                        Timber.e("Export failed: ${result.message}")
                        Toast.makeText(
                            requireContext(),
                            "Export failed: ${result.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    is NetworkResult.Loading -> {
                        Toast.makeText(requireContext(), "Exporting...", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                Timber.e("Exception during export: ${e.message}")
                Toast.makeText(requireContext(), "Export error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun observeIncidents() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.incidents.collect { incidents ->
                    adapter.submitList(incidents)
                    binding.tvEmptyState.visibility = if (incidents.isEmpty()) View.VISIBLE else View.GONE
                    Timber.d("Incidents updated: count = ${incidents.size}")
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

