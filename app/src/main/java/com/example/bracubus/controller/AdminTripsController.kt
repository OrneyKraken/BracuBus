package com.example.bracubus.controller

import com.example.bracubus.model.entity.Route
import com.example.bracubus.model.entity.Trip
import com.example.bracubus.model.repository.AdminRepository
import com.example.bracubus.model.repository.RouteRepository
import com.example.bracubus.model.repository.TripRepository
import com.example.bracubus.model.util.Result
import java.time.LocalDate

interface AdminTripsView {
    fun showRoutes(routes: List<Route>)
    fun showTrips(trips: List<Trip>)
    fun showOpMessage(msg: String)
    fun showOpError(msg: String)
}

class AdminTripsController(
    private val routesRepo: RouteRepository,
    private val tripsRepo: TripRepository,
    private val adminRepo: AdminRepository,
    private val view: AdminTripsView
) {
    suspend fun loadRoutes() {
        val r: Result<List<Route>> = routesRepo.listActive()
        when (r) {
            is Result.Success -> view.showRoutes(r.data)
            is Result.Error   -> view.showOpError(r.message)
        }
    }

    suspend fun loadTrips(routeId: String, date: LocalDate) {
        val r: Result<List<Trip>> = tripsRepo.query(routeId, date)
        when (r) {
            is Result.Success -> view.showTrips(r.data)
            is Result.Error   -> view.showOpError(r.message)
        }
    }

    suspend fun createTrip(t: Trip) {
        val r: Result<AdminRepository.TripCreateResult> = adminRepo.createTrip(t)
        when (r) {
            is Result.Success -> view.showOpMessage("Trip created: ${r.data.label}")
            is Result.Error   -> view.showOpError(r.message)
        }
    }
}
