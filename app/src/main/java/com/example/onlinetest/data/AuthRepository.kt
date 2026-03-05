package com.example.onlinetest.data

import com.example.onlinetest.data.models.User
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.tasks.await
import java.io.IOException
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.withTimeout

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    val currentUser get() = auth.currentUser

    suspend fun register(name: String, email: String, password: String, role: String): Result<User> {
        return try {
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid ?: return Result.failure(Exception("Ошибка регистрации"))

            val user = User(
                uid = uid,
                name = name,
                email = email,
                role = role,
                createdAt = Timestamp.now()
            )

            // Пишем в Firestore, но если сеть упала — не крашимся, а даём понятную ошибку
            try {
                withTimeout(8.seconds) {
                    firestore.collection("users").document(uid).set(user).await()
                }
            } catch (e: Exception) {
                // Аккаунт в Auth уже создан, но профиль не записался
                return Result.failure(Exception("Аккаунт создан, но нет соединения для сохранения профиля. Проверьте интернет и попробуйте войти снова."))
            }

            Result.success(user)
        } catch (e: Exception) {
            Result.failure(mapAuthError(e))
        }
    }

    suspend fun login(email: String, password: String): Result<User> {
        return try {
            val authResult = auth.signInWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid ?: return Result.failure(Exception("Ошибка входа"))

            // Пытаемся получить профиль из Firestore, но:
            // - таймаут
            // - fallback: если не получилось, возвращаем "минимального" пользователя
            val user = try {
                withTimeout(8.seconds) {
                    val userDoc = firestore.collection("users").document(uid).get().await()
                    userDoc.toObject(User::class.java)
                }
            } catch (e: Exception) {
                null
            }

            if (user != null) {
                Result.success(user)
            } else {
                // Фолбэк: не падаем, а пускаем в приложение с дефолтной ролью
                Result.success(
                    User(
                        uid = uid,
                        name = "",
                        email = email,
                        role = "student",
                        createdAt = Timestamp.now()
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(mapAuthError(e))
        }
    }

    suspend fun getUserRole(uid: String): Result<String> {
        return try {
            val role = withTimeout(8.seconds) {
                val userDoc = firestore.collection("users").document(uid).get().await()
                userDoc.getString("role") ?: "student"
            }
            Result.success(role)
        } catch (e: Exception) {
            Result.failure(Exception("Нет соединения. Проверьте интернет."))
        }
    }

    fun logout() {
        auth.signOut()
    }

    private fun mapAuthError(e: Exception): Exception {
        return when (e) {
            is FirebaseAuthUserCollisionException -> Exception("Этот email уже зарегистрирован.")
            is FirebaseAuthInvalidCredentialsException -> Exception("Неверный email или пароль.")
            is FirebaseAuthInvalidUserException -> Exception("Пользователь не найден.")
            is FirebaseFirestoreException -> Exception("Ошибка базы данных. Проверьте интернет.")
            is IOException -> Exception("Нет соединения с интернетом.")
            else -> Exception(e.message ?: "Произошла ошибка.")
        }
    }
}
