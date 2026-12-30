package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GarmentCatalog
import com.example.data.StoreRepository
import com.example.data.local.AuraDatabase
import com.example.data.local.CartItemEntity
import com.example.data.local.OrderEntity
import com.example.model.ColorVariant
import com.example.model.Garment
import com.example.model.GarmentCategory
import com.example.model.PaymentMethod
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class StoreTab(val label: String) {
    HOME("Home"),
    STUDIO("Studio"),
    BAG("Bag"),
    ORDERS("Orders")
}

enum class SortOption(val label: String) {
    FEATURED("Featured"),
    PRICE_ASC("Low to High"),
    PRICE_DESC("High to Low"),
    RATING("Top Rated")
}

sealed interface StoreOverlay {
    data object None : StoreOverlay
    data class ProductDetail(val garmentId: String) : StoreOverlay
    data object Checkout : StoreOverlay
    data class OrderReceipt(val order: OrderEntity) : StoreOverlay
}

data class CheckoutFormState(
    val fullName: String = "",
    val phone: String = "",
    val streetAddress: String = "",
    val city: String = "",
    val pincode: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.UPI,
    val upiId: String = "",
    val cardLast4: String = "",
    val promoInput: String = "",
    val appliedPromo: String? = null,
    val promoError: String? = null,
    val formError: String? = null,
    val isProcessing: Boolean = false
)

data class ExpressBuyItem(
    val garment: Garment,
    val size: String,
    val color: ColorVariant
)

data class StoreUiState(
    val activeTab: StoreTab = StoreTab.HOME,
    val overlay: StoreOverlay = StoreOverlay.None,
    val selectedCategory: GarmentCategory = GarmentCategory.ALL,
    val searchQuery: String = "",
    val sortOption: SortOption = SortOption.FEATURED,
    val wishlistOnly: Boolean = false,
    val expressBuyItem: ExpressBuyItem? = null,
    val checkoutForm: CheckoutFormState = CheckoutFormState(),
    val statusBanner: String? = null
)

class StoreViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: StoreRepository = StoreRepository(
        AuraDatabase.getInstance(application).storeDao()
    )

    private val _uiState = MutableStateFlow(StoreUiState())
    val uiState: StateFlow<StoreUiState> = _uiState.asStateFlow()

    val cartItems: StateFlow<List<CartItemEntity>> = repository.cartItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wishlistIds: StateFlow<List<String>> = repository.wishlistIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<OrderEntity>> = repository.orders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectTab(tab: StoreTab) {
        _uiState.update { it.copy(activeTab = tab, overlay = StoreOverlay.None, expressBuyItem = null) }
    }

    fun selectCategory(category: GarmentCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectSort(option: SortOption) {
        _uiState.update { it.copy(sortOption = option) }
    }

    fun toggleWishlistFilter() {
        _uiState.update { it.copy(wishlistOnly = !it.wishlistOnly) }
    }

    fun openProduct(garmentId: String) {
        _uiState.update { it.copy(overlay = StoreOverlay.ProductDetail(garmentId)) }
    }

    fun openSearchStudio() {
        _uiState.update {
            it.copy(activeTab = StoreTab.STUDIO, overlay = StoreOverlay.None, wishlistOnly = false)
        }
    }

    fun openWishlistStudio() {
        _uiState.update {
            it.copy(activeTab = StoreTab.STUDIO, overlay = StoreOverlay.None, wishlistOnly = true)
        }
    }

    fun navigateBackOverlay() {
        _uiState.update { state ->
            when (state.overlay) {
                is StoreOverlay.Checkout -> state.copy(
                    overlay = if (state.expressBuyItem != null) {
                        StoreOverlay.ProductDetail(state.expressBuyItem.garment.id)
                    } else {
                        StoreOverlay.None
                    },
                    expressBuyItem = null,
                    checkoutForm = state.checkoutForm.copy(formError = null, isProcessing = false)
                )
                is StoreOverlay.OrderReceipt -> state.copy(
                    overlay = StoreOverlay.None,
                    activeTab = StoreTab.ORDERS,
                    expressBuyItem = null
                )
                else -> state.copy(overlay = StoreOverlay.None)
            }
        }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    private fun showBanner(message: String) {
        _uiState.update { it.copy(statusBanner = message) }
    }

    fun toggleWishlist(garmentId: String) {
        val isSaved = wishlistIds.value.contains(garmentId)
        viewModelScope.launch {
            repository.toggleWishlist(garmentId, isSaved)
            showBanner(if (isSaved) "Removed from saved edits" else "Saved to your wishlist")
        }
    }

    fun addToBag(garment: Garment, size: String, color: ColorVariant) {
        viewModelScope.launch {
            repository.addOrIncrementCartItem(garment, size, color, 1)
            showBanner("${garment.name} ($size) added to bag")
        }
    }

    fun startExpressCheckout(garment: Garment, size: String, color: ColorVariant) {
        _uiState.update {
            it.copy(
                expressBuyItem = ExpressBuyItem(garment, size, color),
                overlay = StoreOverlay.Checkout,
                checkoutForm = it.checkoutForm.copy(formError = null, promoError = null)
            )
        }
    }

    fun startBagCheckout() {
        if (cartItems.value.isEmpty()) {
            showBanner("Add a piece to your bag first")
            return
        }
        _uiState.update {
            it.copy(
                expressBuyItem = null,
                overlay = StoreOverlay.Checkout,
                checkoutForm = it.checkoutForm.copy(formError = null, promoError = null)
            )
        }
    }

    fun updateCartQuantity(itemId: Int, newQty: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(itemId, newQty)
        }
    }

    fun removeCartItem(itemId: Int) {
        viewModelScope.launch {
            repository.removeCartItem(itemId)
        }
    }

    fun updateCheckoutForm(transform: (CheckoutFormState) -> CheckoutFormState) {
        _uiState.update { it.copy(checkoutForm = transform(it.checkoutForm)) }
    }

    fun applyPromoCode() {
        val code = _uiState.value.checkoutForm.promoInput.trim().uppercase()
        when (code) {
            "AURA15", "NEON500" -> _uiState.update {
                it.copy(
                    checkoutForm = it.checkoutForm.copy(
                        appliedPromo = code,
                        promoError = null
                    )
                )
            }
            "" -> _uiState.update {
                it.copy(checkoutForm = it.checkoutForm.copy(appliedPromo = null, promoError = "Enter AURA15 or NEON500"))
            }
            else -> _uiState.update {
                it.copy(checkoutForm = it.checkoutForm.copy(appliedPromo = null, promoError = "Invalid code. Try AURA15 or NEON500"))
            }
        }
    }

    fun removePromoCode() {
        _uiState.update {
            it.copy(checkoutForm = it.checkoutForm.copy(appliedPromo = null, promoInput = "", promoError = null))
        }
    }

    fun computeSubtotal(useExpress: Boolean): Int {
        return if (useExpress) {
            _uiState.value.expressBuyItem?.garment?.priceInr ?: 0
        } else {
            cartItems.value.sumOf { it.priceInr * it.quantity }
        }
    }

    fun computeDiscount(subtotal: Int, promo: String?): Int {
        return when (promo) {
            "AURA15" -> (subtotal * 0.15f).toInt()
            "NEON500" -> if (subtotal >= 2500) 500 else 0
            else -> 0
        }
    }

    fun computeDeliveryFee(subtotal: Int): Int {
        return if (subtotal == 0 || subtotal >= 4999) 0 else 199
    }

    fun confirmAndPlaceOrder() {
        val state = _uiState.value
        val form = state.checkoutForm
        val express = state.expressBuyItem

        val name = form.fullName.trim()
        val phone = form.phone.trim()
        val street = form.streetAddress.trim()
        val city = form.city.trim()
        val pin = form.pincode.trim()

        if (name.length < 2) {
            updateCheckoutForm { it.copy(formError = "Please enter your full name.") }
            return
        }
        if (phone.length < 10) {
            updateCheckoutForm { it.copy(formError = "Enter a valid 10-digit mobile number.") }
            return
        }
        if (street.length < 5 || city.length < 2 || pin.length < 6) {
            updateCheckoutForm { it.copy(formError = "Complete your street address, city, and 6-digit PIN code.") }
            return
        }
        if (form.paymentMethod == PaymentMethod.UPI && form.upiId.isNotBlank() && !form.upiId.contains("@")) {
            updateCheckoutForm { it.copy(formError = "Enter a valid UPI ID (example@upi) or leave blank for app pay.") }
            return
        }

        val lineItems = if (express != null) {
            listOf(
                CartItemEntity(
                    garmentId = express.garment.id,
                    name = express.garment.name,
                    subtitle = express.garment.subtitle,
                    imageRes = express.garment.imageRes,
                    priceInr = express.garment.priceInr,
                    selectedSize = express.size,
                    colorName = express.color.name,
                    colorHex = express.color.swatchHex,
                    tintHex = express.color.tintHex,
                    tintAlpha = express.color.tintAlpha,
                    quantity = 1
                )
            )
        } else {
            cartItems.value
        }

        if (lineItems.isEmpty()) {
            updateCheckoutForm { it.copy(formError = "Your bag is empty.") }
            return
        }

        val subtotal = lineItems.sumOf { it.priceInr * it.quantity }
        val discount = computeDiscount(subtotal, form.appliedPromo)
        val delivery = computeDeliveryFee(subtotal)
        val total = (subtotal - discount + delivery).coerceAtLeast(0)
        val orderCode = "AUR-${Random.nextInt(10000, 99999)}"
        val summary = lineItems.joinToString(" • ") {
            "${it.name} (${it.selectedSize}, x${it.quantity})"
        }
        val paymentLabel = when (form.paymentMethod) {
            PaymentMethod.UPI -> if (form.upiId.isNotBlank()) "UPI (${form.upiId.trim()})" else "UPI Instant Pay"
            PaymentMethod.CARD -> if (form.cardLast4.length == 4) "Card •••• ${form.cardLast4}" else "Credit / Debit Card"
            PaymentMethod.COD -> "Cash on Delivery"
        }

        updateCheckoutForm { it.copy(formError = null, isProcessing = true) }

        viewModelScope.launch {
            delay(1150)
            val savedOrder = repository.placeOrder(
                order = OrderEntity(
                    orderCode = orderCode,
                    status = if (form.paymentMethod == PaymentMethod.COD) "Confirmed (COD)" else "Paid & Confirmed",
                    itemCount = lineItems.sumOf { it.quantity },
                    primaryImageRes = lineItems.first().imageRes,
                    itemsSummary = summary,
                    customerName = name,
                    phone = phone,
                    shippingAddress = "$street, $city - $pin",
                    paymentMethod = paymentLabel,
                    subtotalInr = subtotal,
                    discountInr = discount,
                    deliveryFeeInr = delivery,
                    totalInr = total,
                    promoCode = form.appliedPromo
                ),
                clearBag = express == null
            )

            _uiState.update {
                it.copy(
                    overlay = StoreOverlay.OrderReceipt(savedOrder),
                    expressBuyItem = null,
                    checkoutForm = it.checkoutForm.copy(
                        isProcessing = false,
                        appliedPromo = null,
                        promoInput = "",
                        promoError = null,
                        formError = null
                    )
                )
            }
        }
    }

    fun openOrderReceipt(order: OrderEntity) {
        _uiState.update { it.copy(overlay = StoreOverlay.OrderReceipt(order)) }
    }

    fun filteredGarments(
        category: GarmentCategory,
        query: String,
        sort: SortOption,
        wishlistOnly: Boolean,
        savedIds: List<String>
    ): List<Garment> {
        val normalized = query.trim().lowercase()
        val base = GarmentCatalog.items.filter { garment ->
            val catMatch = category == GarmentCategory.ALL || garment.category == category
            val wishMatch = !wishlistOnly || savedIds.contains(garment.id)
            val queryMatch = normalized.isEmpty() ||
                garment.name.lowercase().contains(normalized) ||
                garment.subtitle.lowercase().contains(normalized) ||
                garment.category.label.lowercase().contains(normalized) ||
                garment.fabricDetail.lowercase().contains(normalized)
            catMatch && wishMatch && queryMatch
        }
        return when (sort) {
            SortOption.FEATURED -> base
            SortOption.PRICE_ASC -> base.sortedBy { it.priceInr }
            SortOption.PRICE_DESC -> base.sortedByDescending { it.priceInr }
            SortOption.RATING -> base.sortedByDescending { it.rating }
        }
    }
}
