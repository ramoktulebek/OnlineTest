package com.example.onlinetest.data

import com.example.onlinetest.data.models.QuizResult
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class ResultRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    suspend fun saveResult(result: QuizResult): Result<Unit> {
        return try {
            firestore.collection("results").add(result).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getMyResults(userId: String): List<QuizResult> {
        return try {
            firestore.collection("results")
                .whereEqualTo("userId", userId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
                .toObjects(QuizResult::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getAllResults(): List<QuizResult> {
        return try {
            firestore.collection("results")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
                .toObjects(QuizResult::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }
}
