package com.example.bracubus.controller

import com.example.bracubus.model.entity.Route
import com.example.bracubus.model.entity.Trip
import com.example.bracubus.model.repository.RouteRepository
import com.example.bracubus.model.repository.TripRepository
import com.example.bracubus.model.util.Result
import java.time.LocalDate

interface BrowseRoutesView {
    fun showLoading(show: Boolean)
    fun renderRoutes(routes: List<Route>)
    fun showError(message: String)
}

interface TripTimetableView {
    fun showTripLoading(show: Boolean)
    fun renderTrips(trips: List<Trip>)
    fun showTripError(message: String)
}

class StudentDashboardController(
    private val routeRepo: RouteRepository,
    private val tripRepo: TripRepository,
    private val routesView: BrowseRoutesView? = null,
    private val tripsView: TripTimetableView? = null
) {
    suspend fun loadRoutes() {
        routesView?.showLoading(true)
        val r: Result<List<Route>> = routeRepo.listActive()
        when (r) {
            is Result.Success -> routesView?.renderRoutes(r.data)
            is Result.Error   -> routesView?.showError(r.message)
        }
        routesView?.showLoading(false)
    }

    suspend fun loadTrips(routeId: String, date: LocalDate) {
        tripsView?.showTripLoading(true)
        val r: Result<List<Trip>> = tripRepo.query(routeId, date)
        when (r) {
            is Result.Success -> tripsView?.renderTrips(r.data)
            is Result.Error   -> tripsView?.showTripError(r.message)
        }
        tripsView?.showTripLoading(false)
    }
}
