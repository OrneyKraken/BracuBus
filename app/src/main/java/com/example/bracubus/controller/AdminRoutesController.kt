package com.example.bracubus.controller

import com.example.bracubus.model.entity.Route
import com.example.bracubus.model.repository.AdminRepository
import com.example.bracubus.model.repository.RouteRepository
import com.example.bracubus.model.util.Result

interface AdminRoutesView {
    fun showRoutes(routes: List<Route>)
    fun showRoutesError(msg: String)
    fun showOpMessage(msg: String)
    fun showOpError(msg: String)
}

class AdminRoutesController(
    private val routesRepo: RouteRepository,
    private val adminRepo: AdminRepository,
    private val view: AdminRoutesView
) {
    suspend fun loadRoutes() {
        val r: Result<List<Route>> = routesRepo.listActive()
        when (r) {
            is Result.Success -> view.showRoutes(r.data)
            is Result.Error   -> view.showRoutesError(r.message)
        }
    }

    suspend fun createRoute(code: String, name: String) {
        val route = Route(id = "", code = code, name = name, description = "", active = true)
        val r: Result<String> = adminRepo.createRoute(route)
        when (r) {
            is Result.Success -> view.showOpMessage("Created route: $name")
            is Result.Error   -> view.showOpError(r.message)
        }
        loadRoutes()
    }

    suspend fun deleteRoute(id: String) {
        val r: Result<Unit> = adminRepo.deleteRoute(id)
        when (r) {
            is Result.Success -> view.showOpMessage("Route deleted")
            is Result.Error   -> view.showOpError(r.message)
        }
        loadRoutes()
    }
}
