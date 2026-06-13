package com.example.bayanihanapp.presentation.basket

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.bayanihanapp.presentation.components.BayanihanAlertDialog
import com.example.bayanihanapp.ui.theme.BayanihanAppTheme
import com.example.bayanihanapp.domain.model.BasketItem
import com.example.bayanihanapp.ui.theme.BayanihanGreen
import com.example.bayanihanapp.ui.theme.BayanihanGreenLight
import com.example.bayanihanapp.ui.theme.WarningOrange
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BasketScreen(
    state: BasketState,
    onAction: (BasketAction) -> Unit
) {
    val currencyFormatter = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-PH"))

    if (state.showCheckoutDialog) {
        BayanihanAlertDialog(
            title = "Confirm Checkout",
            text = "Are you sure you want to checkout these items? Total is ${currencyFormatter.format(state.total)}.",
            confirmText = "Confirm",
            dismissText = "Cancel",
            onConfirm = { onAction(BasketAction.OnConfirmCheckout) },
            onDismiss = { onAction(BasketAction.OnCancelCheckout) }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Basket", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { onAction(BasketAction.OnBackClicked) }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                windowInsets = WindowInsets(0, 0, 0, 0)
            )
        },
        bottomBar = {
            if (state.items.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding(),
                    shadowElevation = 8.dp,
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Subtotal", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(currencyFormatter.format(state.subtotal), fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Platform Fee", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(currencyFormatter.format(state.platformFee), fontWeight = FontWeight.Bold)
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                            Text(
                                currencyFormatter.format(state.total),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = BayanihanGreen
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { onAction(BasketAction.OnBackClicked) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Continue Ordering", color = BayanihanGreen, fontSize = 14.sp)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Button(
                                onClick = { onAction(BasketAction.OnCheckoutClicked) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BayanihanGreen),
                                shape = RoundedCornerShape(12.dp),
                                enabled = !state.isCheckingOut
                            ) {
                                if (state.isCheckingOut) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                                } else {
                                    Text("Checkout", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (state.items.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Your basket is empty",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { onAction(BasketAction.OnBackClicked) },
                        colors = ButtonDefaults.buttonColors(containerColor = BayanihanGreen),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Browse Deals")
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(state.items, key = { it.id }) { item ->
                        BasketItemCard(
                            item = item,
                            currencyFormatter = currencyFormatter,
                            onIncrease = { onAction(BasketAction.OnIncreaseQuantity(item.id)) },
                            onDecrease = { onAction(BasketAction.OnDecreaseQuantity(item.id)) }
                        )
                    }
                }
            }

            if (state.checkoutError != null) {
                // Usually handled by Snackbar in MainActivity, but we can show inline error here as fallback
                Text(
                    text = state.checkoutError,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                )
            }
        }
    }
}

@Composable
fun BasketItemCard(
    item: BasketItem,
    currencyFormatter: NumberFormat,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = item.imageUrl?.takeIf { it.isNotEmpty() } ?: "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?auto=format&fit=crop&w=800&q=80",
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = item.vendorName,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = currencyFormatter.format(item.unitPrice),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = BayanihanGreen
                    )
                    if (item.isDiscounted) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = currencyFormatter.format(item.originalPrice),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                }
            }

            // Quantity controls
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.height(100.dp).padding(vertical = 4.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add", tint = BayanihanGreen, modifier = Modifier.size(24.dp).clickable{onIncrease()})
                Text(
                    text = item.quantity.toString(),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Icon(Icons.Default.Remove, contentDescription = "Add", tint = BayanihanGreen, modifier = Modifier.size(24.dp).clickable{onDecrease()})
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BasketScreenPreview() {
    BayanihanAppTheme {
        BasketScreen(
            state = BasketState(
                items = listOf(
                    BasketItem(
                        id = "1",
                        title = "Delicious Food Item 8 from Vendor 1",
                        vendorName = "Vendor One",
                        unitPrice = 229.94,
                        originalPrice = 459.89,
                        isDiscounted = true,
                        imageUrl = "",
                        quantity = 2,
                        discountPercentage = 0.5
                    )
                ),
                subtotal = 459.88,
                platformFee = 15.00,
            ),
            onAction = {}
        )
    }
}
