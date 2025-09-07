package com.example.bracubus.model.repository

import com.example.bracubus.model.entity.User
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await

class UserRepository {
    private val db = Firebase.firestore
    suspend fun get(uid: String): Result<User> = try {
        val snap = db.collection("users").document(uid).get().await()
        val user = snap.toObject(User::class.java)?.copy(uid = snap.id)
            ?: User(uid = uid) // fallback
        Result.Success(user)
    } catch (t: Throwable) {
        Result.Error(t.message ?: "Load user failed", t)
    }
}