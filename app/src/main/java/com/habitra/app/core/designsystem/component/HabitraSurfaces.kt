package com.habitra.app.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.habitra.app.core.designsystem.theme.HabitraBorder
import com.habitra.app.core.designsystem.theme.HabitraElevated
import com.habitra.app.core.designsystem.theme.HabitraSecondaryControl
import com.habitra.app.core.designsystem.theme.HabitraSurface
import com.habitra.app.core.designsystem.theme.HabitraTextPrimary
import com.habitra.app.core.designsystem.theme.HabitraTextSecondary

/**
 * Flat AMOLED card surface: 16 dp radius, 1 dp border, no elevation (design spec §2.5).
 *
 * @param modifier Modifier applied to the card.
 * @param content Card content.
 */
@Composable
fun HabitraCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(HabitraSurface, RoundedCornerShape(16.dp))
            .border(1.dp, HabitraBorder, RoundedCornerShape(16.dp))
            .padding(16.dp),
        content = { content() }
    )
}

/**
 * Uppercase section label with optional supporting text and trailing content.
 *
 * @param title Section title, rendered uppercase in secondary colour.
 * @param modifier Modifier applied to the header row.
 * @param supporting Optional supporting line displayed under the title.
 * @param trailing Optional trailing content (e.g. ratio or count).
 */
@Composable
fun HabitraSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title.uppercase(),
                color = HabitraTextSecondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            if (supporting != null) {
                Text(
                    text = supporting,
                    color = HabitraSecondaryControl,
                    fontSize = 14.sp
                )
            }
        }
        trailing?.invoke()
    }
}

/**
 * Identity pill shown under a habit title. Deliberately secondary so it never competes
 * with the habit name (design spec §3.5).
 *
 * @param name Identity name, e.g. "Pembaca Rutin".
 * @param modifier Modifier applied to the badge.
 */
@Composable
fun IdentityBadge(
    name: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(HabitraElevated, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "◉",
            color = HabitraSecondaryControl,
            fontSize = 14.sp
        )
        Text(
            text = name,
            color = HabitraSecondaryControl,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}

/**
 * Key/value row used inside grouped settings and summary surfaces.
 *
 * @param label Row label on the left.
 * @param value Row value on the right.
 * @param modifier Modifier applied to the row.
 */
@Composable
fun HabitraKeyValueRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = HabitraTextPrimary,
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            text = value,
            color = HabitraTextSecondary,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
