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
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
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
import com.example.bayanihanapp.presentation.navigation.HelpAndSupportRoute
import com.example.bayanihanapp.presentation.navigation.HomeRoute
import com.example.bayanihanapp.presentation.navigation.LoginRoute
import com.example.bayanihanapp.presentation.navigation.NotificationsRoute
import com.example.bayanihanapp.presentation.navigation.OrdersRoute
import com.example.bayanihanapp.presentation.navigation.PantryMapRoute
import com.example.bayanihanapp.presentation.navigation.PaymentMethodsRoute
import com.example.bayanihanapp.presentation.navigation.PersonalInfoRoute
import com.example.bayanihanapp.presentation.navigation.ProfileRoute
import com.example.bayanihanapp.presentation.navigation.FoodListingDetailRoute
import com.example.bayanihanapp.presentation.foodlistingdetail.FoodListingDetailViewModel
import com.example.bayanihanapp.presentation.foodlistingdetail.FoodListingDetailScreen
import com.example.bayanihanapp.presentation.foodlistingdetail.FoodListingDetailState
import com.example.bayanihanapp.presentation.foodlistingdetail.FoodListingDetailEvent
import com.example.bayanihanapp.presentation.navigation.QrCodeRoute
import com.example.bayanihanapp.presentation.navigation.RegisterRoute
import com.example.bayanihanapp.presentation.navigation.SavedVendorsRoute
import com.example.bayanihanapp.presentation.navigation.SettingsRoute
import com.example.bayanihanapp.presentation.navigation.BasketRoute
import com.example.bayanihanapp.presentation.basket.BasketScreen
import com.example.bayanihanapp.presentation.basket.BasketViewModel
import com.example.bayanihanapp.presentation.basket.BasketEvent
import com.example.bayanihanapp.presentation.placeholders.BlankScreen
import com.example.bayanihanapp.presentation.orders.OrdersScreen
import com.example.bayanihanapp.presentation.orders.OrdersViewModel
import com.example.bayanihanapp.presentation.orders.OrdersEvent
import com.example.bayanihanapp.presentation.navigation.OrderDetailRoute
import com.example.bayanihanapp.presentation.orderdetail.OrderDetailScreen
import com.example.bayanihanapp.presentation.orderdetail.OrderDetailViewModel
import com.example.bayanihanapp.presentation.orderdetail.OrderDetailEvent
import com.example.bayanihanapp.presentation.profile.ProfileScreen
import com.example.bayanihanapp.presentation.pantrymap.PantryMapEvent
import com.example.bayanihanapp.presentation.pantrymap.PantryMapScreen
import com.example.bayanihanapp.presentation.pantrymap.PantryMapViewModel
import com.example.bayanihanapp.presentation.register.RegisterEvent
import com.example.bayanihanapp.presentation.register.RegisterScreen
import com.example.bayanihanapp.presentation.register.RegisterViewModel
import com.example.bayanihanapp.ui.theme.BayanihanAppTheme
import kotlinx.coroutines.withTimeoutOrNull
import com.example.bayanihanapp.data.local.SessionManager
import com.example.bayanihanapp.presentation.discover.DiscoverScreen
import com.example.bayanihanapp.presentation.profile.ProfileViewModel
import org.koin.android.ext.android.inject
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {

    private val sessionManager: SessionManager by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            BayanihanAppTheme {
                val navController = rememberNavController()
                val snackbarHostState = remember { SnackbarHostState() }
                val snackbarScope = rememberCoroutineScope()

                // Track current route for bottom bar visibility and selection
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                // Base routes where the bottom navigation bar should be visible
                val baseRoutes = setOf(
                    HomeRoute::class.qualifiedName,
                    DiscoverRoute::class.qualifiedName,
                    PantryMapRoute::class.qualifiedName,
                    OrdersRoute::class.qualifiedName,
                    ProfileRoute::class.qualifiedName
                )
                val showBottomBar = currentRoute in baseRoutes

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
                    val startDest = if (sessionManager.isLoggedIn() || sessionManager.isGuest()) {
                        HomeRoute
                    } else {
                        LoginRoute
                    }

                    NavHost(
                        navController = navController,
                        startDestination = startDest,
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
                                        is LoginEvent.GuestLoginSuccess -> {
                                            // Navigate to Home screen as guest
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
                                onFoodListingClick = { deal ->
                                    navController.navigate(
                                        FoodListingDetailRoute(
                                            id = deal.id,
                                            title = deal.title,
                                            description = deal.description,
                                            originalPrice = deal.originalPrice,
                                            isDiscounted = deal.discountPercentage > 0.0,
                                            discountPercentage = deal.discountPercentage,
                                            vendorName = deal.vendorName ?: "Local Vendor",
                                            distanceKm = 1.5, // Dummy distance
                                            pictureRef = deal.imageUrl ?: "",
                                            stockCount = deal.stockCount.toLong()
                                        )
                                    )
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
                            val discoverViewModel: com.example.bayanihanapp.presentation.discover.DiscoverViewModel = koinViewModel()
                            val state by discoverViewModel.state.collectAsState()

                            DiscoverScreen(
                                state = state,
                                onAction = discoverViewModel::onAction,
                                onFoodListingClick = { deal ->
                                    navController.navigate(
                                        FoodListingDetailRoute(
                                            id = deal.id,
                                            title = deal.title,
                                            description = deal.description,
                                            originalPrice = deal.originalPrice,
                                            isDiscounted = deal.discountPercentage > 0.0,
                                            discountPercentage = deal.discountPercentage,
                                            vendorName = deal.vendorName ?: "Local Vendor",
                                            distanceKm = 1.5, // Dummy distance
                                            pictureRef = deal.imageUrl ?: "",
                                            stockCount = deal.stockCount.toLong()
                                        )
                                    )
                                }
                            )
                        }

                        composable<PantryMapRoute> {
                            val viewModel: PantryMapViewModel = koinViewModel()
                            val state by viewModel.state.collectAsState()
                            
                            LaunchedEffect(Unit) {
                                viewModel.events.collect { event ->
                                    when (event) {
                                        is PantryMapEvent.NavigateToProfileForAuth -> {
                                            navController.navigate(ProfileRoute) {
                                                popUpTo(PantryMapRoute) { inclusive = false }
                                            }
                                        }
                                        else -> {}
                                    }
                                }
                            }

                            PantryMapScreen(
                                state = state,
                                onAction = viewModel::onAction
                            )
                        }

                        composable<FoodListingDetailRoute> {
                            val viewModel: FoodListingDetailViewModel = koinViewModel()
                            val state by viewModel.state.collectAsState()
                            
                            LaunchedEffect(Unit) {
                                viewModel.events.collect { event ->
                                    when (event) {
                                        is FoodListingDetailEvent.NavigateBack -> {
                                            navController.popBackStack()
                                        }
                                        is FoodListingDetailEvent.ShowBasketSuccess -> {
                                            // Provide visual feedback then pop
                                            snackbarScope.launch {
                                                val result = snackbarHostState.showSnackbar(
                                                    message = "Added to basket!",
                                                    actionLabel = "Success",
                                                    duration = SnackbarDuration.Short
                                                )
                                                // We don't need to check result, we just use Success for styling
                                            }
                                        }
                                        is FoodListingDetailEvent.NavigateToBasket -> {
                                            navController.navigate(BasketRoute)
                                        }
                                        is FoodListingDetailEvent.NavigateToProfileForAuth -> {
                                            navController.navigate(ProfileRoute) {
                                                popUpTo(0) { inclusive = true }
                                            }
                                        }
                                        is FoodListingDetailEvent.ShowSnackbar -> {
                                            snackbarScope.launch {
                                                snackbarHostState.showSnackbar(
                                                    message = event.message,
                                                    actionLabel = "Error",
                                                    duration = SnackbarDuration.Short
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            
                            when (val contentState = state) {
                                is FoodListingDetailState.Content -> {
                                    FoodListingDetailScreen(
                                        state = contentState,
                                        onAction = viewModel::onAction
                                    )
                                }
                                else -> {}
                            }
                        }

                        composable<BasketRoute> {
                            val basketViewModel: BasketViewModel = koinViewModel()
                            val state by basketViewModel.state.collectAsState()

                            LaunchedEffect(Unit) {
                                basketViewModel.events.collect { event ->
                                    when (event) {
                                        is BasketEvent.NavigateBack -> navController.popBackStack()
                                        is BasketEvent.CheckoutSuccess -> {
                                            snackbarScope.launch {
                                                snackbarHostState.showSnackbar(
                                                    message = "Checkout complete! Quantity updated.",
                                                    actionLabel = "Success",
                                                    duration = SnackbarDuration.Short
                                                )
                                            }
                                            navController.popBackStack(HomeRoute, false)
                                        }
                                        is BasketEvent.ShowSnackbar -> {
                                            snackbarScope.launch {
                                                snackbarHostState.showSnackbar(
                                                    message = event.message,
                                                    actionLabel = "Error",
                                                    duration = SnackbarDuration.Short
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            BasketScreen(
                                state = state,
                                onAction = basketViewModel::onAction
                            )
                        }

                        composable<OrdersRoute> {
                            val viewModel: OrdersViewModel = koinViewModel()
                            val state by viewModel.state.collectAsState()

                            LaunchedEffect(Unit) {
                                viewModel.events.collect { event ->
                                    when (event) {
                                        is OrdersEvent.NavigateBack -> navController.popBackStack()
                                        is OrdersEvent.NavigateToOrderDetail -> {
                                            navController.navigate(OrderDetailRoute(event.orderId))
                                        }
                                    }
                                }
                            }

                            OrdersScreen(
                                state = state,
                                onAction = viewModel::onAction
                            )
                        }

                        composable<OrderDetailRoute> {
                            val viewModel: OrderDetailViewModel = koinViewModel()
                            val state by viewModel.state.collectAsState()
                            
                            LaunchedEffect(Unit) {
                                viewModel.events.collect { event ->
                                    when (event) {
                                        is OrderDetailEvent.NavigateBack -> navController.popBackStack()
                                        is OrderDetailEvent.OrderCancelledSuccess -> {
                                            snackbarScope.launch {
                                                snackbarHostState.showSnackbar(
                                                    message = "Order cancelled successfully.",
                                                    actionLabel = "Dismiss",
                                                    duration = SnackbarDuration.Short
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            OrderDetailScreen(
                                state = state,
                                onAction = viewModel::onAction
                            )
                        }

                        composable<ProfileRoute> {
                            val profileViewModel: ProfileViewModel = koinViewModel()
                            val state by profileViewModel.state.collectAsState()
                            
                            LaunchedEffect(Unit) {
                                profileViewModel.events.collect { event ->
                                    when (event) {
                                        is com.example.bayanihanapp.presentation.profile.ProfileEvent.LogoutSuccess -> {
                                            loggedInEmail = ""
                                            navController.navigate(LoginRoute) {
                                                popUpTo(navController.graph.id) {
                                                    inclusive = true
                                                }
                                            }
                                        }
                                        else -> {}
                                    }
                                }
                            }

                            ProfileScreen(
                                state = state,
                                onAction = profileViewModel::onAction,
                                onNavigateToSettings = { navController.navigate(SettingsRoute) },
                                onNavigateToPaymentMethods = { navController.navigate(PaymentMethodsRoute) },
                                onNavigateToPersonalInfo = { navController.navigate(PersonalInfoRoute) },
                                onNavigateToSavedVendors = { navController.navigate(SavedVendorsRoute) },
                                onNavigateToNotifications = { navController.navigate(NotificationsRoute) },
                                onNavigateToHelpAndSupport = { navController.navigate(HelpAndSupportRoute) },
                                onNavigateToShowQrCode = { navController.navigate(QrCodeRoute) }
                            )
                        }

                        // --- Inner Flows ---

                        composable<DealDetailRoute> { backStackEntry ->
                            val route: DealDetailRoute = backStackEntry.toRoute()
                            BlankScreen("Deal Details for Item #${route.dealId}")
                        }
                        
                        composable<SettingsRoute> {
                            BlankScreen("Settings Screen")
                        }
                        
                        composable<PaymentMethodsRoute> {
                            BlankScreen("Payment Methods Screen")
                        }
                        
                        composable<PersonalInfoRoute> {
                            BlankScreen("Personal Info Screen")
                        }
                        
                        composable<SavedVendorsRoute> {
                            BlankScreen("Saved Vendors Screen")
                        }
                        
                        composable<NotificationsRoute> {
                            BlankScreen("Notifications Screen")
                        }
                        
                        composable<HelpAndSupportRoute> {
                            BlankScreen("Help and Support Screen")
                        }
                        
                        composable<QrCodeRoute> {
                            BlankScreen("QR Code Screen")
                        }
                    }
                }
            }
        }
    }
}