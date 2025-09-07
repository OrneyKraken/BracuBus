package com.example.bracubus.model.repository

import android.util.Log
import com.example.bracubus.model.entity.Booking
import com.example.bracubus.model.entity.Trip
import com.example.bracubus.model.util.Result
import com.example.bracubus.model.util.tryResult
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Transaction
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "BookingRepository"
private const val FRIENDLY_CANCEL_CUTOFF =
    "You can’t cancel on the day of travel. Please contact admin if you need help."

class BookingRepository {
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()

    /**
     * Real-time list of my bookings (prefer updatedAt desc).
     * If Firestore requires an index and it doesn't exist yet, we:
     *  - notify via onError(e)
     *  - fall back to createdAt desc so the screen still shows your bookings.
     */
    fun listenMine(
        uid: String,
        onChange: (List<Booking>) -> Unit,
        onError: (Throwable) -> Unit = {}
    ): ListenerRegistration {

        var activeReg: ListenerRegistration? = null

        fun attach(orderField: String): ListenerRegistration {
            return db.collection("bookings")
                .whereEqualTo("userId", uid)
                .orderBy(orderField, Query.Direction.DESCENDING)
                .addSnapshotListener { qs, e ->
                    if (e != null) {
                        // If missing index for updatedAt, fall back to createdAt once
                        if (
                            orderField == "updatedAt" &&
                            e is FirebaseFirestoreException &&
                            e.code == FirebaseFirestoreException.Code.FAILED_PRECONDITION
                        ) {
                            Log.w(TAG, "listenMine: missing index for updatedAt; falling back to createdAt", e)
                            onError(e) // let UI show a small hint
                            activeReg?.remove()
                            activeReg = attach("createdAt")
                            return@addSnapshotListener
                        }

                        Log.e(TAG, "listenMine: snapshot failed", e)
                        onError(e)
                        return@addSnapshotListener
                    }

                    val list = qs!!.documents.map {
                        it.toObject(Booking::class.java)!!.copy(bookingId = it.id)
                    }
                    onChange(list)
                }
        }

        activeReg = attach("updatedAt")

        // Return a wrapper that removes whichever registration is active
        return object : ListenerRegistration {
            override fun remove() {
                activeReg?.remove()
                activeReg = null
            }
        }
    }

