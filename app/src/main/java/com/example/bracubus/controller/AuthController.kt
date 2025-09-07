package com.example.bracubus.controller


import com.example.bracubus.model.repository.AuthRepository
import com.example.bracubus.model.repository.Result

interface AuthView {
    fun showLoading(show: Boolean)
    fun showError(message: String)
    fun onAuthSuccess()
}

class AuthController(
    private val authRepo: AuthRepository,
    private val view: AuthView
) {
    suspend fun login(email: String, pass: String) {
        view.showLoading(true)
        when (val r = authRepo.login(email, pass)) {
            is Result.Success -> view.onAuthSuccess()
            is Result.Error   -> view.showError(r.message)
        }
        view.showLoading(false)
    }

    suspend fun register(name: String, email: String, pass: String) {
        view.showLoading(true)
        when (val r = authRepo.register(name, email, pass)) {
            is Result.Success -> view.onAuthSuccess()
            is Result.Error   -> view.showError(r.message)
        }
        view.showLoading(false)
    }
}