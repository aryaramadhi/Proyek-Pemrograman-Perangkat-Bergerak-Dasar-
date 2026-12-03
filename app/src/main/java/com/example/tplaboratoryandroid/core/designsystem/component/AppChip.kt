package com.example.tplaboratoryandroid.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tplaboratoryandroid.core.designsystem.theme.TPLaboratoryTheme
import com.example.tplaboratoryandroid.core.designsystem.theme.TpColors
import com.example.tplaboratoryandroid.core.designsystem.theme.TpCornerRadius
import com.example.tplaboratoryandroid.core.designsystem.theme.TpSpacing

enum class AppChipTone {
    Cream,
    Neutral
}

@Composable
fun AppChip(
    label: String,
    modifier: Modifier = Modifier,
    selected: Boolean = true,
    tone: AppChipTone = AppChipTone.Cream,
    onClick: (() -> Unit)? = null
) {
    val containerColor: Color = when {
        !selected -> Color.Transparent
        tone == AppChipTone.Cream -> TpColors.Cream
        else -> TpColors.BadgeNeutral
    }
    val contentColor: Color = when {
        !selected -> TpColors.TextSecondary
        tone == AppChipTone.Cream -> TpColors.PrimaryBronze
        else -> TpColors.TextPrimary
    }
    val shape = RoundedCornerShape(TpCornerRadius.Chip)

    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier.minimumInteractiveComponentSize(),
            shape = shape,
            color = containerColor,
            contentColor = contentColor
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = containerColor,
            contentColor = contentColor
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AppChipPreview() {
    TPLaboratoryTheme {
        Row(
            modifier = Modifier.padding(TpSpacing.Lg),
            horizontalArrangement = Arrangement.spacedBy(TpSpacing.Sm)
        ) {
            AppChip(label = "Semua", selected = true, onClick = {})
            AppChip(label = "Selesai", selected = false, onClick = {})
            AppChip(label = "Sedang Berjalan", selected = true, tone = AppChipTone.Neutral)
        }
    }
}