    /**
     * BOOK:
     * - Uniqueness keys: /booking_keys_trip/{uid_tripId}, /booking_keys_day/{uid_yyyyMMdd}
     * - Pretty fields written on booking for nicer UI
     */
    suspend fun book(tripId: String, seatCount: Int, uid: String): Result<String> = tryResult {
        Log.d(TAG, "book: start tripId=$tripId uid=$uid seatCount=$seatCount")

        var debugCtx = "pre-tx"
        try {
            val bookingId = db.runTransaction { tx: Transaction ->
                // Load trip
                val tripRef = db.collection("trips").document(tripId)
                val tripSnap = tx.get(tripRef)
                val trip = tripSnap.toObject(Trip::class.java) ?: error("Trip not found")
                require(trip.status == "SCHEDULED") { "Trip not sched" }

                val dayKey = trip.serviceDate?.toDate()?.let {
                    SimpleDateFormat("yyyyMMdd", Locale.US).format(it)
                } ?: error("Trip missing serviceDate")

                // Uniqueness key refs
                val keyTripRef = db.collection("booking_keys_trip").document("${uid}_$tripId")
                val keyDayRef  = db.collection("booking_keys_day").document("${uid}_$dayKey")

                // Uniqueness checks
                if (tx.get(keyTripRef).exists()) error("You already booked this trip.")
                if (tx.get(keyDayRef).exists())  error("You already have a booking today.")

                // Capacity check
                val available = trip.capacity - trip.bookedCount
                require(available >= seatCount) { "No seats left" }

                // Context for error logs
                debugCtx =
                    "tripId=$tripId, routeId=${trip.routeId}, status=${trip.status}, " +
                            "cap=${trip.capacity}, booked=${trip.bookedCount}, requested=$seatCount, " +
                            "uid=$uid, dayKey=$dayKey | ops: UPDATE trips/$tripId, " +
                            "SET bookings/{new}, SET keys_trip, SET keys_day"

                // UPDATE trips/{tripId}
                tx.update(
                    tripRef,
                    mapOf(
                        "bookedCount" to trip.bookedCount + seatCount,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                // SET bookings/{bookingId} with pretty fields
                val bookingRef = db.collection("bookings").document()
                val id = bookingRef.id
                val bookingData = hashMapOf(
                    "bookingId" to id,
                    "userId" to uid,
                    "tripId" to tripId,
                    "routeId" to trip.routeId,

                    // pretty/denormalized for UI
                    "routeName" to (trip.routeName.ifBlank { trip.routeId }),
                    "busPlate" to (trip.busPlate.ifBlank { "" }),
                    "serviceDate" to trip.serviceDate,
                    "departureTime" to trip.departureTime,
                    "arrivalTime" to trip.arrivalTime,

                    "seatCount" to seatCount,
                    "status" to "CONFIRMED",
                    "paymentStatus" to "FAKE_PAID",

                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                    "canceledAt" to null
                )
                tx.set(bookingRef, bookingData)

                // Uniqueness keys
                tx.set(
                    keyTripRef, mapOf(
                        "uid" to uid,
                        "tripId" to tripId,
                        "bookingId" to id,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.set(
                    keyDayRef, mapOf(
                        "uid" to uid,
                        "dayKey" to dayKey,
                        "tripId" to tripId,
                        "bookingId" to id,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )

                id
            }.await()

            Log.d(TAG, "book: success tripId=$tripId uid=$uid bookingId=$bookingId")
            bookingId
        } catch (t: Throwable) {
            val why = explainFirestoreError(
                t, op = "BOOK",
                ctx = debugCtx + " | rules_expectation=[trips] only bookedCount(+updatedAt) changed; " +
                        "[bookings.create] userId==auth.uid; [keys.create] request.resource.data.uid==auth.uid"
            )
            Log.e(TAG, "book: FAILED — $why", t)
            throw RuntimeException(why, t)
        }
    }

    /**
     * CANCEL:
     * - Same-day friendly block (mirrors rules)
     * - Decrement Trip.bookedCount (>=0)
     * - Mark booking CANCELLED
     * - Delete uniqueness keys
     */
    suspend fun cancel(bookingId: String, uid: String): Result<Unit> = tryResult {
        Log.d(TAG, "cancel: start bookingId=$bookingId uid=$uid")

        var debugCtx = "pre-tx"
        try {
            db.runTransaction { tx ->
                val bookingRef = db.collection("bookings").document(bookingId)
                val bSnap = tx.get(bookingRef)
                val booking = bSnap.toObject(Booking::class.java)
                    ?: error("Booking not found")

                require(booking.userId == uid) { "Not your booking" }
                if (booking.status != "CONFIRMED") {
                    // already cancelled; nothing to do
                    return@runTransaction
                }

                val tripRef = db.collection("trips").document(booking.tripId)
                val tSnap = tx.get(tripRef)
                val trip = tSnap.toObject(Trip::class.java) ?: error("Trip not found")

                // same-day friendly guard
                val now = Date()
                val svc = trip.serviceDate?.toDate()
                if (svc != null && !svc.after(now)) {
                    error(FRIENDLY_CANCEL_CUTOFF)
                }

                val newCount = (trip.bookedCount - booking.seatCount).coerceAtLeast(0)

                val dayKey = svc?.let { SimpleDateFormat("yyyyMMdd", Locale.US).format(it) } ?: ""
                val keyTripRef = db.collection("booking_keys_trip")
                    .document("${uid}_${booking.tripId}")
                val keyDayRef = if (dayKey.isNotEmpty())
                    db.collection("booking_keys_day").document("${uid}_$dayKey")
                else null

                debugCtx =
                    "bookingId=$bookingId, tripId=${booking.tripId}, uid=$uid, " +
                            "dayKey=$dayKey, newCount=$newCount | ops: " +
                            "UPDATE trips/${booking.tripId}(bookedCount,updatedAt), " +
                            "UPDATE bookings/$bookingId(status,updatedAt,canceledAt), " +
                            "DELETE booking_keys_trip/${uid}_${booking.tripId}, " +
                            (if (keyDayRef != null) "DELETE ${keyDayRef.path}" else "no day key")

                // UPDATE trip seat count
                tx.update(
                    tripRef,
                    mapOf(
                        "bookedCount" to newCount,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                // UPDATE booking status
                tx.update(
                    bookingRef,
                    mapOf(
                        "status" to "CANCELLED",
                        "updatedAt" to FieldValue.serverTimestamp(),
                        "canceledAt" to FieldValue.serverTimestamp()
                    )
                )

                // DELETE keys
                tx.delete(keyTripRef)
                if (keyDayRef != null) tx.delete(keyDayRef)
            }.await()

            Log.d(TAG, "cancel: success bookingId=$bookingId uid=$uid")
        } catch (t: Throwable) {
            val userMsg: String = when {
                t is IllegalStateException && t.message == FRIENDLY_CANCEL_CUTOFF -> FRIENDLY_CANCEL_CUTOFF
                t is FirebaseFirestoreException &&
                        t.code == FirebaseFirestoreException.Code.PERMISSION_DENIED -> FRIENDLY_CANCEL_CUTOFF
                else -> explainFirestoreError(t, op = "CANCEL", ctx = debugCtx)
            }
            Log.e(TAG, "cancel: FAILED — $userMsg", t)
            throw RuntimeException(userMsg, t)
        }
    }

    // ---------- helpers ----------

    private fun explainFirestoreError(t: Throwable, op: String, ctx: String): String {
        return if (t is FirebaseFirestoreException) {
            val code = t.code.name
            "[$op] Firestore $code: ${t.message ?: "no message"}\nctx=$ctx"
        } else {
            "[$op] ${t::class.java.simpleName}: ${t.message}\nctx=$ctx"
        }
    }
}
