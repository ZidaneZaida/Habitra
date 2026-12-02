package com.habitra.app.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.habitra.app.core.designsystem.theme.HabitraElevated
import com.habitra.app.core.designsystem.theme.HabitraEmerald
import com.habitra.app.core.designsystem.theme.HabitraError
import com.habitra.app.core.designsystem.theme.HabitraSecondaryControl
import com.habitra.app.core.designsystem.theme.HabitraTextPrimary
import com.habitra.app.core.designsystem.theme.HabitraTextSecondary
import com.habitra.app.core.designsystem.theme.HabitraWarning

/**
 * Confirmation dialog used for archive, delete, and restore actions.
 * The confirm colour is explicit so archive (emerald) and delete (error red) stay distinguishable.
 *
 * @param title Dialog title.
 * @param body Explanatory body copy describing the consequence.
 * @param confirmLabel Label of the confirming action.
 * @param onConfirm Invoked when the user confirms.
 * @param onDismiss Invoked when the user cancels or dismisses the dialog.
 * @param modifier Modifier applied to the dialog.
 * @param confirmColor Colour of the confirm action label.
 */
@Composable
fun HabitraConfirmDialog(
    title: String,
    body: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    confirmColor: Color = HabitraEmerald
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        containerColor = HabitraElevated,
        title = {
            Text(
                text = title,
                color = HabitraTextPrimary,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Text(
                text = body,
                color = HabitraTextSecondary,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = confirmLabel,
                    color = confirmColor,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Batal",
                    color = HabitraSecondaryControl,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    )
}

/**
 * Convenience wrapper that pre-selects the destructive colour for permanent deletion.
 *
 * @param title Dialog title.
 * @param body Explanatory body copy.
 * @param onConfirm Invoked when the user confirms deletion.
 * @param onDismiss Invoked when the user cancels.
 * @param modifier Modifier applied to the dialog.
 */
@Composable
fun HabitraDeleteDialog(
    title: String,
    body: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    HabitraConfirmDialog(
        title = title,
        body = body,
        confirmLabel = "Hapus",
        onConfirm = onConfirm,
        onDismiss = onDismiss,
        modifier = modifier,
        confirmColor = HabitraError
    )
}
/**
 * Material 3 time picker dialog for the custom day-reset hour.
 *
 * @param initialHour Initially selected hour (0-23).
 * @param initialMinute Initially selected minute (0-59).
 * @param onConfirm Invoked with the selected hour and minute.
 * @param onDismiss Invoked when the user cancels.
 * @param title Dialog title.
 * @param supporting Optional supporting copy below the title.
 * @param modifier Modifier applied to the dialog.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitraTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onConfirm: (hour: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Pergantian Hari",
    supporting: String? = "Tentukan kapan hari baru dimulai untuk pencatatan kebiasaan."
) {
    val state = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier,
        containerColor = HabitraElevated,
        title = {
            Text(
                text = title,
                color = HabitraTextPrimary,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Column {
                if (supporting != null) {
                    Text(
                        text = supporting,
                        color = HabitraTextSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
                TimePicker(state = state)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Contoh: aktivitas pukul 02.00 masih dihitung sebagai hari sebelumnya.",
                    color = HabitraWarning,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(state.hour, state.minute) }) {
                Text(
                    text = "Simpan",
                    color = HabitraEmerald,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Batal",
                    color = HabitraSecondaryControl,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    )
}

