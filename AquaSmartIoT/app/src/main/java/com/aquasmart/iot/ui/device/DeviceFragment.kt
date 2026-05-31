package com.aquasmart.iot.ui.device

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.aquasmart.iot.R
import com.aquasmart.iot.data.api.NetworkResult
import com.aquasmart.iot.databinding.FragmentDeviceBinding
import com.aquasmart.iot.utils.gone
import com.aquasmart.iot.utils.isValidIpAddress
import com.aquasmart.iot.utils.showToast
import com.aquasmart.iot.utils.visible
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class DeviceFragment : Fragment() {

    private var _binding: FragmentDeviceBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DeviceViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDeviceBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnConnect.setOnClickListener { attemptConnect() }
        observeConnectState()
    }

    private fun attemptConnect() {
        val deviceName = binding.etDeviceName.text.toString().trim()
        val deviceId = binding.etDeviceId.text.toString().trim()
        val ipAddress = binding.etIpAddress.text.toString().trim()
        val apiKey = binding.etApiKey.text.toString().trim()

        // Clear errors
        binding.tilDeviceName.error = null
        binding.tilDeviceId.error = null
        binding.tilIpAddress.error = null
        binding.tilApiKey.error = null
        binding.tvError.gone()

        var isValid = true

        if (deviceName.isEmpty()) {
            binding.tilDeviceName.error = "Device name is required"
            isValid = false
        }

        if (deviceId.isEmpty()) {
            binding.tilDeviceId.error = "Device ID is required"
            isValid = false
        }

        if (ipAddress.isEmpty()) {
            binding.tilIpAddress.error = "IP address is required"
            isValid = false
        } else if (!ipAddress.isValidIpAddress()) {
            binding.tilIpAddress.error = "Please enter a valid IP address (e.g., 192.168.1.100)"
            isValid = false
        }

        if (apiKey.isEmpty()) {
            binding.tilApiKey.error = "API key is required"
            isValid = false
        }

        if (isValid) {
            viewModel.connectDevice(deviceName, deviceId, ipAddress, apiKey)
        }
    }

    private fun observeConnectState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.connectState.collect { state ->
                when (state) {
                    is NetworkResult.Loading -> {
                        binding.progressBar.visible()
                        binding.btnConnect.isEnabled = false
                        binding.btnConnect.text = "Connecting…"
                        binding.tvError.gone()
                    }
                    is NetworkResult.Success -> {
                        binding.progressBar.gone()
                        binding.btnConnect.isEnabled = true
                        binding.btnConnect.text = "Connect Device"
                        showToast("Device connected successfully! 🎉")
                        viewModel.resetState()
                        findNavController().navigate(R.id.homeFragment)
                    }
                    is NetworkResult.Error -> {
                        binding.progressBar.gone()
                        binding.btnConnect.isEnabled = true
                        binding.btnConnect.text = "Connect Device"
                        binding.tvError.text = state.message
                        binding.tvError.visible()
                    }
                    null -> {
                        binding.progressBar.gone()
                        binding.btnConnect.isEnabled = true
                        binding.btnConnect.text = "Connect Device"
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
