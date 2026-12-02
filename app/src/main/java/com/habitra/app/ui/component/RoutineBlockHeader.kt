package com.habitra.app.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitra.app.core.designsystem.theme.HabitraSecondaryControl
import com.habitra.app.core.designsystem.theme.HabitraTextSecondary

/**
 * Routine block header with completion ratio and expand/collapse affordance (design spec §3.3).
 *
 * @param title Block name, e.g. "Pagi".
 * @param completed Number of habits completed in this block.
 * @param total Number of habits scheduled in this block.
 * @param expanded Whether the habit list below is visible.
 * @param onToggle Invoked when the header is tapped.
 * @param modifier Modifier applied to the header.
 */
@Composable
fun RoutineBlockHeader(
    title: String,
    completed: Int,
    total: Int,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(role = Role.Button, onClick = onToggle),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title.uppercase(),
            color = HabitraTextSecondary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "$completed/$total",
                color = HabitraSecondaryControl,
                style = MaterialTheme.typography.bodyMedium
            )
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "Sembunyikan $title" else "Tampilkan $title",
                tint = HabitraSecondaryControl,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
