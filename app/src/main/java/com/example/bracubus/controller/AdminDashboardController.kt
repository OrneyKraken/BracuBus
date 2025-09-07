package com.example.bracubus.controller

import com.example.bracubus.model.entity.Route
import com.example.bracubus.model.entity.Trip
import com.example.bracubus.model.repository.AdminRepository
import com.example.bracubus.model.util.Result
import com.google.firebase.firestore.ListenerRegistration

/** View contract for high-level admin toasts/messages */
interface AdminView {
    fun showAdminMessage(msg: String)
    fun showAdminError(msg: String)
}

/** Only admin-wide orchestration (create route/trip + stream “my trips”) lives here. */
class AdminDashboardController(
    private val repo: AdminRepository,
    private val view: AdminView
) {
    suspend fun createRoute(route: Route) {
        val r: Result<String> = repo.createRoute(route)
        when (r) {
            is Result.Success -> view.showAdminMessage("Route created: ${route.name.ifBlank { r.data }}")
            is Result.Error   -> view.showAdminError(r.message)
        }
    }

    suspend fun createTrip(trip: Trip) {
        val r: Result<AdminRepository.TripCreateResult> = repo.createTrip(trip)
        when (r) {
            is Result.Success -> view.showAdminMessage("Trip created: ${r.data.label}")
            is Result.Error   -> view.showAdminError(r.message)
        }
    }

    /** Realtime: trips this admin created (for an admin “My Trips” screen). */
    fun listenMyTrips(adminUid: String, onChange: (List<Trip>) -> Unit): ListenerRegistration =
        repo.listenMyTrips(adminUid, onChange)
}
