package com.habitra.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.habitra.app.HabitraApplication
import com.habitra.app.core.designsystem.component.HabitraCard
import com.habitra.app.core.designsystem.component.HabitraEmptyState
import com.habitra.app.core.designsystem.component.HabitraProgressBar
import com.habitra.app.core.designsystem.component.HabitraSectionHeader
import com.habitra.app.core.designsystem.component.HabitraStackedBar
import com.habitra.app.core.designsystem.theme.HabitraBlack
import com.habitra.app.core.designsystem.theme.HabitraBorder
import com.habitra.app.core.designsystem.theme.HabitraElevated
import com.habitra.app.core.designsystem.theme.HabitraEmerald
import com.habitra.app.core.designsystem.theme.HabitraHeatmapIdeal
import com.habitra.app.core.designsystem.theme.HabitraHeatmapMini
import com.habitra.app.core.designsystem.theme.HabitraHeatmapMissed
import com.habitra.app.core.designsystem.theme.HabitraSecondaryControl
import com.habitra.app.core.designsystem.theme.HabitraTextPrimary
import com.habitra.app.core.designsystem.theme.HabitraTextSecondary
import com.habitra.app.domain.model.CompletionLevel
import com.habitra.app.ui.screen.dashboard.DashboardUiState
import com.habitra.app.ui.screen.dashboard.DashboardViewModel
import com.habitra.app.ui.screen.dashboard.HeatmapDay
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Screen 3 — Dashboard.
 * Surfaces consistency, identity votes, habit strength, and pattern analytics.
 *
 * @param modifier Modifier applied to the screen.
 */
