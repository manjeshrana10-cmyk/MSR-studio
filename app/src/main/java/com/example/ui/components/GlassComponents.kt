package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.FrostedGlassBottom
import com.example.ui.theme.FrostedGlassTop
import com.example.ui.theme.GlassHighlight
import com.example.ui.theme.GlassRimBorder
import com.example.ui.theme.MidnightDeep
import com.example.ui.theme.NeonAzure
import com.example.ui.theme.NeonCyanGlow
import com.example.ui.theme.NeonIcePrimary
import com.example.ui.theme.NeonIceSoft
import com.example.ui.theme.ObsidianVoid

/**
 * Full-bleed atmospheric obsidian canvas illuminated by soft neon-blue light pools
 * so thick frosted-glass surfaces naturally refract glowing depth.
 */
@Composable
fun ObsidianGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ObsidianVoid, MidnightDeep, Color(0xFF030812))
                )
            )
            .drawBehind {
                // Upper-right soft neon ice orb
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            NeonIcePrimary.copy(alpha = 0.22f),
                            NeonAzure.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.92f, size.height * 0.08f),
                        radius = size.width * 0.95f
                    ),
                    center = Offset(size.width * 0.92f, size.height * 0.08f),
                    radius = size.width * 0.95f
                )
                // Mid-left diffused ambient cyan pool
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            NeonCyanGlow.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.08f, size.height * 0.42f),
                        radius = size.width * 0.85f
                    ),
                    center = Offset(size.width * 0.08f, size.height * 0.42f),
                    radius = size.width * 0.85f
                )
                // Bottom soft neon horizon glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            NeonAzure.copy(alpha = 0.18f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.52f, size.height * 0.96f),
                        radius = size.width * 0.9f
                    ),
                    center = Offset(size.width * 0.52f, size.height * 0.96f),
                    radius = size.width * 0.9f
                )
            },
        content = content
    )
}

/**
 * Thick architectural frosted-glass panel with multi-stop specular bevel border
 * and soft neon ice-blue rim refraction.
 */
@Composable
fun ThickGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(26.dp),
    borderWidth: Dp = 1.6.dp,
    glowStrength: Float = 0.0f,
    onClick: (() -> Unit)? = null,
    fillAlpha: Float = 0.68f,
    content: @Composable BoxScope.() -> Unit
) {
    val rimBrush = remember(glowStrength) {
        Brush.linearGradient(
            colors = listOf(
                GlassHighlight.copy(alpha = (0.48f + glowStrength * 0.25f).coerceAtMost(0.85f)),
                GlassRimBorder.copy(alpha = (0.28f + glowStrength * 0.30f).coerceAtMost(0.75f)),
                Color.White.copy(alpha = 0.07f),
                NeonIcePrimary.copy(alpha = (0.22f + glowStrength * 0.28f).coerceAtMost(0.65f))
            )
        )
    }

    val fillBrush = remember(fillAlpha) {
        Brush.verticalGradient(
            colors = listOf(
                FrostedGlassTop.copy(alpha = fillAlpha),
                FrostedGlassBottom.copy(alpha = (fillAlpha + 0.10f).coerceAtMost(0.92f))
            )
        )
    }

    val baseMod = modifier
        .then(
            if (glowStrength > 0f) {
                Modifier.shadow(
                    elevation = (10f * glowStrength).dp,
                    shape = shape,
                    ambientColor = NeonIcePrimary.copy(alpha = 0.45f * glowStrength),
                    spotColor = NeonIcePrimary.copy(alpha = 0.55f * glowStrength)
                )
            } else {
                Modifier
            }
        )
        .clip(shape)
        .background(fillBrush)
        .border(BorderStroke(borderWidth, rimBrush), shape)
        .drawBehind {
            // Subtle top inner glass specular sheen
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        GlassHighlight.copy(alpha = 0.28f),
                        Color.Transparent
                    )
                ),
                start = Offset(24f, 2f),
                end = Offset(size.width - 24f, 2f),
                strokeWidth = 2.5f
            )
        }

    val interactiveMod = if (onClick != null) {
        baseMod.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(color = NeonIceSoft.copy(alpha = 0.35f)),
            role = Role.Button,
            onClick = onClick
        )
    } else {
        baseMod
    }

    Box(modifier = interactiveMod, content = content)
}

@Composable
fun GlassBadge(
    text: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    accentColor: Color = NeonIcePrimary
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = Color(0xFF0A1F38).copy(alpha = 0.78f),
        border = BorderStroke(
            width = 1.2.dp,
            brush = Brush.horizontalGradient(
                listOf(accentColor.copy(alpha = 0.75f), GlassHighlight.copy(alpha = 0.35f))
            )
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = GlassHighlight,
                maxLines = 1
            )
        }
    }
}

@Composable
fun NeonGlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    isSecondary: Boolean = false
) {
    val shape = RoundedCornerShape(18.dp)
    val bgBrush = if (!enabled) {
        Brush.horizontalGradient(listOf(Color(0xFF1A2838), Color(0xFF14202E)))
    } else if (isSecondary) {
        Brush.horizontalGradient(
            listOf(
                Color(0xFF132A45).copy(alpha = 0.85f),
                Color(0xFF0E2138).copy(alpha = 0.90f)
            )
        )
    } else {
        Brush.horizontalGradient(
            listOf(
                Color(0xFF56C6FF),
                Color(0xFF7BE0FF),
                Color(0xFF3FA8FF)
            )
        )
    }
    val borderBrush = if (isSecondary) {
        Brush.linearGradient(
            listOf(GlassHighlight.copy(alpha = 0.55f), NeonIcePrimary.copy(alpha = 0.35f))
        )
    } else {
        Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.85f), NeonIcePrimary.copy(alpha = 0.65f))
        )
    }
    val contentColor = when {
        !enabled -> Color(0xFF6B849E)
        isSecondary -> GlassHighlight
        else -> Color(0xFF021628)
    }

    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .then(
                if (enabled && !isSecondary) {
                    Modifier.shadow(
                        elevation = 14.dp,
                        shape = shape,
                        ambientColor = NeonIcePrimary.copy(alpha = 0.5f),
                        spotColor = NeonAzure.copy(alpha = 0.6f)
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .background(bgBrush)
            .border(BorderStroke(1.5.dp, borderBrush), shape)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = if (isSecondary) NeonIceSoft else Color.White),
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun GlassCategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) NeonIcePrimary.copy(alpha = 0.24f) else FrostedGlassTop.copy(alpha = 0.42f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "chipBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) NeonIcePrimary.copy(alpha = 0.85f) else GlassRimBorder.copy(alpha = 0.24f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "chipBorder"
    )
    val borderWidth by animateDpAsState(
        targetValue = if (selected) 1.6.dp else 1.2.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "chipWidth"
    )

    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = NeonIceSoft),
                role = Role.Tab,
                onClick = onClick
            ),
        shape = CircleShape,
        color = bgColor,
        border = BorderStroke(borderWidth, borderColor)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) GlassHighlight else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
