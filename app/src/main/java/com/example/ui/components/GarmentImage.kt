package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage

/**
 * Loads bundled 4K photorealistic garment photography asynchronously via Coil,
 * applying an optional soft color-grade glaze when switching garment color swatches.
 */
@Composable
fun GarmentStudioPhoto(
    @DrawableRes imageRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    tintHex: Long = 0xFF000000,
    tintAlpha: Float = 0.0f
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(imageRes)
    } else {
        null
    }

    Box(modifier = modifier) {
        AsyncImage(
            model = imageRes,
            contentDescription = contentDescription,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = contentScale,
            colorFilter = if (tintAlpha > 0.01f) {
                ColorFilter.tint(
                    color = Color(tintHex).copy(alpha = (tintAlpha * 0.48f).coerceIn(0f, 0.25f)),
                    blendMode = BlendMode.SrcAtop
                )
            } else {
                null
            },
            modifier = Modifier.fillMaxSize()
        )
        if (tintAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(tintHex).copy(alpha = (tintAlpha * 0.35f).coerceIn(0f, 0.16f)))
            )
        }
    }
}
