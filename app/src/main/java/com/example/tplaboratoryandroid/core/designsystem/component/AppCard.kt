package com.example.tplaboratoryandroid.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.tplaboratoryandroid.core.designsystem.theme.TPLaboratoryTheme
import com.example.tplaboratoryandroid.core.designsystem.theme.TpColors
import com.example.tplaboratoryandroid.core.designsystem.theme.TpCornerRadius
import com.example.tplaboratoryandroid.core.designsystem.theme.TpSpacing

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    containerColor: Color = TpColors.SurfaceCard,
    borderColor: Color? = TpColors.Divider,
    elevation: Dp = 0.dp,
    contentPadding: PaddingValues = PaddingValues(TpSpacing.Lg),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(TpCornerRadius.Card)
    val colors = CardDefaults.cardColors(
        containerColor = containerColor,
        contentColor = TpColors.TextPrimary
    )
    val cardElevation = CardDefaults.cardElevation(defaultElevation = elevation)
    val border = borderColor?.let { BorderStroke(1.dp, it) }

    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier,
            shape = shape,
            colors = colors,
            elevation = cardElevation,
            border = border
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
                content = content
            )
        }
    } else {
        Card(
            modifier = modifier,
            shape = shape,
            colors = colors,
            elevation = cardElevation,
            border = border
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
                content = content
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AppCardPreview() {
    TPLaboratoryTheme {
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(TpSpacing.Lg),
            onClick = {}
        ) {
            Text(
                text = "Judul Kartu",
                style = MaterialTheme.typography.titleMedium,
                color = TpColors.PrimaryBronze
            )
            Text(
                text = "Ringkasan konten kartu mengikuti permukaan warm surface TP Laboratory.",
                style = MaterialTheme.typography.bodyMedium,
                color = TpColors.TextSecondary,
                modifier = Modifier.padding(top = TpSpacing.Sm)
            )
        }
    }
}
