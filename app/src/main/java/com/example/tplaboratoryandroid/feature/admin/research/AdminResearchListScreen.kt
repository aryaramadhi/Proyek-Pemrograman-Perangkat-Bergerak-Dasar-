package com.example.tplaboratoryandroid.feature.admin.research

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.tplaboratoryandroid.core.designsystem.component.AppCard
import com.example.tplaboratoryandroid.core.designsystem.component.AppChipTone
import com.example.tplaboratoryandroid.core.designsystem.component.EmptyState
import com.example.tplaboratoryandroid.core.designsystem.component.ErrorState
import com.example.tplaboratoryandroid.core.designsystem.component.LoadingIndicator
import com.example.tplaboratoryandroid.core.designsystem.theme.TPLaboratoryTheme
import com.example.tplaboratoryandroid.core.designsystem.theme.TpColors
import com.example.tplaboratoryandroid.core.designsystem.theme.TpSpacing
import com.example.tplaboratoryandroid.core.util.DateFormatters
import com.example.tplaboratoryandroid.domain.model.ResearchProject
import com.example.tplaboratoryandroid.feature.admin.component.AdminConfirmDialog
import com.example.tplaboratoryandroid.feature.admin.component.AdminFormErrorBanner
import com.example.tplaboratoryandroid.feature.admin.component.AdminManageHeader
import com.example.tplaboratoryandroid.feature.admin.component.AdminManageItemCard

@Composable
fun AdminResearchListScreen(
    uiState: AdminResearchListUiState,
    onAddClick: () -> Unit,
    onEditClick: (Int) -> Unit,
    onDeleteConfirm: (Int) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingDelete by remember { mutableStateOf<ResearchProject?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = TpSpacing.Xl, vertical = TpSpacing.Xl),
        verticalArrangement = Arrangement.spacedBy(TpSpacing.Lg)
    ) {
        item(key = "header") {
            AdminManageHeader(
                title = "Kelola Riset",
                subtitle = "Tambah, perbarui, atau hapus proyek riset TP Laboratory.",
                addButtonLabel = "Tambah Riset",
                onAddClick = onAddClick
            )
        }

        if (!uiState.successMessage.isNullOrBlank()) {
            item(key = "success") {
                AppCard(
                    containerColor = TpColors.Cream,
                    contentPadding = PaddingValues(TpSpacing.Md)
                ) {
                    Text(
                        text = uiState.successMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = TpColors.PrimaryBronze
                    )
                }
            }
        }

        if (!uiState.errorMessage.isNullOrBlank() && uiState.items.isNotEmpty()) {
            item(key = "error_banner") {
                AdminFormErrorBanner(message = uiState.errorMessage)
            }
        }

        if (uiState.isLoading && uiState.items.isEmpty()) {
            item(key = "loading") {
                LoadingIndicator(message = "Memuat daftar riset...")
            }
        } else if (uiState.errorMessage != null && uiState.items.isEmpty()) {
            item(key = "error") {
                ErrorState(message = uiState.errorMessage, onRetry = onRetry)
            }
        } else if (uiState.items.isEmpty()) {
            item(key = "empty") {
                EmptyState(
                    title = "Belum ada proyek riset",
                    message = "Gunakan tombol Tambah Riset untuk menambahkan proyek baru.",
                    actionLabel = "Muat Ulang",
                    onAction = onRetry
                )
            }
        } else {
            items(items = uiState.items, key = { it.id }) { project ->
                val isFinished = project.status.equals("Selesai", ignoreCase = true)
                val subtitle = listOfNotNull(
                    project.author?.takeIf { it.isNotBlank() },
                    DateFormatters.formatDateRange(project.startDate, project.endDate)
                ).joinToString(" | ")
                AdminManageItemCard(
                    title = project.title,
                    subtitle = subtitle,
                    thumbnailUrl = project.mainImageUrl,
                    badgeLabel = project.status.takeIf { it.isNotBlank() },
                    badgeTone = if (isFinished) AppChipTone.Cream else AppChipTone.Neutral,
                    isBusy = uiState.deletingId == project.id,
                    onEditClick = { onEditClick(project.id) },
                    onDeleteClick = { pendingDelete = project }
                )
            }
        }
    }

    pendingDelete?.let { target ->
        AdminConfirmDialog(
            title = "Hapus Proyek Riset?",
            message = "Proyek \"${target.title}\" akan dihapus secara permanen dari server.",
            confirmLabel = "Hapus",
            onConfirm = {
                pendingDelete = null
                onDeleteConfirm(target.id)
            },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AdminResearchListScreenPreview() {
    TPLaboratoryTheme {
        AdminResearchListScreen(
            uiState = AdminResearchListUiState(isLoading = false),
            onAddClick = {},
            onEditClick = {},
            onDeleteConfirm = {},
            onRetry = {}
        )
    }
}
