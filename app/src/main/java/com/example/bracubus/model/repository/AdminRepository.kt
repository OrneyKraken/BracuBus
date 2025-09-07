package com.example.bracubus.model.repository

import android.annotation.SuppressLint
import android.util.Log
import com.example.bracubus.model.entity.Route
import com.example.bracubus.model.entity.Trip
import com.example.bracubus.model.util.Result
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat

private const val TAG = "AdminRepository"

class AdminRepository {
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    data class TripCreateResult(
        val id: String,
        val label: String // e.g., "Jiagata • 2025-09-06 08:30 (Bus ABC-123)"
    )

    // ----------------------
    // Routes (admin only)
    // ----------------------

    suspend fun createRoute(route: Route): Result<String> {
        return try {
            val uid = auth.currentUser?.uid ?: return Result.Error("Not signed in")
            ensureAdmin(uid)

            val id = db.collection("routes").document().id
            val data = hashMapOf(
                "id" to id,
                "code" to route.code,
                "name" to route.name,
                "description" to route.description,
                "active" to route.active,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            Log.d(TAG, "[ROUTE_CREATE] start uid=$uid code=${route.code} name=${route.name}")
            db.collection("routes").document(id).set(data).await()
            Log.d(TAG, "[ROUTE_CREATE] success routeId=$id")
            Result.Success(id)
        } catch (t: Throwable) {
            val uid = auth.currentUser?.uid ?: "(no-auth)"
            val why = explainFirestoreError(t, op = "ROUTE_CREATE", ctx = "uid=$uid")
            Log.e(TAG, "[ROUTE_CREATE] FAILED — $why", t)
            Result.Error(why, t)
        }
    }

    suspend fun deleteRoute(id: String): Result<Unit> {
        return try {
            val uid = auth.currentUser?.uid ?: return Result.Error("Not signed in")
            ensureAdmin(uid)
            Log.d(TAG, "[ROUTE_DELETE] start uid=$uid routeId=$id")
            db.collection("routes").document(id).delete().await()
            Log.d(TAG, "[ROUTE_DELETE] success routeId=$id")
            Result.Success(Unit)
        } catch (t: Throwable) {
            val uid = auth.currentUser?.uid ?: "(no-auth)"
            val why = explainFirestoreError(t, op = "ROUTE_DELETE", ctx = "uid=$uid routeId=$id")
            Log.e(TAG, "[ROUTE_DELETE] FAILED — $why", t)
            Result.Error(why, t)
        }
    }

    // ----------------------
    // Trips (admin only)
    // ----------------------

    /**
     * Create a trip with a uniqueness lock:
     * - Key format: "<routeId>_<yyyyMMdd>_<HH:mm>" at /trip_keys/{key}
     * - Transaction fails if key already exists.
     */
    suspend fun createTrip(trip: Trip): Result<TripCreateResult> {
        return try {
            val uid = auth.currentUser?.uid ?: return Result.Error("Not signed in")
            ensureAdmin(uid)

            // Basic validations (client side)
            require(trip.routeId.isNotBlank()) { "routeId required" }
            require(trip.busId.isNotBlank()) { "busId required" }
            require(trip.capacity > 0) { "capacity must be > 0" }
            val serviceTs = requireNotNull(trip.serviceDate) { "serviceDate (Timestamp) required" }
            val depTime = trip.departureTime.ifBlank { error("departureTime (HH:mm) required") }

            // Fetch display fields (for nice labels)
            val adminSnap = db.collection("users").document(uid).get().await()
            val adminName = (adminSnap.get("name") as? String).orEmpty()

            val routeSnap = db.collection("routes").document(trip.routeId).get().await()
            val routeName = (routeSnap.get("name") as? String).orEmpty()

            val busSnap = db.collection("buses").document(trip.busId).get().await()
            val busPlate = (busSnap.get("plate") as? String).orEmpty()

            val key = buildTripKey(trip.routeId, serviceTs, depTime)

            val newTripId = db.collection("trips").document().id
            val tripRef = db.collection("trips").document(newTripId)
            val keyRef  = db.collection("trip_keys").document(key)

            val ctxForLogs = buildString {
                append("uid=$uid ")
                append("routeId=${trip.routeId} routeName=$routeName ")
                append("busId=${trip.busId} busPlate=$busPlate ")
                append("cap=${trip.capacity} booked=0 ")
                append("serviceDate=${fmtYmd(serviceTs)} depTime=$depTime ")
                append("tripKey=$key newTripId=$newTripId")
            }
            Log.d(TAG, "[TRIP_CREATE] start — $ctxForLogs")

            db.runTransaction { tx ->
                // Uniqueness lock
                val keySnap = tx.get(keyRef)
                require(!keySnap.exists()) {
                    "A trip already exists for this route/date/time."
                }

                // Create lock key
                tx.set(
                    keyRef, mapOf(
                        "id" to key,
                        "routeId" to trip.routeId,
                        "serviceDate" to serviceTs,
                        "departureTime" to depTime,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                // Create trip doc
                tx.set(
                    tripRef, mapOf(
                        "id" to newTripId,

                        "routeId" to trip.routeId,
                        "routeName" to routeName,

                        "busId" to trip.busId,
                        "busPlate" to busPlate,

                        "serviceDate" to serviceTs,
                        "departureStopId" to trip.departureStopId,
                        "arrivalStopId" to trip.arrivalStopId,
                        "departureTime" to depTime,
                        "arrivalTime" to trip.arrivalTime,
                        "capacity" to trip.capacity,
                        "bookedCount" to 0,
                        "status" to "SCHEDULED",

                        "tripKey" to key,
                        "createdBy" to uid,
                        "createdByName" to adminName,

                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                null
            }.await()

            Log.d(TAG, "[TRIP_CREATE] success — tripId=$newTripId")
            Result.Success(
                TripCreateResult(
                    id = newTripId,
                    label = buildToastLabel(routeName, busPlate, serviceTs, depTime)
                )
            )
        } catch (t: Throwable) {
            val uid = auth.currentUser?.uid ?: "(no-auth)"
            val why = explainFirestoreError(
                t,
                op = "TRIP_CREATE",
                ctx = "uid=$uid (check rules for /trips and /trip_keys; user must be admin)"
            )
            Log.e(TAG, "[TRIP_CREATE] FAILED — $why", t)
            Result.Error(why, t)
        }
    }

    /** Realtime list of trips created by this admin (newest first). */
    fun listenMyTrips(adminUid: String, onChange: (List<Trip>) -> Unit): ListenerRegistration {
        Log.d(TAG, "[MY_TRIPS_LISTEN] start adminUid=$adminUid")
        return db.collection("trips")
            .whereEqualTo("createdBy", adminUid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { qs, e ->
                if (e != null) {
                    Log.e(TAG, "[MY_TRIPS_LISTEN] error: ${e.message}", e)
                    onChange(emptyList())
                    return@addSnapshotListener
                }
                val list = qs?.documents
                    ?.mapNotNull { it.toObject(Trip::class.java)?.copy(id = it.id) }
                    ?: emptyList()
                Log.d(TAG, "[MY_TRIPS_LISTEN] update size=${list.size}")
                onChange(list)
            }
    }

    // ----------------------
    // Helpers
    // ----------------------

    private suspend fun ensureAdmin(uid: String) {
        val user = db.collection("users").document(uid).get().await()
        val role = (user.get("role") as? String) ?: "student"
        Log.d(TAG, "[ENSURE_ADMIN] uid=$uid role=$role")
        require(role == "admin") { "Your account is not an admin." }
    }

    @SuppressLint("SimpleDateFormat")
    private fun buildTripKey(routeId: String, serviceDate: Timestamp?, departureTime: String): String {
        val day = serviceDate?.toDate()
        val ymd = if (day != null) SimpleDateFormat("yyyyMMdd").format(day) else "unknown"
        return "${routeId}_${ymd}_${departureTime}"
    }

    @SuppressLint("SimpleDateFormat")
    private fun buildToastLabel(
        routeName: String,
        busPlate: String,
        serviceDate: Timestamp?,
        departureTime: String
    ): String {
        val day = serviceDate?.toDate()?.let { SimpleDateFormat("yyyy-MM-dd").format(it) } ?: "—"
        val time = if (departureTime.isNotBlank()) departureTime else "—"
        val bus = if (busPlate.isNotBlank()) " (Bus $busPlate)" else ""
        return "$routeName • $day $time$bus"
    }

    @SuppressLint("SimpleDateFormat")
    private fun fmtYmd(ts: Timestamp?): String {
        return ts?.toDate()?.let { SimpleDateFormat("yyyyMMdd").format(it) } ?: "null"
    }

    private fun explainFirestoreError(t: Throwable, op: String, ctx: String): String {
        if (t is FirebaseFirestoreException) {
            val code = t.code.name
            val base = "[$op] Firestore $code: ${t.message ?: "no message"}"
            val hints = when (t.code) {
                FirebaseFirestoreException.Code.PERMISSION_DENIED -> """
                Possible causes:
                • Signed-in user is not recognized as admin. Rules require users/{uid}.role == "admin".
                • /users/{uid} document missing or role != "admin".
                • Missing rules for /trip_keys (we write a uniqueness lock before creating a trip).
                  Add to Firestore rules:
                      match /trip_keys/{key} {
                        allow read: if isSignedIn() && isAdmin();
                        allow write: if isSignedIn() && isAdmin(); // create/delete only by admins
                      }
                • You didn’t deploy the latest rules to the exact Firebase project the app uses.
                • App is pointing at a different project (check packageName + google-services.json).
                """.trimIndent()
                else -> "See stacktrace; different Firestore error."
            }
            return "$base\nctx=$ctx\n$hints"
        }
        return "[$op] ${t::class.java.simpleName}: ${t.message}\nctx=$ctx"
    }
}
