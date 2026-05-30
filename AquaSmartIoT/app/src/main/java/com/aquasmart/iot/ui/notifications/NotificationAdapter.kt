package com.aquasmart.iot.ui.notifications

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.aquasmart.iot.R
import com.aquasmart.iot.data.local.entities.NotificationEntity
import com.aquasmart.iot.databinding.ItemNotificationBinding
import com.aquasmart.iot.utils.formatTimestamp
import com.aquasmart.iot.utils.hide
import com.aquasmart.iot.utils.show

class NotificationAdapter(
    private val onNotificationClick: (NotificationEntity) -> Unit
) : ListAdapter<NotificationEntity, NotificationAdapter.NotificationViewHolder>(NotificationDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val binding = ItemNotificationBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return NotificationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class NotificationViewHolder(
        private val binding: ItemNotificationBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(notification: NotificationEntity) {
            binding.tvTitle.text = notification.title
            binding.tvMessage.text = notification.message
            binding.tvTime.text = notification.timestamp.formatTimestamp()

            // Set icon based on type
            val iconRes = when (notification.type) {
                "low_temp" -> R.drawable.ic_thermometer
                "high_temp" -> R.drawable.ic_warning
                "device_offline" -> R.drawable.ic_device
                else -> R.drawable.ic_notification
            }
            binding.ivIcon.setImageResource(iconRes)

            // Set icon tint based on type
            val tintColor = when (notification.type) {
                "low_temp" -> R.color.info
                "high_temp" -> R.color.error
                "device_offline" -> R.color.warning
                else -> R.color.aqua_primary
            }
            binding.ivIcon.setColorFilter(
                ContextCompat.getColor(binding.root.context, tintColor)
            )

            // Show/hide unread indicator
            if (notification.isRead) {
                binding.viewUnread.hide()
            } else {
                binding.viewUnread.show()
            }

            // Dim read notifications slightly
            binding.root.alpha = if (notification.isRead) 0.7f else 1.0f

            binding.root.setOnClickListener {
                onNotificationClick(notification)
            }
        }
    }

    class NotificationDiffCallback : DiffUtil.ItemCallback<NotificationEntity>() {
        override fun areItemsTheSame(oldItem: NotificationEntity, newItem: NotificationEntity) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: NotificationEntity, newItem: NotificationEntity) =
            oldItem == newItem
    }
}
