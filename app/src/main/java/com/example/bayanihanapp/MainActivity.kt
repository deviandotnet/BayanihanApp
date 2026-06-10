package com.example.bayanihanapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.bayanihanapp.data.repository.AuthRepositoryImpl
import com.example.bayanihanapp.di.SupabaseModule
import com.example.bayanihanapp.presentation.login.LoginScreen
import com.example.bayanihanapp.presentation.components.BayanihanSnackbar
import com.example.bayanihanapp.presentation.components.BottomNavBar
import com.example.bayanihanapp.presentation.home.HomeScreen
import com.example.bayanihanapp.presentation.home.HomeViewModel
import com.example.bayanihanapp.presentation.login.LoginEvent
import com.example.bayanihanapp.presentation.login.LoginViewModel
import com.example.bayanihanapp.presentation.placeholders.BlankScreen
import com.example.bayanihanapp.presentation.register.RegisterEvent
import com.example.bayanihanapp.presentation.register.RegisterScreen
import com.example.bayanihanapp.presentation.register.RegisterViewModel
import com.example.bayanihanapp.ui.theme.BayanihanAppTheme
import kotlinx.coroutines.withTimeoutOrNull

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Wire dependencies (manual DI — replace with Koin/Hilt later)
        val authRepository = AuthRepositoryImpl(SupabaseModule.supabaseClient)
        val loginViewModel = LoginViewModel(authRepository)
        val registerViewModel = RegisterViewModel(authRepository)
        val homeViewModel = HomeViewModel(authRepository)

        setContent {
            BayanihanAppTheme {
                val navController = rememberNavController()
                val snackbarHostState = remember { SnackbarHostState() }
                
                // Track current route to hide/show BottomNavBar
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                
                // Show bottom bar everywhere except login and register screens
                val showBottomBar = currentRoute != "login" && currentRoute != "register"
                
                // Store the logged-in email to pass to the Home screen without putting it in the route
                var loggedInEmail by remember { mutableStateOf("") }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    snackbarHost = {
                        SnackbarHost(hostState = snackbarHostState) { snackbarData ->
                            BayanihanSnackbar(snackbarData = snackbarData)
                        }
                    },
                    bottomBar = {
                        if (showBottomBar) {
                            BottomNavBar(
                                currentRoute = currentRoute,
                                onNavigate = { route ->
                                    navController.navigate(route) {
                                        // Pop up to home to avoid building up a large stack and make it the base screen
                                        popUpTo("home") {
                                            saveState = true
                                        }
                                        // Avoid multiple copies of the same destination
                                        launchSingleTop = true
                                        // Restore state when reselecting a previously selected item
                                        restoreState = true
                                    }
                                }
                            )
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "login",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("login") {
                            val state by loginViewModel.state.collectAsState()

                            // Handle login one-shot events
                            LaunchedEffect(Unit) {
                                loginViewModel.events.collect { event ->
                                    when (event) {
                                        is LoginEvent.LoginSuccess -> {
                                            withTimeoutOrNull(3000L) {
                                                snackbarHostState.showSnackbar(
                                                    message = "Login successful!",
                                                    actionLabel = "Success",
                                                    duration = SnackbarDuration.Indefinite
                                                )
                                            }
                                            // Navigate to Home screen and clear backstack
                                            loggedInEmail = state.email
                                            navController.navigate("home") {
                                                popUpTo("login") { inclusive = true }
                                            }
                                        }
                                        is LoginEvent.LoginError -> {
                                            withTimeoutOrNull(3000L) {
                                                snackbarHostState.showSnackbar(
                                                    message = event.message,
                                                    actionLabel = "Error",
                                                    duration = SnackbarDuration.Indefinite
                                                )
                                            }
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

                            // Handle register one-shot events
                            LaunchedEffect(Unit) {
                                registerViewModel.events.collect { event ->
                                    when (event) {
                                        is RegisterEvent.RegistrationSuccess -> {
                                            withTimeoutOrNull(3000L) {
                                                snackbarHostState.showSnackbar(
                                                    message = "Account created successfully!",
                                                    actionLabel = "Success",
                                                    duration = SnackbarDuration.Indefinite
                                                )
                                            }
                                            navController.popBackStack()
                                        }
                                        is RegisterEvent.RegistrationError -> {
                                            withTimeoutOrNull(3000L) {
                                                snackbarHostState.showSnackbar(
                                                    message = event.message,
                                                    actionLabel = "Error",
                                                    duration = SnackbarDuration.Indefinite
                                                )
                                            }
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

                        // --- Main App Flow ---
                        
                        composable("home") {
                            val state by homeViewModel.state.collectAsState()

                            HomeScreen(
                                email = loggedInEmail,
                                state = state,
                                onAction = homeViewModel::onAction,
                                onNavigateToSearch = { navController.navigate("search") },
                                onNavigateToDealDetail = { id -> navController.navigate("deal_detail/$id") },
                                onNavigateToSeeAllDeals = { navController.navigate("search") }, // Mapping see all to search
                                onNavigateToSeeAllExpiring = { navController.navigate("search") }
                            )
                        }

                        composable("map") { BlankScreen("Pantry Map Screen") }
                        composable("orders") { BlankScreen("Orders Screen") }
                        composable("profile") { BlankScreen("Profile Screen") }
                        
                        // --- Inner Placeholder Flows ---
                        composable("search") { BlankScreen("Search & Discover Screen") }
                        composable("deal_detail/{id}") { backStackEntry -> 
                            val id = backStackEntry.arguments?.getString("id")
                            BlankScreen("Deal Details for Item #$id") 
                        }
                    }
                }
            }
        }
    }
}