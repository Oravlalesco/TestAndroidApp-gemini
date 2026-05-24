package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.AuthState
import com.example.ui.AuthViewModel
import com.example.ui.VasViewModel
import com.example.ui.screens.AddTaskScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val authViewModel: AuthViewModel = viewModel()
                val vasViewModel: VasViewModel = viewModel()
                
                val authState by authViewModel.authState.collectAsState()

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    when (val state = authState) {
                        is AuthState.Authenticated -> {
                            // User is successfully logged in. Load NavHost with dashboard & add tasks routes
                            val navController = rememberNavController()
                            NavHost(
                                navController = navController,
                                startDestination = "dashboard",
                                modifier = Modifier.padding(innerPadding)
                            ) {
                                composable("dashboard") {
                                    DashboardScreen(
                                        userSession = state.session,
                                        vasViewModel = vasViewModel,
                                        onLogout = {
                                            authViewModel.logout()
                                        },
                                        onAddTaskRequested = {
                                            navController.navigate("add_task")
                                        }
                                    )
                                }
                                composable("add_task") {
                                    AddTaskScreen(
                                        vasViewModel = vasViewModel,
                                        onBack = {
                                            navController.popBackStack()
                                        }
                                    )
                                }
                            }
                        }
                        else -> {
                            // User is unauthenticated, error, or authenticating profile
                            LoginScreen(
                                authViewModel = authViewModel,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }
    }
}
