package com.habitra.app.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.habitra.app.core.designsystem.theme.HabitraBorder
import com.habitra.app.core.designsystem.theme.HabitraEmerald
import com.habitra.app.core.designsystem.theme.HabitraIdealBorder
import com.habitra.app.core.designsystem.theme.HabitraIdealContainer
import com.habitra.app.core.designsystem.theme.HabitraMiniBorder
import com.habitra.app.core.designsystem.theme.HabitraMiniContainer
import com.habitra.app.core.designsystem.theme.HabitraSurface
import com.habitra.app.core.designsystem.theme.HabitraTextPrimary
import com.habitra.app.domain.model.CompletionLevel
import com.habitra.app.ui.screen.today.TodayHabitRow

/**
 * Binary habit card with quick Mini and Ideal completion actions (design spec §3.1).
 *
 * @param row Habit row to render.
 * @param onLevelClick Invoked with the requested completion level.
 * @param modifier Modifier applied to the card.
 * @param onCardClick Invoked when the card body is tapped, opening habit detail.
 */
@Composable
fun BinaryHabitCard(
    row: TodayHabitRow,
    onLevelClick: (CompletionLevel) -> Unit,
    modifier: Modifier = Modifier,
    onCardClick: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(HabitraSurface, RoundedCornerShape(16.dp))
            .border(1.dp, HabitraBorder, RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onCardClick)
            .padding(16.dp)
    ) {
        HabitCardHeader(
            title = row.habit.name,
            identityName = row.identityName,
            completed = row.level == CompletionLevel.IDEAL
        )
        if (row.missedYesterday && row.level == CompletionLevel.NONE) {
            Spacer(modifier = Modifier.height(12.dp))
            MissedYesterdayHint()
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LevelButton(
                label = "Mini",
                selected = row.level == CompletionLevel.MINI,
                activeContainer = HabitraMiniContainer,
                activeBorder = HabitraMiniBorder,
                activeText = HabitraEmerald,
                onClick = { onLevelClick(CompletionLevel.MINI) },
                modifier = Modifier.weight(1f)
            )
            LevelButton(
                label = "Ideal",
                selected = row.level == CompletionLevel.IDEAL,
                activeContainer = HabitraIdealContainer,
                activeBorder = HabitraIdealBorder,
                activeText = HabitraTextPrimary,
                onClick = { onLevelClick(CompletionLevel.IDEAL) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}
