package com.example.bayanihanapp.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.bayanihanapp.ui.theme.BayanihanGreen
import com.example.bayanihanapp.ui.theme.SoftMint
import com.example.bayanihanapp.ui.theme.TextSecondary

@Composable
fun BottomNavBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = Color.White
    ) {
        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, contentDescription = "Discover") },
            label = { Text("Discover") },
            selected = currentRoute == "home",
            onClick = { onNavigate("home") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = BayanihanGreen,
                selectedTextColor = BayanihanGreen,
                indicatorColor = SoftMint,
                unselectedIconColor = TextSecondary,
                unselectedTextColor = TextSecondary
            )
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Map, contentDescription = "Pantry Map") },
            label = { Text("Map") },
            selected = currentRoute == "map",
            onClick = { onNavigate("map") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = BayanihanGreen,
                selectedTextColor = BayanihanGreen,
                indicatorColor = SoftMint,
                unselectedIconColor = TextSecondary,
                unselectedTextColor = TextSecondary
            )
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Checklist, contentDescription = "Orders") },
            label = { Text("Orders") },
            selected = currentRoute == "orders",
            onClick = { onNavigate("orders") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = BayanihanGreen,
                selectedTextColor = BayanihanGreen,
                indicatorColor = SoftMint,
                unselectedIconColor = TextSecondary,
                unselectedTextColor = TextSecondary
            )
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
            label = { Text("Profile") },
            selected = currentRoute == "profile",
            onClick = { onNavigate("profile") },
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
