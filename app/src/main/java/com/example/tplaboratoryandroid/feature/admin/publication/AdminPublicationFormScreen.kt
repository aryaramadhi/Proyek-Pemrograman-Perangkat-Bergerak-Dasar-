package com.example.tplaboratoryandroid.feature.admin.publication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.example.tplaboratoryandroid.core.designsystem.component.AppTextField
import com.example.tplaboratoryandroid.core.designsystem.component.LoadingIndicator
import com.example.tplaboratoryandroid.core.designsystem.theme.TPLaboratoryTheme
import com.example.tplaboratoryandroid.core.designsystem.theme.TpSpacing
import com.example.tplaboratoryandroid.feature.admin.component.AdminConfirmDialog
import com.example.tplaboratoryandroid.feature.admin.component.AdminDropdownField
import com.example.tplaboratoryandroid.feature.admin.component.AdminFormActions
import com.example.tplaboratoryandroid.feature.admin.component.AdminFormErrorBanner

private val PUBLICATION_TYPES = listOf(
    "Publikasi Jurnal",
    "Prosiding Konferensi",
    "Hibah Penelitian",
    "Buku / Monograf",
    "Lainnya"
)

@Composable
fun AdminPublicationFormScreen(
    uiState: AdminPublicationFormUiState,
    onTitleChange: (String) -> Unit,
    onTypeChange: (String) -> Unit,
    onAuthorChange: (String) -> Unit,
    onJournalChange: (String) -> Unit,
    onYearChange: (String) -> Unit,
    onExternalLinkChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onDelete: () -> Unit,
    onCancel: () -> Unit,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.isFinished) {
        if (uiState.isFinished) {
            onFinished()
        }
    }

    LaunchedEffect(uiState.generalError) {
        if (!uiState.generalError.isNullOrBlank()) {
            scrollState.animateScrollTo(0)
        }
    }

    if (uiState.isLoadingInitial) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            LoadingIndicator(message = "Memuat data publikasi...")
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(scrollState)
            .padding(horizontal = TpSpacing.Xl, vertical = TpSpacing.Xl),
        verticalArrangement = Arrangement.spacedBy(TpSpacing.Lg)
    ) {
        AdminFormErrorBanner(message = uiState.generalError)

        AppTextField(
            value = uiState.title,
            onValueChange = onTitleChange,
            label = "Judul Publikasi",
            placeholder = "Masukkan judul publikasi...",
            errorMessage = uiState.titleError,
            enabled = !uiState.isSubmitting
        )

        AdminDropdownField(
            label = "Jenis",
            selectedValue = uiState.type,
            options = PUBLICATION_TYPES,
            onOptionSelected = onTypeChange,
            enabled = !uiState.isSubmitting
        )

        AppTextField(
            value = uiState.author,
            onValueChange = onAuthorChange,
            label = "Penulis",
            placeholder = "Masukkan nama penulis",
            enabled = !uiState.isSubmitting
        )

        AppTextField(
            value = uiState.journalOrScheme,
            onValueChange = onJournalChange,
            label = "Nama Jurnal / Skema",
            placeholder = "Masukkan nama jurnal",
            enabled = !uiState.isSubmitting
        )

        AppTextField(
            value = uiState.year,
            onValueChange = onYearChange,
            label = "Tahun",
            placeholder = "cth: 2026",
            errorMessage = uiState.yearError,
            enabled = !uiState.isSubmitting,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        AppTextField(
            value = uiState.externalLink,
            onValueChange = onExternalLinkChange,
            label = "DOI / tautan",
            placeholder = "https://doi.org/...",
            errorMessage = uiState.externalLinkError,
            enabled = !uiState.isSubmitting,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
        )

        AppTextField(
            value = uiState.description,
            onValueChange = onDescriptionChange,
            label = "Deskripsi Pencapaian (Opsional)",
            placeholder = "Ringkasan publikasi atau hibah...",
            enabled = !uiState.isSubmitting,
            singleLine = false,
            minLines = 3,
            maxLines = 8
        )

        val bottomErrorSummary = uiState.generalError ?: listOfNotNull(
            uiState.titleError,
            uiState.yearError,
            uiState.externalLinkError
        ).firstOrNull()?.let { "Periksa kembali isian yang ditandai merah: $it" }

        AdminFormErrorBanner(message = bottomErrorSummary)

        Spacer(modifier = Modifier.height(TpSpacing.Sm))

        AdminFormActions(
            isSubmitting = uiState.isSubmitting,
            isEditMode = uiState.isEditMode,
            onSave = onSubmit,
            onCancel = onCancel,
            onDeleteRequest = { showDeleteDialog = true }
        )

        Spacer(modifier = Modifier.height(TpSpacing.Lg))
    }

    if (showDeleteDialog) {
        AdminConfirmDialog(
            title = "Hapus Publikasi?",
            message = "Publikasi ini akan dihapus secara permanen.",
            confirmLabel = "Hapus",
            onConfirm = {
                showDeleteDialog = false
                onDelete()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AdminPublicationFormScreenPreview() {
    TPLaboratoryTheme {
        AdminPublicationFormScreen(
            uiState = AdminPublicationFormUiState(),
            onTitleChange = {},
            onTypeChange = {},
            onAuthorChange = {},
            onJournalChange = {},
            onYearChange = {},
            onExternalLinkChange = {},
            onDescriptionChange = {},
            onSubmit = {},
            onDelete = {},
            onCancel = {},
            onFinished = {}
        )
    }
}
