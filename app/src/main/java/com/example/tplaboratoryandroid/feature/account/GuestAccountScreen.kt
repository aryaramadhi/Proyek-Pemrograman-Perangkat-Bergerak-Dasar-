package com.example.tplaboratoryandroid.feature.account

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tplaboratoryandroid.core.designsystem.component.AppCard
import com.example.tplaboratoryandroid.core.designsystem.component.AppChip
import com.example.tplaboratoryandroid.core.designsystem.component.AppChipTone
import com.example.tplaboratoryandroid.core.designsystem.component.PrimaryButton
import com.example.tplaboratoryandroid.core.designsystem.component.SecondaryButton
import com.example.tplaboratoryandroid.core.designsystem.theme.TPLaboratoryTheme
import com.example.tplaboratoryandroid.core.designsystem.theme.TpColors
import com.example.tplaboratoryandroid.core.designsystem.theme.TpSpacing

@Composable
fun GuestAccountScreen(
    uiState: AccountUiState,
    onNavigateToLogin: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val session = uiState.session

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = TpSpacing.Xl, vertical = TpSpacing.Xl)
    ) {
        Text(
            text = "Akun",
            style = MaterialTheme.typography.displaySmall,
            color = TpColors.TextPrimary
        )

        Spacer(modifier = Modifier.height(TpSpacing.Xxl))

        AppCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = TpColors.SurfaceCard,
            borderColor = null,
            contentPadding = PaddingValues(horizontal = TpSpacing.Xl, vertical = 32.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(TpColors.Cream),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccountCircle,
                        contentDescription = null,
                        tint = TpColors.PrimaryBronze,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.height(TpSpacing.Lg))

                if (session == null) {
                    Text(
                        text = "Selamat datang",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TpColors.TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(TpSpacing.Sm))
                    Text(
                        text = "Masuk untuk mengakses akun TP Laboratory.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TpColors.TextSecondary,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Text(
                        text = session.admin.email,
                        style = MaterialTheme.typography.headlineSmall,
                        color = TpColors.TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(TpSpacing.Md))
                    AppChip(
                        label = session.admin.role?.takeIf { it.isNotBlank() } ?: "Administrator",
                        selected = true,
                        tone = AppChipTone.Cream
                    )
                    Spacer(modifier = Modifier.height(TpSpacing.Md))
                    Text(
                        text = "Sesi admin aktif tersimpan. Fitur manajemen konten administrator akan tersedia pada tahap berikutnya.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TpColors.TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        if (!uiState.statusMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(TpSpacing.Md))
            Text(
                text = uiState.statusMessage,
                style = MaterialTheme.typography.bodySmall,
                color = TpColors.Error,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(TpSpacing.Xxl))

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (session == null) {
                PrimaryButton(
                    text = "Masuk",
                    onClick = onNavigateToLogin,
                    modifier = Modifier.widthIn(min = 160.dp)
                )
            } else {
                SecondaryButton(
                    text = if (uiState.isLoggingOut) "Keluar..." else "Keluar",
                    onClick = onLogout,
                    enabled = !uiState.isLoggingOut,
                    modifier = Modifier.widthIn(min = 160.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun GuestAccountScreenPreview() {
    TPLaboratoryTheme {
        GuestAccountScreen(
            uiState = AccountUiState(),
            onNavigateToLogin = {},
            onLogout = {}
        )
    }
}
