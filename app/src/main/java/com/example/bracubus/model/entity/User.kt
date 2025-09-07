package com.example.bracubus.model.entity

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "student" // "student" or "admin"
)