package com.example.tplaboratoryandroid.feature.research

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import com.example.tplaboratoryandroid.core.util.ContentBodyParser
import com.example.tplaboratoryandroid.domain.model.ResearchProject

@Composable
fun ResearchCatalogScreen(
    uiState: ResearchCatalogUiState,
    onFilterSelected: (ResearchFilter) -> Unit,
    onResearchClick: (Int) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = TpSpacing.Xl,
            vertical = TpSpacing.Xl
        ),
        verticalArrangement = Arrangement.spacedBy(TpSpacing.Xl)
    ) {
        item(key = "header") {
            Column {
                Text(
                    text = "Katalog Riset",
                    style = MaterialTheme.typography.displaySmall,
                    color = TpColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(TpSpacing.Sm))
                Text(
                    text = "Building-Integrated Photovoltaics (BIPV) dan pengembangan panel surya.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TpColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(TpSpacing.Lg))
                Row(horizontalArrangement = Arrangement.spacedBy(TpSpacing.Sm)) {
                    ResearchFilter.entries.forEach { filter ->
                        AppChip(
                            label = filter.label,
                            selected = uiState.selectedFilter == filter,
                            tone = AppChipTone.Cream,
                            onClick = { onFilterSelected(filter) }
                        )
                    }
                }
            }
        }

        if (uiState.isLoading && uiState.allItems.isEmpty()) {
            item(key = "loading") {
                LoadingIndicator(message = "Memuat katalog riset...")
            }
        } else if (uiState.errorMessage != null && uiState.allItems.isEmpty()) {
            item(key = "error") {
                ErrorState(
                    message = uiState.errorMessage,
                    onRetry = onRetry
                )
            }
        } else if (uiState.filteredItems.isEmpty()) {
            item(key = "empty") {
                val isFiltered = uiState.selectedFilter != ResearchFilter.ALL && uiState.allItems.isNotEmpty()
                EmptyState(
                    title = if (isFiltered) "Tidak ada riset pada filter ini" else "Belum ada proyek riset",
                    message = if (isFiltered) {
                        "Belum ada proyek dengan status ${uiState.selectedFilter.label}."
                    } else {
                        "Data proyek riset akan tampil di sini setelah tersedia dari server."
                    },
                    actionLabel = if (isFiltered) "Tampilkan Semua" else "Muat Ulang",
                    onAction = {
                        if (isFiltered) onFilterSelected(ResearchFilter.ALL) else onRetry()
                    }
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

            items(items = uiState.filteredItems, key = { it.id }) { project ->
                ResearchCatalogItem(
                    project = project,
                    onClick = { onResearchClick(project.id) }
                )
            }
        }
    }
}

@Composable
private fun ResearchCatalogItem(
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
            style = MaterialTheme.typography.headlineMedium,
            color = TpColors.PrimaryBronze
        )
        val cleanDescription = ContentBodyParser.stripInlineMarkers(project.description)
        if (cleanDescription.isNotBlank()) {
            Spacer(modifier = Modifier.height(TpSpacing.Sm))
            Text(
                text = cleanDescription,
                style = MaterialTheme.typography.bodyMedium,
                color = TpColors.TextSecondary,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(TpSpacing.Md))
        Text(
            text = "Lihat Detail Riset",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = TpColors.PrimaryBronze
        )
        Spacer(modifier = Modifier.height(TpSpacing.Lg))
        HorizontalDivider(thickness = 1.dp, color = TpColors.Divider)
    }
}

@Preview(showBackground = true)
@Composable
private fun ResearchCatalogScreenPreview() {
    TPLaboratoryTheme {
        ResearchCatalogScreen(
            uiState = ResearchCatalogUiState(isLoading = false),
            onFilterSelected = {},
            onResearchClick = {},
            onRetry = {}
        )
    }
}
