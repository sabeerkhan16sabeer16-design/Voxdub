package com.example.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Frosted Glass Colors
val GlassFillDark = Color(0xFF1E293B).copy(alpha = 0.55f)
val GlassFillLight = Color.White.copy(alpha = 0.07f)
val GlassFillAccent = Color(0xFF4F46E5).copy(alpha = 0.18f)

val GlassBorderBrush = Brush.linearGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.22f),
        Color.White.copy(alpha = 0.06f)
    )
)

val GlassBorderActiveBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xFF818CF8),
        Color(0xFF38BDF8),
        Color(0xFFC084FC)
    )
)

val GlassBorderSubtle = Color.White.copy(alpha = 0.12f)

// Reusable Ambient Background for Frosted Glass depth
@Composable
fun FrostedGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .background(Color(0xFF0F172A))
            .drawBehind {
                // Top-Left Glowing Indigo Ambient Orb
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF4F46E5).copy(alpha = 0.35f),
                            Color(0xFF4F46E5).copy(alpha = 0.10f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.1f, size.height * 0.08f),
                        radius = size.width * 0.7f
                    ),
                    center = Offset(size.width * 0.1f, size.height * 0.08f),
                    radius = size.width * 0.7f
                )

                // Mid-Right Glowing Purple Ambient Orb
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF9333EA).copy(alpha = 0.28f),
                            Color(0xFF9333EA).copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.95f, size.height * 0.45f),
                        radius = size.width * 0.75f
                    ),
                    center = Offset(size.width * 0.95f, size.height * 0.45f),
                    radius = size.width * 0.75f
                )

                // Bottom-Left Glowing Cyan/Blue Ambient Orb
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF0284C7).copy(alpha = 0.25f),
                            Color(0xFF0284C7).copy(alpha = 0.05f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.25f, size.height * 0.85f),
                        radius = size.width * 0.65f
                    ),
                    center = Offset(size.width * 0.25f, size.height * 0.85f),
                    radius = size.width * 0.65f
                )
            },
        content = content
    )
}

// Reusable Frosted Glass Card
@Composable
fun FrostedGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    backgroundColor: Color = GlassFillDark,
    borderColor: Color? = null,
    borderBrush: Brush? = GlassBorderBrush,
    borderWidth: Dp = 1.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val cardModifier = if (borderBrush != null) {
        modifier.border(borderWidth, borderBrush, shape)
    } else if (borderColor != null) {
        modifier.border(borderWidth, borderColor, shape)
    } else {
        modifier
    }

    Card(
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        modifier = cardModifier
    ) {
        Box(
            modifier = Modifier
                .background(backgroundColor, shape)
                .clip(shape),
            content = content
        )
    }
}
