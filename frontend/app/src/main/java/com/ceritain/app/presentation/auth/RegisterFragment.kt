package com.ceritain.app.presentation.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.ceritain.app.R
import com.ceritain.app.core.network.NetworkResult
import com.ceritain.app.core.preferences.UserPreferences
import com.ceritain.app.data.repository.DummyAuthRepositoryImpl
import com.ceritain.app.databinding.FragmentRegisterBinding

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: AuthViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val userPreferences = UserPreferences.getInstance(requireContext())
        val authRepository = DummyAuthRepositoryImpl(userPreferences)
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return AuthViewModel(authRepository) as T
            }
        }
        viewModel = ViewModelProvider(this, factory)[AuthViewModel::class.java]

        setupClickListeners()
        observeViewModel()
    }

    private fun setupClickListeners() {
        binding.btnRegister.setOnClickListener {
            val fullName = binding.etFullName.text.toString()
            val username = binding.etUsername.text.toString()
            val phone = binding.etPhone.text.toString()
            val password = binding.etPassword.text.toString()
            val confirmPassword = binding.etConfirmPassword.text.toString()

            viewModel.register(fullName, username, phone, password, confirmPassword)
        }

        binding.tvLoginLink.setOnClickListener {
            findNavController().navigate(R.id.action_registerFragment_to_loginFragment)
        }
    }

    private fun observeViewModel() {
        viewModel.registerState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is NetworkResult.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnRegister.text = ""
                    binding.btnRegister.isEnabled = false
                    binding.tvErrorMessage.visibility = View.GONE
                }
                is NetworkResult.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnRegister.text = "Daftar Akun"
                    binding.btnRegister.isEnabled = true
                    Toast.makeText(context, "Registrasi Berhasil! Silakan masuk dengan akun baru Anda.", Toast.LENGTH_LONG).show()
                }
                is NetworkResult.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnRegister.text = "Daftar Akun"
                    binding.btnRegister.isEnabled = true
                    binding.tvErrorMessage.text = result.message
                    binding.tvErrorMessage.visibility = View.VISIBLE
                }
                null -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnRegister.text = "Daftar Akun"
                    binding.btnRegister.isEnabled = true
                    binding.tvErrorMessage.visibility = View.GONE
                }
            }
        }

        viewModel.navigationToLogin.observe(viewLifecycleOwner) { _: Unit? ->
            findNavController().navigate(R.id.action_registerFragment_to_loginFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
