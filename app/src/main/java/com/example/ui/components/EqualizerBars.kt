package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BroadcastAmber

@Composable
fun EqualizerBars(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    barCount: Int = 4,
    barColor: Color = BroadcastAmber
) {
    val transition = rememberInfiniteTransition(label = "eq_bars")
    val fractions = List(barCount) { index ->
        val duration = 420 + (index % 3) * 130
        val minVal = if (index % 2 == 0) 0.22f else 0.16f
        val maxVal = when (index % 4) {
            0 -> 0.92f
            1 -> 0.68f
            2 -> 1.0f
            else -> 0.78f
        }
        val anim by transition.animateFloat(
            initialValue = minVal,
            targetValue = maxVal,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = duration, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "eq_bar_$index"
        )
        if (isPlaying) anim else 0.22f + (index % 3) * 0.14f
    }

    Canvas(modifier = modifier) {
        val spacing = size.width / (barCount * 2f - 1f)
        val barWidth = spacing.coerceAtLeast(2f)
        val corner = CornerRadius(barWidth / 2f, barWidth / 2f)

        fractions.forEachIndexed { index, fraction ->
            val barHeight = (size.height * fraction).coerceAtLeast(barWidth)
            val x = index * (barWidth + spacing)
            val y = size.height - barHeight
            drawRoundRect(
                color = barColor,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = corner
            )
        }
    }
}
