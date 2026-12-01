package com.gymwp.free.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gymwp.free.ui.theme.ChristmasGold
import com.gymwp.free.ui.theme.ChristmasPine
import com.gymwp.free.ui.theme.ChristmasRed
import com.gymwp.free.ui.theme.ChristmasSnow
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class SnowFlakeSpec(
    val startXFraction: Float,
    val startYFraction: Float,
    val radiusDp: Float,
    val speedMultiplier: Float,
    val driftAmplitudeDp: Float,
    val driftPhase: Float,
    val alpha: Float
)

/**
 * Superposición sutil de nieve cayendo suavemente sin bloquear los toques del usuario.
 */
@Composable
fun ChristmasSnowfallOverlay(
    modifier: Modifier = Modifier,
    flakeCount: Int = 28
) {
    val flakes = remember(flakeCount) {
        val rng = Random(20261225)
        List(flakeCount) {
            SnowFlakeSpec(
                startXFraction = rng.nextFloat(),
                startYFraction = rng.nextFloat(),
                radiusDp = 1.4f + rng.nextFloat() * 2.4f,
                speedMultiplier = 0.65f + rng.nextFloat() * 0.85f,
                driftAmplitudeDp = 6f + rng.nextFloat() * 14f,
                driftPhase = rng.nextFloat() * (2f * PI.toFloat()),
                alpha = 0.16f + rng.nextFloat() * 0.30f
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "christmas_snowfall")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "snow_progress"
    )

    Canvas(modifier = modifier) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        flakes.forEach { flake ->
            val yFraction = (flake.startYFraction + progress * flake.speedMultiplier) % 1f
            val y = yFraction * size.height
            val driftPx = flake.driftAmplitudeDp.dp.toPx() *
                sin((progress * 2f * PI.toFloat() * flake.speedMultiplier) + flake.driftPhase)
            val x = (flake.startXFraction * size.width + driftPx).coerceIn(0f, size.width)
            val r = flake.radiusDp.dp.toPx()

            drawCircle(
                color = ChristmasSnow.copy(alpha = flake.alpha),
                radius = r,
                center = Offset(x, y)
            )
        }
    }
}

/**
 * Guirnalda navideña compacta con luces parpadeando suavemente.
 */
@Composable
fun ChristmasGarlandStrip(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "christmas_garland")
    val twinkle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "garland_twinkle"
    )

    val bulbColors = remember {
        listOf(ChristmasRed, ChristmasGold, Color(0xFF43A047), ChristmasSnow)
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp)
    ) {
        if (size.width <= 0f) return@Canvas
        val bulbCount = 13
        val step = size.width / (bulbCount - 1)
        val wireY = 3.dp.toPx()
        val sag = 4.5.dp.toPx()

        val wirePath = Path().apply {
            moveTo(0f, wireY)
            for (i in 0 until bulbCount - 1) {
                val x1 = i * step
                val x2 = (i + 1) * step
                val midX = (x1 + x2) / 2f
                quadraticTo(midX, wireY + sag, x2, wireY)
            }
        }
        drawPath(
            path = wirePath,
            color = ChristmasPine.copy(alpha = 0.85f),
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        )

        for (i in 0 until bulbCount) {
            val x = i * step
            val color = bulbColors[i % bulbColors.size]
            val phase = if (i % 2 == 0) twinkle else (1f - twinkle)
            val glowAlpha = 0.22f + phase * 0.35f
            val coreAlpha = 0.72f + phase * 0.28f
            val bulbY = wireY + 3.2.dp.toPx()

            drawCircle(
                color = color.copy(alpha = glowAlpha),
                radius = 5.2.dp.toPx(),
                center = Offset(x, bulbY)
            )
            drawCircle(
                color = color.copy(alpha = coreAlpha),
                radius = 2.6.dp.toPx(),
                center = Offset(x, bulbY)
            )
        }
    }
}

/**
 * Insignia compacta de edición navideña para el encabezado principal.
 */
@Composable
fun ChristmasSeasonBadge(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(ChristmasRed.copy(alpha = 0.20f))
            .border(1.dp, ChristmasGold.copy(alpha = 0.55f), RoundedCornerShape(999.dp))
            .padding(horizontal = 7.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.AcUnit,
            contentDescription = null,
            tint = ChristmasGold,
            modifier = Modifier.size(11.dp)
        )
        Spacer(Modifier.width(3.dp))
        Text(
            text = "Navidad",
            color = ChristmasGold,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
