package com.example.langganandigitaldanpengingattagihan.data.repository

import com.example.langganandigitaldanpengingattagihan.data.model.User
import com.example.langganandigitaldanpengingattagihan.util.Resource
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    suspend fun registerUser(name: String, email: String, password: String): Resource<User> {
        return try {
            val authResult = auth.createUserWithEmailAndPassword(email.trim(), password).await()
            val firebaseUser = authResult.user
                ?: return Resource.Error("Registrasi gagal. Pengguna tidak ditemukan.")

            val trimmedName = name.trim()
            val trimmedEmail = email.trim().lowercase()

            if (trimmedName.isNotEmpty()) {
                try {
                    val profileUpdates = UserProfileChangeRequest.Builder()
                        .setDisplayName(trimmedName)
                        .build()
                    firebaseUser.updateProfile(profileUpdates).await()
                } catch (_: Exception) {
                    // Non-blocking profile update
                }
            }

            val newUser = User(
                uid = firebaseUser.uid,
                name = trimmedName,
                email = trimmedEmail,
                createdAt = System.currentTimeMillis()
            )

            firestore.collection("users")
                .document(firebaseUser.uid)
                .set(newUser)
                .await()

            Resource.Success(newUser)
        } catch (e: Exception) {
            Resource.Error(translateAuthError(e), e)
        }
    }

    suspend fun loginUser(email: String, password: String): Resource<User> {
        return try {
            val authResult = auth.signInWithEmailAndPassword(email.trim(), password).await()
            val firebaseUser = authResult.user
                ?: return Resource.Error("Login gagal. Sesi pengguna tidak valid.")

            val userDoc = firestore.collection("users")
                .document(firebaseUser.uid)
                .get()
                .await()

            val existingUser = userDoc.toObject(User::class.java)

            val fbDisplayName = firebaseUser.displayName?.trim().orEmpty()
            val fbEmail = firebaseUser.email?.trim().orEmpty().ifEmpty { email.trim().lowercase() }
            val emailPrefix = fbEmail.substringBefore("@")

            val resolvedName = existingUser?.name?.trim().takeIf { !it.isNullOrBlank() }
                ?: fbDisplayName.ifEmpty {
                    emailPrefix.ifEmpty { "Pengguna SubTrack" }
                }

            val resolvedEmail = existingUser?.email?.trim().takeIf { !it.isNullOrBlank() }
                ?: fbEmail.ifEmpty { email.trim().lowercase() }

            val userToReturn = existingUser?.copy(name = resolvedName, email = resolvedEmail)
                ?: User(
                    uid = firebaseUser.uid,
                    name = resolvedName,
                    email = resolvedEmail,
                    createdAt = System.currentTimeMillis()
                )

            if (!userDoc.exists() || existingUser?.name.isNullOrBlank()) {
                try {
                    firestore.collection("users")
                        .document(firebaseUser.uid)
                        .set(userToReturn)
                        .await()
                } catch (_: Exception) {
                    // Non-blocking save
                }
            }

            if (firebaseUser.displayName.isNullOrBlank() && resolvedName.isNotEmpty()) {
                try {
                    val profileUpdates = UserProfileChangeRequest.Builder()
                        .setDisplayName(resolvedName)
                        .build()
                    firebaseUser.updateProfile(profileUpdates).await()
                } catch (_: Exception) {
                    // Non-blocking update
                }
            }

            Resource.Success(userToReturn)
        } catch (e: Exception) {
            Resource.Error(translateAuthError(e), e)
        }
    }

    suspend fun getUserProfile(uid: String): Resource<User> {
        val firebaseUser = auth.currentUser
        return try {
            val snapshot = firestore.collection("users").document(uid).get().await()
            val existingUser = snapshot.toObject(User::class.java)

            val fbDisplayName = firebaseUser?.displayName?.trim().orEmpty()
            val fbEmail = firebaseUser?.email?.trim().orEmpty()
            val emailPrefix = fbEmail.substringBefore("@")

            val resolvedName = existingUser?.name?.trim().takeIf { !it.isNullOrBlank() }
                ?: fbDisplayName.ifEmpty {
                    emailPrefix.ifEmpty { "Pengguna SubTrack" }
                }

            val resolvedEmail = existingUser?.email?.trim().takeIf { !it.isNullOrBlank() }
                ?: fbEmail

            val updatedUser = existingUser?.copy(name = resolvedName, email = resolvedEmail)
                ?: User(
                    uid = uid,
                    name = resolvedName,
                    email = resolvedEmail,
                    createdAt = System.currentTimeMillis()
                )

            if (!snapshot.exists() || existingUser?.name.isNullOrBlank()) {
                try {
                    firestore.collection("users").document(uid).set(updatedUser).await()
                } catch (_: Exception) {
                    // Non-blocking save
                }
            }

            if (firebaseUser != null && firebaseUser.displayName.isNullOrBlank() && resolvedName.isNotEmpty()) {
                try {
                    val profileUpdates = UserProfileChangeRequest.Builder()
                        .setDisplayName(resolvedName)
                        .build()
                    firebaseUser.updateProfile(profileUpdates).await()
                } catch (_: Exception) {
                    // Non-blocking update
                }
            }

            Resource.Success(updatedUser)
        } catch (e: Exception) {
            if (firebaseUser != null) {
                val fbDisplayName = firebaseUser.displayName?.trim().orEmpty()
                val fbEmail = firebaseUser.email?.trim().orEmpty()
                val emailPrefix = fbEmail.substringBefore("@")
                val resolvedName = when {
                    fbDisplayName.isNotEmpty() -> fbDisplayName
                    emailPrefix.isNotEmpty() -> emailPrefix
                    else -> "Pengguna SubTrack"
                }
                val fallbackUser = User(
                    uid = firebaseUser.uid,
                    name = resolvedName,
                    email = fbEmail
                )
                Resource.Success(fallbackUser)
            } else {
                Resource.Error(translateAuthError(e), e)
            }
        }
    }

    fun logout() {
        auth.signOut()
    }

    private fun translateAuthError(e: Exception): String {
        return when (e) {
            is FirebaseAuthUserCollisionException ->
                "Email ini sudah terdaftar. Silakan gunakan email lain atau masuk."
            is FirebaseAuthInvalidCredentialsException ->
                "Email atau password yang Anda masukkan salah."
            is FirebaseAuthInvalidUserException ->
                "Akun dengan email ini tidak ditemukan."
            is FirebaseNetworkException ->
                "Tidak ada koneksi internet. Periksa koneksi Anda dan coba lagi."
            else ->
                e.localizedMessage ?: "Terjadi kesalahan pada sistem. Silakan coba lagi nanti."
        }
    }
}
