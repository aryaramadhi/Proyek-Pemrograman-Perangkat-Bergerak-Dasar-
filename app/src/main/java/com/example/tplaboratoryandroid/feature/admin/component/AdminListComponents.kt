package com.example.tplaboratoryandroid.feature.admin.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.tplaboratoryandroid.core.designsystem.component.AppCard
import com.example.tplaboratoryandroid.core.designsystem.component.AppChip
import com.example.tplaboratoryandroid.core.designsystem.component.AppChipTone
import com.example.tplaboratoryandroid.core.designsystem.component.PrimaryButton
import com.example.tplaboratoryandroid.core.designsystem.component.SecondaryButton
import com.example.tplaboratoryandroid.core.designsystem.theme.TpColors
import com.example.tplaboratoryandroid.core.designsystem.theme.TpCornerRadius
import com.example.tplaboratoryandroid.core.designsystem.theme.TpSpacing
import com.example.tplaboratoryandroid.core.ui.component.TpRemoteImage

@Composable
fun AdminManageHeader(
    title: String,
    subtitle: String,
    addButtonLabel: String,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.displaySmall,
            color = TpColors.TextPrimary
        )
        Spacer(modifier = Modifier.height(TpSpacing.Xs))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TpColors.TextSecondary
        )
        Spacer(modifier = Modifier.height(TpSpacing.Lg))
        PrimaryButton(
            text = addButtonLabel,
            onClick = onAddClick,
            leadingIcon = Icons.Outlined.Add,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun AdminManageItemCard(
    title: String,
    subtitle: String?,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
    thumbnailUrl: String? = null,
    badgeLabel: String? = null,
    badgeTone: AppChipTone = AppChipTone.Cream,
    isBusy: Boolean = false
) {
    AppCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = TpColors.Background,
        borderColor = TpColors.Divider,
        contentPadding = PaddingValues(TpSpacing.Lg)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            if (!thumbnailUrl.isNullOrBlank()) {
                TpRemoteImage(
                    imageUrl = thumbnailUrl,
                    contentDescription = title,
                    shape = RoundedCornerShape(TpCornerRadius.Medium),
                    modifier = Modifier.size(72.dp)
                )
                Spacer(modifier = Modifier.width(TpSpacing.Md))
            }
            Column(modifier = Modifier.weight(1f)) {
                if (!badgeLabel.isNullOrBlank()) {
                    AppChip(
                        label = badgeLabel,
                        selected = true,
                        tone = badgeTone
                    )
                    Spacer(modifier = Modifier.height(TpSpacing.Xs))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = TpColors.PrimaryBronze,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(TpSpacing.Xs))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TpColors.TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(TpSpacing.Md))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(TpSpacing.Sm)
        ) {
            SecondaryButton(
                text = "Edit",
                onClick = onEditClick,
                enabled = !isBusy,
                leadingIcon = Icons.Outlined.Edit,
                modifier = Modifier.weight(1f)
            )
            OutlinedButton(
                onClick = onDeleteClick,
                enabled = !isBusy,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(TpCornerRadius.Medium),
                border = BorderStroke(1.dp, TpColors.Error),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = TpColors.Background,
                    contentColor = TpColors.Error
                )
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(TpSpacing.Sm))
                Text(
                    text = "Hapus",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
