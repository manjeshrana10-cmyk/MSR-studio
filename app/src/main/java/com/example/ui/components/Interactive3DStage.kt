package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GlassHighlight
import com.example.ui.theme.GlassRimBorder
import com.example.ui.theme.NeonAzure
import com.example.ui.theme.NeonIcePrimary
import com.example.ui.theme.NeonIceSoft

private enum class ViewAngle(val label: String, val yaw: Float, val pitch: Float, val zoom: Float) {
    FRONT("Front", 0f, 0f, 1.0f),
    LEFT("Angle L", -18f, 4f, 1.06f),
    RIGHT("Angle R", 18f, -3f, 1.06f),
    MACRO("4K Weave", 0f, 6f, 1.75f)
}

/**
 * Interactive 3D perspective studio garment stage supporting touch drag tilt,
 * specular glass light sweep, double-tap 4K weave zoom, angle presets, and gentle auto-float.
 */
@Composable
fun Interactive3DGarmentStage(
    @DrawableRes imageRes: Int,
    garmentName: String,
    tintHex: Long,
    tintAlpha: Float,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var targetYaw by remember { mutableFloatStateOf(0f) }
    var targetPitch by remember { mutableFloatStateOf(0f) }
    var targetZoom by remember { mutableFloatStateOf(1.0f) }
    var autoFloat by remember { mutableStateOf(true) }
    var activePreset by remember { mutableStateOf(ViewAngle.FRONT) }

    val infiniteTransition = rememberInfiniteTransition(label = "orbit")
    val ambientFloatY by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY"
    )
    val ambientYaw by infiniteTransition.animateFloat(
        initialValue = -9f,
        targetValue = 9f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ambientYaw"
    )
    val sheenProgress by infiniteTransition.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sheen"
    )

    val animatedYaw by animateFloatAsState(
        targetValue = targetYaw + if (autoFloat && targetZoom <= 1.15f) ambientYaw else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
        label = "yaw"
    )
    val animatedPitch by animateFloatAsState(
        targetValue = targetPitch,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
        label = "pitch"
    )
    val animatedZoom by animateFloatAsState(
        targetValue = targetZoom,
        animationSpec = spring(dampingRatio = 0.76f, stiffness = Spring.StiffnessMediumLow),
        label = "zoom"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(370.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF102845),
                            Color(0xFF061121),
                            Color(0xFF030812)
                        )
                    )
                )
                .border(
                    BorderStroke(
                        width = 1.8.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                GlassHighlight.copy(alpha = 0.65f),
                                NeonIcePrimary.copy(alpha = 0.35f),
                                Color.White.copy(alpha = 0.08f),
                                NeonAzure.copy(alpha = 0.45f)
                            )
                        )
                    ),
                    RoundedCornerShape(30.dp)
                )
                .pointerInput(Unit) {
                    detectTapGestures(
                        onDoubleTap = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            if (targetZoom > 1.3f) {
                                targetZoom = 1.0f
                                targetYaw = 0f
                                targetPitch = 0f
                                activePreset = ViewAngle.FRONT
                            } else {
                                targetZoom = 1.75f
                                autoFloat = false
                                activePreset = ViewAngle.MACRO
                            }
                        }
                    )
                }
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = {
                            autoFloat = false
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            targetYaw = (targetYaw + dragAmount.x * 0.22f).coerceIn(-28f, 28f)
                            targetPitch = (targetPitch - dragAmount.y * 0.16f).coerceIn(-18f, 18f)
                        }
                    )
                }
                .testTag("garment_3d_stage"),
            contentAlignment = Alignment.Center
        ) {
            // Subtle neon blue studio plinth glow beneath the floating garment
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 26.dp)
                    .width(210.dp)
                    .height(28.dp)
                    .graphicsLayer {
                        translationX = animatedYaw * 1.4f
                        scaleX = 1f + (animatedZoom - 1f) * 0.18f
                    }
                    .background(
                        Brush.radialGradient(
                            listOf(
                                NeonIcePrimary.copy(alpha = 0.42f),
                                NeonAzure.copy(alpha = 0.12f),
                                Color.Transparent
                            )
                        ),
                        shape = CircleShape
                    )
            )

            // 3D tilted photorealistic garment card
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp)
                    .graphicsLayer {
                        cameraDistance = 14f * density
                        rotationY = animatedYaw
                        rotationX = animatedPitch
                        scaleX = animatedZoom
                        scaleY = animatedZoom
                        translationY = if (autoFloat && targetZoom <= 1.15f) ambientFloatY else 0f
                    }
                    .clip(RoundedCornerShape(22.dp))
                    .drawWithContent {
                        drawContent()
                        // Specular frosted glass sweep reacting to tilt angle
                        val xShift = (sheenProgress + animatedYaw / 40f) * size.width
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    NeonIceSoft.copy(alpha = 0.11f),
                                    Color.White.copy(alpha = 0.16f),
                                    Color.Transparent
                                ),
                                start = Offset(xShift - 180f, 0f),
                                end = Offset(xShift + 180f, size.height)
                            )
                        )
                    }
            ) {
                GarmentStudioPhoto(
                    imageRes = imageRes,
                    contentDescription = "$garmentName 3D interactive studio view",
                    contentScale = ContentScale.Crop,
                    tintHex = tintHex,
                    tintAlpha = tintAlpha,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Top-left 4K + 3D status badges
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlassBadge(text = "4K STUDIO", leadingIcon = Icons.Rounded.AutoAwesome)
                GlassBadge(
                    text = if (targetZoom > 1.3f) "1.8x WEAVE" else "3D TILT",
                    leadingIcon = if (targetZoom > 1.3f) Icons.Outlined.ZoomIn else Icons.Outlined.ViewInAr
                )
            }

            // Top-right auto-float play/pause toggle
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable {
                        autoFloat = !autoFloat
                        if (autoFloat) {
                            targetYaw = 0f
                            targetPitch = 0f
                        }
                    }
                    .testTag("toggle_auto_float"),
                shape = CircleShape,
                color = Color(0xFF0A1F38).copy(alpha = 0.72f),
                border = BorderStroke(1.2.dp, GlassRimBorder.copy(alpha = 0.45f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (autoFloat) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (autoFloat) "Pause 3D motion" else "Play 3D motion",
                        tint = NeonIceSoft,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Bottom subtle drag hint
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF040B16).copy(alpha = 0.72f))
                    .border(BorderStroke(1.dp, GlassRimBorder.copy(alpha = 0.30f)), CircleShape)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.TouchApp,
                    contentDescription = null,
                    tint = NeonIcePrimary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Drag to rotate • Double-tap 4K zoom",
                    style = MaterialTheme.typography.labelSmall,
                    color = GlassHighlight.copy(alpha = 0.9f)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Camera angle preset pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ViewAngle.entries.forEach { preset ->
                val selected = activePreset == preset
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            activePreset = preset
                            targetYaw = preset.yaw
                            targetPitch = preset.pitch
                            targetZoom = preset.zoom
                            autoFloat = preset == ViewAngle.FRONT
                        }
                        .testTag("angle_${preset.name.lowercase()}"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) NeonIcePrimary.copy(alpha = 0.24f) else Color(0xFF0B1A30).copy(alpha = 0.65f),
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) NeonIcePrimary.copy(alpha = 0.85f) else GlassRimBorder.copy(alpha = 0.24f)
                    )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = preset.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) GlassHighlight else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
