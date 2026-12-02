package com.habitra.app.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.habitra.app.HabitraApplication
import com.habitra.app.core.designsystem.component.HabitraCard
import com.habitra.app.core.designsystem.component.HabitraKeyValueRow
import com.habitra.app.core.designsystem.component.HabitraTimePickerDialog
import com.habitra.app.core.designsystem.theme.HabitraBlack
import com.habitra.app.core.designsystem.theme.HabitraBorder
import com.habitra.app.core.designsystem.theme.HabitraDisabled
import com.habitra.app.core.designsystem.theme.HabitraElevated
import com.habitra.app.core.designsystem.theme.HabitraEmerald
import com.habitra.app.core.designsystem.theme.HabitraSecondaryControl
import com.habitra.app.core.designsystem.theme.HabitraTextPrimary
import com.habitra.app.core.designsystem.theme.HabitraTextSecondary
import com.habitra.app.ui.screen.settings.SettingsUiState
import com.habitra.app.ui.screen.settings.SettingsViewModel
import java.util.Locale


/**
 * Screen 5 — Pengaturan.
 * Exposes the custom day reset, appearance summary, reminder switch, and archive management.
 *
 * @param modifier Modifier applied to the screen.
 */
@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    val app = LocalContext.current.applicationContext as HabitraApplication
    val viewModel: SettingsViewModel = viewModel(
        factory = viewModelFactory { initializer { SettingsViewModel(app.repository) } }
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showTimePicker by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val notificationsGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HabitraBlack)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "PENGATURAN",
            color = HabitraTextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(20.dp))

        SectionLabel("UMUM")
        HabitraCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) { showTimePicker = true }
            ) {
                HabitraKeyValueRow(
                    label = "Pergantian hari",
                    value = String.format(
                        Locale("id", "ID"),
                        "%02d:%02d",
                        state.settings.dayResetHour,
                        state.settings.dayResetMinute
                    )
                )
            }
            HabitraKeyValueRow(label = "Zona waktu", value = "Otomatis")
        }

        Spacer(modifier = Modifier.height(20.dp))
        SectionLabel("TAMPILAN")
        HabitraCard {
            HabitraKeyValueRow(label = "Tema", value = "Gelap")
            HabitraKeyValueRow(label = "AMOLED Mode", value = "Aktif")
        }

        Spacer(modifier = Modifier.height(20.dp))
        SectionLabel("NOTIFIKASI")
        HabitraCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Pengingat kebiasaan",
                    color = HabitraTextPrimary,
                    style = MaterialTheme.typography.bodyLarge
                )
                Switch(
                    checked = state.settings.notificationEnabled,
                    onCheckedChange = viewModel::setNotificationsEnabled,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = HabitraBlack,
                        checkedTrackColor = HabitraEmerald,
                        uncheckedThumbColor = HabitraSecondaryControl,
                        uncheckedTrackColor = HabitraElevated
                    )
                )
            }
            HabitraKeyValueRow(
                label = "Izin notifikasi",
                value = if (notificationsGranted) "Aktif" else "Belum diizinkan"
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        SectionLabel("MANAJEMEN DATA")
        HabitraCard {
            UnavailableRow("Export Backup JSON")
            UnavailableRow("Import Backup JSON")
        }

        Spacer(modifier = Modifier.height(20.dp))
        SectionLabel("IDENTITAS & ARSIP")
        ArchivedHabitsCard(state = state, onRestore = viewModel::restoreHabit)

        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = "HABITRA v1.0",
            color = HabitraSecondaryControl,
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = "Personal Habit Tracker",
            color = HabitraDisabled,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(32.dp))
    }

    if (showTimePicker) {
        HabitraTimePickerDialog(
            initialHour = state.settings.dayResetHour,
            initialMinute = state.settings.dayResetMinute,
            onConfirm = { hour, minute ->
                viewModel.updateDayReset(hour, minute)
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false }
        )
    }
}

/**
 * Uppercase section label.
 *
 * @param text Label text.
 */
@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        color = HabitraTextSecondary,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.5.sp,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

/**
 * Row for a feature that is not implemented yet. Rendered inert and clearly labelled
 * rather than as a control that silently does nothing.
 *
 * @param title Row title.
 */
@Composable
private fun UnavailableRow(title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = HabitraDisabled,
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            text = "Segera hadir",
            color = HabitraSecondaryControl,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

/**
 * Lists archived habits with a restore action.
 *
 * @param state Current settings snapshot.
 * @param onRestore Invoked with the habit id to restore.
 */
@Composable
private fun ArchivedHabitsCard(state: SettingsUiState, onRestore: (String) -> Unit) {
    HabitraCard {
        if (state.archivedHabits.isEmpty()) {
            Text(
                text = "Belum ada kebiasaan diarsipkan.",
                color = HabitraSecondaryControl,
                style = MaterialTheme.typography.bodyMedium
            )
            return@HabitraCard
        }
        state.archivedHabits.forEachIndexed { index, habit ->
            if (index > 0) Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = habit.name,
                    color = HabitraTextPrimary,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Pulihkan",
                    color = HabitraEmerald,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .clickable(role = Role.Button) { onRestore(habit.id) }
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                )
            }
        }
    }
}

