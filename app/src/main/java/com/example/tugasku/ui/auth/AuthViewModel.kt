package com.example.tugasku.ui.auth

import androidx.annotation.StringRes
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.*
import com.example.tugasku.R
import com.example.tugasku.data.AuthRepository

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(@StringRes val message: Int) : AuthState()
}

class AuthViewModel : ViewModel() {
    private val repo = AuthRepository()
    private val _state = MutableLiveData<AuthState>(AuthState.Idle)
    val state: LiveData<AuthState> = _state

    fun login(email: String, password: String) {
        _state.value = AuthState.Loading
        repo.login(email, password) { e -> _state.value = result(e) }
    }

    fun register(email: String, password: String) {
        _state.value = AuthState.Loading
        repo.register(email, password) { e -> _state.value = result(e) }
    }

    private fun result(e: Exception?): AuthState =
        if (e == null) AuthState.Success else AuthState.Error(mapError(e))

    // Urutan penting: WeakPassword adalah turunan InvalidCredentials
    private fun mapError(e: Exception): Int = when (e) {
        is FirebaseAuthWeakPasswordException -> R.string.error_weak_password
        is FirebaseAuthUserCollisionException -> R.string.error_email_used
        is FirebaseAuthInvalidUserException,
        is FirebaseAuthInvalidCredentialsException -> R.string.error_wrong_credentials
        is FirebaseNetworkException -> R.string.error_network
        else -> R.string.error_unknown
    }
}
