package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.GarmentCatalog
import com.example.model.PaymentMethod
import com.example.ui.CheckoutFormState
import com.example.ui.ExpressBuyItem
import com.example.ui.components.NeonGlassButton
import com.example.ui.components.ThickGlassCard
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.GlassHighlight
import com.example.ui.theme.GlassRimBorder
import com.example.ui.theme.NeonIcePrimary
import com.example.ui.theme.NeonIceSoft
import com.example.ui.theme.SuccessIce
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CheckoutScreen(
    form: CheckoutFormState,
    expressBuyItem: ExpressBuyItem?,
    subtotal: Int,
    discount: Int,
    deliveryFee: Int,
    onBack: () -> Unit,
    onUpdateForm: ((CheckoutFormState) -> CheckoutFormState) -> Unit,
    onApplyPromo: () -> Unit,
    onRemovePromo: () -> Unit,
    onConfirmOrder: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = !form.isProcessing, onBack = onBack)

    val total = (subtotal - discount + deliveryFee).coerceAtLeast(0)

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 144.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(enabled = !form.isProcessing, onClick = onBack)
                            .testTag("checkout_back_button"),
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
                    Column {
                        Text(
                            text = "Secure Checkout",
                            style = MaterialTheme.typography.headlineLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = expressBuyItem?.let { "Express: ${it.garment.name} (${it.size})" }
                                ?: "Simulated storefront transaction",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NeonIceSoft
                        )
                    }
                }
            }

            // Delivery Address Card
            item {
                ThickGlassCard(
                    shape = RoundedCornerShape(26.dp),
                    borderWidth = 1.5.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "1. Delivery Details",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        GlassField(
                            value = form.fullName,
                            onValueChange = { v -> onUpdateForm { it.copy(fullName = v, formError = null) } },
                            label = "Full Name",
                            testTag = "checkout_name"
                        )
                        GlassField(
                            value = form.phone,
                            onValueChange = { v -> onUpdateForm { it.copy(phone = v.filter { c -> c.isDigit() }.take(10), formError = null) } },
                            label = "10-digit Mobile Number",
                            keyboardType = KeyboardType.Phone,
                            testTag = "checkout_phone"
                        )
                        GlassField(
                            value = form.streetAddress,
                            onValueChange = { v -> onUpdateForm { it.copy(streetAddress = v, formError = null) } },
                            label = "House / Flat, Street & Landmark",
                            testTag = "checkout_address"
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            GlassField(
                                value = form.city,
                                onValueChange = { v -> onUpdateForm { it.copy(city = v, formError = null) } },
                                label = "City",
                                modifier = Modifier.weight(1.2f),
                                testTag = "checkout_city"
                            )
                            GlassField(
                                value = form.pincode,
                                onValueChange = { v -> onUpdateForm { it.copy(pincode = v.filter { c -> c.isDigit() }.take(6), formError = null) } },
                                label = "PIN Code",
                                keyboardType = KeyboardType.Number,
                                modifier = Modifier.weight(1f),
                                testTag = "checkout_pincode"
                            )
                        }
                    }
                }
            }

            // Promo Code Card
            item {
                ThickGlassCard(
                    shape = RoundedCornerShape(26.dp),
                    borderWidth = 1.5.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.LocalOffer,
                                contentDescription = null,
                                tint = NeonIcePrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Promo Code",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlassField(
                                value = form.promoInput,
                                onValueChange = { v -> onUpdateForm { it.copy(promoInput = v.uppercase(), promoError = null) } },
                                label = "AURA15 or NEON500",
                                modifier = Modifier.weight(1f),
                                testTag = "checkout_promo_input"
                            )
                            if (form.appliedPromo != null) {
                                NeonGlassButton(
                                    text = "Clear",
                                    isSecondary = true,
                                    onClick = onRemovePromo
                                )
                            } else {
                                NeonGlassButton(
                                    text = "Apply",
                                    onClick = onApplyPromo,
                                    modifier = Modifier.testTag("checkout_apply_promo")
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("AURA15" to "15% OFF", "NEON500" to "₹500 OFF").forEach { (code, desc) ->
                                Surface(
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            onUpdateForm { it.copy(promoInput = code, promoError = null) }
                                            onApplyPromo()
                                        },
                                    shape = CircleShape,
                                    color = if (form.appliedPromo == code) NeonIcePrimary.copy(alpha = 0.24f) else Color(0xFF0A1B31),
                                    border = BorderStroke(
                                        1.dp,
                                        if (form.appliedPromo == code) NeonIcePrimary else GlassRimBorder.copy(alpha = 0.28f)
                                    )
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$code • $desc",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (form.appliedPromo == code) GlassHighlight else NeonIceSoft
                                        )
                                    }
                                }
                            }
                        }

                        if (form.promoError != null) {
                            Text(
                                text = form.promoError,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ErrorCoral
                            )
                        } else if (form.appliedPromo != null) {
                            Text(
                                text = "Code ${form.appliedPromo} applied — saving ${GarmentCatalog.formatInr(discount)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SuccessIce
                            )
                        }
                    }
                }
            }

            // Payment Method Card
            item {
                ThickGlassCard(
                    shape = RoundedCornerShape(26.dp),
                    borderWidth = 1.5.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "2. Payment Method",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )

                        PaymentMethod.entries.forEach { method ->
                            val selected = form.paymentMethod == method
                            val icon = when (method) {
                                PaymentMethod.UPI -> Icons.Outlined.PhoneAndroid
                                PaymentMethod.CARD -> Icons.Outlined.CreditCard
                                PaymentMethod.COD -> Icons.Outlined.Payments
                            }

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 60.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable {
                                        onUpdateForm { it.copy(paymentMethod = method, formError = null) }
                                    }
                                    .testTag("payment_${method.id}"),
                                shape = RoundedCornerShape(18.dp),
                                color = if (selected) NeonIcePrimary.copy(alpha = 0.20f) else Color(0xFF0A1A2F).copy(alpha = 0.72f),
                                border = BorderStroke(
                                    width = if (selected) 1.6.dp else 1.dp,
                                    color = if (selected) NeonIcePrimary else GlassRimBorder.copy(alpha = 0.25f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (selected) NeonIcePrimary else TextSecondary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = method.label,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = method.subtitle,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary
                                        )
                                    }
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Selected",
                                            tint = NeonIcePrimary
                                        )
                                    }
                                }
                            }
                        }

                        if (form.paymentMethod == PaymentMethod.UPI) {
                            GlassField(
                                value = form.upiId,
                                onValueChange = { v -> onUpdateForm { it.copy(upiId = v, formError = null) } },
                                label = "UPI ID (optional, e.g. name@okaxis)",
                                testTag = "checkout_upi_id"
                            )
                        } else if (form.paymentMethod == PaymentMethod.CARD) {
                            GlassField(
                                value = form.cardLast4,
                                onValueChange = { v -> onUpdateForm { it.copy(cardLast4 = v.filter { c -> c.isDigit() }.take(4), formError = null) } },
                                label = "Demo Card Last 4 Digits (optional)",
                                keyboardType = KeyboardType.Number,
                                testTag = "checkout_card_last4"
                            )
                        }
                    }
                }
            }

            // Final Bill Card
            item {
                ThickGlassCard(
                    shape = RoundedCornerShape(26.dp),
                    borderWidth = 1.6.dp,
                    glowStrength = 0.28f
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "3. Bill Breakdown",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        SummaryLine("Subtotal", GarmentCatalog.formatInr(subtotal))
                        if (discount > 0) {
                            SummaryLine(
                                "Promo (${form.appliedPromo})",
                                "-${GarmentCatalog.formatInr(discount)}",
                                valueColor = SuccessIce
                            )
                        }
                        SummaryLine(
                            "Express Insured Shipping",
                            if (deliveryFee == 0) "FREE" else GarmentCatalog.formatInr(deliveryFee),
                            valueColor = if (deliveryFee == 0) SuccessIce else TextPrimary
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(GlassRimBorder.copy(alpha = 0.24f))
                        )
                        SummaryLine(
                            label = "Total Payable",
                            value = GarmentCatalog.formatInr(total),
                            bold = true,
                            valueColor = NeonIceSoft
                        )
                        if (form.formError != null) {
                            Text(
                                text = form.formError,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ErrorCoral
                            )
                        }
                    }
                }
            }
        }

        // Pinned Pay CTA
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            ThickGlassCard(
                shape = RoundedCornerShape(26.dp),
                borderWidth = 1.8.dp,
                glowStrength = 0.6f,
                fillAlpha = 0.88f
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column {
                        Text(
                            text = "PAYABLE",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = GarmentCatalog.formatInr(total),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = NeonIceSoft
                        )
                    }
                    NeonGlassButton(
                        text = if (form.paymentMethod == PaymentMethod.COD) "Place Order" else "Confirm & Pay",
                        leadingIcon = Icons.Rounded.Lock,
                        enabled = !form.isProcessing,
                        onClick = onConfirmOrder,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("confirm_pay_button")
                    )
                }
            }
        }

        // Glass Payment Verification Overlay
        if (form.isProcessing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF020711).copy(alpha = 0.82f)),
                contentAlignment = Alignment.Center
            ) {
                ThickGlassCard(
                    shape = RoundedCornerShape(30.dp),
                    borderWidth = 2.dp,
                    glowStrength = 0.85f,
                    modifier = Modifier.padding(28.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 36.dp, vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator(
                            color = NeonIcePrimary,
                            strokeWidth = 3.5.dp,
                            modifier = Modifier.size(52.dp)
                        )
                        Text(
                            text = "Confirming Transaction",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "Recording order in Aura Atelier vault...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    testTag: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = TextMuted) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = NeonIcePrimary,
            unfocusedBorderColor = GlassRimBorder.copy(alpha = 0.30f),
            focusedContainerColor = Color(0xFF0E213A).copy(alpha = 0.72f),
            unfocusedContainerColor = Color(0xFF09182C).copy(alpha = 0.62f),
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = NeonIcePrimary
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}
