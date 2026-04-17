package com.guardian.track.ui.history

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.guardian.track.data.local.entity.IncidentEntity
import com.guardian.track.databinding.ItemIncidentBinding
import java.text.DateFormat
import java.util.Date

class IncidentAdapter(
    private val onDeleteClick: (IncidentEntity) -> Unit,
    private val onSwipeDelete: ((IncidentEntity, (Boolean) -> Unit) -> Unit)? = null
) : ListAdapter<IncidentEntity, IncidentAdapter.IncidentViewHolder>(IncidentDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IncidentViewHolder {
        val binding = ItemIncidentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return IncidentViewHolder(binding, onDeleteClick)
    }

    override fun onBindViewHolder(holder: IncidentViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class IncidentViewHolder(
        private val binding: ItemIncidentBinding,
        private val onDeleteClick: (IncidentEntity) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        private val dateFormat = DateFormat.getDateTimeInstance()
        private var currentIncident: IncidentEntity? = null

        fun bind(incident: IncidentEntity) {
            currentIncident = incident
            binding.apply {
                tvIncidentId.text = "#${incident.id}"
                tvIncidentType.text = incident.type
                tvIncidentTime.text = dateFormat.format(Date(incident.timestamp))
                tvIncidentLocation.text = "📍 ${incident.latitude}, ${incident.longitude}"
                tvIncidentStatus.text = if (incident.isSynced) "✓ Synced" else "⏳ Pending"
                
                btnDeleteIncident.setOnClickListener {
                    currentIncident?.let { onDeleteClick(it) }
                }
            }
        }

        fun getIncident(): IncidentEntity? = currentIncident
    }

    class IncidentDiffCallback : DiffUtil.ItemCallback<IncidentEntity>() {
        override fun areItemsTheSame(oldItem: IncidentEntity, newItem: IncidentEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: IncidentEntity, newItem: IncidentEntity): Boolean {
            return oldItem == newItem
        }
    }
}
