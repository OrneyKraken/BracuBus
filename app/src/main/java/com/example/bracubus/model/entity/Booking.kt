package com.example.bracubus.model.entity

import com.google.firebase.Timestamp

data class Booking(
    val bookingId: String = "",
    val userId: String = "",
    val tripId: String = "",
    val routeId: String = "",

    // Denormalized for display (written when booking is created)
    val routeName: String? = null,
    val busPlate: String? = null,
    val serviceDate: Timestamp? = null,   // midnight of the day
    val departureTime: String? = null,    // "HH:mm"
    val arrivalTime: String? = null,      // "HH:mm"

    val seatCount: Int = 1,
    val status: String = "CONFIRMED",
    val paymentStatus: String = "FAKE_PAID",

    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
    val canceledAt: Timestamp? = null
)
