package com.example.bayanihanapp.presentation.pantrymap

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.bayanihanapp.ui.theme.ErrorRed
import com.example.bayanihanapp.ui.theme.BayanihanGreen
import com.example.bayanihanapp.ui.theme.BayanihanGreenLight
import com.example.bayanihanapp.ui.theme.BayanihanGreen
import com.example.bayanihanapp.ui.theme.BayanihanGreenLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantryMapScreen(
    state: PantryMapState.Content,
    onAction: (PantryMapAction) -> Unit
) {
    val sheetState = rememberStandardBottomSheetState(
        initialValue = SheetValue.PartiallyExpanded,
        skipHiddenState = true
    )
    val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = sheetState)

    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = 100.dp,
        sheetShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        sheetContainerColor = MaterialTheme.colorScheme.surface,
        sheetContent = {
            Surface(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = MaterialTheme.colorScheme.surface
            ) {
                CommunityHubSheetContent(
                    state = state,
                    onAction = onAction
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            InteractiveMap(entities = state.entities, onAction = onAction)
        }
    }
}

@Composable
fun InteractiveMap(
    entities: List<PantryMapEntity>,
    onAction: (PantryMapAction) -> Unit
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    val state = rememberTransformableState { zoomChange, offsetChange, _ ->
        scale = (scale * zoomChange).coerceIn(0.5f, 3f)
        offset += offsetChange
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFE0E0E0)) // Fallback color
            .clip(androidx.compose.ui.graphics.RectangleShape)
            .transformable(state = state)
            .graphicsLayer(
                scaleX = scale,
                scaleY = scale,
                translationX = offset.x,
                translationY = offset.y
            )
    ) {
        // Hardcoded static map image for now
        AsyncImage(
            model = "https://images.unsplash.com/photo-1524661135-423995f22d0b?auto=format&fit=crop&w=800&q=80",
            contentDescription = "Map Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Overlay Map Pins
        // Using hardcoded offsets just for UI demonstration based on the dummy locations
        entities.forEachIndexed { index, entity ->
            val pinOffset = when(index) {
                0 -> Modifier.offset(x = 100.dp, y = 150.dp)
                1 -> Modifier.offset(x = 220.dp, y = 300.dp)
                else -> Modifier.offset(x = 180.dp, y = 120.dp)
            }

            Box(
                modifier = Modifier
                    .then(pinOffset)
                    .size(36.dp)
                    .shadow(6.dp, CircleShape)
                    .background(if (entity is PantryMapEntity.Farm) BayanihanGreen else ErrorRed, CircleShape)
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (entity is PantryMapEntity.Farm) Icons.Rounded.Agriculture else Icons.Rounded.Favorite,
                    contentDescription = entity.name,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun CommunityHubSheetContent(
    state: PantryMapState.Content,
    onAction: (PantryMapAction) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Community Hub",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Pantries & Farms nearby",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Action Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = { onAction(PantryMapAction.OnDonateClicked) },
                colors = ButtonDefaults.buttonColors(containerColor = BayanihanGreen),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(40.dp)
            ) {
                Icon(Icons.Outlined.VolunteerActivism, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Donate", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = { onAction(PantryMapAction.OnOrganizeClicked) },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(40.dp)
            ) {
                Icon(Icons.Outlined.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Organize", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = { onAction(PantryMapAction.OnFarmsClicked) },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(40.dp)
            ) {
                Icon(Icons.Outlined.Agriculture, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Farms", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }

        // List of Pantries/Farms
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(state.entities) { entity ->
                CommunityEntityItem(
                    entity = entity,
                    onClick = { onAction(PantryMapAction.OnEntityClicked(entity.id)) }
                )
            }
            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}

@Composable
fun CommunityEntityItem(
    entity: PantryMapEntity,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon Background
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = if (entity is PantryMapEntity.Farm) BayanihanGreenLight else Color(0xFFFFEBEE),
                        shape = RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (entity is PantryMapEntity.Farm) Icons.Rounded.Agriculture else Icons.Rounded.Favorite,
                    contentDescription = null,
                    tint = if (entity is PantryMapEntity.Farm) BayanihanGreen else ErrorRed,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entity.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                val roleLabel = if (entity is PantryMapEntity.Farm) "Farmer" else "Organizer"
                Text(
                    text = "$roleLabel: ${entity.organizerName} • ${entity.distanceKm} km",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(modifier = Modifier.height(6.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (entity is PantryMapEntity.Pantry) {
                        Text(
                            text = "Accepting Donations",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = BayanihanGreen
                        )
                        Text(
                            text = entity.inventoryStatus,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ErrorRed
                        )
                    } else if (entity is PantryMapEntity.Farm) {
                        Text(
                            text = "Fresh Produce Available",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (entity.isVerified) {
                            Text(
                                text = "Verified",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = BayanihanGreen,
                                modifier = Modifier
                                    .background(BayanihanGreenLight, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, showSystemUi = true)
@Composable
fun PantryMapScreenPreview() {
    com.example.bayanihanapp.ui.theme.BayanihanAppTheme {
        val dummyEntities = listOf(
            PantryMapEntity.Pantry(
                id = java.util.UUID.randomUUID(),
                name = "St. Jude Comm. Pantry",
                organizerName = "Maria Santos",
                latitude = 14.5808,
                longitude = 120.9796,
                distanceKm = 0.2,
                inventoryStatus = "High Demand",
                isVerified = true
            ),
            PantryMapEntity.Farm(
                id = java.util.UUID.randomUUID(),
                name = "Green Valley Farm",
                organizerName = "Juan Dela Cruz",
                latitude = 14.5820,
                longitude = 120.9850,
                distanceKm = 1.5,
                isVerified = true
            )
        )
        PantryMapScreen(
            state = PantryMapState.Content(entities = dummyEntities),
            onAction = {}
        )
    }
}
