package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.GarmentCatalog
import com.example.model.ColorVariant
import com.example.model.Garment
import com.example.ui.components.Interactive3DGarmentStage
import com.example.ui.components.NeonGlassButton
import com.example.ui.components.ThickGlassCard
import com.example.ui.theme.GlassHighlight
import com.example.ui.theme.GlassRimBorder
import com.example.ui.theme.NeonAzure
import com.example.ui.theme.NeonIcePrimary
import com.example.ui.theme.NeonIceSoft
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ProductDetailScreen(
    garment: Garment,
    isWishlisted: Boolean,
    onBack: () -> Unit,
    onToggleWishlist: () -> Unit,
    onAddToBag: (String, ColorVariant) -> Unit,
    onExpressCheckout: (String, ColorVariant) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val haptic = LocalHapticFeedback.current
    var selectedSize by remember(garment.id) { mutableStateOf(garment.sizes.getOrElse(1) { garment.sizes.first() }) }
    var selectedColor by remember(garment.id) { mutableStateOf(garment.colors.first()) }

    val savings = garment.originalPriceInr - garment.priceInr
    val discountPct = (savings * 100) / garment.originalPriceInr

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 148.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onBack)
                            .testTag("detail_back_button"),
                        shape = CircleShape,
                        color = Color(0xFF0E2038).copy(alpha = 0.78f),
                        border = BorderStroke(1.4.dp, GlassRimBorder.copy(alpha = 0.42f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = GlassHighlight
                            )
                        }
                    }

                    Text(
                        text = garment.category.label.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonIceSoft
                    )

                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onToggleWishlist)
                            .testTag("detail_wishlist_button"),
                        shape = CircleShape,
                        color = Color(0xFF0E2038).copy(alpha = 0.78f),
                        border = BorderStroke(1.4.dp, GlassRimBorder.copy(alpha = 0.42f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isWishlisted) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Toggle wishlist",
                                tint = if (isWishlisted) NeonIcePrimary else GlassHighlight
                            )
                        }
                    }
                }
            }

            // Interactive 3D Stage
            item {
                Interactive3DGarmentStage(
                    imageRes = garment.imageRes,
                    garmentName = garment.name,
                    tintHex = selectedColor.tintHex,
                    tintAlpha = selectedColor.tintAlpha
                )
            }

            // Title & Pricing Frosted Card
            item {
                ThickGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    borderWidth = 1.6.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = garment.name,
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = TextPrimary
                                )
                                Text(
                                    text = garment.subtitle,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextSecondary
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(NeonIcePrimary.copy(alpha = 0.16f))
                                    .border(1.dp, NeonIcePrimary.copy(alpha = 0.45f), CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = NeonIcePrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${garment.rating} (${garment.reviewCount})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GlassHighlight
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = GarmentCatalog.formatInr(garment.priceInr),
                                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                                color = NeonIceSoft
                            )
                            Text(
                                text = GarmentCatalog.formatInr(garment.originalPriceInr),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    textDecoration = TextDecoration.LineThrough
                                ),
                                color = TextMuted,
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
                            Text(
                                text = "SAVE $discountPct%",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = NeonAzure,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }

                        Text(
                            text = garment.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Colorway & Size Selector Card
            item {
                ThickGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    borderWidth = 1.6.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Colorway
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Color Finish",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = selectedColor.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NeonIcePrimary
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                garment.colors.forEach { variant ->
                                    val isSelected = selectedColor.id == variant.id
                                    Surface(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                selectedColor = variant
                                            }
                                            .testTag("color_${variant.id}"),
                                        shape = CircleShape,
                                        color = Color.Transparent,
                                        border = BorderStroke(
                                            width = if (isSelected) 2.2.dp else 1.dp,
                                            color = if (isSelected) NeonIcePrimary else GlassRimBorder.copy(alpha = 0.25f)
                                        )
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(5.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(CircleShape)
                                                    .background(Color(variant.swatchHex))
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Size Picker
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Select Size",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = garment.fitType,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                garment.sizes.forEach { size ->
                                    val isSelected = selectedSize == size
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 50.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                selectedSize = size
                                            }
                                            .testTag("size_$size"),
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (isSelected) NeonIcePrimary.copy(alpha = 0.28f) else Color(0xFF0A192E).copy(alpha = 0.7f),
                                        border = BorderStroke(
                                            width = if (isSelected) 1.8.dp else 1.dp,
                                            color = if (isSelected) NeonIcePrimary else GlassRimBorder.copy(alpha = 0.28f)
                                        )
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = size,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (isSelected) GlassHighlight else TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Fabric Spec Card
            item {
                ThickGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    borderWidth = 1.4.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Atelier Craft & Spec",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        SpecRow(Icons.Outlined.Checkroom, "Fabric", garment.fabricDetail)
                        SpecRow(Icons.Rounded.Bolt, "Density", "${garment.gsmWeight} • ${garment.fitType}")
                        SpecRow(Icons.Outlined.WaterDrop, "Care", garment.careNotes)
                    }
                }
            }
        }

        // Pinned Frosted Glass Checkout Bar
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            ThickGlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                borderWidth = 1.8.dp,
                glowStrength = 0.55f,
                fillAlpha = 0.86f
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NeonGlassButton(
                        text = "Add to Bag",
                        leadingIcon = Icons.Outlined.ShoppingBag,
                        isSecondary = true,
                        onClick = { onAddToBag(selectedSize, selectedColor) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_to_bag_button")
                    )
                    NeonGlassButton(
                        text = "Buy Now",
                        leadingIcon = Icons.Rounded.Bolt,
                        onClick = { onExpressCheckout(selectedSize, selectedColor) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("express_buy_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun SpecRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = NeonIcePrimary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = NeonIceSoft
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }
    }
}
