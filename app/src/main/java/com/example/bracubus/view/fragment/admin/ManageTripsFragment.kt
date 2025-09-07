package com.example.bracubus.view.fragment.admin

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.*
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bracubus.databinding.FragmentManageTripsBinding
import com.example.bracubus.model.entity.Route
import com.example.bracubus.model.entity.Trip
import com.example.bracubus.model.repository.AdminRepository
import com.example.bracubus.model.repository.RouteRepository
import com.example.bracubus.model.repository.TripRepository
import com.example.bracubus.view.adapter.AdminTripAdapter
import com.example.bracubus.controller.AdminTripsController
import com.example.bracubus.controller.AdminTripsView
import kotlinx.coroutines.launch
import java.time.LocalDate
import com.google.firebase.Timestamp
import java.util.Calendar

class ManageTripsFragment : Fragment(), AdminTripsView {
    private var _binding: FragmentManageTripsBinding? = null
    private val binding get() = _binding!!
    private val adapter = AdminTripAdapter()
    private val controller by lazy {
        AdminTripsController(RouteRepository(), TripRepository(), AdminRepository(), this)
    }

    private var routes: List<Route> = emptyList()
    private var selectedRouteId: String? = null
    private var selectedDate: LocalDate = LocalDate.now()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentManageTripsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.rvTrips.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTrips.adapter = adapter

        binding.btnPickDate.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(requireContext(),
                { _, y, m, d ->
                    selectedDate = LocalDate.of(y, m + 1, d)
                    binding.tvDate.text = selectedDate.toString()
                    viewLifecycleOwner.lifecycleScope.launch {
                        selectedRouteId?.let { controller.loadTrips(it, selectedDate) }
                    }
                },
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        binding.btnCreateTrip.setOnClickListener {
            val routeId = selectedRouteId
            val busId = binding.etBusId.text.toString().trim()
            val depTime = binding.etDepTime.text.toString().trim() // "HH:mm"
            val arrTime = binding.etArrTime.text.toString().trim()
            val capacity = binding.etCapacity.text.toString().trim().toIntOrNull() ?: 0
            if (routeId.isNullOrEmpty() || busId.isEmpty() || depTime.isEmpty() || capacity <= 0) {
                Toast.makeText(requireContext(), "Fill route, bus, dep time, capacity", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            val serviceMidnight = Timestamp(selectedDate.atStartOfDay(java.time.ZoneId.systemDefault()).toEpochSecond(), 0)
            val trip = Trip(
                routeId = routeId,
                busId = busId,
                serviceDate = serviceMidnight,
                departureTime = depTime,
                arrivalTime = arrTime,
                capacity = capacity,
                bookedCount = 0,
                status = "SCHEDULED"
            )
            viewLifecycleOwner.lifecycleScope.launch {
                controller.createTrip(trip)
                controller.loadTrips(routeId, selectedDate)
            }
        }

        binding.spinnerRoutes.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                selectedRouteId = routes.getOrNull(position)?.id
                viewLifecycleOwner.lifecycleScope.launch {
                    selectedRouteId?.let { controller.loadTrips(it, selectedDate) }
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    override fun onStart() {
        super.onStart()
        binding.tvDate.text = selectedDate.toString()
        viewLifecycleOwner.lifecycleScope.launch { controller.loadRoutes() }
    }

    // AdminTripsView
    override fun showRoutes(routes: List<Route>) {
        this.routes = routes
        val titles = routes.map { "${it.code} — ${it.name}" }
        binding.spinnerRoutes.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, titles)
        if (routes.isEmpty()) {
            Toast.makeText(requireContext(), "No routes yet. Create one in Routes tab.", Toast.LENGTH_LONG).show()
        }
    }

    override fun showTrips(trips: List<Trip>) { adapter.submitList(trips) }
    override fun showOpMessage(msg: String) { Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show() }
    override fun showOpError(msg: String) { Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show() }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
