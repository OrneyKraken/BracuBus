package com.example.bracubus.view.fragment.admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bracubus.databinding.FragmentAdminMyTripsBinding
import com.example.bracubus.model.entity.Trip
import com.example.bracubus.model.repository.AdminRepository
import com.example.bracubus.model.repository.AuthRepository
import com.example.bracubus.view.adapter.AdminTripAdapter
import com.google.firebase.firestore.ListenerRegistration

class AdminMyTripsFragment : Fragment() {

    private var _binding: FragmentAdminMyTripsBinding? = null
    private val binding get() = _binding!!

    private val adminRepo = AdminRepository()
    private val authRepo = AuthRepository()

    private var reg: ListenerRegistration? = null
    private lateinit var adapter: AdminTripAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAdminMyTripsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        adapter = AdminTripAdapter()
        binding.rvTrips.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTrips.adapter = adapter
    }

    override fun onStart() {
        super.onStart()
        val uid = authRepo.currentUid()
        if (uid == null) {
            Toast.makeText(requireContext(), "Not signed in", Toast.LENGTH_LONG).show()
            return
        }
        binding.progress.visibility = View.VISIBLE
        reg = adminRepo.listenMyTrips(uid) { list: List<Trip> ->
            binding.progress.visibility = View.GONE
            binding.empty.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            adapter.submitList(list)
        }
    }

    override fun onStop() {
        super.onStop()
        reg?.remove(); reg = null
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
