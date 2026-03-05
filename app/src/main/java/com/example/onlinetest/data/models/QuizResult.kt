package com.example.onlinetest.data.models

import com.google.firebase.Timestamp

data class QuizResult(
    val id: String = "",
    val userId: String = "",
    val userName: String = "", // Added for teacher view
    val userEmail: String = "", // Added for teacher view
    val subject: String = "",
    val score: Int = 0,
    val total: Int = 0,
    val createdAt: Timestamp? = null
)
