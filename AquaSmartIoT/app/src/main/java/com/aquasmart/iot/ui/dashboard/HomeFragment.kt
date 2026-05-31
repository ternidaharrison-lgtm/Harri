package com.aquasmart.iot.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.aquasmart.iot.R
import com.aquasmart.iot.data.models.TemperatureStatus
import com.aquasmart.iot.databinding.FragmentHomeBinding
import com.aquasmart.iot.utils.NotificationHelper
import com.aquasmart.iot.utils.formatTemperature
import com.aquasmart.iot.utils.gone
import com.aquasmart.iot.utils.toDisplayDate
import com.aquasmart.iot.utils.visible
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DashboardViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupSwipeRefresh()
        observeUiState()
        observeAlerts()

        binding.btnConnectDevice.setOnClickListener {
            findNavController().navigate(R.id.deviceFragment)
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setColorSchemeColors(
            requireContext().getColor(R.color.aqua_primary)
        )
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refreshDeviceStatus()
        }
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                binding.swipeRefresh.isRefreshing = state.isLoading

                // User info
                binding.tvUserName.text = state.userName.ifEmpty { "Fish Farmer" }

                // Device info
                if (state.activeDevice != null) {
                    binding.tvDeviceName.text = state.activeDevice.deviceName
                    binding.tvDeviceId.text = "ID: ${state.activeDevice.deviceId}"
                    binding.btnConnectDevice.gone()

                    if (state.activeDevice.isOnline) {
                        binding.tvDeviceStatus.text = "Online"
                        binding.tvDeviceStatus.setTextColor(requireContext().getColor(R.color.status_online))
                        binding.statusIndicator.setBackgroundResource(R.drawable.bg_circle_online)
                    } else {
                        binding.tvDeviceStatus.text = "Offline"
                        binding.tvDeviceStatus.setTextColor(requireContext().getColor(R.color.status_offline))
                        binding.statusIndicator.setBackgroundResource(R.drawable.bg_circle_offline)
                    }
                } else {
                    binding.tvDeviceName.text = "No Device Connected"
                    binding.tvDeviceId.text = "ID: --"
                    binding.tvDeviceStatus.text = "Offline"
                    binding.tvDeviceStatus.setTextColor(requireContext().getColor(R.color.status_offline))
                    binding.statusIndicator.setBackgroundResource(R.drawable.bg_circle_offline)
                    binding.btnConnectDevice.visible()
                }

                // Temperature
                if (state.currentTemperature != null) {
                    binding.tvTemperature.text = state.currentTemperature.formatTemperature()
                    binding.tvLastUpdated.text = "Last updated: ${state.lastUpdated.toDisplayDate()}"

                    // Alert
                    when (state.temperatureStatus) {
                        TemperatureStatus.TOO_COLD -> {
                            binding.cardAlert.visible()
                            binding.tvAlert.text = "⚠️ Water Too Cold! Below 24°C"
                            binding.cardTemperature.setCardBackgroundColor(
                                requireContext().getColor(R.color.temp_cold)
                            )
                        }
                        TemperatureStatus.TOO_HOT -> {
                            binding.cardAlert.visible()
                            binding.tvAlert.text = "⚠️ Water Too Hot! Above 32°C"
                            binding.cardTemperature.setCardBackgroundColor(
                                requireContext().getColor(R.color.status_offline)
                            )
                        }
                        TemperatureStatus.NORMAL -> {
                            binding.cardAlert.gone()
                            binding.cardTemperature.setCardBackgroundColor(
                                requireContext().getColor(R.color.aqua_primary_dark)
                            )
                        }
                    }
                } else {
                    binding.tvTemperature.text = "--"
                    binding.tvLastUpdated.text = "Last updated: --"
                    binding.cardAlert.gone()
                }
            }
        }
    }

    private fun observeAlerts() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.temperatureAlert.collect { alertMessage ->
                val title = if (alertMessage.contains("Cold")) "⚠️ Water Too Cold!" else "⚠️ Water Too Hot!"
                NotificationHelper.showTemperatureAlert(requireContext(), title, alertMessage)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
