package com.example.bracubus.view.fragment.student


import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bracubus.R
import com.example.bracubus.controller.BrowseRoutesView
import com.example.bracubus.controller.StudentDashboardController
import com.example.bracubus.databinding.FragmentBrowseRoutesBinding
import com.example.bracubus.model.entity.Route
import com.example.bracubus.model.repository.RouteRepository
import com.example.bracubus.model.repository.TripRepository
import com.example.bracubus.view.adapter.RouteAdapter
import kotlinx.coroutines.launch


class BrowseRoutesFragment : Fragment(), BrowseRoutesView {
    private var _binding: FragmentBrowseRoutesBinding? = null
    private val binding get() = _binding!!


    private val controller = StudentDashboardController(RouteRepository(), TripRepository(), routesView = this)
    private val adapter = RouteAdapter { route ->
        val bundle = Bundle().apply { putString("routeId", route.id) }
        requireActivity().findNavController(R.id.nav_host_student).navigate(R.id.tripTimetableFragment, bundle)
    }


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentBrowseRoutesBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.rvRoutes.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRoutes.adapter = adapter
        viewLifecycleOwner.lifecycleScope.launch { controller.loadRoutes() }
    }


    // BrowseRoutesView
    override fun showLoading(show: Boolean) { binding.progress.visibility = if (show) View.VISIBLE else View.GONE }
    override fun renderRoutes(routes: List<Route>) { adapter.submitList(routes) }
    override fun showError(message: String) { Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show() }


    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}