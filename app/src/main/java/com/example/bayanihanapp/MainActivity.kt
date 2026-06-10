package com.example.bayanihanapp

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.bayanihanapp.data.repository.AuthRepositoryImpl
import com.example.bayanihanapp.di.SupabaseModule
import com.example.bayanihanapp.presentation.LoginScreen
import com.example.bayanihanapp.presentation.login.LoginEvent
import com.example.bayanihanapp.presentation.login.LoginViewModel
import com.example.bayanihanapp.presentation.register.RegisterEvent
import com.example.bayanihanapp.presentation.register.RegisterScreen
import com.example.bayanihanapp.presentation.register.RegisterViewModel
import com.example.bayanihanapp.ui.theme.BayanihanAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Wire dependencies (manual DI — replace with Koin/Hilt later)
        val authRepository = AuthRepositoryImpl(SupabaseModule.supabaseClient)
        val loginViewModel = LoginViewModel(authRepository)
        val registerViewModel = RegisterViewModel(authRepository)

        setContent {
            BayanihanAppTheme {
                val navController = rememberNavController()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "login",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("login") {
                            val state by loginViewModel.state.collectAsState()
                            val context = LocalContext.current

                            // Handle login one-shot events
                            LaunchedEffect(Unit) {
                                loginViewModel.events.collect { event ->
                                    when (event) {
                                        is LoginEvent.LoginSuccess -> {
                                            Toast.makeText(
                                                context,
                                                "Login successful!",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            // TODO: Navigate to Home screen
                                        }
                                        is LoginEvent.LoginError -> {
                                            Toast.makeText(
                                                context,
                                                event.message,
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }
                                }
                            }

                            LoginScreen(
                                state = state,
                                onAction = loginViewModel::onAction,
                                onNavigateToRegister = {
                                    navController.navigate("register")
                                }
                            )
                        }

                        composable("register") {
                            val state by registerViewModel.state.collectAsState()
                            val context = LocalContext.current

                            // Handle register one-shot events
                            LaunchedEffect(Unit) {
                                registerViewModel.events.collect { event ->
                                    when (event) {
                                        is RegisterEvent.RegistrationSuccess -> {
                                            Toast.makeText(
                                                context,
                                                "Account created successfully!",
                                                Toast.LENGTH_LONG
                                            ).show()
                                            navController.popBackStack()
                                        }
                                        is RegisterEvent.RegistrationError -> {
                                            Toast.makeText(
                                                context,
                                                event.message,
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }
                                }
                            }

                            RegisterScreen(
                                state = state,
                                onAction = registerViewModel::onAction,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}