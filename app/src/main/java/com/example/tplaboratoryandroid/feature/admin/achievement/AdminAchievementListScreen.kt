package com.example.tplaboratoryandroid.feature.admin.achievement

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
import com.example.tplaboratoryandroid.domain.model.Achievement
import com.example.tplaboratoryandroid.feature.admin.component.AdminConfirmDialog
import com.example.tplaboratoryandroid.feature.admin.component.AdminFormErrorBanner
import com.example.tplaboratoryandroid.feature.admin.component.AdminManageHeader
import com.example.tplaboratoryandroid.feature.admin.component.AdminManageItemCard

@Composable
fun AdminAchievementListScreen(
    uiState: AdminAchievementListUiState,
    onAddClick: () -> Unit,
    onEditClick: (Int) -> Unit,
    onDeleteConfirm: (Int) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pendingDelete by remember { mutableStateOf<Achievement?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = TpSpacing.Xl, vertical = TpSpacing.Xl),
        verticalArrangement = Arrangement.spacedBy(TpSpacing.Lg)
    ) {
        item(key = "header") {
            AdminManageHeader(
                title = "Kelola Prestasi & Pencapaian",
                subtitle = "Tambah, perbarui, atau hapus catatan prestasi TP Laboratory.",
                addButtonLabel = "Tambah Prestasi",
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
                LoadingIndicator(message = "Memuat daftar prestasi...")
            }
        } else if (uiState.errorMessage != null && uiState.items.isEmpty()) {
            item(key = "error") {
                ErrorState(message = uiState.errorMessage, onRetry = onRetry)
            }
        } else if (uiState.items.isEmpty()) {
            item(key = "empty") {
                EmptyState(
                    title = "Belum ada prestasi",
                    message = "Gunakan tombol Tambah Prestasi untuk menambahkan pencapaian baru.",
                    actionLabel = "Muat Ulang",
                    onAction = onRetry
                )
            }
        } else {
            items(items = uiState.items, key = { it.id }) { achievement ->
                val subtitle = listOfNotNull(
                    achievement.organizer?.takeIf { it.isNotBlank() },
                    achievement.author?.takeIf { it.isNotBlank() },
                    achievement.year?.toString()
                ).joinToString(" | ")
                AdminManageItemCard(
                    title = achievement.title,
                    subtitle = subtitle,
                    thumbnailUrl = achievement.mainImageUrl,
                    badgeLabel = achievement.level?.takeIf { it.isNotBlank() }
                        ?: achievement.year?.toString(),
                    badgeTone = AppChipTone.Cream,
                    isBusy = uiState.deletingId == achievement.id,
                    onEditClick = { onEditClick(achievement.id) },
                    onDeleteClick = { pendingDelete = achievement }
                )
            }
        }
    }

    pendingDelete?.let { target ->
        AdminConfirmDialog(
            title = "Hapus Prestasi?",
            message = "Prestasi \"${target.title}\" akan dihapus secara permanen dari server.",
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
private fun AdminAchievementListScreenPreview() {
    TPLaboratoryTheme {
        AdminAchievementListScreen(
            uiState = AdminAchievementListUiState(isLoading = false),
            onAddClick = {},
            onEditClick = {},
            onDeleteConfirm = {},
            onRetry = {}
        )
    }
}
