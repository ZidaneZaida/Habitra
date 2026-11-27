package com.habitra.app.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitra.app.core.designsystem.theme.HabitraBlack
import com.habitra.app.core.designsystem.theme.HabitraBorder
import com.habitra.app.core.designsystem.theme.HabitraElevated
import com.habitra.app.core.designsystem.theme.HabitraTextSecondary

/**
 * Reusable minimalist tooltip component adhering to rules.md (Rule 4: gunakan tooltips dan validasi).
 *
 * @param tooltipText Descriptive explanation displayed in the tooltip popover.
 * @param modifier Modifier for styling the tooltip wrapper.
 * @param content Anchor composable on which the tooltip is attached.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitraTooltip(
    tooltipText: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val tooltipState = rememberTooltipState()

    TooltipBox(
        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
        tooltip = {
            Box(
                modifier = Modifier
                    .background(HabitraElevated, RoundedCornerShape(8.dp))
                    .border(1.dp, HabitraBorder, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = tooltipText,
                    color = HabitraTextSecondary,
                    fontSize = 14.sp
                )
            }
        },
        state = tooltipState,
        modifier = modifier
    ) {
        content()
    }
}
