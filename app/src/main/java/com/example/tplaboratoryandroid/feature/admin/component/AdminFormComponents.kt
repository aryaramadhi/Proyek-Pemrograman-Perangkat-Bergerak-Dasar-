package com.example.tplaboratoryandroid.feature.admin.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.tplaboratoryandroid.core.designsystem.component.AppCard
import com.example.tplaboratoryandroid.core.designsystem.component.PrimaryButton
import com.example.tplaboratoryandroid.core.designsystem.component.SecondaryButton
import com.example.tplaboratoryandroid.core.designsystem.theme.TpColors
import com.example.tplaboratoryandroid.core.designsystem.theme.TpCornerRadius
import com.example.tplaboratoryandroid.core.designsystem.theme.TpSpacing
import com.example.tplaboratoryandroid.core.ui.component.TpRemoteImage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun AdminFormErrorBanner(
    message: String?,
    modifier: Modifier = Modifier
) {
    if (message.isNullOrBlank()) return
    AppCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = TpColors.ErrorContainer,
        borderColor = TpColors.Error,
        contentPadding = PaddingValues(TpSpacing.Md)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = TpColors.OnErrorContainer
        )
    }
}

@Composable
fun AdminFieldLabel(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = TpColors.TextPrimary,
        modifier = modifier.padding(bottom = TpSpacing.Sm)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDatePickerField(
    label: String,
    isoDateValue: String,
    onIsoDateSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "dd/mm/yyyy",
    errorMessage: String? = null,
    enabled: Boolean = true
) {
    var showDialog by remember { mutableStateOf(false) }
    val displayText = remember(isoDateValue) { formatIsoToDisplay(isoDateValue) }

    Column(modifier = modifier.fillMaxWidth()) {
        AdminFieldLabel(text = label)
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = displayText,
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                enabled = enabled,
                isError = !errorMessage.isNullOrBlank(),
                placeholder = {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TpColors.Placeholder
                    )
                },
                trailingIcon = {
                    IconButton(
                        onClick = { if (enabled) showDialog = true },
                        enabled = enabled
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = "Pilih $label",
                            tint = TpColors.TextPrimary
                        )
                    }
                },
                supportingText = errorMessage?.takeIf { it.isNotBlank() }?.let { err ->
                    {
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = TpColors.Error
                        )
                    }
                },
                shape = RoundedCornerShape(TpCornerRadius.Medium),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = TpColors.Background,
                    unfocusedContainerColor = TpColors.Background,
                    disabledContainerColor = TpColors.SurfaceCard,
                    focusedBorderColor = TpColors.PrimaryBronze,
                    unfocusedBorderColor = TpColors.Divider,
                    errorBorderColor = TpColors.Error
                )
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(enabled = enabled) { showDialog = true }
            )
        }
    }

    if (showDialog) {
        val initialMillis = remember(isoDateValue) { parseIsoToUtcMillis(isoDateValue) }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            onIsoDateSelected(formatUtcMillisToIso(millis))
                        }
                        showDialog = false
                    }
                ) {
                    Text(text = "Pilih", color = TpColors.PrimaryBronze)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text(text = "Batal", color = TpColors.TextSecondary)
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDropdownField(
    label: String,
    selectedValue: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    enabled: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        AdminFieldLabel(text = label)
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { if (enabled) expanded = !expanded }
        ) {
            OutlinedTextField(
                value = selectedValue,
                onValueChange = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled),
                readOnly = true,
                enabled = enabled,
                isError = !errorMessage.isNullOrBlank(),
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                supportingText = errorMessage?.takeIf { it.isNotBlank() }?.let { err ->
                    {
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = TpColors.Error
                        )
                    }
                },
                shape = RoundedCornerShape(TpCornerRadius.Medium),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = TpColors.Background,
                    unfocusedContainerColor = TpColors.Background,
                    disabledContainerColor = TpColors.SurfaceCard,
                    focusedBorderColor = TpColors.PrimaryBronze,
                    unfocusedBorderColor = TpColors.Divider,
                    errorBorderColor = TpColors.Error
                )
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = TpColors.Background
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyLarge,
                                color = TpColors.TextPrimary
                            )
                        },
                        onClick = {
                            onOptionSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AdminFilePickerSlot(
    label: String,
    selectedFileName: String?,
    existingRemoteUrl: String?,
    onPickClick: () -> Unit,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    enabled: Boolean = true,
    isDocument: Boolean = false,
    onRemoveSelected: (() -> Unit)? = null
) {
    Column(modifier = modifier.fillMaxWidth()) {
        AdminFieldLabel(text = label)
        Surface(
            onClick = onPickClick,
            enabled = enabled,
            shape = RoundedCornerShape(TpCornerRadius.Medium),
            color = TpColors.Cream,
            border = BorderStroke(
                width = 1.dp,
                color = if (!errorMessage.isNullOrBlank()) TpColors.Error else TpColors.Gold
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = TpSpacing.Lg, vertical = TpSpacing.Md),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isDocument) Icons.Outlined.Description else Icons.Outlined.AddPhotoAlternate,
                    contentDescription = null,
                    tint = TpColors.PrimaryBronze,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(TpSpacing.Md))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pilih File",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TpColors.PrimaryBronze
                    )
                    Text(
                        text = selectedFileName?.takeIf { it.isNotBlank() }
                            ?: if (!existingRemoteUrl.isNullOrBlank()) "File saat ini tersimpan" else "Belum ada file dipilih",
                        style = MaterialTheme.typography.bodySmall,
                        color = TpColors.TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = "Pilih $label",
                    tint = TpColors.PrimaryBronze,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        val hasPreview = !selectedFileName.isNullOrBlank() || !existingRemoteUrl.isNullOrBlank()
        if (hasPreview) {
            Spacer(modifier = Modifier.height(TpSpacing.Sm))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(TpCornerRadius.Medium))
                    .border(1.dp, TpColors.Divider, RoundedCornerShape(TpCornerRadius.Medium))
                    .background(TpColors.Background)
                    .padding(TpSpacing.Sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isDocument && !existingRemoteUrl.isNullOrBlank() && selectedFileName.isNullOrBlank()) {
                    TpRemoteImage(
                        imageUrl = existingRemoteUrl,
                        contentDescription = label,
                        shape = RoundedCornerShape(TpCornerRadius.Small),
                        modifier = Modifier.size(44.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(TpCornerRadius.Small))
                            .background(TpColors.SurfaceCard),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isDocument) Icons.Outlined.Description else Icons.Outlined.AddPhotoAlternate,
                            contentDescription = null,
                            tint = TpColors.PrimaryBronze,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(TpSpacing.Md))
                Text(
                    text = selectedFileName?.takeIf { it.isNotBlank() }
                        ?: existingRemoteUrl?.substringAfterLast('/')
                        ?: "File terlampir",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = TpColors.TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (onRemoveSelected != null) {
                    IconButton(
                        onClick = onRemoveSelected,
                        enabled = enabled
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .border(1.dp, TpColors.Error, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Hapus $label",
                                tint = TpColors.Error,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(TpSpacing.Xs))
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = TpColors.Error
            )
        }
    }
}

@Composable
fun AdminSupportingImagesGroup(
    selectedFile1Name: String?,
    existingUrl1: String?,
    selectedFile2Name: String?,
    existingUrl2: String?,
    onPickImage1: () -> Unit,
    onPickImage2: () -> Unit,
    onClearPair: (() -> Unit)?,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    enabled: Boolean = true
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(TpCornerRadius.Card))
            .border(
                width = 1.dp,
                color = if (!errorMessage.isNullOrBlank()) TpColors.Error else TpColors.Gold,
                shape = RoundedCornerShape(TpCornerRadius.Card)
            )
            .padding(TpSpacing.Lg),
        verticalArrangement = Arrangement.spacedBy(TpSpacing.Lg)
    ) {
        AdminFilePickerSlot(
            label = "Gambar Pendukung 1 (Opsional)",
            selectedFileName = selectedFile1Name,
            existingRemoteUrl = existingUrl1,
            onPickClick = onPickImage1,
            enabled = enabled,
            onRemoveSelected = onClearPair
        )
        AdminFilePickerSlot(
            label = "Gambar Pendukung 2 (Opsional)",
            selectedFileName = selectedFile2Name,
            existingRemoteUrl = existingUrl2,
            onPickClick = onPickImage2,
            enabled = enabled,
            onRemoveSelected = onClearPair
        )
        Text(
            text = "Gambar pendukung wajib diisi berpasangan (keduanya diisi atau keduanya kosong). Format JPEG/PNG/WEBP maksimal 2MB.",
            style = MaterialTheme.typography.labelSmall,
            color = TpColors.TextSecondary
        )
        if (!errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = TpColors.Error
            )
        }
    }
}

