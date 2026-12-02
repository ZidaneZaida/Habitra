package com.habitra.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.habitra.app.HabitraApplication
import com.habitra.app.core.designsystem.component.HabitraCard
import com.habitra.app.core.designsystem.component.HabitraConfirmDialog
import com.habitra.app.core.designsystem.component.HabitraDeleteDialog
import com.habitra.app.core.designsystem.component.HabitraProgressBar
import com.habitra.app.core.designsystem.component.HabitraSectionHeader
import com.habitra.app.core.designsystem.component.HabitraStackedBar
import com.habitra.app.core.designsystem.component.IdentityBadge
import com.habitra.app.core.designsystem.theme.HabitraBlack
import com.habitra.app.core.designsystem.theme.HabitraBorder
import com.habitra.app.core.designsystem.theme.HabitraElevated
import com.habitra.app.core.designsystem.theme.HabitraEmerald
import com.habitra.app.core.designsystem.theme.HabitraHeatmapIdeal
import com.habitra.app.core.designsystem.theme.HabitraHeatmapMini
import com.habitra.app.core.designsystem.theme.HabitraHeatmapMissed
import com.habitra.app.core.designsystem.theme.HabitraSecondaryControl
import com.habitra.app.core.designsystem.theme.HabitraSurface
import com.habitra.app.core.designsystem.theme.HabitraTextPrimary
import com.habitra.app.core.designsystem.theme.HabitraTextSecondary
import com.habitra.app.domain.model.CompletionLevel
import com.habitra.app.ui.screen.detail.CalendarDay
import com.habitra.app.ui.screen.detail.HabitDetailUiState
import com.habitra.app.ui.screen.detail.HabitDetailViewModel
import java.time.format.DateTimeFormatter
import java.util.Locale


/**
 * Screen 4 — Habit Detail.
 * Shows strength, streaks, completion distribution, and a monthly history calendar.
 *
 * @param habitId Habit being inspected.
 * @param onBack Invoked when the user navigates back.
 * @param onEdit Invoked when the user chooses to edit the habit.
 * @param modifier Modifier applied to the screen.
 */
@Composable
fun HabitDetailScreen(
    habitId: String,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val app = LocalContext.current.applicationContext as HabitraApplication
    val viewModel: HabitDetailViewModel = viewModel(
        key = "detail-$habitId",
        factory = viewModelFactory {
            initializer { HabitDetailViewModel(app.repository, app.effectiveDateProvider, habitId) }
        }
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showArchive by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HabitraBlack)
    ) {
        DetailTopBar(
            onBack = onBack,
            onEdit = onEdit,
            onArchive = { showArchive = true },
            onDelete = { showDelete = true }
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            HabitHeader(state)
            Spacer(modifier = Modifier.height(20.dp))
            StrengthBlock(state)
            Spacer(modifier = Modifier.height(20.dp))
            StreakRow(state)
            Spacer(modifier = Modifier.height(20.dp))
            CompletionStats(state)
            Spacer(modifier = Modifier.height(20.dp))
            MonthlyHistory(
                state = state,
                onPrevious = viewModel::previousMonth,
                onNext = viewModel::nextMonth
            )
            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (showArchive) {
        HabitraConfirmDialog(
            title = "Arsipkan Kebiasaan?",
            body = "Kebiasaan ini tidak akan muncul lagi dalam rutinitas aktif. Riwayat pencapaiannya tetap tersimpan.",
            confirmLabel = "Arsipkan",
            onConfirm = {
                showArchive = false
                viewModel.archive(onBack)
            },
            onDismiss = { showArchive = false }
        )
    }

    if (showDelete) {
        HabitraDeleteDialog(
            title = "Hapus Kebiasaan?",
            body = "Penghapusan permanen dapat menghilangkan riwayat kebiasaan ini. Tindakan ini tidak dapat dibatalkan.",
            onConfirm = {
                showDelete = false
                viewModel.delete(onBack)
            },
            onDismiss = { showDelete = false }
        )
    }
}

/**
 * Top bar with back navigation and an overflow menu for edit, archive, and delete.
 *
 * @param onBack Invoked when back is pressed.
 * @param onEdit Invoked when edit is chosen.
 * @param onArchive Invoked when archive is chosen.
 * @param onDelete Invoked when delete is chosen.
 */
@Composable
private fun DetailTopBar(
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onArchive: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Kembali",
                tint = HabitraTextPrimary
            )
        }
        Text(
            text = "Detail Kebiasaan",
            color = HabitraTextPrimary,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        Box {
            IconButton(onClick = { expanded = true }) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Menu lainnya",
                    tint = HabitraTextPrimary
                )
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = HabitraElevated
            ) {
                DropdownMenuItem(
                    text = { Text("Edit kebiasaan", color = HabitraTextPrimary) },
                    onClick = {
                        expanded = false
                        onEdit()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Arsipkan", color = HabitraEmerald) },
                    onClick = {
                        expanded = false
                        onArchive()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Hapus", color = com.habitra.app.core.designsystem.theme.HabitraError) },
                    onClick = {
                        expanded = false
                        onDelete()
                    }
                )
            }
        }
    }
}

/**
 * Habit title, identity badge, and target summary.
 *
 * @param state Current detail snapshot.
 */
