package com.lk.matemticainterativa.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.lk.matemticainterativa.data.network.NetworkMonitor
import com.lk.matemticainterativa.data.repository.UserRepository

class AuthViewModelFactory(
    private val userRepository: UserRepository,
    private val networkMonitor: NetworkMonitor
) : ViewModelProvider.Factory {

    override fun <T: ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)){
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(
                userRepository,
                networkMonitor
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }

}