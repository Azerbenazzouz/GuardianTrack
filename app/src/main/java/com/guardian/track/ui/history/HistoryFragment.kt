package com.guardian.track.ui.history

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.guardian.track.databinding.FragmentHistoryBinding
import com.guardian.track.data.local.entity.IncidentEntity
import com.guardian.track.data.remote.NetworkResult
import com.guardian.track.service.ExportService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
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
        setupSwipeToDelete()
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
            
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    
                    val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                    val visibleItemCount = layoutManager.childCount
                    val totalItemCount = layoutManager.itemCount
                    val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()
                    
                    if (visibleItemCount + firstVisibleItemPosition >= totalItemCount - 5) {
                        val state = viewModel.uiState.value
                        if (!state.isLoading && state.incidents.size < state.totalCount) {
                            viewModel.loadNextPage()
                        }
                    }
                }
            })
        }
    }

    private fun setupSwipeToDelete() {
        val deleteBackground = ColorDrawable(Color.parseColor("#FF3C3C"))

        val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback(
            0,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                if (viewHolder is IncidentAdapter.IncidentViewHolder) {
                    val incident = adapter.currentList.getOrNull(viewHolder.adapterPosition)
                    incident?.let {
                        viewModel.deleteIncident(it)
                        Toast.makeText(requireContext(), "Incident deleted", Toast.LENGTH_SHORT).show()
                    }
                }
            }

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                val itemView = viewHolder.itemView
                
                if (dX > 0) {
                    deleteBackground.setBounds(
                        itemView.left,
                        itemView.top,
                        (itemView.left + dX.toInt()),
                        itemView.bottom
                    )
                } else {
                    deleteBackground.setBounds(
                        (itemView.right + dX.toInt()),
                        itemView.top,
                        itemView.right,
                        itemView.bottom
                    )
                }

                deleteBackground.draw(c)

                super.onChildDraw(
                    c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive
                )
            }
        }

        ItemTouchHelper(itemTouchHelperCallback).attachToRecyclerView(binding.rvIncidents)
    }

    private fun setupExportButton() {
        binding.btnExportCsv.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                viewModel.uiState.collect { state ->
                    if (state.incidents.isEmpty()) {
                        Toast.makeText(requireContext(), "No incidents to export", Toast.LENGTH_SHORT).show()
                    } else {
                        exportIncidents(state.incidents)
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
                        Log.d("HistoryFragment","CSV export successful: ${result.data}")
                        Toast.makeText(
                            requireContext(),
                            "Incidents exported successfully",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    is NetworkResult.Error -> {
                        Log.e("HistoryFragment","Export failed: ${result.message}")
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
                Log.e("HistoryFragment", "Exception during export: ${e.message}")
                Toast.makeText(requireContext(), "Export error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun observeIncidents() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    adapter.submitList(state.incidents)
                    binding.tvEmptyState.visibility = if (state.incidents.isEmpty() && !state.isLoading) View.VISIBLE else View.GONE
                    binding.progressLoading.visibility = if (state.isLoading) View.VISIBLE else View.GONE
                    
                    Log.d("HistoryFragment","Incidents updated: count = ${state.incidents.size}, page = ${state.currentPage}, total = ${state.totalCount}")
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

