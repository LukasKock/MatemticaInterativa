package com.lk.matemticainterativa

import android.app.Application
import com.lk.matemticainterativa.data.local.DatabaseProvider
import com.lk.matemticainterativa.data.network.NetworkMonitor
import com.lk.matemticainterativa.data.repository.UserRepository

class MatematicaApplication : Application() {
    private val databaseProvider by lazy {
        DatabaseProvider(this)
    }
    val database by lazy {
        databaseProvider.db
    }

    val userRespository by lazy {
        UserRepository(database.userDao())
    }

    val networkMonitor by lazy {
        NetworkMonitor(this)
    }
}