package com.example.bracubus.model.repository

import com.example.bracubus.model.entity.User
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await

sealed class Result<out T> {
    data class Success<T>(val data: T): Result<T>()
    data class Error(val message: String, val cause: Throwable? = null): Result<Nothing>()
}

class AuthRepository {
    private val auth = Firebase.auth
    private val db = Firebase.firestore

    suspend fun register(name: String, email: String, password: String): Result<Unit> = try {
        auth.createUserWithEmailAndPassword(email, password).await()
        val uid = requireNotNull(auth.currentUser?.uid)
        val user = User(uid = uid, name = name, email = email, role = "student")
        db.collection("users").document(uid).set(user).await()
        Result.Success(Unit)
    } catch (t: Throwable) {
        Result.Error(t.message ?: "Register failed", t)
    }

    suspend fun login(email: String, password: String): Result<Unit> = try {
        auth.signInWithEmailAndPassword(email, password).await()
        Result.Success(Unit)
    } catch (t: Throwable) {
        Result.Error(t.message ?: "Login failed", t)
    }

    fun currentUid(): String? = auth.currentUser?.uid
}