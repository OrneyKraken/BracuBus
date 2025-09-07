package com.example.bracubus.model.entity

data class Announcement(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val createdBy: String = "",
    val active: Boolean = true,
    val createdAt: com.google.firebase.Timestamp? = null
)
