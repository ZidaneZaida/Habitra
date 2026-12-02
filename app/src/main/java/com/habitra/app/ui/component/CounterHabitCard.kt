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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitra.app.core.designsystem.component.HabitraProgressBar
import com.habitra.app.core.designsystem.theme.HabitraBorder
import com.habitra.app.core.designsystem.theme.HabitraElevated
import com.habitra.app.core.designsystem.theme.HabitraEmerald
import com.habitra.app.core.designsystem.theme.HabitraSecondaryControl
import com.habitra.app.core.designsystem.theme.HabitraSurface
import com.habitra.app.core.designsystem.theme.HabitraTextPrimary
import com.habitra.app.core.designsystem.theme.HabitraTextSecondary
import com.habitra.app.domain.model.CompletionLevel
import com.habitra.app.ui.screen.today.TodayHabitRow

/**
 * Counter habit card with stepper, progress bar, and threshold status (design spec §3.2).
 *
 * @param row Counter habit row to render.
 * @param onIncrement Invoked when the plus button is pressed.
 * @param onDecrement Invoked when the minus button is pressed.
 * @param modifier Modifier applied to the card.
 * @param onCardClick Invoked when the card body is tapped, opening habit detail.
 */
@Composable
fun CounterHabitCard(
    row: TodayHabitRow,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier,
    onCardClick: () -> Unit = {}
) {
    val habit = row.habit
    val progress = if (habit.targetIdeal <= 0) 0f else row.counterValue.toFloat() / habit.targetIdeal
    val statusText = when (row.level) {
        CompletionLevel.IDEAL -> "Target ideal tercapai"
        CompletionLevel.MINI -> "Target minimum tercapai"
        CompletionLevel.NONE -> "Belum tercapai"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(HabitraSurface, RoundedCornerShape(16.dp))
            .border(1.dp, HabitraBorder, RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onCardClick)
            .padding(16.dp)
    ) {
        HabitCardHeader(
            title = habit.name,
            identityName = row.identityName,
            completed = row.level == CompletionLevel.IDEAL
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CounterButton(
                icon = Icons.Default.Remove,
                contentDescription = "Kurangi ${habit.name}",
                enabled = row.counterValue > 0,
                onClick = onDecrement
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = row.counterValue.toString(),
                    color = HabitraTextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = habit.unit,
                    color = HabitraTextSecondary,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }
            CounterButton(
                icon = Icons.Default.Add,
                contentDescription = "Tambah ${habit.name}",
                enabled = true,
                onClick = onIncrement,
                tint = HabitraEmerald
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        HabitraProgressBar(progress = progress, height = 4.dp)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Mini: ${habit.targetMini} ${habit.unit}   Ideal: ${habit.targetIdeal} ${habit.unit}",
                color = HabitraSecondaryControl,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = statusText,
                color = if (row.level == CompletionLevel.NONE) HabitraSecondaryControl else HabitraEmerald,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

/**
 * Stepper button with a guaranteed 48 dp touch target.
 *
 * @param icon Icon to draw.
 * @param contentDescription Accessibility label.
 * @param enabled Whether the button accepts input.
 * @param onClick Invoked on tap.
 * @param tint Icon colour when enabled.
 */
@Composable
private fun CounterButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
    tint: Color = HabitraTextSecondary
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .size(48.dp)
            .background(HabitraElevated, RoundedCornerShape(12.dp))
            .border(1.dp, HabitraBorder, RoundedCornerShape(12.dp))
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) tint else HabitraSecondaryControl.copy(alpha = 0.4f)
        )
    }
}
