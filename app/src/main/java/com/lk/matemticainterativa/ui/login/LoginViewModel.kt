package com.lk.matemticainterativa.ui.login

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.lk.matemticainterativa.data.local.AppDatabase
import com.lk.matemticainterativa.data.local.User
import com.lk.matemticainterativa.okhttpapi.ApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(val message: String) : AuthState()
}
class LoginViewModel(application: Application) : AndroidViewModel(application) {

    val migration = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {

            db.execSQL("""
            CREATE TABLE IF NOT EXISTS user_answers (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                userId BLOB NOT NULL,
                questionId INTEGER NOT NULL,
                isCorrect INTEGER NOT NULL,
                answeredAt INTEGER NOT NULL,
                FOREIGN KEY(userId)
                    REFERENCES users(id)
                    ON UPDATE NO ACTION
                    ON DELETE CASCADE
            )
        """)

            db.execSQL("""
            CREATE INDEX index_user_answers_userId
            ON user_answers(userId)
        """)
        }
    }
    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java,
        "app_database"
    )
        .addMigrations(migration)
//        .fallbackToDestructiveMigration(true) // if you need to delete the tables.
        //also you have to upgrade the AppDatabase version=(+1)
        .build()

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
            withContext(Dispatchers.IO) {
                db.userDao().insertUser(user = user)
            }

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



            _authState.value = AuthState.Success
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

                when (serverResult) {
                    true -> { _authState.value = AuthState.Success; return@launch }
                    false -> { _authState.value = AuthState.Error("Usuário ou senha inválidos"); return@launch }
                    null -> { _authState.value = AuthState.Error("Não foi possível se conectar com a base de dados")
                        /* server unreachable, fall through to local:
                    -- create an AuthState.Error here and delete the offline login --
                     */ }
                }
            } else{
                _authState.value = AuthState.Error("Sem conexão de rede disponível")
            }
        }
    }

    private fun isOnline(): Boolean {
        val cm = getApplication<Application>()
            .getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }
}