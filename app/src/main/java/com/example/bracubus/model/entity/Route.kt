package com.example.bracubus.model.entity


data class Route(
    val id: String = "",
    val code: String = "",
    val name: String = "",
    val description: String = "",
    val stopIds: List<String> = emptyList(),
    val active: Boolean = true,
    val searchKey: String = "", // code+name lowercased for prefix search
    val createdAt: com.google.firebase.Timestamp? = null,
    val updatedAt: com.google.firebase.Timestamp? = null
)