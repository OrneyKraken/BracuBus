package com.example.bracubus.model.repository

import com.example.bracubus.model.entity.Trip
import com.example.bracubus.model.util.Result
import com.example.bracubus.model.util.tryResult
import com.example.bracubus.model.util.endOfDayTimestamp
import com.example.bracubus.model.util.startOfDayTimestamp
import com.google.firebase.Firebase
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await
import java.time.LocalDate

class TripRepository {
    private val db = Firebase.firestore

    suspend fun query(routeId: String, date: LocalDate): Result<List<Trip>> = tryResult {
        val start = date.startOfDayTimestamp()
        val end = date.endOfDayTimestamp()
        val snap = db.collection("trips")
            .whereEqualTo("routeId", routeId)
            .whereGreaterThanOrEqualTo("serviceDate", start)
            .whereLessThan("serviceDate", end)
            .orderBy("serviceDate", Query.Direction.DESCENDING)
            .get()
            .await()
        snap.documents.map { it.toObject(Trip::class.java)!!.copy(id = it.id) }
    }
}
