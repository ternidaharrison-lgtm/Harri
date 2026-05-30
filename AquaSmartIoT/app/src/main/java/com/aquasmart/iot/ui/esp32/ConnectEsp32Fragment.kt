package com.aquasmart.iot.ui.esp32

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.aquasmart.iot.data.local.AquaSmartDatabase
import com.aquasmart.iot.data.remote.api.RetrofitClient
import com.aquasmart.iot.data.repository.DeviceRepository
import com.aquasmart.iot.databinding.FragmentConnectEsp32Binding
import com.aquasmart.iot.utils.*
import com.aquasmart.iot.viewmodel.DeviceViewModel
import com.aquasmart.iot.viewmodel.DeviceViewModelFactory

class ConnectEsp32Fragment : Fragment() {

    private var _binding: FragmentConnectEsp32Binding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager
    private lateinit var deviceAdapter: DeviceAdapter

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
        _binding = FragmentConnectEsp32Binding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        deviceAdapter = DeviceAdapter { device ->
            // Set as active device
            sessionManager.saveActiveDevice(device.deviceId, device.deviceName)
            requireContext().toast("${device.deviceName} set as active device")
        }
        binding.rvDevices.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = deviceAdapter
        }
    }

    private fun setupClickListeners() {
        binding.btnConnect.setOnClickListener {
            hideKeyboard()
            connectDevice()
        }
    }

    private fun connectDevice() {
        val deviceName = binding.etDeviceName.text.toString().trim()
        val deviceId = binding.etDeviceId.text.toString().trim()
        val ipAddress = binding.etIpAddress.text.toString().trim()
        val apiKey = binding.etApiKey.text.toString().trim()

        if (!validateInputs(deviceName, deviceId, ipAddress, apiKey)) return

        viewModel.connectDevice(deviceName, deviceId, ipAddress, apiKey)
    }

    private fun validateInputs(
        deviceName: String, deviceId: String,
        ipAddress: String, apiKey: String
    ): Boolean {
        var isValid = true

        if (deviceName.isEmpty()) {
            binding.tilDeviceName.error = "Device name is required"
            isValid = false
        } else {
            binding.tilDeviceName.error = null
        }

        if (deviceId.isEmpty()) {
            binding.tilDeviceId.error = "Device ID is required"
            isValid = false
        } else {
            binding.tilDeviceId.error = null
        }

        if (ipAddress.isEmpty()) {
            binding.tilIpAddress.error = "IP address is required"
            isValid = false
        } else {
            binding.tilIpAddress.error = null
        }

        if (apiKey.isEmpty()) {
            binding.tilApiKey.error = "API key is required"
            isValid = false
        } else {
            binding.tilApiKey.error = null
        }

        return isValid
    }

    private fun observeViewModel() {
        viewModel.connectDeviceState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBar.show()
                    binding.btnConnect.isEnabled = false
                }
                is Resource.Success -> {
                    binding.progressBar.hide()
                    binding.btnConnect.isEnabled = true
                    clearForm()
                    requireContext().toast("Device connected successfully!")
                }
                is Resource.Error -> {
                    binding.progressBar.hide()
                    binding.btnConnect.isEnabled = true
                    binding.root.showSnackbarError(resource.message)
                }
            }
        }

        viewModel.allDevices.observe(viewLifecycleOwner) { devices ->
            deviceAdapter.submitList(devices)
            if (devices.isEmpty()) {
                binding.tvNoDevices.show()
                binding.rvDevices.hide()
            } else {
                binding.tvNoDevices.hide()
                binding.rvDevices.show()
            }
        }
    }

    private fun clearForm() {
        binding.etDeviceName.text?.clear()
        binding.etDeviceId.text?.clear()
        binding.etIpAddress.text?.clear()
        binding.etApiKey.text?.clear()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
