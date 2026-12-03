package com.example.tplaboratoryandroid.feature.achievement

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.tplaboratoryandroid.core.util.DateFormatters
import com.example.tplaboratoryandroid.domain.model.Achievement
import com.example.tplaboratoryandroid.feature.news.KabarSection
import com.example.tplaboratoryandroid.feature.news.KabarTabBar

@Composable
fun AchievementScreen(
    uiState: AchievementListUiState,
    onSelectNewsTab: () -> Unit,
    onAchievementClick: (Int) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        KabarTabBar(
            selectedSection = KabarSection.ACHIEVEMENTS,
            onSelectNews = onSelectNewsTab,
            onSelectAchievements = {}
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
                        text = "Prestasi & Pencapaian",
                        style = MaterialTheme.typography.displaySmall,
                        color = TpColors.TextPrimary
                    )
                    Spacer(modifier = Modifier.height(TpSpacing.Sm))
                    Text(
                        text = "Penghargaan, hibah, dan capaian TP Laboratory.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TpColors.TextSecondary
                    )
                }
            }

            if (uiState.isLoading && uiState.achievements.isEmpty()) {
                item(key = "loading") {
                    LoadingIndicator(message = "Memuat prestasi dan pencapaian...")
                }
            } else if (uiState.errorMessage != null && uiState.achievements.isEmpty()) {
                item(key = "error") {
                    ErrorState(
                        message = uiState.errorMessage,
                        onRetry = onRetry
                    )
                }
            } else if (uiState.achievements.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        title = "Belum ada prestasi",
                        message = "Data prestasi dan pencapaian akan tampil di sini setelah tersedia dari server.",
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

                items(items = uiState.achievements, key = { it.id }) { achievement ->
                    AchievementCardItem(
                        achievement = achievement,
                        onClick = { onAchievementClick(achievement.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AchievementCardItem(
    achievement: Achievement,
    onClick: () -> Unit
) {
    val badgeText = achievement.year?.toString()
        ?: DateFormatters.formatIndonesianDate(achievement.createdAt)?.uppercase()

    AppCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = TpColors.Background,
        borderColor = TpColors.Divider,
        elevation = 2.dp,
        contentPadding = PaddingValues(0.dp),
        onClick = onClick
    ) {
        if (!achievement.mainImageUrl.isNullOrBlank()) {
            Box(modifier = Modifier.fillMaxWidth()) {
                TpRemoteImage(
                    imageUrl = achievement.mainImageUrl,
                    contentDescription = achievement.title,
                    shape = RoundedCornerShape(
                        topStart = TpCornerRadius.Card,
                        topEnd = TpCornerRadius.Card
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f)
                )
                if (!badgeText.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .background(TpColors.PrimaryBronze)
                            .padding(horizontal = TpSpacing.Md, vertical = TpSpacing.Xs)
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = TpColors.OnDark
                        )
                    }
                }
            }
        }

        Column(modifier = Modifier.padding(TpSpacing.Lg)) {
            Text(
                text = achievement.title,
                style = MaterialTheme.typography.headlineMedium,
                color = TpColors.PrimaryBronze
            )
            val subtitle = listOfNotNull(
                achievement.organizer?.takeIf { it.isNotBlank() },
                achievement.level?.takeIf { it.isNotBlank() }
            ).joinToString(" | ")
            if (subtitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(TpSpacing.Xs))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = TpColors.TextSecondary
                )
            }
            val cleanDescription = ContentBodyParser.stripInlineMarkers(achievement.description)
            if (cleanDescription.isNotBlank()) {
                Spacer(modifier = Modifier.height(TpSpacing.Sm))
                Text(
                    text = cleanDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TpColors.TextPrimary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AchievementScreenPreview() {
    TPLaboratoryTheme {
        AchievementScreen(
            uiState = AchievementListUiState(isLoading = false),
            onSelectNewsTab = {},
            onAchievementClick = {},
            onRetry = {}
        )
    }
}
