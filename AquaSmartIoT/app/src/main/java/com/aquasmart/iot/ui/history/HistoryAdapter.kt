package com.aquasmart.iot.ui.history

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.aquasmart.iot.data.remote.models.TemperatureHistoryDto
import com.aquasmart.iot.databinding.ItemHistoryBinding
import com.aquasmart.iot.utils.formatDate
import com.aquasmart.iot.utils.formatTemperature
import com.aquasmart.iot.utils.formatTimestamp

class HistoryAdapter : ListAdapter<TemperatureHistoryDto, HistoryAdapter.HistoryViewHolder>(HistoryDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val binding = ItemHistoryBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return HistoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class HistoryViewHolder(
        private val binding: ItemHistoryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: TemperatureHistoryDto) {
            binding.tvDate.text = item.date.formatDate()
            binding.tvReadingsCount.text = "${item.readings.size} readings"
            binding.tvAvg.text = "Avg: ${item.avgTemperature.formatTemperature()}°C"
            binding.tvMax.text = "↑${item.maxTemperature.formatTemperature()}°C"
            binding.tvMin.text = "↓${item.minTemperature.formatTemperature()}°C"
        }
    }

    class HistoryDiffCallback : DiffUtil.ItemCallback<TemperatureHistoryDto>() {
        override fun areItemsTheSame(oldItem: TemperatureHistoryDto, newItem: TemperatureHistoryDto) =
            oldItem.date == newItem.date

        override fun areContentsTheSame(oldItem: TemperatureHistoryDto, newItem: TemperatureHistoryDto) =
            oldItem == newItem
    }
}
