package com.example.bracubus.model.repository

import com.example.bracubus.model.entity.Announcement
import com.example.bracubus.model.repository.Result // <- use your ONE shared Result
import com.google.firebase.Firebase
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await

class AnnouncementRepository {
    private val db = Firebase.firestore

    fun listenActive(onChange: (List<Announcement>) -> Unit): ListenerRegistration =
        db.collection("announcements")
            .whereEqualTo("active", true)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { qs, _ ->
                val list = qs?.documents
                    ?.map { it.toObject(Announcement::class.java)!!.copy(id = it.id) }
                    ?: emptyList()
                onChange(list)
            }

    suspend fun post(title: String, body: String, uid: String): Result<Unit> = try {
        val data = hashMapOf<String, Any>(
            "title" to title,
            "body" to body,
            "createdBy" to uid,
            "active" to true,
            "createdAt" to FieldValue.serverTimestamp()
        )
        db.collection("announcements").add(data).await()
        Result.Success(Unit)
    } catch (t: Throwable) {
        Result.Error(t.message ?: "Failed to post announcement", t)
    }
}
