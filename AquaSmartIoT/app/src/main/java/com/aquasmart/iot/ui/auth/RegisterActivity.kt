package com.aquasmart.iot.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.aquasmart.iot.data.api.NetworkResult
import com.aquasmart.iot.databinding.ActivityRegisterBinding
import com.aquasmart.iot.ui.dashboard.DashboardActivity
import com.aquasmart.iot.utils.gone
import com.aquasmart.iot.utils.isValidEmail
import com.aquasmart.iot.utils.isValidPassword
import com.aquasmart.iot.utils.visible
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
        observeAuthState()
    }

    private fun setupClickListeners() {
        binding.btnRegister.setOnClickListener { attemptRegister() }

        binding.tvLogin.setOnClickListener {
            finish() // Go back to login
        }
    }

    private fun attemptRegister() {
        val fullName = binding.etFullName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val confirmPassword = binding.etConfirmPassword.text.toString()

        // Clear errors
        binding.tilFullName.error = null
        binding.tilEmail.error = null
        binding.tilPassword.error = null
        binding.tilConfirmPassword.error = null
        binding.tvError.gone()

        var isValid = true

        if (fullName.isEmpty()) {
            binding.tilFullName.error = "Full name is required"
            isValid = false
        }

        if (email.isEmpty()) {
            binding.tilEmail.error = "Email is required"
            isValid = false
        } else if (!email.isValidEmail()) {
            binding.tilEmail.error = "Please enter a valid email address"
            isValid = false
        }

        if (password.isEmpty()) {
            binding.tilPassword.error = "Password is required"
            isValid = false
        } else if (!password.isValidPassword()) {
            binding.tilPassword.error = "Password must be at least 8 characters"
            isValid = false
        }

        if (confirmPassword != password) {
            binding.tilConfirmPassword.error = "Passwords do not match"
            isValid = false
        }

        if (isValid) {
            authViewModel.register(fullName, email, password)
        }
    }

    private fun observeAuthState() {
        lifecycleScope.launch {
            authViewModel.authState.collect { state ->
                when (state) {
                    is NetworkResult.Loading -> {
                        binding.progressBar.visible()
                        binding.btnRegister.isEnabled = false
                        binding.tvError.gone()
                    }
                    is NetworkResult.Success -> {
                        binding.progressBar.gone()
                        binding.btnRegister.isEnabled = true
                        navigateToDashboard()
                    }
                    is NetworkResult.Error -> {
                        binding.progressBar.gone()
                        binding.btnRegister.isEnabled = true
                        binding.tvError.text = state.message
                        binding.tvError.visible()
                    }
                    null -> {
                        binding.progressBar.gone()
                        binding.btnRegister.isEnabled = true
                    }
                }
            }
        }
    }

    private fun navigateToDashboard() {
        startActivity(Intent(this, DashboardActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }
}
