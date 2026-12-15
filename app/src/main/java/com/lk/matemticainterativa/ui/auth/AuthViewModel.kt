package com.lk.matemticainterativa.ui.auth

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.lk.matemticainterativa.data.local.AppDatabase
import com.lk.matemticainterativa.data.local.DatabaseProvider
import com.lk.matemticainterativa.data.local.User
import com.lk.matemticainterativa.data.network.NetworkMonitor
import com.lk.matemticainterativa.data.repository.UserRepository
import com.lk.matemticainterativa.okhttpapi.ApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class AuthViewModel(
    private val userRepository: UserRepository,
    private val networkMonitor: NetworkMonitor
) : ViewModel() {



    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState



    // REGISTER — sends to remote API + saves locally
    fun register(username: String, email: String, password: String) {
        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("Preencha todos os campos")
            return
        }
        if (password.length < 6) {
            _authState.value = AuthState.Error("A senha deve conter no mínimo 6 caracteres")
            return
        }

        viewModelScope.launch {
            _authState.value = AuthState.Loading

            val id = UUID.randomUUID()
            val user = User(
                id = id,
                username = username,
                email = email
            )
            // 2. Save locally in Room (with hashed password)
            userRepository.insert(user)

            // 1. Send to remote MariaDB via OkHttp
            val remoteSuccess = withContext(Dispatchers.IO) {
                ApiClient.createUser(
                    user = user,
                    password = password)
            }

            if (!remoteSuccess) {
                _authState.value = AuthState.Error("Não foi possível se conectar com o servidor")
                return@launch
            }



            _authState.value = AuthState.Success(user)
        }
    }


    fun login(username: String, email: String, password: String) {
        if (username.isBlank() || password.isBlank() || email.isBlank()) {
            _authState.value = AuthState.Error("Preencha todos os campos")
            return
        }

        viewModelScope.launch {
            _authState.value = AuthState.Loading

            if (isOnline()) {
                // Try server first — sends plain password, bcrypt compares on server
                val serverResult = withContext(Dispatchers.IO) {
                    ApiClient.loginUser(username, email, password)
                }

                serverResult.onSuccess { user ->
                    _authState.value = AuthState.Success(user)
                }
                serverResult.onFailure { error ->
                    _authState.value = AuthState.Error("Usuário ou senha inválidos")
                }
            } else{
                _authState.value = AuthState.Error("Sem conexão de rede disponível")
            }
        }
    }

    private fun isOnline(): Boolean {
        return networkMonitor.isOnline()
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }
}