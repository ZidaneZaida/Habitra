package com.habitra.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.habitra.app.HabitraApplication
import com.habitra.app.domain.model.InputType
import com.habitra.app.domain.model.RoutineBlock
import com.habitra.app.ui.screen.addhabit.AddHabitUiState
import com.habitra.app.ui.screen.addhabit.AddHabitViewModel
import java.util.Locale
import com.habitra.app.core.designsystem.component.HabitraChip
import com.habitra.app.core.designsystem.component.HabitraPrimaryButton
import com.habitra.app.core.designsystem.component.HabitraSegmentedControl
import com.habitra.app.core.designsystem.component.HabitraTimePickerDialog
import com.habitra.app.core.designsystem.theme.HabitraBlack
import com.habitra.app.core.designsystem.theme.HabitraBorder
import com.habitra.app.core.designsystem.theme.HabitraElevated
import com.habitra.app.core.designsystem.theme.HabitraEmerald
import com.habitra.app.core.designsystem.theme.HabitraError
import com.habitra.app.core.designsystem.theme.HabitraMiniBorder
import com.habitra.app.core.designsystem.theme.HabitraMiniContainer
import com.habitra.app.core.designsystem.theme.HabitraSecondaryControl
import com.habitra.app.core.designsystem.theme.HabitraSurface
import com.habitra.app.core.designsystem.theme.HabitraTextPrimary
import com.habitra.app.core.designsystem.theme.HabitraTextSecondary

/**
 * Screen 2 — Tambah / Edit Habit.
 * Full-screen form with inline validation and a sticky save action (design spec §Screen 2).
 *
 * @param habitId Null when creating a habit, existing id when editing.
 * @param onBack Invoked when the user leaves the screen without saving.
 * @param onSaved Invoked after a successful save.
 * @param modifier Modifier applied to the screen.
 */
@Composable
fun AddHabitScreen(
    habitId: String?,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier
) {
    val app = LocalContext.current.applicationContext as HabitraApplication
    val viewModel: AddHabitViewModel = viewModel(
        key = "add-habit-${habitId ?: "new"}",
        factory = viewModelFactory {
            initializer { AddHabitViewModel(app.repository, habitId) }
        }
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showTimePicker by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(HabitraBlack)
            .imePadding()
    ) {
        AddHabitTopBar(
            isEditing = state.isEditing,
            onBack = onBack,
            onSave = { viewModel.save(onSaved) }
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            FormFieldLabel("NAMA KEBIASAAN")
            OutlinedTextField(
                value = state.name,
                onValueChange = viewModel::onNameChange,
                placeholder = { Text("Contoh: Membaca buku", color = HabitraSecondaryControl) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = habitraFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
            )
            Text(
                text = "${state.name.length}/60",
                color = HabitraSecondaryControl,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.End
            )

            Spacer(modifier = Modifier.height(20.dp))
            FormFieldLabel("ROUTINE BLOCK")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RoutineBlock.entries.forEach { block ->
                    HabitraChip(
                        label = block.displayName,
                        selected = state.routineBlock == block,
                        onClick = { viewModel.onBlockChange(block) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            FormFieldLabel("IDENTITY")
            IdentitySelector(
                state = state,
                onIdentityChange = viewModel::onIdentityChange
            )

            Spacer(modifier = Modifier.height(20.dp))
            FormFieldLabel("INPUT TYPE")
            HabitraSegmentedControl(
                options = listOf("Binary", "Counter"),
                selectedIndex = if (state.inputType == InputType.BINARY) 0 else 1,
                onSelect = { index ->
                    viewModel.onInputTypeChange(if (index == 0) InputType.BINARY else InputType.COUNTER)
                }
            )

            Spacer(modifier = Modifier.height(20.dp))
            FormFieldLabel("TARGET KEBIASAAN")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TargetField(
                    label = "TARGET MINI",
                    value = state.targetMini,
                    unit = state.unit,
                    onValueChange = viewModel::onMiniChange,
                    onUnitChange = viewModel::onUnitChange,
                    modifier = Modifier.weight(1f)
                )
                TargetField(
                    label = "TARGET IDEAL",
                    value = state.targetIdeal,
                    unit = state.unit,
                    onValueChange = viewModel::onIdealChange,
                    onUnitChange = viewModel::onUnitChange,
                    modifier = Modifier.weight(1f)
                )
            }
            Text(
                text = "Target ideal harus lebih besar atau sama dengan target mini.",
                color = HabitraSecondaryControl,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))
            FormFieldLabel("HARI AKTIF")
            DaySelector(
                activeDays = state.activeDays,
                onToggle = viewModel::onDayToggle
            )

            Spacer(modifier = Modifier.height(20.dp))
            ReminderSection(
                state = state,
                onToggle = viewModel::onReminderToggle,
                onPickTime = { showTimePicker = true }
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
        BottomSaveBar(
            isSaving = state.isSaving,
            error = state.error,
            onSave = { viewModel.save(onSaved) }
        )
    }

    if (showTimePicker) {
        HabitraTimePickerDialog(
            initialHour = state.reminderHour,
            initialMinute = state.reminderMinute,
            onConfirm = { hour, minute ->
                viewModel.onReminderTimeChange(hour, minute)
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false },
            title = "Waktu Pengingat",
            supporting = "Pilih waktu pengingat harian untuk kebiasaan ini."
        )
    }
}

private val dayLabels = listOf("S", "S", "R", "K", "J", "S", "M")

/**
 * Top bar with back navigation and a save action.
 *
 * @param isEditing Whether the form edits an existing habit.
 * @param onBack Invoked when back is pressed.
 * @param onSave Invoked when save is pressed.
 */
@Composable
private fun AddHabitTopBar(isEditing: Boolean, onBack: () -> Unit, onSave: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Kembali",
                tint = HabitraTextPrimary
            )
        }
        Text(
            text = if (isEditing) "Edit Kebiasaan" else "Tambah Kebiasaan",
            color = HabitraTextPrimary,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "Simpan",
            color = HabitraEmerald,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .clickable(role = Role.Button, onClick = onSave)
                .padding(horizontal = 12.dp, vertical = 12.dp)
        )
    }
}

/**
 * Uppercase field label used across the form.
 *
 * @param text Label text.
 */
@Composable
private fun FormFieldLabel(text: String) {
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
 * Shared AMOLED styling for form text fields.
 */
@Composable
private fun habitraFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = HabitraSurface,
    unfocusedContainerColor = HabitraSurface,
    focusedBorderColor = HabitraEmerald,
    unfocusedBorderColor = HabitraBorder,
    focusedTextColor = HabitraTextPrimary,
    unfocusedTextColor = HabitraTextPrimary,
    cursorColor = HabitraEmerald
)

/**
 * Dropdown identity selector.
 *
 * @param state Current form state.
 * @param onIdentityChange Invoked with the chosen identity id.
 */
@Composable
private fun IdentitySelector(state: AddHabitUiState, onIdentityChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val selectedName = state.identities.firstOrNull { it.id == state.identityId }?.name ?: "Pilih identitas"

    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .background(HabitraSurface, RoundedCornerShape(12.dp))
                .border(1.dp, HabitraBorder, RoundedCornerShape(12.dp))
                .clickable(role = Role.DropdownList) { expanded = true }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = selectedName, color = HabitraTextPrimary, style = MaterialTheme.typography.bodyLarge)
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = "Buka daftar identitas",
                tint = HabitraSecondaryControl
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = HabitraElevated
        ) {
            state.identities.forEach { identity ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = identity.name,
                            color = if (identity.id == state.identityId) HabitraEmerald else HabitraTextPrimary
                        )
                    },
                    onClick = {
                        onIdentityChange(identity.id)
                        expanded = false
                    }
                )
            }
        }
    }
}


