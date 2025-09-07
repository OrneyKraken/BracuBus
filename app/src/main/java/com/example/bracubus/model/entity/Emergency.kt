package com.example.bracubus.model.entity

import com.google.firebase.Timestamp

data class Emergency(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val message: String = "",
    val routeId: String? = null,
    val stopId: String? = null,
    val createdAt: Timestamp? = null,
    val resolved: Boolean = false,
    val resolvedBy: String? = null,
    val resolvedAt: Timestamp? = null
)
