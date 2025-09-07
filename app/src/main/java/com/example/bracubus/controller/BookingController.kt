package com.example.bracubus.controller

import com.example.bracubus.model.repository.AuthRepository
import com.example.bracubus.model.repository.BookingRepository
import com.example.bracubus.model.util.Result

interface BookingView {
    fun showBookingLoading(show: Boolean)
    fun showBookingSuccess(bookingId: String)
    fun showBookingError(message: String)
}

class BookingController(
    private val auth: AuthRepository,
    private val bookings: BookingRepository,
    private val view: BookingView
) {
    @Volatile private var inFlight = false

    suspend fun book(tripId: String, seatCount: Int = 1) {
        val uid = auth.currentUid() ?: return view.showBookingError("Not signed in")
        if (inFlight) {
            view.showBookingError("Please wait…")
            return
        }
        inFlight = true
        view.showBookingLoading(true)
        try {
            when (val r = bookings.book(tripId, seatCount, uid)) {
                is Result.Success -> view.showBookingSuccess(r.data)
                is Result.Error   -> view.showBookingError(r.message)
            }
        } finally {
            view.showBookingLoading(false)
            inFlight = false
        }
    }
}
