package com.example.tplaboratoryandroid.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tplaboratoryandroid.core.designsystem.theme.TPLaboratoryTheme
import com.example.tplaboratoryandroid.core.designsystem.theme.TpColors
import com.example.tplaboratoryandroid.core.designsystem.theme.TpCornerRadius
import com.example.tplaboratoryandroid.core.designsystem.theme.TpSpacing

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    leadingIcon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        enabled = enabled && !isLoading,
        shape = RoundedCornerShape(TpCornerRadius.Medium),
        colors = ButtonDefaults.buttonColors(
            containerColor = TpColors.Gold,
            contentColor = TpColors.OnDark,
            disabledContainerColor = TpColors.Gold.copy(alpha = 0.45f),
            disabledContentColor = TpColors.OnDark.copy(alpha = 0.8f)
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = TpColors.OnDark
            )
            Spacer(modifier = Modifier.width(TpSpacing.Sm))
        } else if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(TpSpacing.Sm))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        enabled = enabled,
        shape = RoundedCornerShape(TpCornerRadius.Medium),
        border = BorderStroke(
            width = 1.dp,
            color = if (enabled) TpColors.BorderSubtle else TpColors.Divider
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = TpColors.Background,
            contentColor = TpColors.PrimaryBronze,
            disabledContentColor = TpColors.TextSecondary.copy(alpha = 0.5f)
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(TpSpacing.Sm))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AppButtonsPreview() {
    TPLaboratoryTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(TpSpacing.Lg),
            verticalArrangement = Arrangement.spacedBy(TpSpacing.Md)
        ) {
            PrimaryButton(
                text = "Masuk",
                onClick = {},
                modifier = Modifier.fillMaxWidth()
            )
            PrimaryButton(
                text = "Memproses...",
                onClick = {},
                isLoading = true,
                modifier = Modifier.fillMaxWidth()
            )
            SecondaryButton(
                text = "Batal",
                onClick = {},
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