@Composable
private fun HabitHeader(state: HabitDetailUiState) {
    Column(modifier = Modifier.padding(top = 8.dp)) {
        Text(
            text = state.habit?.name.orEmpty(),
            color = HabitraTextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(8.dp))
        IdentityBadge(name = state.identityName)
        state.habit?.let { habit ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Mini ${habit.targetMini} ${habit.unit} · Ideal ${habit.targetIdeal} ${habit.unit}",
                color = HabitraTextSecondary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

/**
 * Habit strength score with progress bar.
 *
 * @param state Current detail snapshot.
 */
@Composable
private fun StrengthBlock(state: HabitDetailUiState) {
    HabitraCard {
        Text(
            text = "HABIT STRENGTH",
            color = HabitraTextSecondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "${state.strength}%",
            color = HabitraEmerald,
            fontSize = 36.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = "Konsistensi kebiasaan",
            color = HabitraSecondaryControl,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        HabitraProgressBar(progress = state.strength / 100f, height = 6.dp)
    }
}

/**
 * Current and best streak side by side.
 *
 * @param state Current detail snapshot.
 */
@Composable
private fun StreakRow(state: HabitDetailUiState) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        StreakTile("CURRENT STREAK", state.currentStreak, Modifier.weight(1f))
        StreakTile("BEST STREAK", state.bestStreak, Modifier.weight(1f))
    }
}

/**
 * Single streak metric tile.
 */
@Composable
private fun StreakTile(label: String, value: Int, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(HabitraSurface, RoundedCornerShape(16.dp))
            .border(1.dp, HabitraBorder, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Text(
            text = label,
            color = HabitraTextSecondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "$value hari",
            color = HabitraTextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

/**
 * Total completions plus the Mini versus Ideal distribution.
 *
 * @param state Current detail snapshot.
 */
@Composable
private fun CompletionStats(state: HabitDetailUiState) {
    HabitraSectionHeader(title = "Total Completions")
    Spacer(modifier = Modifier.height(8.dp))
    HabitraCard {
        Text(
            text = state.totalCompletions.toString(),
            color = HabitraTextPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(16.dp))
        HabitraStackedBar(
            miniFraction = state.miniCount.toFloat(),
            idealFraction = state.idealCount.toFloat()
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = "Mini ${state.miniCount}",
                color = HabitraHeatmapMini,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Ideal ${state.idealCount}",
                color = HabitraHeatmapIdeal,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

/**
 * Monthly history with month navigation, calendar grid, and legend.
 *
 * @param state Current detail snapshot.
 * @param onPrevious Invoked when the previous month is requested.
 * @param onNext Invoked when the next month is requested.
 */
@Composable
private fun MonthlyHistory(
    state: HabitDetailUiState,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    HabitraSectionHeader(title = "Monthly History")
    Spacer(modifier = Modifier.height(8.dp))
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPrevious) {
            Icon(Icons.Default.ChevronLeft, contentDescription = "Bulan sebelumnya", tint = HabitraSecondaryControl)
        }
        Text(
            text = state.month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale("id", "ID"))),
            color = HabitraTextPrimary,
            style = MaterialTheme.typography.bodyLarge
        )
        IconButton(onClick = onNext) {
            Icon(Icons.Default.ChevronRight, contentDescription = "Bulan berikutnya", tint = HabitraSecondaryControl)
        }
    }
    Spacer(modifier = Modifier.height(8.dp))
    CalendarGrid(state.calendar)
    Spacer(modifier = Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        LegendDot("Mini", HabitraHeatmapMini)
        LegendDot("Ideal", HabitraHeatmapIdeal)
        LegendDot("Terlewat", HabitraHeatmapMissed)
        LegendDot("Tidak terjadwal", HabitraBlack)
    }
}

/**
 * Seven-column month grid. Leading blanks align the first day to its weekday.
 *
 * @param days Day cells for the selected month.
 */
@Composable
private fun CalendarGrid(days: List<CalendarDay>) {
    if (days.isEmpty()) return
    val leadingBlanks = days.first().date.dayOfWeek.value - 1
    val cells: List<CalendarDay?> = List(leadingBlanks) { null } + days
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        cells.chunked(7).forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                week.forEach { day ->
                    if (day == null) {
                        Box(modifier = Modifier.weight(1f).height(32.dp))
                    } else {
                        CalendarCell(day, Modifier.weight(1f))
                    }
                }
                repeat(7 - week.size) { Box(modifier = Modifier.weight(1f).height(32.dp)) }
            }
        }
    }
}

/**
 * Single calendar cell coloured by completion level.
 */
@Composable
private fun CalendarCell(day: CalendarDay, modifier: Modifier = Modifier) {
    val color = when {
        !day.scheduled -> HabitraBlack
        day.level == CompletionLevel.IDEAL -> HabitraHeatmapIdeal
        day.level == CompletionLevel.MINI -> HabitraHeatmapMini
        else -> HabitraHeatmapMissed
    }
    val textColor = if (day.level == CompletionLevel.NONE) HabitraTextSecondary else HabitraBlack
    Box(
        modifier = modifier
            .height(32.dp)
            .background(color, RoundedCornerShape(6.dp))
            .border(1.dp, HabitraBorder, RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = day.date.dayOfMonth.toString(),
            color = textColor,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

/**
 * Legend swatch with a text label.
 */
@Composable
private fun LegendDot(label: String, color: Color) {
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
