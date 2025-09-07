package com.example.bracubus.view.fragment.student

import android.os.Bundle
import android.view.*
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bracubus.controller.BookingController
import com.example.bracubus.controller.BookingView
import com.example.bracubus.controller.StudentDashboardController
import com.example.bracubus.controller.TripTimetableView
import com.example.bracubus.databinding.FragmentTripTimetableBinding
import com.example.bracubus.model.entity.Trip
import com.example.bracubus.model.repository.*
import com.example.bracubus.view.adapter.TripAdapter
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class TripTimetableFragment : Fragment(), TripTimetableView, BookingView {
    private var _binding: FragmentTripTimetableBinding? = null
    private val binding get() = _binding!!

    // Controllers / repos
    private val tripsController =
        StudentDashboardController(RouteRepository(), TripRepository(), tripsView = this)
    private val bookingController =
        BookingController(AuthRepository(), BookingRepository(), this)

    private val adapter = TripAdapter(onBook = { trip ->
        viewLifecycleOwner.lifecycleScope.launch { bookingController.book(trip.id) }
    })

    // Allowed dates: today + next 3 days
    private lateinit var allowedDates: List<LocalDate>
    private var selectedDate: LocalDate? = null
    private var routeId: String? = null

    private val dayFmt = DateTimeFormatter.ofPattern("EEE d") // e.g. Fri 5

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTripTimetableBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.rvTrips.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTrips.adapter = adapter

        routeId = arguments?.getString("routeId")
        if (routeId.isNullOrBlank()) {
            showEmpty("Pick a route from the Browse tab to view trips.")
            return
        }

        // Build allowed date window (today..today+3)
        val today = LocalDate.now()
        allowedDates = (0..3).map { today.plusDays(it.toLong()) }
        setupDateTabs()

        // Initial load = today
        selectDate(0)
    }

    private fun setupDateTabs() {
        binding.tabsDates.removeAllTabs()
        allowedDates.forEachIndexed { idx, date ->
            val label = if (idx == 0) "Today" else date.format(dayFmt)
            binding.tabsDates.addTab(binding.tabsDates.newTab().setText(label), idx == 0)
        }
        binding.tabsDates.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                selectDate(tab.position)
            }
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {
                // Optional: refresh on reselect
                selectDate(tab.position)
            }
        })
    }

    private fun selectDate(index: Int) {
        if (index !in allowedDates.indices) return
        selectedDate = allowedDates[index]
        binding.tvSelectedDate.text = selectedDate?.let {
            if (index == 0) "Today" else it.format(dayFmt)
        } ?: ""

        // Load trips for that day
        val rid = routeId ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            tripsController.loadTrips(rid, selectedDate!!)
        }
    }

    // ---- Helpers (UI states)
    private fun showEmpty(msg: String) {
        binding.progress.visibility = View.GONE
        binding.rvTrips.visibility = View.GONE
        binding.tvEmpty.visibility = View.VISIBLE
        binding.tvEmpty.text = msg
    }

    // ---- TripTimetableView
    override fun showTripLoading(show: Boolean) {
        binding.progress.visibility = if (show) View.VISIBLE else View.GONE
        if (show) {
            binding.tvEmpty.visibility = View.GONE
            binding.rvTrips.visibility = View.GONE
        }
    }

    override fun renderTrips(trips: List<Trip>) {
        binding.progress.visibility = View.GONE
        if (trips.isEmpty()) {
            showEmpty("No trips scheduled for ${binding.tvSelectedDate.text}.")
        } else {
            binding.tvEmpty.visibility = View.GONE
            binding.rvTrips.visibility = View.VISIBLE
            adapter.submitList(trips)
        }
    }

    override fun showTripError(message: String) {
        binding.progress.visibility = View.GONE
        showEmpty(message)
    }

    // ---- BookingView
    override fun showBookingLoading(show: Boolean) {
        binding.progress.visibility = if (show) View.VISIBLE else View.GONE
    }

    override fun showBookingSuccess(bookingId: String) {
        Toast.makeText(requireContext(), "Booked: $bookingId", Toast.LENGTH_LONG).show()
    }

    override fun showBookingError(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
