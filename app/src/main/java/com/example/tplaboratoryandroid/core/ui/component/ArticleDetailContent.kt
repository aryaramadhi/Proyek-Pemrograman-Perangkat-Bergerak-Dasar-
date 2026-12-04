package com.example.tplaboratoryandroid.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.tplaboratoryandroid.core.designsystem.component.AppChip
import com.example.tplaboratoryandroid.core.designsystem.component.AppChipTone
import com.example.tplaboratoryandroid.core.designsystem.component.PrimaryButton
import com.example.tplaboratoryandroid.core.designsystem.component.SecondaryButton
import com.example.tplaboratoryandroid.core.designsystem.theme.TpColors
import com.example.tplaboratoryandroid.core.designsystem.theme.TpCornerRadius
import com.example.tplaboratoryandroid.core.designsystem.theme.TpSpacing
import com.example.tplaboratoryandroid.core.util.ContentBodyParser

data class DetailMetadataItem(
    val icon: ImageVector,
    val text: String
)

@Composable
fun ArticleDetailContent(
    title: String,
    mainImageUrl: String?,
    dateLabel: String?,
    authorLabel: String?,
    bodyText: String?,
    supportingImage1Url: String?,
    supportingImage2Url: String?,
    backButtonLabel: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeLabel: String? = null,
    badgeTone: AppChipTone = AppChipTone.Cream,
    extraMetadata: List<DetailMetadataItem> = emptyList(),
    documentButtonLabel: String? = null,
    onOpenDocument: (() -> Unit)? = null
) {
    val parsedBody = ContentBodyParser.splitForDetailLayout(bodyText)
    val supportingImages = listOfNotNull(
        supportingImage1Url?.takeIf { it.isNotBlank() },
        supportingImage2Url?.takeIf { it.isNotBlank() }
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = TpSpacing.Xl, vertical = TpSpacing.Lg)
    ) {
        if (!mainImageUrl.isNullOrBlank()) {
            TpRemoteImage(
                imageUrl = mainImageUrl,
                contentDescription = title,
                shape = RoundedCornerShape(TpCornerRadius.Card),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
            )
            Spacer(modifier = Modifier.height(TpSpacing.Lg))
        }

        if (!badgeLabel.isNullOrBlank()) {
            AppChip(
                label = badgeLabel,
                selected = true,
                tone = badgeTone
            )
            Spacer(modifier = Modifier.height(TpSpacing.Md))
        }

        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = TpColors.PrimaryBronze
        )

        val metadataItems = buildList {
            if (!dateLabel.isNullOrBlank()) {
                add(DetailMetadataItem(Icons.Outlined.CalendarToday, dateLabel))
            }
            if (!authorLabel.isNullOrBlank()) {
                add(DetailMetadataItem(Icons.Outlined.PersonOutline, "Oleh: $authorLabel"))
            }
            addAll(extraMetadata)
        }

        if (metadataItems.isNotEmpty()) {
            Spacer(modifier = Modifier.height(TpSpacing.Md))
            Column(verticalArrangement = Arrangement.spacedBy(TpSpacing.Sm)) {
                metadataItems.forEach { item ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = TpColors.PrimaryBronze,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(TpSpacing.Sm))
                        Text(
                            text = item.text,
                            style = MaterialTheme.typography.bodySmall,
                            color = TpColors.TextSecondary
                        )
                    }
                }
            }
        }

        if (parsedBody.beforeImages.isNotEmpty()) {
            Spacer(modifier = Modifier.height(TpSpacing.Xl))
            Column(verticalArrangement = Arrangement.spacedBy(TpSpacing.Lg)) {
                parsedBody.beforeImages.forEach { paragraph ->
                    Text(
                        text = paragraph,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TpColors.TextPrimary
                    )
                }
            }
        }

        if (supportingImages.isNotEmpty()) {
            Spacer(modifier = Modifier.height(TpSpacing.Xl))
            Column(verticalArrangement = Arrangement.spacedBy(TpSpacing.Md)) {
                supportingImages.forEachIndexed { index, url ->
                    TpRemoteImage(
                        imageUrl = url,
                        contentDescription = "$title - Gambar pendukung ${index + 1}",
                        shape = RoundedCornerShape(TpCornerRadius.Medium),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                    )
                }
            }
        }

        if (parsedBody.afterImages.isNotEmpty()) {
            Spacer(modifier = Modifier.height(TpSpacing.Xl))
            Column(verticalArrangement = Arrangement.spacedBy(TpSpacing.Lg)) {
                parsedBody.afterImages.forEach { paragraph ->
                    Text(
                        text = paragraph,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TpColors.TextPrimary
                    )
                }
            }
        }

        if (!documentButtonLabel.isNullOrBlank() && onOpenDocument != null) {
            Spacer(modifier = Modifier.height(TpSpacing.Xl))
            PrimaryButton(
                text = documentButtonLabel,
                onClick = onOpenDocument,
                leadingIcon = Icons.AutoMirrored.Outlined.OpenInNew,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(TpSpacing.Xxl))
        BoxCenteredAction {
            SecondaryButton(
                text = backButtonLabel,
                onClick = onBackClick
            )
        }
        Spacer(modifier = Modifier.height(TpSpacing.Lg))
    }
}

@Composable
private fun BoxCenteredAction(content: @Composable () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        content()
    }
}
