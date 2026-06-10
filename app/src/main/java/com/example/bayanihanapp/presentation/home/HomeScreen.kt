package com.example.bayanihanapp.presentation.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bayanihanapp.R
import com.example.bayanihanapp.presentation.components.FoodCard
import com.example.bayanihanapp.presentation.components.SectionHeader
import com.example.bayanihanapp.presentation.register.RegisterAction
import com.example.bayanihanapp.ui.theme.BayanihanAppTheme
import com.example.bayanihanapp.ui.theme.BayanihanGreen
import com.example.bayanihanapp.ui.theme.CardBackground
import com.example.bayanihanapp.ui.theme.TextPrimary
import com.example.bayanihanapp.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    email: String,
    state: HomeState,
    onAction: (HomeAction) -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToDealDetail: (String) -> Unit,
    onNavigateToSeeAllDeals: () -> Unit,
    onNavigateToSeeAllExpiring: () -> Unit
) {
    LaunchedEffect(email) {
        onAction(HomeAction.FetchProfile(email))
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(bottom = 80.dp) // padding for bottom nav bar
    ) {
        // --- Top Bar Area ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "${state.greeting}, ${state.userName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Location",
                        tint = BayanihanGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = state.userLocation,
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            Icon(imageVector = Icons.Outlined.Notifications,
                contentDescription = null,
                tint = TextPrimary,
                modifier = Modifier.size(30.dp)
            )
        }

        // --- Search Bar (Mock) ---
//        var query by remember { mutableStateOf("") }
//        SearchBar(
//            query = query,
//            onQueryChange = { query = it },
//            onSearch = { onNavigateToSearch() },
//            active = false,
//            onActiveChange = {},
//            placeholder = { Text("Search for surplus food...") },
//            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(horizontal = 16.dp)
//                .clickable { onNavigateToSearch() }, // Redirect to actual search screen when clicked
//            content = {}
//        )

        Spacer(modifier = Modifier.height(16.dp))

        // --- Promo Banner ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(140.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(color = MaterialTheme.colorScheme.primary)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 16.dp, top = 16.dp, bottom = 16.dp, end = 8.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Save Meals Today",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Get up to 50% off on fresh surplus food from your local vendors.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { onNavigateToSearch() },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.background),
                        modifier = Modifier.height(36.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp)
                    ){
                        Text(
                            text = "Browse Now",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Promo Image on the right side
                Image(
                    painter = painterResource(id = R.drawable.veggies_bag), 
                    contentDescription = "Promo Image",
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(130.dp),
                    contentScale = ContentScale.Fit
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Categories ---
        SectionHeader(
            title = "Categories",
            onSeeAllClick = onNavigateToSeeAllDeals,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(state.categories) { category ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onNavigateToSearch() }
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Dummy Icon
                        Icon(
                            painter = painterResource(id = android.R.drawable.ic_menu_gallery),
                            contentDescription = category.name,
                            tint = BayanihanGreen
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = category.name,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Nearby Deals ---
        SectionHeader(
            title = "Nearby Deals",
            onSeeAllClick = onNavigateToSeeAllDeals,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(state.nearbyDeals) { deal ->
                FoodCard(
                    deal = deal,
                    onClick = { onNavigateToDealDetail(deal.id) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Expiring Soon ---
        SectionHeader(
            title = "Expiring Soon",
            onSeeAllClick = onNavigateToSeeAllExpiring,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(state.expiringSoon) { deal ->
                FoodCard(
                    deal = deal,
                    onClick = { onNavigateToDealDetail(deal.id) }
                )
            }
        }
        
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    BayanihanAppTheme {
        HomeScreen(
            email = "user@example.com",
            state = HomeState(
                userName = "Juan",
                greeting = "Good afternoon",
                userLocation = "Quezon City, Philippines",
                categories = listOf(
                    CategoryInfo(1, "Meals", R.drawable.ic_launcher_foreground),
                    CategoryInfo(2, "Breads", R.drawable.ic_launcher_foreground)
                ),
                nearbyDeals = listOf(
                    FoodDeal("1", "Surplus Rice", "Aling Nena", 100.0, 50.0, 2, false)
                )
            ),
            onAction = {},
            onNavigateToSearch = {},
            onNavigateToDealDetail = {},
            onNavigateToSeeAllDeals = {},
            onNavigateToSeeAllExpiring = {}
        )
    }
}
