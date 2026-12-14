package com.glasskit

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import kotlin.math.roundToInt

private val LocalBackdropSize = compositionLocalOf { DpSize.Zero }

/** Colourful scene. Glass needs something colourful behind it. */
@Composable
fun AuroraBackground(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        drawRect(Brush.linearGradient(
            listOf(Color(0xFF1B1464), Color(0xFF6A11CB), Color(0xFF2575FC)),
            Offset.Zero, Offset(size.width, size.height)))
        listOf(
            Triple(0.2f, 0.18f, Color(0xFFFF6FD8)),
            Triple(0.85f, 0.45f, Color(0xFF00E5FF)),
            Triple(0.3f, 0.85f, Color(0xFFFFB86C)),
        ).forEach { (x, y, c) ->
            val center = Offset(size.width * x, size.height * y)
            val r = size.width * 0.6f
            drawCircle(Brush.radialGradient(listOf(c.copy(alpha = 0.75f), Color.Transparent), center, r), r, center)
        }
    }
}

/** Root wrapper: draws the backdrop and tells GlassCards how big it is. */
@Composable
fun GlassScreen(content: @Composable BoxScope.() -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        CompositionLocalProvider(LocalBackdropSize provides DpSize(maxWidth, maxHeight)) {
            AuroraBackground(Modifier.fillMaxSize())
            content()
        }
    }
}

/** Frosted card: blurred copy of the backdrop + white tint + light border. */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    radius: Dp = 24.dp,
    blurRadius: Dp = 28.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val pos = remember { mutableStateOf(Offset.Zero) }
    val backdrop = LocalBackdropSize.current
    val shape = RoundedCornerShape(radius)
    Box(
        modifier
            .onGloballyPositioned { pos.value = it.positionInRoot() }
            .shadow(16.dp, shape, ambientColor = Color.Black.copy(0.25f), spotColor = Color.Black.copy(0.25f))
            .clip(shape)
            .border(1.dp, Brush.linearGradient(listOf(Color.White.copy(0.65f), Color.White.copy(0.08f))), shape)
    ) {
        Box(Modifier.matchParentSize()) {
            Box(
                Modifier
                    .requiredSize(backdrop.width, backdrop.height)
                    .offset { IntOffset(-pos.value.x.roundToInt(), -pos.value.y.roundToInt()) }
                    .blur(blurRadius)
            ) { AuroraBackground(Modifier.fillMaxSize()) }
        }
        Box(Modifier.matchParentSize().background(
            Brush.linearGradient(listOf(Color.White.copy(0.24f), Color.White.copy(0.07f)))))
        content()
    }
}

/** Floating bottom dock, like ColorOS 17. */
@Composable
fun GlassDock(items: List<String>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    GlassCard(modifier, radius = 32.dp) {
        Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            items.forEachIndexed { i, label ->
                Box(
                    Modifier.clip(RoundedCornerShape(24.dp))
                        .background(if (i == selected) Color.White.copy(0.28f) else Color.Transparent)
                        .clickable { onSelect(i) }
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = Color.White,
                        fontWeight = if (i == selected) FontWeight.SemiBold else FontWeight.Normal)
                }
            }
        }
    }
}
