package com.habitra.app.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.habitra.app.core.designsystem.theme.HabitraEmerald
import com.habitra.app.core.designsystem.theme.HabitraSecondaryControl
import com.habitra.app.core.designsystem.theme.HabitraTextPrimary
import com.habitra.app.core.designsystem.theme.HabitraTextSecondary

/**
 * Centred empty state. No illustration, no mascot (design spec §Screen 1 B).
 *
 * @param title Short headline, e.g. "Mulai dari kecil."
 * @param message Supporting copy.
 * @param modifier Modifier applied to the container.
 * @param icon Optional small icon above the headline.
 * @param action Optional CTA composable rendered under the message.
 */
@Composable
fun HabitraEmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.Spa,
    action: (@Composable () -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = HabitraEmerald,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            color = HabitraTextPrimary,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = message,
            color = HabitraTextSecondary,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        if (action != null) {
            Spacer(modifier = Modifier.height(24.dp))
            action()
        }
    }
}

/**
 * Thin horizontal divider matching the AMOLED border system.
 *
 * @param modifier Modifier applied to the divider.
 */
@Composable
fun HabitraDivider(modifier: Modifier = Modifier) {
    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(com.habitra.app.core.designsystem.theme.HabitraDivider)
    )
}

/**
 * Small secondary hint line used for tooltips and inline guidance.
 *
 * @param text Hint text.
 * @param modifier Modifier applied to the text.
 */
@Composable
fun HabitraHint(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = HabitraSecondaryControl,
        style = MaterialTheme.typography.bodyMedium,
        modifier = modifier
    )
}
