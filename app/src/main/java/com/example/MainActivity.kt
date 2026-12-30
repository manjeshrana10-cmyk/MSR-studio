package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.GarmentCatalog
import com.example.ui.StoreOverlay
import com.example.ui.StoreTab
import com.example.ui.StoreViewModel
import com.example.ui.components.ObsidianGlassBackdrop
import com.example.ui.components.ThickGlassCard
import com.example.ui.screens.BagScreen
import com.example.ui.screens.CheckoutScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrderReceiptScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.StudioExploreScreen
import com.example.ui.theme.AuraAtelierTheme
import com.example.ui.theme.GlassHighlight
import com.example.ui.theme.GlassRimBorder
import com.example.ui.theme.NeonAzure
import com.example.ui.theme.NeonIcePrimary
import com.example.ui.theme.NeonIceSoft
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AuraAtelierTheme {
                AuraAtelierApp()
            }
        }
    }
}

@Composable
fun AuraAtelierApp(viewModel: StoreViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val wishlistIds by viewModel.wishlistIds.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()

    val bagCount = remember(cartItems) { cartItems.sumOf { it.quantity } }

    LaunchedEffect(uiState.statusBanner) {
        if (uiState.statusBanner != null) {
            delay(2300)
            viewModel.clearStatusBanner()
        }
    }

    ObsidianGlassBackdrop {
        // Main tab layer vs full-screen overlay layer
        AnimatedContent(
            targetState = uiState.overlay,
            transitionSpec = {
                (fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
                    slideInVertically { it / 16 }) togetherWith
                    (fadeOut(spring(stiffness = Spring.StiffnessMedium)))
            },
            label = "overlayTransition"
        ) { overlay ->
            when (overlay) {
                is StoreOverlay.ProductDetail -> {
                    val garment = GarmentCatalog.findById(overlay.garmentId) ?: GarmentCatalog.heroGarment
                    ProductDetailScreen(
                        garment = garment,
                        isWishlisted = wishlistIds.contains(garment.id),
                        onBack = { viewModel.navigateBackOverlay() },
                        onToggleWishlist = { viewModel.toggleWishlist(garment.id) },
                        onAddToBag = { size, color -> viewModel.addToBag(garment, size, color) },
                        onExpressCheckout = { size, color -> viewModel.startExpressCheckout(garment, size, color) }
                    )
                }

                is StoreOverlay.Checkout -> {
                    val useExpress = uiState.expressBuyItem != null
                    val subtotal = viewModel.computeSubtotal(useExpress)
                    val discount = viewModel.computeDiscount(subtotal, uiState.checkoutForm.appliedPromo)
                    val delivery = viewModel.computeDeliveryFee(subtotal)
                    CheckoutScreen(
                        form = uiState.checkoutForm,
                        expressBuyItem = uiState.expressBuyItem,
                        subtotal = subtotal,
                        discount = discount,
                        deliveryFee = delivery,
                        onBack = { viewModel.navigateBackOverlay() },
                        onUpdateForm = { viewModel.updateCheckoutForm(it) },
                        onApplyPromo = { viewModel.applyPromoCode() },
                        onRemovePromo = { viewModel.removePromoCode() },
                        onConfirmOrder = { viewModel.confirmAndPlaceOrder() }
                    )
                }

                is StoreOverlay.OrderReceipt -> {
                    OrderReceiptScreen(
                        order = overlay.order,
                        onViewOrders = { viewModel.navigateBackOverlay() },
                        onContinueShopping = { viewModel.selectTab(StoreTab.HOME) }
                    )
                }

                is StoreOverlay.None -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AnimatedContent(
                            targetState = uiState.activeTab,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding(),
                            label = "tabTransition"
                        ) { tab ->
                            when (tab) {
                                StoreTab.HOME -> HomeScreen(
                                    selectedCategory = uiState.selectedCategory,
                                    wishlistIds = wishlistIds,
                                    onSelectCategory = { viewModel.selectCategory(it) },
                                    onOpenProduct = { viewModel.openProduct(it) },
                                    onToggleWishlist = { viewModel.toggleWishlist(it) },
                                    onOpenSearch = { viewModel.openSearchStudio() },
                                    onOpenWishlist = { viewModel.openWishlistStudio() }
                                )

                                StoreTab.STUDIO -> StudioExploreScreen(
                                    garments = viewModel.filteredGarments(
                                        category = uiState.selectedCategory,
                                        query = uiState.searchQuery,
                                        sort = uiState.sortOption,
                                        wishlistOnly = uiState.wishlistOnly,
                                        savedIds = wishlistIds
                                    ),
                                    selectedCategory = uiState.selectedCategory,
                                    searchQuery = uiState.searchQuery,
                                    sortOption = uiState.sortOption,
                                    wishlistOnly = uiState.wishlistOnly,
                                    wishlistIds = wishlistIds,
                                    onSearchChange = { viewModel.updateSearchQuery(it) },
                                    onSelectCategory = { viewModel.selectCategory(it) },
                                    onSelectSort = { viewModel.selectSort(it) },
                                    onToggleWishlistFilter = { viewModel.toggleWishlistFilter() },
                                    onOpenProduct = { viewModel.openProduct(it) },
                                    onToggleWishlist = { viewModel.toggleWishlist(it) }
                                )

                                StoreTab.BAG -> BagScreen(
                                    items = cartItems,
                                    onIncrement = { viewModel.updateCartQuantity(it.id, it.quantity + 1) },
                                    onDecrement = { viewModel.updateCartQuantity(it.id, it.quantity - 1) },
                                    onRemove = { viewModel.removeCartItem(it.id) },
                                    onOpenProduct = { viewModel.openProduct(it) },
                                    onProceedToCheckout = { viewModel.startBagCheckout() },
                                    onExploreClick = { viewModel.selectTab(StoreTab.STUDIO) }
                                )

                                StoreTab.ORDERS -> OrdersScreen(
                                    orders = orders,
                                    onOpenReceipt = { viewModel.openOrderReceipt(it) },
                                    onExploreClick = { viewModel.selectTab(StoreTab.HOME) }
                                )
                            }
                        }

                        // Floating Thick Frosted-Glass Bottom Navigation Pill
                        FloatingGlassNavBar(
                            activeTab = uiState.activeTab,
                            bagCount = bagCount,
                            onSelectTab = { viewModel.selectTab(it) },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(horizontal = 18.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }

        // Subtle Floating Neon Glass Toast Banner
        AnimatedVisibility(
            visible = uiState.statusBanner != null,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 12.dp, start = 24.dp, end = 24.dp)
        ) {
            uiState.statusBanner?.let { message ->
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF0A223D).copy(alpha = 0.92f),
                    border = BorderStroke(
                        1.4.dp,
                        Brush.horizontalGradient(listOf(NeonIcePrimary, NeonAzure.copy(alpha = 0.6f)))
                    ),
                    shadowElevation = 10.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(NeonIcePrimary)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = message,
                            style = MaterialTheme.typography.labelLarge,
                            color = GlassHighlight
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FloatingGlassNavBar(
    activeTab: StoreTab,
    bagCount: Int,
    onSelectTab: (StoreTab) -> Unit,
    modifier: Modifier = Modifier
) {
    ThickGlassCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        borderWidth = 1.8.dp,
        glowStrength = 0.42f,
        fillAlpha = 0.80f
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassNavItem(
                label = StoreTab.HOME.label,
                selected = activeTab == StoreTab.HOME,
                selectedIcon = Icons.Rounded.Home,
                unselectedIcon = Icons.Outlined.Home,
                onClick = { onSelectTab(StoreTab.HOME) },
                testTag = "nav_home",
                modifier = Modifier.weight(1f)
            )
            GlassNavItem(
                label = StoreTab.STUDIO.label,
                selected = activeTab == StoreTab.STUDIO,
                selectedIcon = Icons.Rounded.GridView,
                unselectedIcon = Icons.Outlined.GridView,
                onClick = { onSelectTab(StoreTab.STUDIO) },
                testTag = "nav_studio",
                modifier = Modifier.weight(1f)
            )
            GlassNavItem(
                label = StoreTab.BAG.label,
                selected = activeTab == StoreTab.BAG,
                selectedIcon = Icons.Rounded.ShoppingBag,
                unselectedIcon = Icons.Outlined.ShoppingBag,
                badgeCount = bagCount,
                onClick = { onSelectTab(StoreTab.BAG) },
                testTag = "nav_bag",
                modifier = Modifier.weight(1f)
            )
            GlassNavItem(
                label = StoreTab.ORDERS.label,
                selected = activeTab == StoreTab.ORDERS,
                selectedIcon = Icons.Rounded.ReceiptLong,
                unselectedIcon = Icons.Outlined.ReceiptLong,
                onClick = { onSelectTab(StoreTab.ORDERS) },
                testTag = "nav_orders",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun GlassNavItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    badgeCount: Int = 0
) {
    Column(
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(22.dp))
            .then(
                if (selected) {
                    Modifier
                        .background(NeonIcePrimary.copy(alpha = 0.20f))
                        .border(1.2.dp, NeonIcePrimary.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
                } else {
                    Modifier
                }
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = NeonIceSoft),
                role = Role.Tab,
                onClick = onClick
            )
            .padding(vertical = 6.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = label,
                tint = if (selected) NeonIcePrimary else TextSecondary,
                modifier = Modifier.size(22.dp)
            )
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 8.dp, y = (-4).dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(NeonIcePrimary)
                        .border(1.dp, Color(0xFF040B16), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (badgeCount > 9) "9+" else "$badgeCount",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF021628)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) GlassHighlight else TextSecondary,
            maxLines = 1
        )
    }
}
