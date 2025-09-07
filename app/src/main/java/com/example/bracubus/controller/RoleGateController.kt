package com.example.bracubus.controller



import com.example.bracubus.model.repository.AuthRepository
import com.example.bracubus.model.repository.Result
import com.example.bracubus.model.repository.UserRepository

interface RoleGateView {
    fun openAdmin()
    fun openStudent()
    fun showError(message: String)
}

class RoleGateController(
    private val auth: AuthRepository,
    private val users: UserRepository,
    private val view: RoleGateView
) {
    suspend fun go() {
        val uid = auth.currentUid() ?: return view.showError("Not signed in")
        when (val r = users.get(uid)) {
            is Result.Success -> if (r.data.role == "admin") view.openAdmin() else view.openStudent()
            is Result.Error   -> view.showError(r.message)
        }
    }
}
