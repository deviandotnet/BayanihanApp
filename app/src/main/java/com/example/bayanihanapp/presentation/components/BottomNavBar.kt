package com.example.bayanihanapp.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import com.example.bayanihanapp.presentation.navigation.DiscoverRoute
import com.example.bayanihanapp.presentation.navigation.HomeRoute
import com.example.bayanihanapp.presentation.navigation.OrdersRoute
import com.example.bayanihanapp.presentation.navigation.PantryMapRoute
import com.example.bayanihanapp.presentation.navigation.ProfileRoute
import com.example.bayanihanapp.ui.theme.BayanihanAppTheme
import com.example.bayanihanapp.ui.theme.BayanihanGreen
import com.example.bayanihanapp.ui.theme.SoftMint
import com.example.bayanihanapp.ui.theme.TextSecondary

/**
 * Represents a single item in the bottom navigation bar.
 * Uses the type-safe route object for navigation identity matching.
 */
data class BottomNavItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val route: Any // Type-safe @Serializable route object
)

/**
 * Ordered list of bottom navigation items.
 * Order: Home → Discover → Pantry Map → Orders → Profile
 */
val bottomNavItems = listOf(
    BottomNavItem(
        label = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        route = HomeRoute
    ),
    BottomNavItem(
        label = "Discover",
        selectedIcon = Icons.Filled.Search,
        unselectedIcon = Icons.Outlined.Search,
        route = DiscoverRoute
    ),
    BottomNavItem(
        label = "Pantry Map",
        selectedIcon = Icons.Filled.Map,
        unselectedIcon = Icons.Outlined.Map,
        route = PantryMapRoute
    ),
    BottomNavItem(
        label = "Orders",
        selectedIcon = Icons.Filled.Receipt,
        unselectedIcon = Icons.Outlined.Receipt,
        route = OrdersRoute
    ),
    BottomNavItem(
        label = "Profile",
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person,
        route = ProfileRoute
    )
)

/**
 * Bottom navigation bar with 5 tabs: Home, Discover, Pantry Map, Orders, Profile.
 *
 * @param currentRoute The fully qualified class name of the current destination route,
 *                     used to determine which tab is selected.
 * @param onNavigate   Callback invoked with the type-safe route object when a tab is tapped.
 */
@Composable
fun BottomNavBar(
    currentRoute: String?,
    onNavigate: (Any) -> Unit
) {
    NavigationBar(
        containerColor = Color.White
    ) {
        bottomNavItems.forEach { item ->
            // Match the current route against the route object's class name
            val isSelected = currentRoute == item.route::class.qualifiedName

            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label
                    )
                },
                label = { Text(item.label) },
                selected = isSelected,
                onClick = { onNavigate(item.route) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = BayanihanGreen,
                    selectedTextColor = BayanihanGreen,
                    indicatorColor = SoftMint,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BottomNavBarPreview() {
    BayanihanAppTheme {
        BottomNavBar(
            currentRoute = HomeRoute::class.qualifiedName,
            onNavigate = {}
        )
    }
}
