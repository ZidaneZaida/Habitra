package com.habitra.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.habitra.app.core.designsystem.component.HabitraEmptyState
import com.habitra.app.core.designsystem.component.HabitraProgressBar
import com.habitra.app.core.designsystem.component.HabitraTooltip
import com.habitra.app.core.designsystem.theme.HabitraBlack
import com.habitra.app.core.designsystem.theme.HabitraBorder
import com.habitra.app.core.designsystem.theme.HabitraEmerald
import com.habitra.app.core.designsystem.theme.HabitraSecondaryControl
import com.habitra.app.core.designsystem.theme.HabitraSurface
import com.habitra.app.core.designsystem.theme.HabitraTextPrimary
import com.habitra.app.core.designsystem.theme.HabitraTextSecondary
import com.habitra.app.domain.model.CompletionLevel
import com.habitra.app.domain.model.InputType
import com.habitra.app.domain.model.RoutineBlock
import com.habitra.app.ui.component.BinaryHabitCard
import com.habitra.app.ui.component.CounterHabitCard
import com.habitra.app.ui.component.RoutineBlockHeader
import com.habitra.app.ui.screen.today.TodayHabitRow
import com.habitra.app.ui.screen.today.TodayViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Top app bar: wordmark on the left, offline indicator on the right.
 */
@Composable
private fun TodayTopBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "HABITRA",
            color = HabitraTextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            letterSpacing = 1.sp
        )
        Box(
            modifier = Modifier
                .background(HabitraSurface, RoundedCornerShape(12.dp))
                .border(1.dp, HabitraBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = "● OFFLINE",
                color = HabitraEmerald,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * Daily progress header: effective date, contextual headline, ratio, and progress bar (design spec §3.4).
 *
 * @param date Effective date being displayed.
 * @param completed Number of habits completed today.
 * @param total Number of habits scheduled today.
 * @param progress Fraction completed, 0f..1f.
 */
@Composable
private fun DailyProgressHeader(
    date: LocalDate,
    completed: Int,
    total: Int,
    progress: Float
) {
    Column(modifier = Modifier.padding(bottom = 20.dp)) {
        Text(
            text = date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale("id", "ID"))).uppercase(),
            color = HabitraTextSecondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Build your consistency",
            color = HabitraTextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Progress hari ini", color = HabitraTextSecondary, fontSize = 14.sp)
            Text(
                text = "$completed/$total",
                color = HabitraEmerald,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        HabitraProgressBar(progress = progress, height = 6.dp)
    }
}


/**
 * Screen 1 — Hari Ini.
 * Shows the effective date, today's progress, and every habit scheduled today grouped by routine block.
 *
 * @param onAddHabitClick Callback triggered when the FAB is tapped.
 * @param onHabitClick Callback triggered when a habit card is tapped.
 * @param modifier Modifier applied to the screen.
 */
@Composable
fun TodayScreen(
    onAddHabitClick: () -> Unit,
    onHabitClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val app = LocalContext.current.applicationContext as HabitraApplication
    val viewModel: TodayViewModel = viewModel(
        factory = viewModelFactory {
            initializer { TodayViewModel(app.repository, app.effectiveDateProvider) }
        }
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val collapsed = remember { mutableStateMapOf<RoutineBlock, Boolean>() }

    Scaffold(
        containerColor = HabitraBlack,
        floatingActionButton = {
            HabitraTooltip(tooltipText = "Tambah kebiasaan baru") {
                FloatingActionButton(
                    onClick = onAddHabitClick,
                    containerColor = HabitraEmerald,
                    contentColor = HabitraBlack,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Kebiasaan")
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            TodayTopBar()
            if (state.isEmpty) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    HabitraEmptyState(
                        title = "Mulai dari kecil.",
                        message = "Satu kebiasaan kecil hari ini adalah awal dari perubahan.",
                        action = { EmptyStateAddButton(onClick = onAddHabitClick) }
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    item { DailyProgressHeader(state.date, state.completed, state.total, state.progress) }
                    state.sections.forEach { section ->
                        val expanded = collapsed[section.block] ?: true
                        item(key = "header-${section.block}") {
                            RoutineBlockHeader(
                                title = section.block.displayName,
                                completed = section.completed,
                                total = section.total,
                                expanded = expanded,
                                onToggle = { collapsed[section.block] = !expanded }
                            )
                        }
                        if (expanded) {
                            items(section.rows, key = { it.habit.id }) { row ->
                                HabitRowItem(
                                    row = row,
                                    onClick = { onHabitClick(row.habit.id) },
                                    onLevelClick = { level -> viewModel.onBinaryTap(row, level) },
                                    onIncrement = { viewModel.onCounterChange(row, 1) },
                                    onDecrement = { viewModel.onCounterChange(row, -1) }
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                            }

                        }
                        item(key = "gap-${section.block}") {
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }
}

/**
 * Renders the correct card variant for a habit row.
 *
 * @param row Habit row to render.
 * @param onClick Invoked when the card body is tapped.
 * @param onLevelClick Invoked when Mini or Ideal is tapped.
 * @param onIncrement Invoked when a counter habit is incremented.
 * @param onDecrement Invoked when a counter habit is decremented.
 */
@Composable
private fun HabitRowItem(
    row: TodayHabitRow,
    onClick: () -> Unit,
    onLevelClick: (CompletionLevel) -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    if (row.habit.inputType == InputType.COUNTER) {
        CounterHabitCard(
            row = row,
            onIncrement = onIncrement,
            onDecrement = onDecrement,
            onCardClick = onClick
        )
    } else {
        BinaryHabitCard(
            row = row,
            onLevelClick = onLevelClick,
            onCardClick = onClick
        )
    }
}

/**
 * Primary CTA shown inside the empty state.
 *
 * @param onClick Invoked when the button is pressed.
 */
@Composable
private fun EmptyStateAddButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(HabitraEmerald, RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 14.dp)
    ) {
        Text(
            text = "Tambah Habit",
            color = HabitraBlack,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

