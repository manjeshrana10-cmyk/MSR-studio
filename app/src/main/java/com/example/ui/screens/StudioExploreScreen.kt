package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.unit.dp
import com.example.model.Garment
import com.example.model.GarmentCategory
import com.example.ui.SortOption
import com.example.ui.components.GlassCategoryChip
import com.example.ui.components.ThickGlassCard
import com.example.ui.theme.GlassHighlight
import com.example.ui.theme.GlassRimBorder
import com.example.ui.theme.NeonIcePrimary
import com.example.ui.theme.NeonIceSoft
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun StudioExploreScreen(
    garments: List<Garment>,
    selectedCategory: GarmentCategory,
    searchQuery: String,
    sortOption: SortOption,
    wishlistOnly: Boolean,
    wishlistIds: List<String>,
    onSearchChange: (String) -> Unit,
    onSelectCategory: (GarmentCategory) -> Unit,
    onSelectSort: (SortOption) -> Unit,
    onToggleWishlistFilter: () -> Unit,
    onOpenProduct: (String) -> Unit,
    onToggleWishlist: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val pairs = garments.chunked(2)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (wishlistOnly) "Saved Studio Edits" else "4K Studio Catalog",
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "${garments.size} garments available",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                Surface(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleWishlistFilter)
                        .testTag("filter_wishlist_toggle"),
                    shape = CircleShape,
                    color = if (wishlistOnly) NeonIcePrimary.copy(alpha = 0.25f) else Color(0xFF0E2038).copy(alpha = 0.72f),
                    border = BorderStroke(
                        1.4.dp,
                        if (wishlistOnly) NeonIcePrimary else GlassRimBorder.copy(alpha = 0.35f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (wishlistOnly) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Filter saved items",
                            tint = if (wishlistOnly) NeonIcePrimary else GlassHighlight,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Saved (${wishlistIds.size})",
                            style = MaterialTheme.typography.labelMedium,
                            color = GlassHighlight
                        )
                    }
                }
            }
        }

        // Frosted Search Bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = {
                    Text("Search blazer, silk, bomber, hoodie...", color = TextMuted)
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = NeonIcePrimary
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Clear search",
                                tint = TextSecondary
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonIcePrimary,
                    unfocusedBorderColor = GlassRimBorder.copy(alpha = 0.32f),
                    focusedContainerColor = Color(0xFF0F223B).copy(alpha = 0.72f),
                    unfocusedContainerColor = Color(0xFF0B1A30).copy(alpha = 0.62f),
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = NeonIcePrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("studio_search_input")
            )
        }

        // Categories
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(GarmentCategory.entries) { category ->
                    GlassCategoryChip(
                        label = category.label,
                        selected = selectedCategory == category,
                        onClick = { onSelectCategory(category) }
                    )
                }
            }
        }

        // Sort Selector
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = null,
                    tint = NeonIceSoft,
                    modifier = Modifier.size(16.dp)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SortOption.entries) { option ->
                        val selected = option == sortOption
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSelectSort(option) }
                                .testTag("sort_${option.name.lowercase()}"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) NeonIcePrimary.copy(alpha = 0.22f) else Color.Transparent,
                            border = BorderStroke(
                                1.dp,
                                if (selected) NeonIcePrimary.copy(alpha = 0.75f) else GlassRimBorder.copy(alpha = 0.20f)
                            )
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = option.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) GlassHighlight else TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        if (garments.isEmpty()) {
            item {
                ThickGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 18.dp),
                    shape = RoundedCornerShape(26.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = if (wishlistOnly) Icons.Outlined.FavoriteBorder else Icons.Outlined.Search,
                            contentDescription = null,
                            tint = NeonIcePrimary,
                            modifier = Modifier.size(38.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (wishlistOnly) "No saved garments yet" else "No matching pieces found",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (wishlistOnly) {
                                "Tap the heart icon on any 4K piece to bookmark it here."
                            } else {
                                "Try clearing your search term or switching categories."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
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
}
