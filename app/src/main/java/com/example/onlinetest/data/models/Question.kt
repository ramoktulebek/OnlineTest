package com.example.onlinetest.data.models

import com.google.firebase.Timestamp

data class Question(
    val id: String = "", // Firestore document ID or local ID string
    val text: String = "",
    val options: List<String> = emptyList(),
    val correctAnswerIndex: Int = 0,
    val subject: Subject = Subject.HISTORY,
    val createdBy: String = "",
    val createdAt: Timestamp? = null
)
