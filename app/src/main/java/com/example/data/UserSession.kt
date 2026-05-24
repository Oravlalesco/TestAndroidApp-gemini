package com.example.data

data class UserSession(
    val email: String = "",
    val name: String = "",
    val photoUrl: String? = null,
    val isLoggedIn: Boolean = false
)
