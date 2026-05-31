package com.aquasmart.iot.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.aquasmart.iot.data.api.NetworkResult
import com.aquasmart.iot.databinding.FragmentProfileBinding
import com.aquasmart.iot.ui.auth.AuthViewModel
import com.aquasmart.iot.ui.dashboard.DashboardActivity
import com.aquasmart.iot.utils.gone
import com.aquasmart.iot.utils.isValidEmail
import com.aquasmart.iot.utils.isValidPassword
import com.aquasmart.iot.utils.showToast
import com.aquasmart.iot.utils.visible
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val profileViewModel: ProfileViewModel by viewModels()
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupClickListeners()
        observeProfileState()
        observePasswordState()
    }

    private fun setupClickListeners() {
        binding.btnSaveProfile.setOnClickListener { attemptUpdateProfile() }
        binding.btnChangePassword.setOnClickListener { attemptChangePassword() }
        binding.btnLogout.setOnClickListener { logout() }
    }

    private fun attemptUpdateProfile() {
        val fullName = binding.etFullName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()

        binding.tilFullName.error = null
        binding.tilEmail.error = null

        var isValid = true

        if (fullName.isEmpty()) {
            binding.tilFullName.error = "Full name is required"
            isValid = false
        }

        if (email.isEmpty()) {
            binding.tilEmail.error = "Email is required"
            isValid = false
        } else if (!email.isValidEmail()) {
            binding.tilEmail.error = "Please enter a valid email"
            isValid = false
        }

        if (isValid) {
            profileViewModel.updateProfile(fullName, email)
        }
    }

    private fun attemptChangePassword() {
        val currentPassword = binding.etCurrentPassword.text.toString()
        val newPassword = binding.etNewPassword.text.toString()
        val confirmNewPassword = binding.etConfirmNewPassword.text.toString()

        binding.tilCurrentPassword.error = null
        binding.tilNewPassword.error = null
        binding.tilConfirmNewPassword.error = null

        var isValid = true

        if (currentPassword.isEmpty()) {
            binding.tilCurrentPassword.error = "Current password is required"
            isValid = false
        }

        if (newPassword.isEmpty()) {
            binding.tilNewPassword.error = "New password is required"
            isValid = false
        } else if (!newPassword.isValidPassword()) {
            binding.tilNewPassword.error = "Password must be at least 8 characters"
            isValid = false
        }

        if (confirmNewPassword != newPassword) {
            binding.tilConfirmNewPassword.error = "Passwords do not match"
            isValid = false
        }

        if (isValid) {
            profileViewModel.changePassword(currentPassword, newPassword)
        }
    }

    private fun logout() {
        authViewModel.logout()
        (activity as? DashboardActivity)?.navigateToLogin()
    }

    private fun observeProfileState() {
        viewLifecycleOwner.lifecycleScope.launch {
            profileViewModel.uiState.collect { state ->
                // Update UI with profile data
                binding.tvProfileName.text = state.fullName.ifEmpty { "Fish Farmer" }
                binding.tvProfileEmail.text = state.email.ifEmpty { "farmer@aquasmart.io" }
                binding.tvDeviceCount.text = "${state.deviceCount} Devices Connected"
                binding.tvAvatarInitial.text = state.fullName.firstOrNull()?.uppercase() ?: "F"

                // Pre-fill edit fields
                if (binding.etFullName.text.isNullOrEmpty()) {
                    binding.etFullName.setText(state.fullName)
                }
                if (binding.etEmail.text.isNullOrEmpty()) {
                    binding.etEmail.setText(state.email)
                }

                // Loading state
                if (state.isLoading) {
                    binding.progressBarProfile.visible()
                    binding.btnSaveProfile.isEnabled = false
                } else {
                    binding.progressBarProfile.gone()
                    binding.btnSaveProfile.isEnabled = true
                }

                // Success
                if (state.updateSuccess) {
                    showToast("Profile updated successfully! ✅")
                    profileViewModel.resetUpdateSuccess()
                }

                // Error
                state.error?.let { showToast(it) }
            }
        }
    }

    private fun observePasswordState() {
        viewLifecycleOwner.lifecycleScope.launch {
            profileViewModel.passwordChangeState.collect { state ->
                when (state) {
                    is NetworkResult.Loading -> {
                        binding.progressBarPassword.visible()
                        binding.btnChangePassword.isEnabled = false
                    }
                    is NetworkResult.Success -> {
                        binding.progressBarPassword.gone()
                        binding.btnChangePassword.isEnabled = true
                        showToast("Password changed successfully! 🔒")
                        binding.etCurrentPassword.text?.clear()
                        binding.etNewPassword.text?.clear()
                        binding.etConfirmNewPassword.text?.clear()
                    }
                    is NetworkResult.Error -> {
                        binding.progressBarPassword.gone()
                        binding.btnChangePassword.isEnabled = true
                        showToast(state.message)
                    }
                    null -> {
                        binding.progressBarPassword.gone()
                        binding.btnChangePassword.isEnabled = true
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
