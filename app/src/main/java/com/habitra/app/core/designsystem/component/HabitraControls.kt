package com.habitra.app.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.habitra.app.core.designsystem.theme.HabitraBlack
import com.habitra.app.core.designsystem.theme.HabitraBorder
import com.habitra.app.core.designsystem.theme.HabitraEmerald
import com.habitra.app.core.designsystem.theme.HabitraMiniBorder
import com.habitra.app.core.designsystem.theme.HabitraMiniContainer
import com.habitra.app.core.designsystem.theme.HabitraSecondaryControl
import com.habitra.app.core.designsystem.theme.HabitraSurface
import com.habitra.app.core.designsystem.theme.HabitraTextPrimary

/**
 * Primary emerald action button (design spec: 52 dp sticky save, 48 dp empty-state CTA).
 *
 * @param text Button label.
 * @param onClick Invoked when the button is pressed.
 * @param modifier Modifier applied to the button.
 * @param enabled Whether the button accepts input.
 * @param height Button height in dp.
 */
@Composable
fun HabitraPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Int = 52
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(height.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = HabitraEmerald,
            contentColor = HabitraBlack,
            disabledContainerColor = HabitraSurface,
            disabledContentColor = HabitraSecondaryControl
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

/**
 * Selectable pill used for routine blocks, filters, and identity choices.
 * Guarantees a 48 dp touch target per accessibility rules.
 *
 * @param label Chip label.
 * @param selected Whether the chip is currently active.
 * @param onClick Invoked when the chip is tapped.
 * @param modifier Modifier applied to the chip.
 */
@Composable
fun HabitraChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val container = if (selected) HabitraMiniContainer else HabitraSurface
    val border = if (selected) HabitraMiniBorder else HabitraBorder
    val content = if (selected) HabitraEmerald else HabitraSecondaryControl

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .background(container, RoundedCornerShape(12.dp))
            .border(1.dp, border, RoundedCornerShape(12.dp))
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = content,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal
        )
    }
}

/**
 * Two-option segmented control (design spec: Input Type Binary / Counter).
 *
 * @param options Labels for the two options.
 * @param selectedIndex Index of the active option.
 * @param onSelect Invoked with the newly selected index.
 * @param modifier Modifier applied to the control.
 */
@Composable
fun HabitraSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(HabitraSurface, RoundedCornerShape(12.dp))
            .border(1.dp, HabitraBorder, RoundedCornerShape(12.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .background(
                        color = if (selected) HabitraMiniContainer else Color.Transparent,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .then(
                        if (selected) Modifier.border(1.dp, HabitraMiniBorder, RoundedCornerShape(10.dp))
                        else Modifier
                    )
                    .clickable(role = Role.RadioButton) { onSelect(index) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (selected) HabitraEmerald else HabitraSecondaryControl,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal
                )
            }
        }
    }
}
