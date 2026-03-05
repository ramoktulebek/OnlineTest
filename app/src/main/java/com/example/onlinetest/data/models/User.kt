package com.example.onlinetest.data.models

import com.google.firebase.Timestamp

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "student",
    val createdAt: Timestamp? = null
)
