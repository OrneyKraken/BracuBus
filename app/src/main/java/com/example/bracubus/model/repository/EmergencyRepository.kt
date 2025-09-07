package com.example.bracubus.model.repository

import android.util.Log
import com.example.bracubus.model.entity.Emergency
import com.example.bracubus.model.util.Result
import com.google.firebase.Firebase
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await

private const val TAG = "EmergencyRepository"

class EmergencyRepository {
    private val db = Firebase.firestore

    /** Student sends an emergency */
    suspend fun send(
        userId: String,
        userName: String,
        message: String,
        routeId: String?,
        stopId: String?
    ): Result<Unit> {
        return try {
            Log.d(TAG, "send: start uid=$userId routeId=$routeId stopId=$stopId msg='$message'")
            val doc = mapOf(
                "userId" to userId,
                "userName" to userName,
                "message" to message,
                "routeId" to routeId,
                "stopId" to stopId,
                "resolved" to false,
                "resolvedBy" to null,
                "resolvedAt" to null,
                "createdAt" to FieldValue.serverTimestamp()
            )
            db.collection("emergencies").add(doc).await()
            Log.d(TAG, "send: success")
            Result.Success(Unit)
        } catch (t: Throwable) {
            Log.e(TAG, "send: FAILED ${t.message}", t)
            Result.Error(t.message ?: "Failed to send emergency", t)
        }
    }

    /** Admin inbox: real-time list of unresolved emergencies (newest first) */
    fun listenActive(onChange: (List<Emergency>) -> Unit): ListenerRegistration {
        Log.d(TAG, "listenActive: start")
        return db.collection("emergencies")
            .whereEqualTo("resolved", false)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { qs, e ->
                if (e != null) {
                    Log.e(TAG, "listenActive: FAILED ${e.message}", e)
                    onChange(emptyList())
                    return@addSnapshotListener
                }
                val list = qs?.documents?.map {
                    it.toObject(Emergency::class.java)!!.copy(id = it.id)
                } ?: emptyList()
                Log.d(TAG, "listenActive: got ${list.size} items")
                onChange(list)
            }
    }

    /** Admin resolves an emergency */
    suspend fun resolve(id: String, adminUid: String): Result<Unit> {
        return try {
            Log.d(TAG, "resolve: start id=$id by=$adminUid")
            db.collection("emergencies").document(id).update(
                mapOf(
                    "resolved" to true,
                    "resolvedBy" to adminUid,
                    "resolvedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Log.d(TAG, "resolve: success")
            Result.Success(Unit)
        } catch (t: Throwable) {
            Log.e(TAG, "resolve: FAILED ${t.message}", t)
            Result.Error(t.message ?: "Failed to resolve emergency", t)
        }
    }
}
