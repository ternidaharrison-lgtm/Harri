package com.aquasmart.iot.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.aquasmart.iot.R
import com.aquasmart.iot.data.local.AquaSmartDatabase
import com.aquasmart.iot.data.remote.api.RetrofitClient
import com.aquasmart.iot.data.repository.AuthRepository
import com.aquasmart.iot.databinding.FragmentLoginBinding
import com.aquasmart.iot.ui.MainActivity
import com.aquasmart.iot.utils.*
import com.aquasmart.iot.viewmodel.AuthViewModel
import com.aquasmart.iot.viewmodel.AuthViewModelFactory

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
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
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        sessionManager = SessionManager(requireContext())

        // Pre-fill email if remember me was set
        if (sessionManager.isRememberMe()) {
            binding.etEmail.setText(sessionManager.getUserEmail())
            binding.cbRememberMe.isChecked = true
        }

        setupClickListeners()
        observeViewModel()
    }

    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            hideKeyboard()
            performLogin()
        }

        binding.tvRegister.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_register)
        }

        binding.tvForgotPassword.setOnClickListener {
            requireContext().toast("Password reset link will be sent to your email")
        }

        // Allow login on keyboard done action
        binding.etPassword.setOnEditorActionListener { _, _, _ ->
            performLogin()
            true
        }
    }

    private fun performLogin() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()

        // Validate inputs
        if (!validateInputs(email, password)) return

        // Save remember me preference
        sessionManager.setRememberMe(binding.cbRememberMe.isChecked)

        viewModel.login(email, password, binding.cbRememberMe.isChecked)
    }

    private fun validateInputs(email: String, password: String): Boolean {
        var isValid = true

        if (email.isEmpty()) {
            binding.tilEmail.error = getString(R.string.error_empty_field)
            isValid = false
        } else if (!email.isValidEmail()) {
            binding.tilEmail.error = getString(R.string.error_invalid_email)
            isValid = false
        } else {
            binding.tilEmail.error = null
        }

        if (password.isEmpty()) {
            binding.tilPassword.error = getString(R.string.error_empty_field)
            isValid = false
        } else {
            binding.tilPassword.error = null
        }

        return isValid
    }

    private fun observeViewModel() {
        viewModel.loginState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBar.show()
                    binding.btnLogin.isEnabled = false
                }
                is Resource.Success -> {
                    binding.progressBar.hide()
                    binding.btnLogin.isEnabled = true
                    navigateToDashboard()
                }
                is Resource.Error -> {
                    binding.progressBar.hide()
                    binding.btnLogin.isEnabled = true
                    binding.root.showSnackbarError(resource.message)
                }
            }
        }
    }

    private fun navigateToDashboard() {
        val intent = Intent(requireContext(), MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        requireActivity().overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