@Composable
fun DashboardScreen(modifier: Modifier = Modifier) {
    val app = LocalContext.current.applicationContext as HabitraApplication
    val viewModel: DashboardViewModel = viewModel(
        factory = viewModelFactory {
            initializer { DashboardViewModel(app.repository, app.effectiveDateProvider) }
        }
    )
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HabitraBlack)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "DASHBOARD",
            color = HabitraTextSecondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
        Text(
            text = "Your progress, over time",
            color = HabitraTextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (state.isEmpty) {
            HabitraEmptyState(
                title = "Belum ada data.",
                message = "Selesaikan kebiasaan pertamamu untuk melihat perkembangan di sini."
            )
        } else {
            OverviewCard(state)
            Spacer(modifier = Modifier.height(24.dp))
            IdentityScorecard(state)
            Spacer(modifier = Modifier.height(24.dp))
            HeatmapSection(state)
            Spacer(modifier = Modifier.height(24.dp))
            StrengthSection(state)
            Spacer(modifier = Modifier.height(24.dp))
            PatternSection(state)
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

/**
 * Two headline metrics plus the Mini/Ideal split.
 *
 * @param state Current dashboard snapshot.
 */
@Composable
private fun OverviewCard(state: DashboardUiState) {
    HabitraCard {
        Text(
            text = "OVERVIEW",
            color = HabitraTextSecondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            MetricBlock(
                value = state.totalCompletions.toString(),
                label = "Completions",
                modifier = Modifier.weight(1f)
            )
            MetricBlock(
                value = "${state.consistencyPercent}%",
                label = "Consistency",
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "${state.miniCount} Mini     ${state.idealCount} Ideal",
            color = HabitraSecondaryControl,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

/**
 * Large tabular number with a supporting label.
 *
 * @param value Metric value.
 * @param label Metric label.
 * @param modifier Modifier applied to the column.
 */
@Composable
private fun MetricBlock(value: String, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = value,
            color = HabitraTextPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = label,
            color = HabitraSecondaryControl,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

/**
 * Identity vote scorecard sorted by vote count.
 *
 * @param state Current dashboard snapshot.
 */
@Composable
private fun IdentityScorecard(state: DashboardUiState) {
    HabitraSectionHeader(title = "Identity Scorecard", supporting = "Last 30 days")
    Spacer(modifier = Modifier.height(8.dp))
    HabitraCard {
        if (state.identityVotes.isEmpty()) {
            Text(
                text = "Belum ada vote identitas.",
                color = HabitraSecondaryControl,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        val maxVotes = state.identityVotes.maxOfOrNull { it.votes } ?: 0
        state.identityVotes.forEachIndexed { index, vote ->
            if (index > 0) Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = vote.name,
                    color = HabitraTextPrimary,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = vote.votes.toString(),
                    color = HabitraEmerald,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            HabitraProgressBar(
                progress = if (maxVotes == 0) 0f else vote.votes.toFloat() / maxVotes,
                height = 4.dp
            )
        }
    }
}

/**
 * 90-day consistency heatmap with a text legend so colour is never the only signal.
 *
 * @param state Current dashboard snapshot.
 */
@Composable
private fun HeatmapSection(state: DashboardUiState) {
    HabitraSectionHeader(title = "Consistency", supporting = "Last 90 days")
    Spacer(modifier = Modifier.height(12.dp))
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        state.heatmap.chunked(7).forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                week.forEach { day ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(14.dp)
                            .background(heatmapColor(day), RoundedCornerShape(3.dp))
                    )
                }
                repeat(7 - week.size) {
                    Box(modifier = Modifier.weight(1f))
                }
            }
        }
    }
    Spacer(modifier = Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        HeatmapLegendItem("Tidak terjadwal", HabitraBlack)
        HeatmapLegendItem("Terlewat", HabitraHeatmapMissed)
        HeatmapLegendItem("Mini", HabitraHeatmapMini)
        HeatmapLegendItem("Ideal", HabitraHeatmapIdeal)
    }
}

/**
 * Resolves the fill colour for a heatmap cell.
 *
 * @param day Heatmap cell to colour.
 */
private fun heatmapColor(day: HeatmapDay): Color = when {
    !day.scheduled -> HabitraBlack
    day.level == CompletionLevel.IDEAL -> HabitraHeatmapIdeal
    day.level == CompletionLevel.MINI -> HabitraHeatmapMini
    else -> HabitraHeatmapMissed
}

/**
 * One legend entry: swatch plus label.
 *
 * @param label Legend label.
 * @param color Swatch fill colour.
 */

@Composable
private fun HeatmapLegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, RoundedCornerShape(3.dp))
                .border(1.dp, HabitraBorder, RoundedCornerShape(3.dp))
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, color = HabitraSecondaryControl, style = MaterialTheme.typography.bodyMedium)
    }
}

/**
 * Habit strength cards for the three most recently created habits.
 *
 * @param state Current dashboard snapshot.
 */
@Composable
private fun StrengthSection(state: DashboardUiState) {
    HabitraSectionHeader(title = "Habit Strength", supporting = "Last 90 days")
    Spacer(modifier = Modifier.height(8.dp))
    if (state.strengths.isEmpty()) {
        Text(
            text = "Belum ada kebiasaan aktif.",
            color = HabitraSecondaryControl,
            style = MaterialTheme.typography.bodyMedium
        )
        return
    }
    state.strengths.forEach { card ->
        HabitraCard {
            Text(
                text = card.name,
                color = HabitraTextPrimary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${card.score}%",
                color = HabitraEmerald,
                fontSize = 32.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "Konsistensi kebiasaan",
                color = HabitraSecondaryControl,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            HabitraProgressBar(progress = card.score / 100f, height = 6.dp)
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Current streak", color = HabitraSecondaryControl, style = MaterialTheme.typography.bodyMedium)
                    Text("${card.currentStreak} hari", color = HabitraTextPrimary, style = MaterialTheme.typography.bodyLarge)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Best streak", color = HabitraSecondaryControl, style = MaterialTheme.typography.bodyMedium)
                    Text("${card.bestStreak} hari", color = HabitraTextPrimary, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}


/**
 * Weekly pattern bars plus the Mini versus Ideal distribution.
 *
 * @param state Current dashboard snapshot.
 */
@Composable
private fun PatternSection(state: DashboardUiState) {
    HabitraSectionHeader(title = "Pattern Analytics")
    Spacer(modifier = Modifier.height(12.dp))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        state.weekly.forEach { day ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((96 * day.fraction).dp.coerceAtLeast(2.dp))
                        .background(HabitraEmerald, RoundedCornerShape(4.dp))
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = day.label, color = HabitraSecondaryControl, fontSize = 14.sp)
            }
        }
    }
    Spacer(modifier = Modifier.height(20.dp))
    Text(
        text = "COMPLETION DISTRIBUTION",
        color = HabitraTextSecondary,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.5.sp
    )
    Spacer(modifier = Modifier.height(8.dp))
    HabitraStackedBar(
        miniFraction = state.miniCount.toFloat(),
        idealFraction = state.idealCount.toFloat()
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "Mini: ${state.miniCount}       Ideal: ${state.idealCount}",
        color = HabitraSecondaryControl,
        style = MaterialTheme.typography.bodyMedium
    )
}

