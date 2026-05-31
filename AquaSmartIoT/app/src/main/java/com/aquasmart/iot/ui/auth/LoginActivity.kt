package com.aquasmart.iot.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.aquasmart.iot.data.api.NetworkResult
import com.aquasmart.iot.databinding.ActivityLoginBinding
import com.aquasmart.iot.ui.dashboard.DashboardActivity
import com.aquasmart.iot.utils.gone
import com.aquasmart.iot.utils.isValidEmail
import com.aquasmart.iot.utils.isValidPassword
import com.aquasmart.iot.utils.visible
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
        observeAuthState()
    }

    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener { attemptLogin() }

        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.tvForgotPassword.setOnClickListener {
            // TODO: Implement forgot password flow
            binding.tvError.text = "Please contact support to reset your password."
            binding.tvError.visible()
        }
    }

    private fun attemptLogin() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val rememberMe = binding.cbRememberMe.isChecked

        // Clear previous errors
        binding.tilEmail.error = null
        binding.tilPassword.error = null
        binding.tvError.gone()

        var isValid = true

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

        if (isValid) {
            authViewModel.login(email, password, rememberMe)
        }
    }

    private fun observeAuthState() {
        lifecycleScope.launch {
            authViewModel.authState.collect { state ->
                when (state) {
                    is NetworkResult.Loading -> {
                        binding.progressBar.visible()
                        binding.btnLogin.isEnabled = false
                        binding.tvError.gone()
                    }
                    is NetworkResult.Success -> {
                        binding.progressBar.gone()
                        binding.btnLogin.isEnabled = true
                        navigateToDashboard()
                    }
                    is NetworkResult.Error -> {
                        binding.progressBar.gone()
                        binding.btnLogin.isEnabled = true
                        binding.tvError.text = state.message
                        binding.tvError.visible()
                    }
                    null -> {
                        binding.progressBar.gone()
                        binding.btnLogin.isEnabled = true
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
