package com.example.tplaboratoryandroid.feature.publication

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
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
import com.example.tplaboratoryandroid.domain.model.PublicationGrant

@Composable
fun PublicationScreen(
    uiState: PublicationUiState,
    onToggleYear: (String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            horizontal = TpSpacing.Xl,
            vertical = TpSpacing.Xl
        ),
        verticalArrangement = Arrangement.spacedBy(TpSpacing.Md)
    ) {
        item(key = "header") {
            Column(modifier = Modifier.padding(bottom = TpSpacing.Sm)) {
                Text(
                    text = "Publikasi",
                    style = MaterialTheme.typography.displaySmall,
                    color = TpColors.TextPrimary
                )
                Spacer(modifier = Modifier.height(TpSpacing.Sm))
                Text(
                    text = "Telusuri publikasi menurut tahun.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TpColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(TpSpacing.Lg))
                AsyncImage(
                    model = R.drawable.hero_slide_3,
                    contentDescription = "Publikasi TP Laboratory",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(TpCornerRadius.Card))
                        .background(TpColors.SurfaceCard)
                )
            }
        }

        if (uiState.isLoading && uiState.groups.isEmpty()) {
            item(key = "loading") {
                LoadingIndicator(message = "Memuat daftar publikasi...")
            }
        } else if (uiState.errorMessage != null && uiState.groups.isEmpty()) {
            item(key = "error") {
                ErrorState(
                    message = uiState.errorMessage,
                    onRetry = onRetry
                )
            }
        } else if (uiState.groups.isEmpty()) {
            item(key = "empty") {
                EmptyState(
                    title = "Belum ada publikasi",
                    message = "Data publikasi dan hibah akan tampil di sini setelah tersedia dari server.",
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

            items(items = uiState.groups, key = { it.yearLabel }) { group ->
                val isExpanded = group.yearLabel in uiState.expandedYears
                PublicationYearAccordion(
                    group = group,
                    isExpanded = isExpanded,
                    onToggle = { onToggleYear(group.yearLabel) },
                    onOpenLink = { url ->
                        runCatching { uriHandler.openUri(url) }
                    }
                )
            }
        }
    }
}

@Composable
private fun PublicationYearAccordion(
    group: PublicationYearGroup,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onOpenLink: (String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(TpCornerRadius.Medium),
        color = TpColors.SurfaceCard
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = TpSpacing.Lg, vertical = TpSpacing.Lg),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isExpanded) {
                        Icons.Rounded.KeyboardArrowUp
                    } else {
                        Icons.Rounded.KeyboardArrowDown
                    },
                    contentDescription = if (isExpanded) {
                        "Tutup tahun ${group.yearLabel}"
                    } else {
                        "Buka tahun ${group.yearLabel}"
                    },
                    tint = TpColors.TextSecondary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(TpSpacing.Md))
                Text(
                    text = group.yearLabel,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TpColors.TextPrimary,
                    modifier = Modifier.weight(1f)
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = TpSpacing.Lg,
                            end = TpSpacing.Lg,
                            bottom = TpSpacing.Lg
                        ),
                    verticalArrangement = Arrangement.spacedBy(TpSpacing.Md)
                ) {
                    HorizontalDivider(thickness = 1.dp, color = TpColors.Divider)
                    group.items.forEachIndexed { index, item ->
                        PublicationItemRow(
                            item = item,
                            onOpenLink = onOpenLink
                        )
                        if (index < group.items.lastIndex) {
                            HorizontalDivider(thickness = 1.dp, color = TpColors.Divider)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PublicationItemRow(
    item: PublicationGrant,
    onOpenLink: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = TpSpacing.Xs),
        verticalArrangement = Arrangement.spacedBy(TpSpacing.Xs)
    ) {
        if (!item.type.isNullOrBlank()) {
            AppChip(
                label = item.type,
                selected = true,
                tone = AppChipTone.Cream
            )
            Spacer(modifier = Modifier.height(TpSpacing.Xs))
        }

        Text(
            text = item.title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = TpColors.PrimaryBronze
        )

        if (!item.author.isNullOrBlank()) {
            Text(
                text = item.author,
                style = MaterialTheme.typography.bodySmall,
                color = TpColors.TextPrimary
            )
        }

        if (!item.journalOrScheme.isNullOrBlank()) {
            Text(
                text = item.journalOrScheme,
                style = MaterialTheme.typography.bodySmall,
                color = TpColors.TextSecondary
            )
        }

        if (!item.description.isNullOrBlank()) {
            Text(
                text = item.description,
                style = MaterialTheme.typography.bodySmall,
                color = TpColors.TextSecondary
            )
        }

        if (!item.externalLink.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(TpSpacing.Xs))
            SecondaryButton(
                text = "Buka Tautan",
                onClick = { onOpenLink(item.externalLink) },
                leadingIcon = Icons.AutoMirrored.Outlined.OpenInNew
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PublicationScreenPreview() {
    TPLaboratoryTheme {
        PublicationScreen(
            uiState = PublicationUiState(isLoading = false),
            onToggleYear = {},
            onRetry = {}
        )
    }
}
