package com.example.tplaboratoryandroid.feature.achievement

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.tooling.preview.Preview
import com.example.tplaboratoryandroid.core.designsystem.component.AppChipTone
import com.example.tplaboratoryandroid.core.designsystem.component.EmptyState
import com.example.tplaboratoryandroid.core.designsystem.component.ErrorState
import com.example.tplaboratoryandroid.core.designsystem.component.LoadingIndicator
import com.example.tplaboratoryandroid.core.designsystem.theme.TPLaboratoryTheme
import com.example.tplaboratoryandroid.core.network.ImageUrlNormalizer
import com.example.tplaboratoryandroid.core.ui.component.ArticleDetailContent
import com.example.tplaboratoryandroid.core.ui.component.DetailMetadataItem
import com.example.tplaboratoryandroid.core.util.DateFormatters

@Composable
fun AchievementDetailScreen(
    uiState: AchievementDetailUiState,
    onRetry: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    val achievement = uiState.achievement

    when {
        achievement != null -> {
            val extraMetadata = buildList {
                achievement.organizer?.takeIf { it.isNotBlank() }?.let { organizer ->
                    add(DetailMetadataItem(Icons.Outlined.EmojiEvents, "Penyelenggara: $organizer"))
                }
            }
            val normalizedDocUrl = ImageUrlNormalizer.normalize(achievement.proofDocumentUrl)

            ArticleDetailContent(
                title = achievement.title,
                mainImageUrl = achievement.mainImageUrl,
                dateLabel = achievement.year?.toString()
                    ?: DateFormatters.formatIndonesianDate(achievement.createdAt),
                authorLabel = achievement.author?.takeIf { it.isNotBlank() },
                bodyText = achievement.description,
                supportingImage1Url = achievement.supportingImage1Url,
                supportingImage2Url = achievement.supportingImage2Url,
                backButtonLabel = "Kembali ke Prestasi & Pencapaian",
                onBackClick = onNavigateBack,
                badgeLabel = achievement.level?.takeIf { it.isNotBlank() },
                badgeTone = AppChipTone.Cream,
                extraMetadata = extraMetadata,
                documentButtonLabel = if (normalizedDocUrl != null) "Lihat Dokumentasi Bukti" else null,
                onOpenDocument = normalizedDocUrl?.let { url ->
                    { runCatching { uriHandler.openUri(url) } }
                },
                modifier = modifier
            )
        }
        uiState.isLoading -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                LoadingIndicator(message = "Memuat detail prestasi...")
            }
        }
        uiState.errorMessage != null -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                ErrorState(
                    message = uiState.errorMessage,
                    onRetry = onRetry
                )
            }
        }
        else -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                EmptyState(
                    title = "Detail prestasi tidak ditemukan",
                    message = "Data prestasi tidak tersedia.",
                    actionLabel = "Kembali",
                    onAction = onNavigateBack
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AchievementDetailScreenPreview() {
    TPLaboratoryTheme {
        AchievementDetailScreen(
            uiState = AchievementDetailUiState(isLoading = false),
            onRetry = {},
            onNavigateBack = {}
        )
    }
}
