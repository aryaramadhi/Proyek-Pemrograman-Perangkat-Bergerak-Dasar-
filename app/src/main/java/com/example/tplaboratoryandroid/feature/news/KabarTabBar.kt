package com.example.tplaboratoryandroid.feature.news

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.tplaboratoryandroid.core.designsystem.theme.TpColors
import com.example.tplaboratoryandroid.core.designsystem.theme.TpCornerRadius
import com.example.tplaboratoryandroid.core.designsystem.theme.TpSpacing

enum class KabarSection {
    NEWS,
    ACHIEVEMENTS
}

@Composable
fun KabarTabBar(
    selectedSection: KabarSection,
    onSelectNews: () -> Unit,
    onSelectAchievements: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = TpSpacing.Xl, vertical = TpSpacing.Md),
            horizontalArrangement = Arrangement.spacedBy(TpSpacing.Lg)
        ) {
            KabarTabItem(
                label = "Berita",
                selected = selectedSection == KabarSection.NEWS,
                onClick = onSelectNews
            )
            KabarTabItem(
                label = "Prestasi & Pencapaian",
                selected = selectedSection == KabarSection.ACHIEVEMENTS,
                onClick = onSelectAchievements
            )
        }
        HorizontalDivider(thickness = 1.dp, color = TpColors.Divider)
    }
}

@Composable
private fun KabarTabItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Text(
        text = label,
        style = MaterialTheme.typography.titleSmall.copy(
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        ),
        color = if (selected) TpColors.PrimaryBronze else TpColors.TextSecondary,
        modifier = Modifier
            .clip(RoundedCornerShape(TpCornerRadius.Small))
            .clickable(onClick = onClick)
            .padding(vertical = TpSpacing.Xs, horizontal = TpSpacing.Xs)
    )
}
