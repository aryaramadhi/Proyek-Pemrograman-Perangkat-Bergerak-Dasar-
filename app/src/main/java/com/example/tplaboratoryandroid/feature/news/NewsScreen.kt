package com.example.tplaboratoryandroid.feature.news

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tplaboratoryandroid.core.designsystem.component.AppCard
import com.example.tplaboratoryandroid.core.designsystem.component.EmptyState
import com.example.tplaboratoryandroid.core.designsystem.component.ErrorState
import com.example.tplaboratoryandroid.core.designsystem.component.LoadingIndicator
import com.example.tplaboratoryandroid.core.designsystem.component.SecondaryButton
import com.example.tplaboratoryandroid.core.designsystem.theme.TPLaboratoryTheme
import com.example.tplaboratoryandroid.core.designsystem.theme.TpColors
import com.example.tplaboratoryandroid.core.designsystem.theme.TpCornerRadius
import com.example.tplaboratoryandroid.core.designsystem.theme.TpSpacing
import com.example.tplaboratoryandroid.core.ui.component.TpRemoteImage
import com.example.tplaboratoryandroid.core.util.ContentBodyParser
import com.example.tplaboratoryandroid.domain.model.NewsArticle

@Composable
fun NewsScreen(
    uiState: NewsListUiState,
    onSelectAchievementsTab: () -> Unit,
    onArticleClick: (Int) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        KabarTabBar(
            selectedSection = KabarSection.NEWS,
            onSelectNews = {},
            onSelectAchievements = onSelectAchievementsTab
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = TpSpacing.Xl,
                vertical = TpSpacing.Xl
            ),
            verticalArrangement = Arrangement.spacedBy(TpSpacing.Xl)
        ) {
            item(key = "header") {
                Column {
                    Text(
                        text = "Berita",
                        style = MaterialTheme.typography.displaySmall,
                        color = TpColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(TpSpacing.Sm))
                    Text(
                        text = "Kabar dari TP Laboratory Research Group.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TpColors.TextSecondary
                    )
                }
            }

            if (uiState.isLoading && uiState.articles.isEmpty()) {
                item(key = "loading") {
                    LoadingIndicator(message = "Memuat berita terbaru...")
                }
            } else if (uiState.errorMessage != null && uiState.articles.isEmpty()) {
                item(key = "error") {
                    ErrorState(
                        message = uiState.errorMessage,
                        onRetry = onRetry
                    )
                }
            } else if (uiState.articles.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        title = "Belum ada berita",
                        message = "Berita dan isu terbaru akan tampil di sini setelah tersedia dari server.",
                        actionLabel = "Muat Ulang",
                        onAction = onRetry
                    )
                }
            } else {
                if (uiState.errorMessage != null) {
                    item(key = "cache_notice") {
                        AppCard(
                            containerColor = TpColors.Cream,
                            contentPadding = PaddingValues(TpSpacing.Md)
                        ) {
                            Text(
                                text = "Menampilkan data cache lokal. ${uiState.errorMessage}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TpColors.TextPrimary
                            )
                            Spacer(modifier = Modifier.height(TpSpacing.Sm))
                            SecondaryButton(text = "Muat Ulang", onClick = onRetry)
                        }
                    }
                }

                items(items = uiState.articles, key = { it.id }) { article ->
                    NewsArticleCard(
                        article = article,
                        onClick = { onArticleClick(article.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun NewsArticleCard(
    article: NewsArticle,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(TpCornerRadius.Card))
            .clickable(onClick = onClick)
    ) {
        if (!article.mainImageUrl.isNullOrBlank()) {
            TpRemoteImage(
                imageUrl = article.mainImageUrl,
                contentDescription = article.title,
                shape = RoundedCornerShape(TpCornerRadius.Card),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
            )
            Spacer(modifier = Modifier.height(TpSpacing.Md))
        }
        Text(
            text = article.title,
            style = MaterialTheme.typography.headlineMedium,
            color = TpColors.PrimaryBronze
        )
        val cleanContent = ContentBodyParser.stripInlineMarkers(article.content)
        if (cleanContent.isNotBlank()) {
            Spacer(modifier = Modifier.height(TpSpacing.Sm))
            Text(
                text = cleanContent,
                style = MaterialTheme.typography.bodyMedium,
                color = TpColors.TextSecondary,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(TpSpacing.Md))
        Text(
            text = "Lihat Detail Berita",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = TpColors.PrimaryBronze
        )
        Spacer(modifier = Modifier.height(TpSpacing.Lg))
        HorizontalDivider(thickness = 1.dp, color = TpColors.Divider)
    }
}

@Preview(showBackground = true)
@Composable
private fun NewsScreenPreview() {
    TPLaboratoryTheme {
        NewsScreen(
            uiState = NewsListUiState(isLoading = false),
            onSelectAchievementsTab = {},
            onArticleClick = {},
            onRetry = {}
        )
    }
}
