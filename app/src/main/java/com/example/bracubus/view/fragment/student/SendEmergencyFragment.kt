package com.example.bracubus.view.fragment.student

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.bracubus.R
import com.example.bracubus.databinding.FragmentSendEmergencyBinding
import com.example.bracubus.model.repository.EmergencyRepository
import com.example.bracubus.model.util.Result
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class SendEmergencyFragment : Fragment() {
    private var _binding: FragmentSendEmergencyBinding? = null
    private val binding get() = _binding!!

    private val repo = EmergencyRepository()
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSendEmergencyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnSend.setOnClickListener { sendEmergency() }
    }

    private fun sendEmergency() {
        val user = auth.currentUser
        val uid = user?.uid
        if (uid == null) {
            Toast.makeText(requireContext(), getString(R.string.must_sign_in), Toast.LENGTH_LONG).show()
            return
        }

        val message = binding.etMessage.text?.toString().orEmpty().trim()
        val routeId = binding.etRouteId.text?.toString()?.trim()?.ifBlank { null }
        val stopId = binding.etStopId.text?.toString()?.trim()?.ifBlank { null }
        val userName = user.displayName ?: user.email ?: "Student"

        if (message.isBlank()) {
            Toast.makeText(requireContext(), getString(R.string.emergency_please_describe), Toast.LENGTH_LONG).show()
            return
        }

        binding.progress.visibility = View.VISIBLE
        binding.btnSend.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {
            when (val r = repo.send(uid, userName, message, routeId, stopId)) {
                is Result.Success -> {
                    Toast.makeText(requireContext(), getString(R.string.emergency_sent), Toast.LENGTH_SHORT).show()
                    binding.etMessage.setText("")
                    binding.etRouteId.setText("")
                    binding.etStopId.setText("")
                }
                is Result.Error -> {
                    Toast.makeText(requireContext(), r.message, Toast.LENGTH_LONG).show()
                }
            }
            binding.progress.visibility = View.GONE
            binding.btnSend.isEnabled = true
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
