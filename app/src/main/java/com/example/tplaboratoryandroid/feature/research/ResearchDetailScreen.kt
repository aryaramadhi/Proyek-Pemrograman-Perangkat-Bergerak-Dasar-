package com.example.tplaboratoryandroid.feature.research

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
fun ResearchDetailScreen(
    uiState: ResearchDetailUiState,
    onRetry: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val project = uiState.project
    when {
        project != null -> {
            val isFinished = project.status.equals("Selesai", ignoreCase = true)
            ArticleDetailContent(
                title = project.title,
                mainImageUrl = project.mainImageUrl,
                dateLabel = DateFormatters.formatDateRange(project.startDate, project.endDate),
                authorLabel = project.author?.takeIf { it.isNotBlank() } ?: project.adminName,
                bodyText = project.description,
                supportingImage1Url = project.supportingImage1Url,
                supportingImage2Url = project.supportingImage2Url,
                backButtonLabel = "Kembali ke Katalog Riset",
                onBackClick = onNavigateBack,
                badgeLabel = project.status.takeIf { it.isNotBlank() },
                badgeTone = if (isFinished) AppChipTone.Cream else AppChipTone.Neutral,
                modifier = modifier
            )
        }
        uiState.isLoading -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                LoadingIndicator(message = "Memuat detail riset...")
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
                    title = "Detail riset tidak ditemukan",
                    message = "Data proyek riset tidak tersedia.",
                    actionLabel = "Kembali",
                    onAction = onNavigateBack
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ResearchDetailScreenPreview() {
    TPLaboratoryTheme {
        ResearchDetailScreen(
            uiState = ResearchDetailUiState(isLoading = false),
            onRetry = {},
            onNavigateBack = {}
        )
    }
}
