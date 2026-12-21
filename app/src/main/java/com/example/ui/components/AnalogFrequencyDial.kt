package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.BroadcastAmber
import com.example.ui.theme.BrassGold
import com.example.ui.theme.MutedStone
import com.example.ui.theme.StudioBorder

@Composable
fun AnalogFrequencyDial(
    frequencyLabel: String,
    onStepNext: () -> Unit,
    onStepPrevious: () -> Unit,
    modifier: Modifier = Modifier
) {
    var accumulatedDrag by remember { mutableFloatStateOf(0f) }

    val numericOffset = remember(frequencyLabel) {
        val parsed = frequencyLabel.toFloatOrNull() ?: 98.4f
        ((parsed - 87.5f) / 20.5f).coerceIn(0f, 1f)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "FM 87.5",
                style = MaterialTheme.typography.labelSmall,
                color = MutedStone
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "$frequencyLabel MHz",
                style = MaterialTheme.typography.labelMedium,
                color = BrassGold
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "108.0",
                style = MaterialTheme.typography.labelSmall,
                color = MutedStone
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragEnd = { accumulatedDrag = 0f },
                        onDragCancel = { accumulatedDrag = 0f },
                        onHorizontalDrag = { _, dragAmount ->
                            accumulatedDrag += dragAmount
                            if (accumulatedDrag > 68f) {
                                accumulatedDrag = 0f
                                onStepPrevious()
                            } else if (accumulatedDrag < -68f) {
                                accumulatedDrag = 0f
                                onStepNext()
                            }
                        }
                    )
                }
        ) {
            val tickCount = 41
            val startX = 12f
            val endX = size.width - 12f
            val span = (endX - startX).coerceAtLeast(1f)
            val centerY = size.height / 2f

            // Subtle baseline
            drawLine(
                color = StudioBorder,
                start = Offset(startX, size.height - 6f),
                end = Offset(endX, size.height - 6f),
                strokeWidth = 2f
            )

            for (i in 0 until tickCount) {
                val fraction = i.toFloat() / (tickCount - 1)
                val x = startX + fraction * span
                val isMajor = i % 5 == 0
                val isNearNeedle = kotlin.math.abs(fraction - numericOffset) < 0.045f
                val tickHeight = if (isMajor) 24f else 13f
                val color = when {
                    isNearNeedle -> BroadcastAmber
                    isMajor -> BrassGold.copy(alpha = 0.7f)
                    else -> MutedStone.copy(alpha = 0.45f)
                }
                drawLine(
                    color = color,
                    start = Offset(x, centerY - tickHeight / 2f),
                    end = Offset(x, centerY + tickHeight / 2f),
                    strokeWidth = if (isMajor) 3f else 1.8f,
                    cap = StrokeCap.Round
                )
            }

            // Glowing Amber Tuner Needle
            val needleX = startX + numericOffset * span
            drawLine(
                color = BroadcastAmber.copy(alpha = 0.30f),
                start = Offset(needleX, 0f),
                end = Offset(needleX, size.height),
                strokeWidth = 14f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = BroadcastAmber,
                start = Offset(needleX, 2f),
                end = Offset(needleX, size.height - 2f),
                strokeWidth = 4.5f,
                cap = StrokeCap.Round
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = stringResource(R.string.tuner_hint),
            style = MaterialTheme.typography.bodySmall,
            color = MutedStone
        )
    }
}
