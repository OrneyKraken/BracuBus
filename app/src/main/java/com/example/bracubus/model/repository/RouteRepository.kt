package com.example.bracubus.model.repository

import com.example.bracubus.model.entity.Route
import com.example.bracubus.model.util.Result
import com.example.bracubus.model.util.tryResult
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await

class RouteRepository {
    private val db = Firebase.firestore

    suspend fun listActive(): Result<List<Route>> = tryResult {
        val snap = db.collection("routes")
            .whereEqualTo("active", true)
            .get()
            .await()
        snap.documents.map { it.toObject(Route::class.java)!!.copy(id = it.id) }
    }
}
