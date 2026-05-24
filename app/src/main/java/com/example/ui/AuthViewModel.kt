package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.UserSession
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AuthState {
    object Unauthenticated : AuthState
    object Authenticating : AuthState
    data class Authenticated(val session: UserSession) : AuthState
    data class Error(val message: String) : AuthState
}

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Unauthenticated)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    fun startGoogleSignIn() {
        viewModelScope.launch {
            _authState.value = AuthState.Authenticating
            // Simulates Google Play Services connection delay
            delay(1500)
        }
    }

    fun selectGoogleAccount(email: String, name: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Authenticating
            delay(800) // Aesthetic delay for sign-in process
            val session = UserSession(
                email = email,
                name = name,
                photoUrl = "https://lh3.googleusercontent.com/a/default-user=s120-c",
                isLoggedIn = true
            )
            _authState.value = AuthState.Authenticated(session)
        }
    }

    fun logout() {
        _authState.value = AuthState.Unauthenticated
    }
}
