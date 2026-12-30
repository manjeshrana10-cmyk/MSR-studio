package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GarmentCatalog
import com.example.model.Garment
import com.example.model.GarmentCategory
import com.example.ui.components.GarmentStudioPhoto
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCategoryChip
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
fun HomeScreen(
    selectedCategory: GarmentCategory,
    wishlistIds: List<String>,
    onSelectCategory: (GarmentCategory) -> Unit,
    onOpenProduct: (String) -> Unit,
    onToggleWishlist: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenWishlist: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hero = GarmentCatalog.heroGarment
    val catalog = GarmentCatalog.items.filter { garment ->
        selectedCategory == GarmentCategory.ALL || garment.category == selectedCategory
    }
    val pairs = catalog.chunked(2)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Brand App Top Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(NeonIcePrimary)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AURA ATELIER",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                letterSpacing = 1.6.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = TextPrimary
                        )
                    }
                    Text(
                        text = "4K Glass Edition • New Season Drop",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonIceSoft.copy(alpha = 0.78f),
                        modifier = Modifier.padding(start = 17.dp, top = 2.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassHeaderIconButton(
                        icon = Icons.Outlined.Search,
                        contentDescription = "Search garments",
                        onClick = onOpenSearch,
                        testTag = "home_search_button"
                    )
                    Box {
                        GlassHeaderIconButton(
                            icon = Icons.Outlined.FavoriteBorder,
                            contentDescription = "Saved items",
                            onClick = onOpenWishlist,
                            testTag = "home_wishlist_button"
                        )
                        if (wishlistIds.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(NeonIcePrimary)
                                    .border(1.dp, Color(0xFF040914), CircleShape)
                            )
                        }
                    }
                }
            }
        }

        // Flagship 3D Floating Hero Showcase
        item {
            HeroShowcaseCard(
                garment = hero,
                onInspectClick = { onOpenProduct(hero.id) }
            )
        }

        // Value Proposition Frosted Strip
        item {
            ThickGlassCard(
                shape = RoundedCornerShape(22.dp),
                borderWidth = 1.4.dp,
                fillAlpha = 0.56f
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PromisePill(Icons.Outlined.ViewInAr, "3D Inspect")
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(22.dp)
                            .background(GlassRimBorder.copy(alpha = 0.25f))
                    )
                    PromisePill(Icons.Outlined.LocalShipping, "Free ₹4,999+")
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(22.dp)
                            .background(GlassRimBorder.copy(alpha = 0.25f))
                    )
                    PromisePill(Icons.Outlined.VerifiedUser, "Insured Pay")
                }
            }
        }

        // Category Filter Rail
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Curated Collection",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "${catalog.size} pieces",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonIceSoft.copy(alpha = 0.85f)
                    )
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(GarmentCategory.entries) { category ->
                        GlassCategoryChip(
                            label = category.label,
                            selected = selectedCategory == category,
                            onClick = { onSelectCategory(category) },
                            modifier = Modifier.testTag("cat_${category.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // Two-Column 4K Studio Garment Grid
        items(pairs, key = { row -> row.joinToString("_") { it.id } }) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { garment ->
                    GarmentGlassCard(
                        garment = garment,
                        isWishlisted = wishlistIds.contains(garment.id),
                        onClick = { onOpenProduct(garment.id) },
                        onToggleWishlist = { onToggleWishlist(garment.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun HeroShowcaseCard(
    garment: Garment,
    onInspectClick: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "heroFloat")
    val gentleTilt by infinite.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(3800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tilt"
    )

    ThickGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_garment_card"),
        shape = RoundedCornerShape(30.dp),
        borderWidth = 2.0.dp,
        glowStrength = 0.72f,
        fillAlpha = 0.62f,
        onClick = onInspectClick
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10.5f)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .graphicsLayer {
                        cameraDistance = 14f * density
                        rotationY = gentleTilt
                    }
            ) {
                GarmentStudioPhoto(
                    imageRes = garment.imageRes,
                    contentDescription = garment.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    Color.Transparent,
                                    Color(0xFF040B18).copy(alpha = 0.65f)
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassBadge(text = "4K STUDIO", leadingIcon = Icons.Rounded.AutoAwesome)
                    GlassBadge(text = "3D VIEW", leadingIcon = Icons.Outlined.ViewInAr)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, bottom = 18.dp, top = 4.dp)
            ) {
                Text(
                    text = "FLAGSHIP DROP • ${garment.gsmWeight}",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonIcePrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = garment.name,
                            style = MaterialTheme.typography.headlineLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = garment.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = GarmentCatalog.formatInr(garment.priceInr),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = GlassHighlight
                        )
                        Text(
                            text = GarmentCatalog.formatInr(garment.originalPriceInr),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                textDecoration = TextDecoration.LineThrough
                            ),
                            color = TextMuted
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                NeonGlassButton(
                    text = "Inspect in 3D & Shop",
                    leadingIcon = Icons.Outlined.ViewInAr,
                    onClick = onInspectClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hero_inspect_button")
                )
            }
        }
    }
}

@Composable
fun GarmentGlassCard(
    garment: Garment,
    isWishlisted: Boolean,
    onClick: () -> Unit,
    onToggleWishlist: () -> Unit,
    modifier: Modifier = Modifier
) {
    val discountPct = ((garment.originalPriceInr - garment.priceInr) * 100) / garment.originalPriceInr
    val firstColor = garment.colors.first()

    ThickGlassCard(
        modifier = modifier.testTag("garment_card_${garment.id}"),
        shape = RoundedCornerShape(24.dp),
        borderWidth = 1.5.dp,
        glowStrength = 0.18f,
        fillAlpha = 0.62f,
        onClick = onClick
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(3f / 3.7f)
                    .padding(7.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF06101F))
            ) {
                GarmentStudioPhoto(
                    imageRes = garment.imageRes,
                    contentDescription = garment.name,
                    tintHex = firstColor.tintHex,
                    tintAlpha = firstColor.tintAlpha,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                if (garment.badge != null) {
                    GlassBadge(
                        text = garment.badge,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                    )
                }

                // 48dp accessible wishlist button
                IconButton(
                    onClick = onToggleWishlist,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("wishlist_${garment.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF050E1D).copy(alpha = 0.70f))
                            .border(1.dp, GlassRimBorder.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isWishlisted) "Remove from wishlist" else "Save to wishlist",
                            tint = if (isWishlisted) NeonIcePrimary else GlassHighlight,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Subtle bottom glass rating chip
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF040B16).copy(alpha = 0.76f))
                        .border(1.dp, GlassRimBorder.copy(alpha = 0.25f), CircleShape)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = NeonIcePrimary,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "${garment.rating}",
                        style = MaterialTheme.typography.labelSmall,
                        color = GlassHighlight
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 12.dp)
            ) {
                Text(
                    text = garment.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = garment.subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 11.5.sp),
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = GarmentCatalog.formatInr(garment.priceInr),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = NeonIceSoft
                    )
                    Text(
                        text = "-$discountPct%",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = NeonAzure
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    garment.colors.take(3).forEach { variant ->
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(CircleShape)
                                .background(Color(variant.swatchHex))
                                .border(0.8.dp, GlassHighlight.copy(alpha = 0.45f), CircleShape)
                        )
                    }
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = garment.gsmWeight,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassHeaderIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = CircleShape,
        color = Color(0xFF10243D).copy(alpha = 0.72f),
        border = BorderStroke(1.4.dp, GlassRimBorder.copy(alpha = 0.42f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = GlassHighlight,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun PromisePill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = NeonIcePrimary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = GlassHighlight,
            maxLines = 1
        )
    }
}
