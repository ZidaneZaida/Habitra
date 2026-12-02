package com.habitra.app.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.habitra.app.core.designsystem.theme.HabitraBorder
import com.habitra.app.core.designsystem.theme.HabitraEmerald
import com.habitra.app.core.designsystem.theme.HabitraHeatmapIdeal
import com.habitra.app.core.designsystem.theme.HabitraHeatmapMini

/**
 * Single-colour linear progress bar used across habit cards and analytics.
 *
 * @param progress Fraction between 0f and 1f; values outside the range are clamped.
 * @param modifier Modifier applied to the track.
 * @param height Track thickness in dp (design spec: 4 dp for counters, 6 dp for headers).
 * @param fillColor Colour of the filled portion.
 * @param trackColor Colour of the empty portion.
 */
@Composable
fun HabitraProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 6.dp,
    fillColor: Color = HabitraEmerald,
    trackColor: Color = HabitraBorder
) {
    val shape = RoundedCornerShape(height / 2)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .background(fillColor)
        )
    }
}

/**
 * Horizontal stacked bar comparing Mini versus Ideal completions (design spec §3.7 E).
 *
 * @param miniFraction Portion of the bar representing Mini completions.
 * @param idealFraction Portion of the bar representing Ideal completions.
 * @param modifier Modifier applied to the bar.
 */
@Composable
fun HabitraStackedBar(
    miniFraction: Float,
    idealFraction: Float,
    modifier: Modifier = Modifier
) {
    val total = (miniFraction.coerceAtLeast(0f) + idealFraction.coerceAtLeast(0f)).takeIf { it > 0f }
    val mini = (miniFraction.coerceAtLeast(0f) / (total ?: 1f)).coerceIn(0f, 1f)
    val ideal = (idealFraction.coerceAtLeast(0f) / (total ?: 1f)).coerceIn(0f, 1f - mini)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(HabitraBorder)
    ) {
        if (mini > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(mini)
                    .background(HabitraHeatmapMini)
            )
        }
        if (ideal > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(ideal)
                    .background(HabitraHeatmapIdeal)
            )
        }
    }
}
