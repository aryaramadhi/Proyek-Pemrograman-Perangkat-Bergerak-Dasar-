package com.example.tplaboratoryandroid.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tplaboratoryandroid.core.designsystem.theme.TPLaboratoryTheme
import com.example.tplaboratoryandroid.core.designsystem.theme.TpColors
import com.example.tplaboratoryandroid.core.designsystem.theme.TpSpacing

@Composable
fun LoadingIndicator(
    modifier: Modifier = Modifier,
    message: String = "Memuat data..."
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(TpSpacing.Xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            color = TpColors.PrimaryBronze,
            trackColor = TpColors.Cream,
            strokeWidth = 3.dp
        )
        if (message.isNotBlank()) {
            Spacer(modifier = Modifier.height(TpSpacing.Md))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = TpColors.TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun EmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Outlined.Inbox,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(TpSpacing.Xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(TpColors.Cream),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TpColors.PrimaryBronze,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(TpSpacing.Lg))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TpColors.TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(TpSpacing.Sm))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = TpColors.TextSecondary,
            textAlign = TextAlign.Center
        )
        if (!actionLabel.isNullOrBlank() && onAction != null) {
            Spacer(modifier = Modifier.height(TpSpacing.Lg))
            SecondaryButton(
                text = actionLabel,
                onClick = onAction
            )
        }
    }
}

@Composable
fun ErrorState(
    message: String,
    modifier: Modifier = Modifier,
    title: String = "Gagal memuat data",
    retryLabel: String = "Coba Lagi",
    onRetry: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(TpSpacing.Xxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(TpColors.ErrorContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = TpColors.Error,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(TpSpacing.Lg))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TpColors.TextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(TpSpacing.Sm))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = TpColors.TextSecondary,
            textAlign = TextAlign.Center
        )
        if (onRetry != null) {
            Spacer(modifier = Modifier.height(TpSpacing.Lg))
            PrimaryButton(
                text = retryLabel,
                onClick = onRetry
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoadingIndicatorPreview() {
    TPLaboratoryTheme {
        LoadingIndicator()
    }
}

@Preview(showBackground = true)
@Composable
private fun EmptyStatePreview() {
    TPLaboratoryTheme {
        EmptyState(
            title = "Belum ada data riset",
            message = "Data proyek riset akan tampil di sini setelah tersedia dari server.",
            actionLabel = "Muat Ulang",
            onAction = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ErrorStatePreview() {
    TPLaboratoryTheme {
        ErrorState(
            message = "Koneksi ke server terputus. Periksa jaringan Anda lalu coba lagi.",
            onRetry = {}
        )
    }
}
