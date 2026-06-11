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
import androidx.navigation.toRoute
import com.example.bayanihanapp.presentation.components.BayanihanSnackbar
import com.example.bayanihanapp.presentation.components.BottomNavBar
import com.example.bayanihanapp.presentation.home.HomeScreen
import com.example.bayanihanapp.presentation.home.HomeViewModel
import com.example.bayanihanapp.presentation.login.LoginEvent
import com.example.bayanihanapp.presentation.login.LoginScreen
import com.example.bayanihanapp.presentation.login.LoginViewModel
import com.example.bayanihanapp.presentation.navigation.DealDetailRoute
import com.example.bayanihanapp.presentation.navigation.DiscoverRoute
import com.example.bayanihanapp.presentation.navigation.HomeRoute
import com.example.bayanihanapp.presentation.navigation.LoginRoute
import com.example.bayanihanapp.presentation.navigation.OrdersRoute
import com.example.bayanihanapp.presentation.navigation.PantryMapRoute
import com.example.bayanihanapp.presentation.navigation.ProfileRoute
import com.example.bayanihanapp.presentation.navigation.RegisterRoute
import com.example.bayanihanapp.presentation.placeholders.BlankScreen
import com.example.bayanihanapp.presentation.register.RegisterEvent
import com.example.bayanihanapp.presentation.register.RegisterScreen
import com.example.bayanihanapp.presentation.register.RegisterViewModel
import com.example.bayanihanapp.ui.theme.BayanihanAppTheme
import kotlinx.coroutines.withTimeoutOrNull
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            BayanihanAppTheme {
                val navController = rememberNavController()
                val snackbarHostState = remember { SnackbarHostState() }

                // Track current route for bottom bar visibility and selection
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                // Auth routes where bottom bar should be hidden
                val authRoutes = setOf(
                    LoginRoute::class.qualifiedName,
                    RegisterRoute::class.qualifiedName
                )
                val showBottomBar = currentRoute != null && currentRoute !in authRoutes

                // Store the logged-in email to pass to the Home screen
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
                                        // Pop up to HomeRoute to avoid building up a large back stack
                                        popUpTo<HomeRoute> {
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
                        startDestination = LoginRoute,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        // --- Auth Flow ---

                        composable<LoginRoute> {
                            val loginViewModel: LoginViewModel = koinViewModel()
                            val state by loginViewModel.state.collectAsState()

                            // Handle login one-shot events
                            LaunchedEffect(Unit) {
                                loginViewModel.events.collect { event ->
                                    when (event) {
                                        is LoginEvent.LoginSuccess -> {
                                            // Navigate to Home screen and clear auth backstack
                                            loggedInEmail = state.email
                                            navController.navigate(HomeRoute) {
                                                popUpTo<LoginRoute> { inclusive = true }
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
                                    navController.navigate(RegisterRoute)
                                }
                            )
                        }

                        composable<RegisterRoute> {
                            val registerViewModel: RegisterViewModel = koinViewModel()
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

                        // --- Main App Flow (Bottom Navigation Destinations) ---

                        composable<HomeRoute> {
                            val homeViewModel: HomeViewModel = koinViewModel()
                            val state by homeViewModel.state.collectAsState()

                            HomeScreen(
                                email = loggedInEmail,
                                state = state,
                                onAction = homeViewModel::onAction,
                                onNavigateToSearch = {
                                    navController.navigate(DiscoverRoute) {
                                        popUpTo<HomeRoute> { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onNavigateToDealDetail = { id ->
                                    navController.navigate(DealDetailRoute(dealId = id))
                                },
                                onNavigateToSeeAllDeals = {
                                    navController.navigate(DiscoverRoute) {
                                        popUpTo<HomeRoute> { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                onNavigateToSeeAllExpiring = {
                                    navController.navigate(DiscoverRoute) {
                                        popUpTo<HomeRoute> { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }

                        composable<DiscoverRoute> {
                            BlankScreen("Search & Discover Screen")
                        }

                        composable<PantryMapRoute> {
                            BlankScreen("Pantry Map Screen")
                        }

                        composable<OrdersRoute> {
                            BlankScreen("Orders Screen")
                        }

                        composable<ProfileRoute> {
                            BlankScreen("Profile Screen")
                        }

                        // --- Inner Flows ---

                        composable<DealDetailRoute> { backStackEntry ->
                            val route: DealDetailRoute = backStackEntry.toRoute()
                            BlankScreen("Deal Details for Item #${route.dealId}")
                        }
                    }
                }
            }
        }
    }
}