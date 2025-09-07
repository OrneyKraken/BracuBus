package com.example.bracubus.view.fragment.auth

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.bracubus.controller.AuthController
import com.example.bracubus.controller.AuthView
import com.example.bracubus.controller.RoleGateController
import com.example.bracubus.controller.RoleGateView
import com.example.bracubus.databinding.FragmentLoginBinding
import com.example.bracubus.model.repository.AuthRepository
import com.example.bracubus.model.repository.UserRepository
import com.example.bracubus.view.activity.AdminDashboardActivity
import com.example.bracubus.view.activity.StudentDashboardActivity
import kotlinx.coroutines.launch

class LoginFragment : Fragment(), AuthView, RoleGateView {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val authRepo = AuthRepository()
    private val userRepo = UserRepository()
    private val authController = AuthController(authRepo, this)
    private val gateController = RoleGateController(authRepo, userRepo, this)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val pass = binding.etPassword.text.toString().trim()

            if (email.isEmpty() || pass.isEmpty()) {
                showError("Please enter email and password")
                return@setOnClickListener
            }

            viewLifecycleOwner.lifecycleScope.launch {
                authController.login(email, pass)
            }
        }
    }

    // ---- AuthView ----
    override fun showLoading(show: Boolean) {
        binding.progress.visibility = if (show) View.VISIBLE else View.GONE
        binding.btnLogin.isEnabled = !show
    }

    // One implementation satisfies BOTH AuthView.showError and RoleGateView.showError
    override fun showError(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }

    override fun onAuthSuccess() {
        viewLifecycleOwner.lifecycleScope.launch { gateController.go() }
    }

    // ---- RoleGateView ----
    override fun openAdmin() {
        startActivity(Intent(requireContext(), AdminDashboardActivity::class.java))
        requireActivity().finish()
    }

    override fun openStudent() {
        startActivity(Intent(requireContext(), StudentDashboardActivity::class.java))
        requireActivity().finish()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
