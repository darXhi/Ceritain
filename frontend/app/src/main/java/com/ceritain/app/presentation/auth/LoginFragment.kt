package com.ceritain.app.presentation.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.ceritain.app.R
import com.ceritain.app.core.network.NetworkResult
import com.ceritain.app.core.preferences.UserPreferences
import com.ceritain.app.data.repository.DummyAuthRepositoryImpl
import com.ceritain.app.databinding.FragmentLoginBinding

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: AuthViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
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
        binding.btnLogin.setOnClickListener {
            val username = binding.etUsername.text.toString()
            val password = binding.etPassword.text.toString()
            viewModel.login(username, password)
        }

        binding.tvRegisterLink.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
        }

        binding.tvForgotPassword.setOnClickListener {
            showForgotPasswordDialog()
        }
    }

    private fun observeViewModel() {
        viewModel.loginState.observe(viewLifecycleOwner) { result ->
            when (result) {
                is NetworkResult.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnLogin.text = ""
                    binding.btnLogin.isEnabled = false
                    binding.tvErrorMessage.visibility = View.GONE
                }
                is NetworkResult.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnLogin.text = "Masuk"
                    binding.btnLogin.isEnabled = true
                    Toast.makeText(context, "Login Berhasil! Selamat datang ${result.data.fullName}", Toast.LENGTH_SHORT).show()
                }
                is NetworkResult.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnLogin.text = "Masuk"
                    binding.btnLogin.isEnabled = true
                    binding.tvErrorMessage.text = result.message
                    binding.tvErrorMessage.visibility = View.VISIBLE
                }
                null -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnLogin.text = "Masuk"
                    binding.btnLogin.isEnabled = true
                    binding.tvErrorMessage.visibility = View.GONE
                }
            }
        }

        viewModel.navigationToHome.observe(viewLifecycleOwner) { _: Unit? ->
            findNavController().navigate(R.id.action_loginFragment_to_homeFragment)
        }
    }

    private fun showForgotPasswordDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Lupa Password")
            .setMessage("Fitur pendaftaran ulang/reset password akan segera hadir. Untuk pengujian dummy, gunakan username: haidar atau user dengan password bebas (minimal 8 karakter).")
            .setPositiveButton("Mengerti") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
