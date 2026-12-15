package com.lk.matemticainterativa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lk.matemticainterativa.ui.auth.AuthViewModel
import com.lk.matemticainterativa.ui.auth.AuthViewModelFactory
import com.lk.matemticainterativa.ui.navigation.AppNav

class MainActivity : ComponentActivity() {
    companion object {
        const val numberOfTriangleActivities = 7
        const val numberOfVectorActivities = 10
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val application = LocalContext.current.applicationContext as MatematicaApplication
            val authViewModel: AuthViewModel = viewModel(
                factory = AuthViewModelFactory(
                    application.userRespository,
                    application.networkMonitor
                )
            )
            MaterialTheme {
                AppNav(authViewModel)
            }
        }
    }
}

