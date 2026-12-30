package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.GarmentCatalog
import com.example.data.local.CartItemEntity
import com.example.ui.components.GarmentStudioPhoto
import com.example.ui.components.NeonGlassButton
import com.example.ui.components.ThickGlassCard
import com.example.ui.theme.GlassHighlight
import com.example.ui.theme.GlassRimBorder
import com.example.ui.theme.NeonAzure
import com.example.ui.theme.NeonIcePrimary
import com.example.ui.theme.NeonIceSoft
import com.example.ui.theme.SuccessIce
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun BagScreen(
    items: List<CartItemEntity>,
    onIncrement: (CartItemEntity) -> Unit,
    onDecrement: (CartItemEntity) -> Unit,
    onRemove: (CartItemEntity) -> Unit,
    onOpenProduct: (String) -> Unit,
    onProceedToCheckout: () -> Unit,
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val subtotal = items.sumOf { it.priceInr * it.quantity }
    val freeShipThreshold = 4999
    val deliveryFee = if (subtotal == 0 || subtotal >= freeShipThreshold) 0 else 199
    val remaining = (freeShipThreshold - subtotal).coerceAtLeast(0)
    val progress = (subtotal.toFloat() / freeShipThreshold.toFloat()).coerceIn(0f, 1f)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 126.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Shopping Bag",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary
                )
                Text(
                    text = "${items.sumOf { it.quantity }} piece(s) selected",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        if (items.isEmpty()) {
            item {
                ThickGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp),
                    shape = RoundedCornerShape(28.dp),
                    borderWidth = 1.6.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(NeonIcePrimary.copy(alpha = 0.14f))
                                .border(1.4.dp, NeonIcePrimary.copy(alpha = 0.45f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ShoppingBag,
                                contentDescription = null,
                                tint = NeonIcePrimary,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Your bag is empty",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Inspect our 4K garments in 3D and add your size to start checkout.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        NeonGlassButton(
                            text = "Explore Collection",
                            onClick = onExploreClick,
                            modifier = Modifier.testTag("empty_bag_explore_button")
                        )
                    }
                }
            }
        } else {
            // Free Shipping Progress Glass Bar
            item {
                ThickGlassCard(
                    shape = RoundedCornerShape(22.dp),
                    borderWidth = 1.4.dp,
                    fillAlpha = 0.58f
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.LocalShipping,
                                contentDescription = null,
                                tint = if (remaining == 0) SuccessIce else NeonIcePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (remaining == 0) {
                                    "Insured Express Delivery unlocked FREE"
                                } else {
                                    "Add ${GarmentCatalog.formatInr(remaining)} more for FREE Express Delivery"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (remaining == 0) SuccessIce else GlassHighlight
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0A1B31))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progress)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(NeonAzure, if (remaining == 0) SuccessIce else NeonIcePrimary)
                                        )
                                    )
                            )
                        }
                    }
                }
            }

            // Bag Items
            items(items, key = { it.id }) { item ->
                BagItemCard(
                    item = item,
                    onClick = { onOpenProduct(item.garmentId) },
                    onIncrement = { onIncrement(item) },
                    onDecrement = { onDecrement(item) },
                    onRemove = { onRemove(item) }
                )
            }

            // Summary Card + Checkout CTA
            item {
                ThickGlassCard(
                    shape = RoundedCornerShape(26.dp),
                    borderWidth = 1.6.dp,
                    glowStrength = 0.35f
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Order Summary",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        SummaryLine("Subtotal", GarmentCatalog.formatInr(subtotal))
                        SummaryLine(
                            "Express Delivery",
                            if (deliveryFee == 0) "FREE" else GarmentCatalog.formatInr(deliveryFee),
                            valueColor = if (deliveryFee == 0) SuccessIce else TextPrimary
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(GlassRimBorder.copy(alpha = 0.22f))
                        )
                        SummaryLine(
                            label = "Estimated Total",
                            value = GarmentCatalog.formatInr(subtotal + deliveryFee),
                            bold = true,
                            valueColor = NeonIceSoft
                        )
                        Text(
                            text = "Apply promo codes (AURA15 or NEON500) at checkout.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        NeonGlassButton(
                            text = "Proceed to Checkout",
                            leadingIcon = Icons.Rounded.Lock,
                            onClick = onProceedToCheckout,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("proceed_checkout_button")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BagItemCard(
    item: CartItemEntity,
    onClick: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit
) {
    ThickGlassCard(
        shape = RoundedCornerShape(24.dp),
        borderWidth = 1.4.dp,
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bag_item_${item.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(86.dp)
                    .height(104.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF061121))
                    .border(BorderStroke(1.dp, GlassRimBorder.copy(alpha = 0.28f)), RoundedCornerShape(16.dp))
            ) {
                GarmentStudioPhoto(
                    imageRes = item.imageRes,
                    contentDescription = item.name,
                    tintHex = item.tintHex,
                    tintAlpha = item.tintAlpha,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.testTag("bag_remove_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Remove item",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .clip(CircleShape)
                            .background(Color(item.colorHex))
                            .border(1.dp, GlassHighlight.copy(alpha = 0.5f), CircleShape)
                    )
                    Text(
                        text = "${item.colorName} • Size ${item.selectedSize}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 1
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = GarmentCatalog.formatInr(item.priceInr * item.quantity),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = NeonIceSoft
                    )

                    // Tactile Stepper
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFF0A1B32))
                            .border(1.dp, GlassRimBorder.copy(alpha = 0.35f), CircleShape),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clickable(onClick = onDecrement)
                                .testTag("bag_dec_${item.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = "Decrease quantity",
                                tint = GlassHighlight,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = "${item.quantity}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clickable(onClick = onIncrement)
                                .testTag("bag_inc_${item.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Increase quantity",
                                tint = NeonIcePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryLine(
    label: String,
    value: String,
    bold: Boolean = false,
    valueColor: Color = TextPrimary
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.bodyMedium,
            color = if (bold) TextPrimary else TextSecondary
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.titleSmall,
            color = valueColor
        )
    }
}
