package com.example.tplaboratoryandroid.feature.admin.achievement

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.example.tplaboratoryandroid.core.designsystem.component.AppTextField
import com.example.tplaboratoryandroid.core.designsystem.component.LoadingIndicator
import com.example.tplaboratoryandroid.core.designsystem.theme.TPLaboratoryTheme
import com.example.tplaboratoryandroid.core.designsystem.theme.TpSpacing
import com.example.tplaboratoryandroid.core.util.FileReadResult
import com.example.tplaboratoryandroid.core.util.UriFileReader
import com.example.tplaboratoryandroid.domain.model.UploadFilePart
import com.example.tplaboratoryandroid.feature.admin.component.AdminConfirmDialog
import com.example.tplaboratoryandroid.feature.admin.component.AdminFieldLabel
import com.example.tplaboratoryandroid.feature.admin.component.AdminFilePickerSlot
import com.example.tplaboratoryandroid.feature.admin.component.AdminFormActions
import com.example.tplaboratoryandroid.feature.admin.component.AdminFormErrorBanner
import com.example.tplaboratoryandroid.feature.admin.component.AdminInsertMarkerButton
import com.example.tplaboratoryandroid.feature.admin.component.AdminSupportingImagesGroup

@Composable
fun AdminAchievementFormScreen(
    uiState: AdminAchievementFormUiState,
    onTitleChange: (String) -> Unit,
    onAuthorChange: (String) -> Unit,
    onYearChange: (String) -> Unit,
    onOrganizerChange: (String) -> Unit,
    onLevelChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onInsertMarker: () -> Unit,
    onMainImageSelected: (UploadFilePart) -> Unit,
    onMainImageError: (String) -> Unit,
    onProofDocumentSelected: (UploadFilePart) -> Unit,
    onProofDocumentError: (String) -> Unit,
    onClearSelectedProofDocument: () -> Unit,
    onSupportingImage1Selected: (UploadFilePart) -> Unit,
    onSupportingImage2Selected: (UploadFilePart) -> Unit,
    onSupportingImageError: (String) -> Unit,
    onClearSupportingImages: () -> Unit,
    onSubmit: () -> Unit,
    onDelete: () -> Unit,
    onCancel: () -> Unit,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    val mainImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            when (val res = UriFileReader.readImage(context, uri)) {
                is FileReadResult.Success -> onMainImageSelected(res.part)
                is FileReadResult.Error -> onMainImageError(res.message)
            }
        }
    }
    val proofDocPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            when (val res = UriFileReader.readProofDocument(context, uri)) {
                is FileReadResult.Success -> onProofDocumentSelected(res.part)
                is FileReadResult.Error -> onProofDocumentError(res.message)
            }
        }
    }
    val supImage1Picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            when (val res = UriFileReader.readImage(context, uri)) {
                is FileReadResult.Success -> onSupportingImage1Selected(res.part)
                is FileReadResult.Error -> onSupportingImageError(res.message)
            }
        }
    }
    val supImage2Picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            when (val res = UriFileReader.readImage(context, uri)) {
                is FileReadResult.Success -> onSupportingImage2Selected(res.part)
                is FileReadResult.Error -> onSupportingImageError(res.message)
            }
        }
    }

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
            LoadingIndicator(message = "Memuat data prestasi...")
        }
        return
    }

    val imageMimeFilter = arrayOf("image/jpeg", "image/png", "image/webp")
    val documentMimeFilter = arrayOf("application/pdf", "image/jpeg", "image/png", "image/webp")
    val hasSupporting = uiState.selectedSupportingImage1 != null ||
        uiState.selectedSupportingImage2 != null ||
        !uiState.existingSupportingImage1Url.isNullOrBlank() ||
        !uiState.existingSupportingImage2Url.isNullOrBlank()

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
            label = "Judul prestasi & pencapaian",
            placeholder = "Masukkan judul prestasi & pencapaian...",
            errorMessage = uiState.titleError,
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
            value = uiState.year,
            onValueChange = onYearChange,
            label = "Tahun Diperoleh",
            placeholder = "cth: 2026",
            errorMessage = uiState.yearError,
            enabled = !uiState.isSubmitting,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        AppTextField(
            value = uiState.organizer,
            onValueChange = onOrganizerChange,
            label = "Penyelenggara (Opsional)",
            placeholder = "Masukkan nama penyelenggara",
            enabled = !uiState.isSubmitting
        )

        AppTextField(
            value = uiState.level,
            onValueChange = onLevelChange,
            label = "Tingkat (Opsional)",
            placeholder = "Contoh: Nasional atau Internasional",
            enabled = !uiState.isSubmitting
        )

        AdminFilePickerSlot(
            label = if (uiState.isEditMode) "Gambar prestasi & pencapaian" else "Gambar utama",
            selectedFileName = uiState.selectedMainImage?.fileName,
            existingRemoteUrl = uiState.existingMainImageUrl,
            onPickClick = { mainImagePicker.launch(imageMimeFilter) },
            errorMessage = uiState.mainImageError,
            enabled = !uiState.isSubmitting
        )

        AdminFilePickerSlot(
            label = "Dokumentasi Bukti (Opsional)",
            selectedFileName = uiState.selectedProofDocument?.fileName,
            existingRemoteUrl = uiState.existingProofDocumentUrl,
            onPickClick = { proofDocPicker.launch(documentMimeFilter) },
            errorMessage = uiState.proofDocumentError,
            enabled = !uiState.isSubmitting,
            isDocument = true,
            onRemoveSelected = if (uiState.selectedProofDocument != null) {
                onClearSelectedProofDocument
            } else {
                null
            }
        )

        AdminSupportingImagesGroup(
            selectedFile1Name = uiState.selectedSupportingImage1?.fileName,
            existingUrl1 = if (uiState.removeSupportingImages) null else uiState.existingSupportingImage1Url,
            selectedFile2Name = uiState.selectedSupportingImage2?.fileName,
            existingUrl2 = if (uiState.removeSupportingImages) null else uiState.existingSupportingImage2Url,
            onPickImage1 = { supImage1Picker.launch(imageMimeFilter) },
            onPickImage2 = { supImage2Picker.launch(imageMimeFilter) },
            onClearPair = if (hasSupporting) onClearSupportingImages else null,
            errorMessage = uiState.supportingImagesError,
            enabled = !uiState.isSubmitting
        )

        Column(modifier = Modifier.fillMaxWidth()) {
            AdminFieldLabel(text = "Isi prestasi & pencapaian")
            AdminInsertMarkerButton(
                onClick = onInsertMarker,
                enabled = !uiState.isSubmitting
            )
            Spacer(modifier = Modifier.height(TpSpacing.Sm))
            AppTextField(
                value = uiState.description,
                onValueChange = onDescriptionChange,
                placeholder = "Tulis isi prestasi & pencapaian...",
                enabled = !uiState.isSubmitting,
                singleLine = false,
                minLines = 5,
                maxLines = 10
            )
        }

        val bottomErrorSummary = uiState.generalError ?: listOfNotNull(
            uiState.titleError,
            uiState.yearError,
            uiState.mainImageError,
            uiState.proofDocumentError,
            uiState.supportingImagesError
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
            title = "Hapus Prestasi?",
            message = "Prestasi ini akan dihapus secara permanen.",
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
private fun AdminAchievementFormScreenPreview() {
    TPLaboratoryTheme {
        AdminAchievementFormScreen(
            uiState = AdminAchievementFormUiState(),
            onTitleChange = {},
            onAuthorChange = {},
            onYearChange = {},
            onOrganizerChange = {},
            onLevelChange = {},
            onDescriptionChange = {},
            onInsertMarker = {},
            onMainImageSelected = {},
            onMainImageError = {},
            onProofDocumentSelected = {},
            onProofDocumentError = {},
            onClearSelectedProofDocument = {},
            onSupportingImage1Selected = {},
            onSupportingImage2Selected = {},
            onSupportingImageError = {},
            onClearSupportingImages = {},
            onSubmit = {},
            onDelete = {},
            onCancel = {},
            onFinished = {}
        )
    }
}
