package com.aquasmart.iot.ui.esp32

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.aquasmart.iot.R
import com.aquasmart.iot.data.local.entities.DeviceEntity
import com.aquasmart.iot.databinding.ItemDeviceBinding

class DeviceAdapter(
    private val onDeviceClick: (DeviceEntity) -> Unit
) : ListAdapter<DeviceEntity, DeviceAdapter.DeviceViewHolder>(DeviceDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DeviceViewHolder {
        val binding = ItemDeviceBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return DeviceViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DeviceViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class DeviceViewHolder(
        private val binding: ItemDeviceBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(device: DeviceEntity) {
            binding.tvDeviceName.text = device.deviceName
            binding.tvDeviceId.text = "ID: ${device.deviceId}"
            binding.tvIpAddress.text = "IP: ${device.ipAddress}"

            val context = binding.root.context

            if (device.isOnline) {
                binding.chipStatus.text = "Online"
                binding.chipStatus.chipBackgroundColor = ColorStateList.valueOf(
                    ContextCompat.getColor(context, R.color.status_online)
                )
                binding.chipStatus.setTextColor(
                    ContextCompat.getColor(context, R.color.white)
                )
                binding.viewStatus.backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(context, R.color.status_online)
                )
            } else {
                binding.chipStatus.text = "Offline"
                binding.chipStatus.chipBackgroundColor = ColorStateList.valueOf(
                    ContextCompat.getColor(context, R.color.status_offline)
                )
                binding.chipStatus.setTextColor(
                    ContextCompat.getColor(context, R.color.white)
                )
                binding.viewStatus.backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(context, R.color.status_offline)
                )
            }

            binding.root.setOnClickListener { onDeviceClick(device) }
        }
    }

    class DeviceDiffCallback : DiffUtil.ItemCallback<DeviceEntity>() {
        override fun areItemsTheSame(oldItem: DeviceEntity, newItem: DeviceEntity) =
            oldItem.deviceId == newItem.deviceId

        override fun areContentsTheSame(oldItem: DeviceEntity, newItem: DeviceEntity) =
            oldItem == newItem
    }
}
