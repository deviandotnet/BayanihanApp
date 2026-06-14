package com.example.bayanihanapp.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.bayanihanapp.presentation.model.FoodDeal
import com.example.bayanihanapp.ui.theme.BayanihanAppTheme
import com.example.bayanihanapp.ui.theme.BayanihanGreen
import com.example.bayanihanapp.ui.theme.ErrorRed
import com.example.bayanihanapp.ui.theme.TextSecondary
import com.example.bayanihanapp.ui.theme.WarningOrange

/**
 * A card component displaying a food deal with async image loading.
 * Uses Coil's [SubcomposeAsyncImage] for loading images from URLs
 * with built-in loading and error states.
 *
 * Title uses [TextOverflow.Ellipsis] with maxLines=1 to prevent
 * layout disruption from long titles.
 */
@Composable
fun FoodCard(
    deal: FoodDeal,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(160.dp)
            .then(if (deal.stockCount > 0) Modifier.clickable { onClick() } else Modifier)
            .then(if (deal.stockCount <= 0) Modifier.alpha(0.5f) else Modifier),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
            ) {
                // Async image loading via Coil
                SubcomposeAsyncImage(
                    model = deal.imageUrl,
                    contentDescription = deal.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
                    loading = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFFF0F0F0)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = BayanihanGreen,
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp
                            )
                        }
                    },
                    error = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFFF0F0F0)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.BrokenImage,
                                contentDescription = "Image failed to load",
                                tint = TextSecondary,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                )

                // Status Badge Overlay - Top Left (Expiry / Stock)
                val isOutOfStock = deal.stockCount <= 0
                val isLowStock = deal.stockCount in 1..5

                val expiryText = when {
                    isOutOfStock -> "OUT OF STOCK"
                    deal.isExpiringSoon && deal.expiresInString != null -> deal.expiresInString
                    deal.isExpiringSoon -> "Expiring Soon"
                    isLowStock -> "LOW STOCK"
                    else -> null
                }
                
                if (expiryText != null) {
                    val badgeColor = if (isOutOfStock || deal.isExpiringSoon) ErrorRed else WarningOrange
                    Box(
                        modifier = Modifier
                            .padding(8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(badgeColor.copy(alpha = 0.9f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .align(Alignment.TopStart)
                    ) {
                        Text(
                            text = expiryText,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Status Badge Overlay - Top Right (Discount)
                if (deal.discountPercentage > 0) {
                    Box(
                        modifier = Modifier
                            .padding(8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(BayanihanGreen.copy(alpha = 0.9f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .align(Alignment.TopEnd)
                    ) {
                        Text(
                            text = "${deal.discountPercentage.toInt()}% OFF",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(8.dp)) {
                // Title with ellipsis for long text
                Text(
                    text = deal.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                if (!deal.vendorName.isNullOrBlank()) {
                    Text(
                        text = deal.vendorName,
                        color = TextSecondary,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Description with ellipsis
                if (deal.description.isNotBlank()) {
                    Text(
                        text = deal.description,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "₱${"%.2f".format(deal.discountedPrice)}",
                        color = BayanihanGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    if (deal.discountPercentage > 0) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "₱${"%.2f".format(deal.originalPrice)}",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FoodCardPreview() {
    BayanihanAppTheme {
        FoodCard(
            deal = FoodDeal(
                id = "preview-1",
                title = "Very Long Title That Should Be Truncated",
                description = "Fresh surplus food from vendor",
                originalPrice = 250.0,
                discountedPrice = 125.0,
                discountPercentage = 50.0,
                stockCount = 5,
                isExpiringSoon = false,
                imageUrl = null
            ),
            onClick = {}
        )
    }
}
