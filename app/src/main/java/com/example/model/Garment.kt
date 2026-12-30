package com.example.model

import androidx.annotation.DrawableRes

enum class GarmentCategory(val label: String) {
    ALL("All"),
    OUTERWEAR("Outerwear"),
    TAILORING("Tailoring"),
    ESSENTIALS("Essentials"),
    ATELIER("Atelier")
}

data class ColorVariant(
    val id: String,
    val name: String,
    val swatchHex: Long,
    val tintHex: Long,
    val tintAlpha: Float
)

data class Garment(
    val id: String,
    val name: String,
    val subtitle: String,
    val category: GarmentCategory,
    val priceInr: Int,
    val originalPriceInr: Int,
    val rating: Float,
    val reviewCount: Int,
    @DrawableRes val imageRes: Int,
    val fabricDetail: String,
    val gsmWeight: String,
    val fitType: String,
    val careNotes: String,
    val badge: String? = null,
    val isHero: Boolean = false,
    val sizes: List<String> = listOf("S", "M", "L", "XL"),
    val colors: List<ColorVariant>,
    val description: String
)

enum class PaymentMethod(val id: String, val label: String, val subtitle: String) {
    UPI("upi", "UPI Instant Pay", "GPay, PhonePe, Paytm, BHIM"),
    CARD("card", "Credit / Debit Card", "Visa, Mastercard, RuPay"),
    COD("cod", "Cash on Delivery", "Pay when your parcel arrives")
}
