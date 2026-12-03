package com.example.tplaboratoryandroid.feature.home

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.tplaboratoryandroid.R
import com.example.tplaboratoryandroid.core.designsystem.component.AppCard
import com.example.tplaboratoryandroid.core.designsystem.component.AppChip
import com.example.tplaboratoryandroid.core.designsystem.component.AppChipTone
import com.example.tplaboratoryandroid.core.designsystem.component.EmptyState
import com.example.tplaboratoryandroid.core.designsystem.component.ErrorState
import com.example.tplaboratoryandroid.core.designsystem.component.LoadingIndicator
import com.example.tplaboratoryandroid.core.designsystem.component.SecondaryButton
import com.example.tplaboratoryandroid.core.designsystem.theme.TPLaboratoryTheme
import com.example.tplaboratoryandroid.core.designsystem.theme.TpColors
import com.example.tplaboratoryandroid.core.designsystem.theme.TpCornerRadius
import com.example.tplaboratoryandroid.core.designsystem.theme.TpSpacing
import com.example.tplaboratoryandroid.core.ui.component.TpRemoteImage
import com.example.tplaboratoryandroid.core.util.DateFormatters
import com.example.tplaboratoryandroid.domain.model.Achievement
import com.example.tplaboratoryandroid.domain.model.NewsArticle
import com.example.tplaboratoryandroid.domain.model.ResearchProject

@DrawableRes
internal val HOME_HERO_SLIDES: List<Int> = listOf(
    R.drawable.hero_slide_1,
    R.drawable.hero_slide_2,
    R.drawable.hero_slide_3,
    R.drawable.hero_slide_4
)

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onRetry: () -> Unit,
    onSeeAllResearch: () -> Unit,
    onResearchClick: (Int) -> Unit,
    onSeeAllNews: () -> Unit,
    onNewsClick: (Int) -> Unit,
    onSeeAllAchievements: () -> Unit,
    onAchievementClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = TpSpacing.Xxl),
        verticalArrangement = Arrangement.spacedBy(TpSpacing.Xl)
    ) {
        item(key = "hero") {
            HomeHeroSection(heroSlideResIds = HOME_HERO_SLIDES)
        }

        if (uiState.isLoading && !uiState.hasAnyContent) {
            item(key = "loading") {
                LoadingIndicator(message = "Memuat ringkasan TP Laboratory...")
            }
        } else if (uiState.errorMessage != null && !uiState.hasAnyContent) {
            item(key = "error") {
                ErrorState(
                    message = uiState.errorMessage,
                    onRetry = onRetry
                )
            }
        } else {
            if (uiState.errorMessage != null) {
                item(key = "offline_banner") {
                    OfflineNoticeBanner(
                        message = uiState.errorMessage,
                        onRetry = onRetry,
                        modifier = Modifier.padding(horizontal = TpSpacing.Xl)
                    )
                }
            }

            item(key = "research_section") {
                HomeResearchSection(
                    items = uiState.researchItems,
                    onSeeAll = onSeeAllResearch,
                    onItemClick = onResearchClick
                )
            }

            item(key = "news_section") {
                HomeNewsSection(
                    items = uiState.newsItems,
                    onSeeAll = onSeeAllNews,
                    onItemClick = onNewsClick
                )
            }

            item(key = "achievement_section") {
                HomeAchievementSection(
                    items = uiState.achievementItems,
                    onSeeAll = onSeeAllAchievements,
                    onItemClick = onAchievementClick
                )
            }
        }
    }
}

