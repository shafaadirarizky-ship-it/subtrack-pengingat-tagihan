package com.example.langganandigitaldanpengingattagihan.ui.auth

import android.util.Patterns
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.langganandigitaldanpengingattagihan.data.model.User
import com.example.langganandigitaldanpengingattagihan.data.repository.AuthRepository
import com.example.langganandigitaldanpengingattagihan.util.Resource
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _loginResult = MutableLiveData<Resource<User>>()
    val loginResult: LiveData<Resource<User>> = _loginResult

    private val _registerResult = MutableLiveData<Resource<User>>()
    val registerResult: LiveData<Resource<User>> = _registerResult

    private val _userProfileResult = MutableLiveData<Resource<User>>()
    val userProfileResult: LiveData<Resource<User>> = _userProfileResult

    fun isUserLoggedIn(): Boolean {
        return repository.isUserLoggedIn()
    }

    fun getCurrentUserId(): String? {
        return repository.currentUser?.uid
    }

    fun login(email: String, password: String) {
        if (!validateLoginInput(email, password)) return

        _loginResult.value = Resource.Loading
        viewModelScope.launch {
            val result = repository.loginUser(email, password)
            _loginResult.postValue(result)
        }
    }

    fun register(name: String, email: String, password: String, confirmPassword: String) {
        if (!validateRegisterInput(name, email, password, confirmPassword)) return

        _registerResult.value = Resource.Loading
        viewModelScope.launch {
            val result = repository.registerUser(name, email, password)
            _registerResult.postValue(result)
        }
    }

    fun loadUserProfile() {
        val uid = getCurrentUserId() ?: return
        _userProfileResult.value = Resource.Loading
        viewModelScope.launch {
            val result = repository.getUserProfile(uid)
            _userProfileResult.postValue(result)
        }
    }

    fun logout() {
        repository.logout()
    }

    private fun validateLoginInput(email: String, password: String): Boolean {
        if (email.trim().isEmpty()) {
            _loginResult.value = Resource.Error("Email wajib diisi.")
            return false
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            _loginResult.value = Resource.Error("Format email tidak valid.")
            return false
        }
        if (password.isEmpty()) {
            _loginResult.value = Resource.Error("Password wajib diisi.")
            return false
        }
        return true
    }

    private fun validateRegisterInput(
        name: String,
        email: String,
        password: String,
        confirmPassword: String
    ): Boolean {
        if (name.trim().isEmpty()) {
            _registerResult.value = Resource.Error("Nama lengkap wajib diisi.")
            return false
        }
        if (email.trim().isEmpty()) {
            _registerResult.value = Resource.Error("Email wajib diisi.")
            return false
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            _registerResult.value = Resource.Error("Format email tidak valid.")
            return false
        }
        if (password.isEmpty()) {
            _registerResult.value = Resource.Error("Password wajib diisi.")
            return false
        }
        if (password.length < 6) {
            _registerResult.value = Resource.Error("Password minimal 6 karakter.")
            return false
        }
        if (password != confirmPassword) {
            _registerResult.value = Resource.Error("Konfirmasi password tidak cocok.")
            return false
        }
        return true
    }
}
