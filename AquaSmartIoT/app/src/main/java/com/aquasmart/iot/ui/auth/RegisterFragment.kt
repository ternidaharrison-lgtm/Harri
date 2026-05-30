package com.aquasmart.iot.ui.auth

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
import com.aquasmart.iot.databinding.FragmentRegisterBinding
import com.aquasmart.iot.utils.*
import com.aquasmart.iot.viewmodel.AuthViewModel
import com.aquasmart.iot.viewmodel.AuthViewModelFactory

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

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
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
        observeViewModel()
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        binding.tvLogin.setOnClickListener {
            findNavController().navigate(R.id.action_register_to_login)
        }

        binding.btnRegister.setOnClickListener {
            hideKeyboard()
            performRegister()
        }

        binding.etConfirmPassword.setOnEditorActionListener { _, _, _ ->
            performRegister()
            true
        }
    }

    private fun performRegister() {
        val fullName = binding.etFullName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val confirmPassword = binding.etConfirmPassword.text.toString().trim()

        if (!validateInputs(fullName, email, password, confirmPassword)) return

        viewModel.register(fullName, email, password)
    }

    private fun validateInputs(
        fullName: String, email: String,
        password: String, confirmPassword: String
    ): Boolean {
        var isValid = true

        if (fullName.isEmpty()) {
            binding.tilFullName.error = getString(R.string.error_empty_field)
            isValid = false
        } else {
            binding.tilFullName.error = null
        }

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
        } else if (!password.isValidPassword()) {
            binding.tilPassword.error = getString(R.string.error_password_short)
            isValid = false
        } else {
            binding.tilPassword.error = null
        }

        if (confirmPassword.isEmpty()) {
            binding.tilConfirmPassword.error = getString(R.string.error_empty_field)
            isValid = false
        } else if (password != confirmPassword) {
            binding.tilConfirmPassword.error = getString(R.string.error_password_mismatch)
            isValid = false
        } else {
            binding.tilConfirmPassword.error = null
        }

        return isValid
    }

    private fun observeViewModel() {
        viewModel.registerState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> {
                    binding.progressBar.show()
                    binding.btnRegister.isEnabled = false
                }
                is Resource.Success -> {
                    binding.progressBar.hide()
                    binding.btnRegister.isEnabled = true
                    requireContext().toast(getString(R.string.success_register))
                    findNavController().navigate(R.id.action_register_to_login)
                }
                is Resource.Error -> {
                    binding.progressBar.hide()
                    binding.btnRegister.isEnabled = true
                    binding.root.showSnackbarError(resource.message)
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