@Composable
fun AdminInsertMarkerButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp),
        shape = RoundedCornerShape(TpCornerRadius.Medium),
        border = BorderStroke(1.dp, TpColors.Gold),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = TpColors.Background,
            contentColor = TpColors.TextPrimary
        )
    ) {
        Icon(
            imageVector = Icons.Outlined.Add,
            contentDescription = null,
            tint = TpColors.PrimaryBronze,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(TpSpacing.Sm))
        Text(
            text = "Sisipkan Gambar Pendukung",
            style = MaterialTheme.typography.titleSmall
        )
    }
}

@Composable
fun AdminFormActions(
    isSubmitting: Boolean,
    isEditMode: Boolean,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    onDeleteRequest: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(TpSpacing.Md)
    ) {
        PrimaryButton(
            text = if (isSubmitting) "Menyimpan..." else "Simpan",
            onClick = onSave,
            isLoading = isSubmitting,
            modifier = Modifier.widthIn(min = 160.dp)
        )
        SecondaryButton(
            text = "Batal",
            onClick = onCancel,
            enabled = !isSubmitting,
            modifier = Modifier.widthIn(min = 160.dp)
        )
        if (isEditMode && onDeleteRequest != null) {
            OutlinedButton(
                onClick = onDeleteRequest,
                enabled = !isSubmitting,
                modifier = Modifier
                    .widthIn(min = 160.dp)
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(TpCornerRadius.Medium),
                border = BorderStroke(1.dp, TpColors.Error),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = TpColors.Background,
                    contentColor = TpColors.Error
                )
            ) {
                Text(
                    text = "Hapus",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun AdminConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    isDestructive: Boolean = true,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = TpColors.Background,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TpColors.TextPrimary
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = TpColors.TextSecondary
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = confirmLabel,
                    color = if (isDestructive) TpColors.Error else TpColors.PrimaryBronze,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Batal",
                    color = TpColors.TextSecondary
                )
            }
        }
    )
}

private fun formatIsoToDisplay(isoDate: String): String {
    val trimmed = isoDate.trim()
    if (trimmed.isEmpty()) return ""
    val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
    val date = runCatching { parser.parse(trimmed.take(10)) }.getOrNull() ?: return trimmed
    return SimpleDateFormat("dd/MM/yyyy", Locale.US).format(date)
}

private fun parseIsoToUtcMillis(isoDate: String): Long? {
    val trimmed = isoDate.trim()
    if (trimmed.isEmpty()) return null
    val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        isLenient = false
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return runCatching { parser.parse(trimmed.take(10))?.time }.getOrNull()
}

private fun formatUtcMillisToIso(millis: Long): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formatter.format(Date(millis))
}