/**
 * Numeric target field with an inline unit editor.
 *
 * @param label Field label, e.g. "TARGET MINI".
 * @param value Current numeric value as text.
 * @param unit Measurement unit shown under the number.
 * @param onValueChange Invoked with the new numeric text.
 * @param onUnitChange Invoked with the new unit text.
 * @param modifier Modifier applied to the field.
 */
@Composable
private fun TargetField(
    label: String,
    value: String,
    unit: String,
    onValueChange: (String) -> Unit,
    onUnitChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(HabitraSurface, RoundedCornerShape(12.dp))
            .border(1.dp, HabitraBorder, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Text(
            text = label,
            color = HabitraSecondaryControl,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = habitraFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
        )
        OutlinedTextField(
            value = unit,
            onValueChange = onUnitChange,
            singleLine = true,
            placeholder = { Text("unit", color = HabitraSecondaryControl) },
            colors = habitraFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
        )
    }
}

/**
 * Seven weekday toggles, Monday first, each with a 48 dp touch target.
 *
 * @param activeDays Selected ISO weekday numbers.
 * @param onToggle Invoked with the tapped weekday number.
 */
@Composable
private fun DaySelector(activeDays: Set<Int>, onToggle: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        dayLabels.forEachIndexed { index, label ->
            val day = index + 1
            val selected = day in activeDays
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .background(
                        color = if (selected) HabitraMiniContainer else HabitraSurface,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = if (selected) HabitraMiniBorder else HabitraBorder,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable(role = Role.Checkbox) { onToggle(day) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    color = if (selected) HabitraEmerald else HabitraSecondaryControl,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}


/**
 * Reminder toggle with a reveal-on-demand time row.
 *
 * @param state Current form state.
 * @param onToggle Invoked when the switch changes.
 * @param onPickTime Invoked when the time row is tapped.
 */
@Composable
private fun ReminderSection(
    state: AddHabitUiState,
    onToggle: (Boolean) -> Unit,
    onPickTime: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Aktifkan pengingat",
                color = HabitraTextPrimary,
                style = MaterialTheme.typography.bodyLarge
            )
            Switch(
                checked = state.reminderEnabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = HabitraBlack,
                    checkedTrackColor = HabitraEmerald,
                    uncheckedThumbColor = HabitraSecondaryControl,
                    uncheckedTrackColor = HabitraElevated
                )
            )
        }
        if (state.reminderEnabled) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .background(HabitraSurface, RoundedCornerShape(12.dp))
                    .border(1.dp, HabitraBorder, RoundedCornerShape(12.dp))
                    .clickable(role = Role.Button, onClick = onPickTime)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Waktu pengingat",
                    color = HabitraTextPrimary,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = String.format(Locale("id", "ID"), "%02d:%02d", state.reminderHour, state.reminderMinute),
                    color = HabitraEmerald,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

/**
 * Sticky bottom save action plus inline error message.
 *
 * @param isSaving Disables the button while a write is in flight.
 * @param error Validation message to display, if any.
 * @param onSave Invoked when the button is pressed.
 */
@Composable
private fun BottomSaveBar(isSaving: Boolean, error: String?, onSave: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(HabitraBlack)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        if (error != null) {
            Text(
                text = error,
                color = HabitraError,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
        HabitraPrimaryButton(
            text = if (isSaving) "Menyimpan…" else "Simpan Kebiasaan",
            onClick = onSave,
            enabled = !isSaving
        )
    }
}

