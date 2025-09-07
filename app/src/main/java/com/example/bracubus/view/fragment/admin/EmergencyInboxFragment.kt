package com.example.bracubus.view.fragment.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bracubus.databinding.FragmentEmergencyInboxBinding
import com.example.bracubus.model.entity.Emergency
import com.example.bracubus.model.repository.EmergencyRepository
import com.example.bracubus.model.util.Result
import com.example.bracubus.view.adapter.EmergencyAdapter
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.launch

class EmergencyInboxFragment : Fragment() {
    private var _binding: FragmentEmergencyInboxBinding? = null
    private val binding get() = _binding!!

    private val repo = EmergencyRepository()
    private val auth by lazy { FirebaseAuth.getInstance() }
    private var reg: ListenerRegistration? = null
    private lateinit var adapter: EmergencyAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentEmergencyInboxBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = EmergencyAdapter(onResolve = { id -> resolveEmergency(id) })
        binding.rvInbox.layoutManager = LinearLayoutManager(requireContext())
        binding.rvInbox.adapter = adapter
    }

    override fun onStart() {
        super.onStart()
        binding.progress.visibility = View.VISIBLE
        reg = repo.listenActive { list: List<Emergency> ->
            binding.progress.visibility = View.GONE
            adapter.submitList(list)
            binding.empty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onStop() {
        super.onStop()
        reg?.remove()
        reg = null
    }

    private fun resolveEmergency(id: String) {
        val adminUid = auth.currentUser?.uid ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            when (val r = repo.resolve(id, adminUid)) {
                is Result.Success -> Toast.makeText(requireContext(), getString(com.example.bracubus.R.string.resolved), Toast.LENGTH_SHORT).show()
                is Result.Error -> Toast.makeText(requireContext(), r.message, Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
