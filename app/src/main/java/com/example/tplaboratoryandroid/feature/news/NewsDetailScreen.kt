package com.example.tplaboratoryandroid.feature.news

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.tplaboratoryandroid.core.designsystem.component.AppChipTone
import com.example.tplaboratoryandroid.core.designsystem.component.EmptyState
import com.example.tplaboratoryandroid.core.designsystem.component.ErrorState
import com.example.tplaboratoryandroid.core.designsystem.component.LoadingIndicator
import com.example.tplaboratoryandroid.core.designsystem.theme.TPLaboratoryTheme
import com.example.tplaboratoryandroid.core.ui.component.ArticleDetailContent
import com.example.tplaboratoryandroid.core.util.DateFormatters

@Composable
fun NewsDetailScreen(
    uiState: NewsDetailUiState,
    onRetry: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val article = uiState.article
    when {
        article != null -> {
            ArticleDetailContent(
                title = article.title,
                mainImageUrl = article.mainImageUrl,
                dateLabel = DateFormatters.formatIndonesianDate(article.releaseDate ?: article.createdAt),
                authorLabel = article.author?.takeIf { it.isNotBlank() } ?: article.adminName,
                bodyText = article.content,
                supportingImage1Url = article.supportingImage1Url,
                supportingImage2Url = article.supportingImage2Url,
                backButtonLabel = "Kembali ke Berita",
                onBackClick = onNavigateBack,
                badgeLabel = article.topic?.takeIf { it.isNotBlank() },
                badgeTone = AppChipTone.Cream,
                modifier = modifier
            )
        }
        uiState.isLoading -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                LoadingIndicator(message = "Memuat detail berita...")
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
                    title = "Detail berita tidak ditemukan",
                    message = "Data berita tidak tersedia.",
                    actionLabel = "Kembali",
                    onAction = onNavigateBack
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NewsDetailScreenPreview() {
    TPLaboratoryTheme {
        NewsDetailScreen(
            uiState = NewsDetailUiState(isLoading = false),
            onRetry = {},
            onNavigateBack = {}
        )
    }
}
