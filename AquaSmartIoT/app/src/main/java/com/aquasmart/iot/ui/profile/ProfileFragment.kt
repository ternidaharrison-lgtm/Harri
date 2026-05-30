package com.aquasmart.iot.ui.profile

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.aquasmart.iot.R
import com.aquasmart.iot.data.local.AquaSmartDatabase
import com.aquasmart.iot.data.remote.api.RetrofitClient
import com.aquasmart.iot.data.repository.AuthRepository
import com.aquasmart.iot.databinding.DialogChangePasswordBinding
import com.aquasmart.iot.databinding.DialogEditProfileBinding
import com.aquasmart.iot.databinding.FragmentProfileBinding
import com.aquasmart.iot.ui.auth.AuthActivity
import com.aquasmart.iot.utils.*
import com.aquasmart.iot.viewmodel.AuthViewModel
import com.aquasmart.iot.viewmodel.AuthViewModelFactory

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager

    private val viewModel: AuthViewModel by viewModels {
        val db = AquaSmartDatabase.getInstance(requireContext())
        val repo = AuthRepository(
            RetrofitClient.apiService,
            db.userDao(),
            SessionManager(requireContext())
        )
        AuthViewModelFactory(repo)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        setupUI()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupUI() {
        binding.tvUserName.text = sessionManager.getUserName()
        binding.tvUserEmail.text = sessionManager.getUserEmail()

        // Check dark mode
        val isDarkMode = AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES
        binding.switchDarkMode.isChecked = isDarkMode
    }

    private fun setupClickListeners() {
        binding.llEditProfile.setOnClickListener {
            showEditProfileDialog()
        }

        binding.llChangePassword.setOnClickListener {
            showChangePasswordDialog()
        }

        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        }

        binding.switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            requireContext().toast(
                if (isChecked) "Notifications enabled" else "Notifications disabled"
            )
        }

        binding.btnLogout.setOnClickListener {
            showLogoutConfirmation()
        }
    }

    private fun observeViewModel() {
        viewModel.currentUser.observe(viewLifecycleOwner) { user ->
            user?.let {
                binding.tvUserName.text = it.fullName
                binding.tvUserEmail.text = it.email
                binding.tvDeviceCount.text = it.deviceCount.toString()
                if (it.createdAt.isNotEmpty()) {
                    binding.tvMemberSince.text = it.createdAt.take(4) // Year
                }
            }
        }

        viewModel.updateProfileState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Success -> {
                    requireContext().toast(getString(R.string.success_profile_updated))
                    binding.tvUserName.text = sessionManager.getUserName()
                    binding.tvUserEmail.text = sessionManager.getUserEmail()
                }
                is Resource.Error -> {
                    binding.root.showSnackbarError(resource.message)
                }
                else -> {}
            }
        }

        viewModel.changePasswordState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Success -> {
                    requireContext().toast(getString(R.string.success_password_changed))
                }
                is Resource.Error -> {
                    binding.root.showSnackbarError(resource.message)
                }
                else -> {}
            }
        }

        viewModel.logoutState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Success -> navigateToAuth()
                is Resource.Error -> navigateToAuth() // Logout anyway
                else -> {}
            }
        }
    }

    private fun showEditProfileDialog() {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val dialogBinding = DialogEditProfileBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        // Pre-fill current values
        dialogBinding.etFullName.setText(sessionManager.getUserName())
        dialogBinding.etEmail.setText(sessionManager.getUserEmail())

        dialogBinding.btnCancel.setOnClickListener { dialog.dismiss() }
        dialogBinding.btnSave.setOnClickListener {
            val fullName = dialogBinding.etFullName.text.toString().trim()
            val email = dialogBinding.etEmail.text.toString().trim()

            if (fullName.isEmpty()) {
                dialogBinding.tilFullName.error = "Name is required"
                return@setOnClickListener
            }
            if (email.isEmpty() || !email.isValidEmail()) {
                dialogBinding.tilEmail.error = "Valid email is required"
                return@setOnClickListener
            }

            viewModel.updateProfile(fullName, email)
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun showChangePasswordDialog() {
        val dialog = Dialog(requireContext())
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val dialogBinding = DialogChangePasswordBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogBinding.btnCancel.setOnClickListener { dialog.dismiss() }
        dialogBinding.btnChange.setOnClickListener {
            val currentPwd = dialogBinding.etCurrentPassword.text.toString()
            val newPwd = dialogBinding.etNewPassword.text.toString()
            val confirmPwd = dialogBinding.etConfirmPassword.text.toString()

            if (currentPwd.isEmpty()) {
                dialogBinding.tilCurrentPassword.error = "Current password is required"
                return@setOnClickListener
            }
            if (newPwd.length < 8) {
                dialogBinding.tilNewPassword.error = "Password must be at least 8 characters"
                return@setOnClickListener
            }
            if (newPwd != confirmPwd) {
                dialogBinding.tilConfirmPassword.error = "Passwords do not match"
                return@setOnClickListener
            }

            viewModel.changePassword(currentPwd, newPwd)
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun showLogoutConfirmation() {
        AlertDialog.Builder(requireContext())
            .setTitle("Logout")
            .setMessage(getString(R.string.logout_confirm))
            .setPositiveButton("Logout") { _, _ ->
                viewModel.logout()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun navigateToAuth() {
        val intent = Intent(requireContext(), AuthActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
