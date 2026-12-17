package com.lk.matemticainterativa.ui.main


import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.lk.matemticainterativa.ui.auth.AuthState
import com.lk.matemticainterativa.ui.login.LoginScreen
import com.lk.matemticainterativa.ui.auth.AuthViewModel
import com.lk.matemticainterativa.ui.menu.MenuScreen


@Composable
fun MainScreen(authViewModel: AuthViewModel,
               navController: NavController
) {
    val isDark = isSystemInDarkTheme()

    val contentColor = if (isDark) MaterialTheme.colorScheme.onSurfaceVariant else
        MaterialTheme.colorScheme.background

    val authState by authViewModel.authState.collectAsState()

    Scaffold(
        containerColor = contentColor,
        topBar = {
            MainTopBar(
                onSettingsClick = { navController.navigate("menu") },
                onLogoutClick = {
                    authViewModel.resetState()
                    navController.navigate("main")
                }
            )
        }
    ) { innerPadding ->
        Column(Modifier.padding(innerPadding)
            .padding(16.dp)
            .fillMaxSize()) {
            when(authState){
                is AuthState.Success -> MenuScreen(navController)
                else -> LoginScreen(authViewModel, navController)
            }
        }
    }
}