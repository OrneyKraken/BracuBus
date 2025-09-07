package com.example.bracubus.model.entity

data class Trip(
    val id: String = "",

    val routeId: String = "",
    val routeName: String = "",          // <-- NEW (denormalized)

    val busId: String = "",
    val busPlate: String = "",           // <-- NEW (denormalized)

    val serviceDate: com.google.firebase.Timestamp? = null, // midnight of the day
    val departureStopId: String = "",
    val arrivalStopId: String = "",
    val departureTime: String = "", // "HH:mm"
    val arrivalTime: String = "",

    val capacity: Int = 0,
    val bookedCount: Int = 0,
    val status: String = "SCHEDULED",

    val departureAt: com.google.firebase.Timestamp? = null, // optional

    val createdBy: String = "",             // <-- NEW (admin uid)
    val createdByName: String = "",         // <-- NEW (admin name)

    val createdAt: com.google.firebase.Timestamp? = null,
    val updatedAt: com.google.firebase.Timestamp? = null,
    val tripKey: String? = null,

)