@Composable
private fun HomeHeroSection(heroSlideResIds: List<Int>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = TpSpacing.Xl, vertical = TpSpacing.Xl),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Selamat Datang di\nTP Laboratory",
            style = MaterialTheme.typography.displaySmall,
            color = TpColors.TextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(TpSpacing.Xl))
        val pagerState = rememberPagerState(pageCount = { heroSlideResIds.size })
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            AsyncImage(
                model = heroSlideResIds[page],
                contentDescription = "Dokumentasi TP Laboratory ${page + 1}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .clip(RoundedCornerShape(TpCornerRadius.Card))
                    .background(TpColors.SurfaceCard)
            )
        }

        Spacer(modifier = Modifier.height(TpSpacing.Md))
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(heroSlideResIds.size) { index ->
                val isSelected = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .height(5.dp)
                        .width(if (isSelected) 22.dp else 6.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) TpColors.PrimaryBronze else TpColors.Divider
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(TpSpacing.Xl))
        Text(
            text = "TP Laboratory Research Group",
            style = MaterialTheme.typography.titleLarge,
            color = TpColors.PrimaryBronze,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(TpSpacing.Sm))
        Text(
            text = "TP Laboratory Research Group adalah kelompok riset terapan di bidang energi terbarukan yang berfokus pada teknologi Building-Integrated Photovoltaics (BIPV) dan pengembangan panel surya di bawah bimbingan Dr.Eng. Tika Erna Putri.",
            style = MaterialTheme.typography.bodySmall,
            color = TpColors.TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun HomeSectionHeader(
    title: String,
    onSeeAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = TpSpacing.Xl),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = TpColors.TextPrimary
        )
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(TpCornerRadius.Small))
                .clickable(onClick = onSeeAll)
                .padding(horizontal = TpSpacing.Xs, vertical = TpSpacing.Xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Lihat semua",
                style = MaterialTheme.typography.labelMedium,
                color = TpColors.PrimaryBronze
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Lihat semua $title",
                tint = TpColors.PrimaryBronze,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun HomeResearchSection(
    items: List<ResearchProject>,
    onSeeAll: () -> Unit,
    onItemClick: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(TpSpacing.Md)) {
        HomeSectionHeader(title = "Hasil riset", onSeeAll = onSeeAll)
        if (items.isEmpty()) {
            EmptyState(
                title = "Belum ada data riset",
                message = "Data proyek riset akan tampil setelah tersedia dari server."
            )
        } else {
            Column(
                modifier = Modifier.padding(horizontal = TpSpacing.Xl),
                verticalArrangement = Arrangement.spacedBy(TpSpacing.Xl)
            ) {
                items.forEach { project ->
                    HomeResearchCard(
                        project = project,
                        onClick = { onItemClick(project.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeResearchCard(
    project: ResearchProject,
    onClick: () -> Unit
) {
    val isFinished = project.status.equals("Selesai", ignoreCase = true)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(TpCornerRadius.Card))
            .clickable(onClick = onClick)
    ) {
        if (!project.mainImageUrl.isNullOrBlank()) {
            TpRemoteImage(
                imageUrl = project.mainImageUrl,
                contentDescription = project.title,
                shape = RoundedCornerShape(TpCornerRadius.Card),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
            )
            Spacer(modifier = Modifier.height(TpSpacing.Md))
        }
        if (project.status.isNotBlank()) {
            AppChip(
                label = project.status,
                selected = true,
                tone = if (isFinished) AppChipTone.Cream else AppChipTone.Neutral
            )
            Spacer(modifier = Modifier.height(TpSpacing.Sm))
        }
        Text(
            text = project.title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = TpColors.PrimaryBronze,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HomeNewsSection(
    items: List<NewsArticle>,
    onSeeAll: () -> Unit,
    onItemClick: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(TpSpacing.Md)) {
        HomeSectionHeader(title = "Berita terkini", onSeeAll = onSeeAll)
        if (items.isEmpty()) {
            EmptyState(
                title = "Belum ada berita",
                message = "Berita terbaru TP Laboratory akan tampil di sini."
            )
        } else {
            Column(
                modifier = Modifier.padding(horizontal = TpSpacing.Xl),
                verticalArrangement = Arrangement.spacedBy(TpSpacing.Xl)
            ) {
                items.forEach { article ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(TpCornerRadius.Card))
                            .clickable { onItemClick(article.id) }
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
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TpColors.PrimaryBronze,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeAchievementSection(
    items: List<Achievement>,
    onSeeAll: () -> Unit,
    onItemClick: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(TpSpacing.Md)) {
        HomeSectionHeader(title = "Prestasi & Pencapaian", onSeeAll = onSeeAll)
        if (items.isEmpty()) {
            EmptyState(
                title = "Belum ada prestasi",
                message = "Daftar prestasi dan pencapaian akan tampil di sini."
            )
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = TpSpacing.Xl),
                horizontalArrangement = Arrangement.spacedBy(TpSpacing.Md)
            ) {
                items(items = items, key = { it.id }) { achievement ->
                    AppCard(
                        modifier = Modifier.width(244.dp),
                        containerColor = TpColors.Background,
                        borderColor = TpColors.Divider,
                        contentPadding = PaddingValues(0.dp),
                        onClick = { onItemClick(achievement.id) }
                    ) {
                        if (!achievement.mainImageUrl.isNullOrBlank()) {
                            TpRemoteImage(
                                imageUrl = achievement.mainImageUrl,
                                contentDescription = achievement.title,
                                shape = RoundedCornerShape(
                                    topStart = TpCornerRadius.Card,
                                    topEnd = TpCornerRadius.Card
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(148.dp)
                            )
                        }
                        Column(modifier = Modifier.padding(TpSpacing.Lg)) {
                            Text(
                                text = achievement.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = TpColors.PrimaryBronze,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                            val dateCaption = achievement.year?.toString()
                                ?: DateFormatters.formatIndonesianDate(achievement.createdAt)
                            if (!dateCaption.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(TpSpacing.Sm))
                                Text(
                                    text = dateCaption,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TpColors.TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OfflineNoticeBanner(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    AppCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = TpColors.Cream,
        borderColor = TpColors.Divider,
        contentPadding = PaddingValues(TpSpacing.Md)
    ) {
        Text(
            text = "Menampilkan data tersimpan. $message",
            style = MaterialTheme.typography.bodySmall,
            color = TpColors.TextPrimary
        )
        Spacer(modifier = Modifier.height(TpSpacing.Sm))
        SecondaryButton(
            text = "Muat Ulang",
            onClick = onRetry
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenEmptyPreview() {
    TPLaboratoryTheme {
        HomeScreen(
            uiState = HomeUiState(isLoading = false),
            onRetry = {},
            onSeeAllResearch = {},
            onResearchClick = {},
            onSeeAllNews = {},
            onNewsClick = {},
            onSeeAllAchievements = {},
            onAchievementClick = {}
        )
    }
}
