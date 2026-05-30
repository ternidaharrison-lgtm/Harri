package com.aquasmart.iot.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.aquasmart.iot.R
import com.aquasmart.iot.data.local.AquaSmartDatabase
import com.aquasmart.iot.data.local.entities.TemperatureEntity
import com.aquasmart.iot.data.remote.api.RetrofitClient
import com.aquasmart.iot.data.repository.DeviceRepository
import com.aquasmart.iot.databinding.FragmentDashboardBinding
import com.aquasmart.iot.utils.*
import com.aquasmart.iot.viewmodel.DeviceViewModel
import com.aquasmart.iot.viewmodel.DeviceViewModelFactory

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager

    private val viewModel: DeviceViewModel by viewModels {
        val db = AquaSmartDatabase.getInstance(requireContext())
        val repo = DeviceRepository(
            RetrofitClient.apiService,
            db.deviceDao(),
            db.temperatureDao(),
            db.notificationDao(),
            SessionManager(requireContext())
        )
        DeviceViewModelFactory(repo)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        setupUI()
        setupClickListeners()
        observeViewModel()
        startMonitoring()
    }

    private fun setupUI() {
        binding.tvUserName.text = sessionManager.getUserName().ifEmpty { "Farmer" }
    }

    private fun setupClickListeners() {
        binding.swipeRefresh.setOnRefreshListener {
            refreshData()
        }

        binding.btnConnectDevice.setOnClickListener {
            findNavController().navigate(R.id.esp32Fragment)
        }

        binding.btnNotifications.setOnClickListener {
            findNavController().navigate(R.id.action_dashboard_to_notifications)
        }

        binding.cardHistory.setOnClickListener {
            findNavController().navigate(R.id.action_dashboard_to_history)
        }

        binding.cardNotificationsQuick.setOnClickListener {
            findNavController().navigate(R.id.action_dashboard_to_notifications)
        }
    }

    private fun observeViewModel() {
        // Observe devices
        viewModel.allDevices.observe(viewLifecycleOwner) { devices ->
            if (devices.isNotEmpty()) {
                val device = devices.first()
                binding.tvDeviceName.text = device.deviceName
                binding.tvDeviceId.text = "ID: ${device.deviceId}"
                binding.tvIpAddress.text = device.ipAddress
                binding.tvLastSeen.text = device.lastSeen?.formatTimestamp() ?: "--"
                updateDeviceStatus(device.isOnline)
            } else {
                binding.tvDeviceName.text = "No Device Connected"
                binding.tvDeviceId.text = "ID: --"
                binding.tvIpAddress.text = "--"
                binding.tvLastSeen.text = "--"
                updateDeviceStatus(false)
            }
        }

        // Observe unread notifications count
        viewModel.unreadCount.observe(viewLifecycleOwner) { count ->
            // Could add badge to notification button
        }
    }

    private fun startMonitoring() {
        val deviceId = sessionManager.getActiveDeviceId()
        if (deviceId != null) {
            // Observe latest temperature from Room
            viewModel.getLatestTemperature(deviceId).observe(viewLifecycleOwner) { reading ->
                reading?.let { updateTemperatureUI(it) }
            }

            // Start polling for real-time updates
            viewModel.startTemperaturePolling(deviceId, 30)
        } else {
            // Show demo data
            viewModel.allDevices.observe(viewLifecycleOwner) { devices ->
                if (devices.isNotEmpty()) {
                    val device = devices.first()
                    viewModel.getLatestTemperature(device.deviceId).observe(viewLifecycleOwner) { reading ->
                        reading?.let { updateTemperatureUI(it) }
                    }
                    viewModel.startTemperaturePolling(device.deviceId, 30)
                }
            }
        }
    }

    private fun refreshData() {
        val deviceId = sessionManager.getActiveDeviceId()
            ?: viewModel.allDevices.value?.firstOrNull()?.deviceId

        if (deviceId != null) {
            viewModel.fetchCurrentTemperature(deviceId)
            viewModel.refreshDeviceStatus(deviceId)
        }
        binding.swipeRefresh.isRefreshing = false
    }

    private fun updateDeviceStatus(isOnline: Boolean) {
        if (isOnline) {
            binding.chipStatus.text = getString(R.string.device_online)
            binding.chipStatus.chipBackgroundColor =
                android.content.res.ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.status_online)
                )
        } else {
            binding.chipStatus.text = getString(R.string.device_offline)
            binding.chipStatus.chipBackgroundColor =
                android.content.res.ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.status_offline)
                )
        }
    }

    private fun updateTemperatureUI(reading: TemperatureEntity) {
        binding.tvTemperature.text = reading.temperature.formatTemperature()
        binding.tvLastUpdated.text = "Last updated: ${reading.timestamp.formatTimestamp()}"

        when (reading.status) {
            "low" -> {
                binding.chipTempStatus.text = getString(R.string.temp_low)
                binding.chipTempStatus.chipBackgroundColor =
                    android.content.res.ColorStateList.valueOf(
                        ContextCompat.getColor(requireContext(), R.color.info)
                    )
                showAlert(
                    getString(R.string.alert_low_title),
                    "Water temperature is ${reading.temperature.formatTemperature()}°C – Too Cold! (Below 24°C)"
                )
                // Show system notification
                NotificationHelper.showTemperatureAlert(
                    requireContext(),
                    getString(R.string.alert_low_title),
                    "Water temperature is ${reading.temperature.formatTemperature()}°C"
                )
            }
            "high" -> {
                binding.chipTempStatus.text = getString(R.string.temp_high)
                binding.chipTempStatus.chipBackgroundColor =
                    android.content.res.ColorStateList.valueOf(
                        ContextCompat.getColor(requireContext(), R.color.error)
                    )
                showAlert(
                    getString(R.string.alert_high_title),
                    "Water temperature is ${reading.temperature.formatTemperature()}°C – Too Hot! (Above 32°C)"
                )
                NotificationHelper.showTemperatureAlert(
                    requireContext(),
                    getString(R.string.alert_high_title),
                    "Water temperature is ${reading.temperature.formatTemperature()}°C",
                    1002
                )
            }
            else -> {
                binding.chipTempStatus.text = getString(R.string.temp_normal)
                binding.chipTempStatus.chipBackgroundColor =
                    android.content.res.ColorStateList.valueOf(
                        ContextCompat.getColor(requireContext(), R.color.status_online)
                    )
                binding.cardAlert.hide()
            }
        }
    }

    private fun showAlert(title: String, message: String) {
        binding.cardAlert.show()
        binding.tvAlertTitle.text = title
        binding.tvAlertMessage.text = message
    }

    override fun onDestroyView() {
        super.onDestroyView()
        viewModel.stopPolling()
        _binding = null
    }
}
