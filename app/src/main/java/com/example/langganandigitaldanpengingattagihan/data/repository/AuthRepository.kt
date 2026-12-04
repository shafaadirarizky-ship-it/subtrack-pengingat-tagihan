package com.example.langganandigitaldanpengingattagihan.data.repository

import com.example.langganandigitaldanpengingattagihan.data.model.User
import com.example.langganandigitaldanpengingattagihan.util.Resource
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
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

            val newUser = User(
                uid = firebaseUser.uid,
                name = name.trim(),
                email = email.trim().lowercase(),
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

            val user = userDoc.toObject(User::class.java)
                ?: User(uid = firebaseUser.uid, email = firebaseUser.email ?: email)

            Resource.Success(user)
        } catch (e: Exception) {
            Resource.Error(translateAuthError(e), e)
        }
    }

    suspend fun getUserProfile(uid: String): Resource<User> {
        return try {
            val snapshot = firestore.collection("users").document(uid).get().await()
            val user = snapshot.toObject(User::class.java)
            if (user != null) {
                Resource.Success(user)
            } else {
                Resource.Error("Data profil tidak ditemukan.")
            }
        } catch (e: Exception) {
            Resource.Error(translateAuthError(e), e)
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
