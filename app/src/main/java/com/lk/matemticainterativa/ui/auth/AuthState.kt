package com.lk.matemticainterativa.ui.auth

import com.lk.matemticainterativa.data.local.User

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()

    data class Success(val user: User) : AuthState()
    data class Error(val message: String) : AuthState()
}