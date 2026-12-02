package com.habitra.app.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.habitra.app.core.designsystem.component.IdentityBadge
import com.habitra.app.core.designsystem.theme.HabitraBorder
import com.habitra.app.core.designsystem.theme.HabitraElevated
import com.habitra.app.core.designsystem.theme.HabitraEmerald
import com.habitra.app.core.designsystem.theme.HabitraTextPrimary
import com.habitra.app.core.designsystem.theme.HabitraTextSecondary
import com.habitra.app.core.designsystem.theme.HabitraWarning

/**
 * Shared card header: habit title, identity badge, and an optional completion check.
 *
 * @param title Habit name.
 * @param identityName Identity the habit votes for.
 * @param completed Whether the ideal target is reached.
 */
@Composable
internal fun HabitCardHeader(
    title: String,
    identityName: String,
    completed: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = HabitraTextPrimary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(6.dp))
            IdentityBadge(name = identityName)
        }
        if (completed) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Target ideal tercapai",
                tint = HabitraEmerald,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Gentle "never miss twice" hint shown under a habit that was missed yesterday.
 */
@Composable
internal fun MissedYesterdayHint() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Outlined.WarningAmber,
            contentDescription = null,
            tint = HabitraWarning,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "Kemarin terlewat. Mulai lagi dengan langkah kecil hari ini.",
            color = HabitraWarning,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}


/**
 * Mini / Ideal toggle button. Selected states stay visually distinct without becoming loud.
 *
 * @param label Button label.
 * @param selected Whether this level is currently recorded.
 * @param activeContainer Background colour when selected.
 * @param activeBorder Border colour when selected.
 * @param activeText Text and icon colour when selected.
 * @param onClick Invoked on tap.
 * @param modifier Modifier applied to the button.
 */
@Composable
internal fun LevelButton(
    label: String,
    selected: Boolean,
    activeContainer: Color,
    activeBorder: Color,
    activeText: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .heightIn(min = 44.dp)
            .background(
                color = if (selected) activeContainer else HabitraElevated,
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = 1.dp,
                color = if (selected) activeBorder else HabitraBorder,
                shape = RoundedCornerShape(12.dp)
            )
            .selectable(selected = selected, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = activeText,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = label,
            color = if (selected) activeText else HabitraTextSecondary,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal
        )
    }
}
