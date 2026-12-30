package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GarmentCatalog
import com.example.data.local.OrderEntity
import com.example.ui.components.NeonGlassButton
import com.example.ui.components.ThickGlassCard
import com.example.ui.theme.GlassRimBorder
import com.example.ui.theme.NeonIcePrimary
import com.example.ui.theme.NeonIceSoft
import com.example.ui.theme.SuccessIce
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OrderReceiptScreen(
    order: OrderEntity,
    onViewOrders: () -> Unit,
    onContinueShopping: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onViewOrders)

    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { revealed = true }

    val badgeScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.55f,
        animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMediumLow),
        label = "receiptScale"
    )

    val formattedDate = remember(order.createdAt) {
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH).format(Date(order.createdAt))
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .scale(badgeScale)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(SuccessIce.copy(alpha = 0.34f), NeonIcePrimary.copy(alpha = 0.14f))
                            )
                        )
                        .border(2.dp, SuccessIce.copy(alpha = 0.78f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Transaction confirmed",
                        tint = SuccessIce,
                        modifier = Modifier.size(48.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Transaction Confirmed",
                    style = MaterialTheme.typography.headlineLarge,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Order ${order.orderCode} • ${order.status}",
                    style = MaterialTheme.typography.labelLarge,
                    color = NeonIcePrimary
                )
                Text(
                    text = formattedDate,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        item {
            ThickGlassCard(
                shape = RoundedCornerShape(28.dp),
                borderWidth = 1.8.dp,
                glowStrength = 0.45f,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ReceiptLong,
                            contentDescription = null,
                            tint = NeonIcePrimary
                        )
                        Text(
                            text = "Digital Receipt",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                    }

                    ReceiptRow("Items (${order.itemCount})", order.itemsSummary)
                    ReceiptRow("Recipient", "${order.customerName} • ${order.phone}")
                    ReceiptRow("Deliver To", order.shippingAddress)
                    ReceiptRow("Payment", order.paymentMethod)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(GlassRimBorder.copy(alpha = 0.28f))
                    )

                    SummaryLine("Subtotal", GarmentCatalog.formatInr(order.subtotalInr))
                    if (order.discountInr > 0) {
                        SummaryLine(
                            "Discount (${order.promoCode ?: "PROMO"})",
                            "-${GarmentCatalog.formatInr(order.discountInr)}",
                            valueColor = SuccessIce
                        )
                    }
                    SummaryLine(
                        "Delivery",
                        if (order.deliveryFeeInr == 0) "FREE" else GarmentCatalog.formatInr(order.deliveryFeeInr),
                        valueColor = if (order.deliveryFeeInr == 0) SuccessIce else TextPrimary
                    )
                    SummaryLine(
                        label = "Amount Paid",
                        value = GarmentCatalog.formatInr(order.totalInr),
                        bold = true,
                        valueColor = NeonIceSoft
                    )
                }
            }
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NeonGlassButton(
                    text = "View All Orders",
                    onClick = onViewOrders,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("receipt_view_orders")
                )
                NeonGlassButton(
                    text = "Continue Shopping",
                    isSecondary = true,
                    onClick = onContinueShopping,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("receipt_continue_shopping")
                )
            }
        }
    }
}

@Composable
private fun ReceiptRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = NeonIceSoft
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = TextPrimary
        )
    }
}
