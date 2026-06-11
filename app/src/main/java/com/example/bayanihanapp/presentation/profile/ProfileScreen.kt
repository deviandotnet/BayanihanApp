package com.example.bayanihanapp.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.bayanihanapp.ui.theme.BayanihanAppTheme
import com.example.bayanihanapp.ui.theme.BayanihanGreen
import com.example.bayanihanapp.ui.theme.CardBackground
import com.example.bayanihanapp.ui.theme.GradientGreenEnd
import com.example.bayanihanapp.ui.theme.GradientGreenStart
import com.example.bayanihanapp.ui.theme.TextSecondary

@Composable
fun ProfileScreen(
    state: ProfileState,
    onAction: (ProfileAction) -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToPaymentMethods: () -> Unit,
    onNavigateToPersonalInfo: () -> Unit,
    onNavigateToSavedVendors: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToHelpAndSupport: () -> Unit,
    onNavigateToShowQrCode: () -> Unit
) {
    if (state.isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = BayanihanGreen)
        }
        return
    }

    if (state.isGuestMode) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Guest",
                tint = BayanihanGreen.copy(alpha = 0.5f),
                modifier = Modifier.size(80.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Welcome, Guest!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Create an account to access all the features of the app, track your impact, and manage your orders.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(modifier = Modifier.height(32.dp))
            androidx.compose.material3.Button(
                onClick = { onAction(ProfileAction.Logout) },
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = BayanihanGreen
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text(text = "Log In / Create Account")
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .padding(bottom = 80.dp) // padding for bottom nav
    ) {
        // Header
        ProfileHeader(
            userName = state.userName,
            userEmail = state.userEmail
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Impact Card
        ImpactCard(
            mealsSaved = state.mealsSaved,
            foodWasteReducedKg = state.foodWasteReducedKg,
            donationsMade = state.donationsMade
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Menu Section
        Text(
            text = "Menu",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column {
                MenuItem(
                    icon = Icons.Default.Person,
                    title = "Personal Info",
                    iconTint = BayanihanGreen,
                    onClick = onNavigateToPersonalInfo
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                MenuItem(
                    icon = Icons.Default.Favorite,
                    title = "Saved Vendors",
                    iconTint = BayanihanGreen,
                    onClick = onNavigateToSavedVendors
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                MenuItem(
                    icon = Icons.Default.Payment,
                    title = "Payment Methods",
                    iconTint = BayanihanGreen,
                    onClick = onNavigateToPaymentMethods
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                MenuItem(
                    icon = Icons.Default.QrCode,
                    title = "Show QR Code",
                    iconTint = BayanihanGreen,
                    onClick = onNavigateToShowQrCode
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                MenuItem(
                    icon = Icons.Default.Notifications,
                    title = "Notifications",
                    iconTint = BayanihanGreen,
                    onClick = onNavigateToNotifications
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                MenuItem(
                    icon = Icons.Default.Settings,
                    title = "Settings",
                    iconTint = BayanihanGreen,
                    onClick = onNavigateToSettings
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                MenuItem(
                    icon = Icons.Default.HelpOutline,
                    title = "Help and Support",
                    iconTint = BayanihanGreen,
                    onClick = onNavigateToHelpAndSupport
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                VendorModeItem(
                    isVendorModeEnabled = state.isVendorModeEnabled,
                    onToggle = { onAction(ProfileAction.ToggleVendorMode(it)) }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                MenuItem(
                    icon = Icons.Default.ExitToApp,
                    title = "Logout",
                    iconTint = MaterialTheme.colorScheme.error,
                    textColor = MaterialTheme.colorScheme.error,
                    onClick = { onAction(ProfileAction.Logout) }
                )
            }
        }
    }
}

@Composable
fun ProfileHeader(userName: String, userEmail: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Avatar placeholder
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(BayanihanGreen.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Avatar",
                tint = BayanihanGreen,
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = userName,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            text = userEmail,
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ImpactCard(
    mealsSaved: Int,
    foodWasteReducedKg: Double,
    donationsMade: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(GradientGreenStart, GradientGreenEnd)
                    )
                )
                .padding(16.dp)
        ) {
            Text(
                text = "Your Impact",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ImpactStat(value = "$mealsSaved", label = "Meals\nSaved")
                ImpactStat(value = "${foodWasteReducedKg}kg", label = "Waste\nReduced")
                ImpactStat(value = "$donationsMade", label = "Donations\nMade")
            }
        }
    }
}

@Composable
fun ImpactStat(value: String, label: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
            lineHeight = MaterialTheme.typography.bodySmall.lineHeight
        )
    }
}

@Composable
fun MenuItem(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    iconTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    textColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = textColor,
            modifier = Modifier.weight(1f)
        )
        if (title != "Logout") {
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Navigate",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun VendorModeItem(
    isVendorModeEnabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Store,
            contentDescription = null,
            tint = BayanihanGreen,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = "Switch to Vendor Mode",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = isVendorModeEnabled,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = BayanihanGreen
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    BayanihanAppTheme {
        ProfileScreen(
            state = ProfileState(
                userName = "Juan Dela Cruz",
                userEmail = "juan@example.com",
                mealsSaved = 42,
                foodWasteReducedKg = 15.5,
                donationsMade = 12
            ),
            onAction = {},
            onNavigateToSettings = {},
            onNavigateToPaymentMethods = {},
            onNavigateToPersonalInfo = {},
            onNavigateToSavedVendors = {},
            onNavigateToNotifications = {},
            onNavigateToHelpAndSupport = {},
            onNavigateToShowQrCode = {}
        )
    }
}
