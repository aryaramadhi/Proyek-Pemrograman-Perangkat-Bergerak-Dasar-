package com.example.tplaboratoryandroid.feature.admin.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tplaboratoryandroid.core.designsystem.component.AppCard
import com.example.tplaboratoryandroid.core.designsystem.component.AppChip
import com.example.tplaboratoryandroid.core.designsystem.component.AppChipTone
import com.example.tplaboratoryandroid.core.designsystem.theme.TPLaboratoryTheme
import com.example.tplaboratoryandroid.core.designsystem.theme.TpColors
import com.example.tplaboratoryandroid.core.designsystem.theme.TpCornerRadius
import com.example.tplaboratoryandroid.core.designsystem.theme.TpSpacing
import com.example.tplaboratoryandroid.domain.model.AdminProfile
import com.example.tplaboratoryandroid.feature.admin.component.AdminConfirmDialog
import com.example.tplaboratoryandroid.feature.admin.component.AdminFormErrorBanner

@Composable
fun AdminProfileScreen(
    admin: AdminProfile,
    isLoggingOut: Boolean,
    statusMessage: String?,
    onManageResearch: () -> Unit,
    onManagePublications: () -> Unit,
    onManageNews: () -> Unit,
    onManageAchievements: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showLogoutDialog by remember { mutableStateOf(false) }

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

        Spacer(modifier = Modifier.height(TpSpacing.Xl))

        AppCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = TpColors.SurfaceCard,
            borderColor = null,
            contentPadding = PaddingValues(horizontal = TpSpacing.Xl, vertical = 28.dp)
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

                Text(
                    text = admin.email,
                    style = MaterialTheme.typography.headlineSmall,
                    color = TpColors.TextPrimary,
                    textAlign = TextAlign.Center
                )

                if (!admin.fullName.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(TpSpacing.Xs))
                    Text(
                        text = admin.fullName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TpColors.TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(TpSpacing.Md))

                Row(horizontalArrangement = Arrangement.spacedBy(TpSpacing.Sm)) {
                    AppChip(
                        label = admin.role?.takeIf { it.isNotBlank() } ?: "Administrator",
                        selected = true,
                        tone = AppChipTone.Cream
                    )
                    AppChip(
                        label = if (admin.accessEnabled) "Akses Aktif" else "Nonaktif",
                        selected = true,
                        tone = AppChipTone.Neutral
                    )
                }
            }
        }

        if (!statusMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(TpSpacing.Md))
            AdminFormErrorBanner(message = statusMessage)
        }

        Spacer(modifier = Modifier.height(TpSpacing.Xl))

        Text(
            text = "EMAIL",
            style = MaterialTheme.typography.labelMedium,
            color = TpColors.TextSecondary
        )
        Spacer(modifier = Modifier.height(TpSpacing.Xs))
        Text(
            text = admin.email,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = TpColors.TextPrimary
        )

        Spacer(modifier = Modifier.height(TpSpacing.Xl))

        AdminMenuRow(label = "Kelola Riset", onClick = onManageResearch)
        HorizontalDivider(thickness = 1.dp, color = TpColors.Divider)
        AdminMenuRow(label = "Kelola Publikasi", onClick = onManagePublications)
        HorizontalDivider(thickness = 1.dp, color = TpColors.Divider)
        AdminMenuRow(label = "Kelola Berita", onClick = onManageNews)
        HorizontalDivider(thickness = 1.dp, color = TpColors.Divider)
        AdminMenuRow(label = "Kelola Prestasi & Pencapaian", onClick = onManageAchievements)
        HorizontalDivider(thickness = 1.dp, color = TpColors.Divider)

        Spacer(modifier = Modifier.height(TpSpacing.Xxl))

        OutlinedButton(
            onClick = { showLogoutDialog = true },
            enabled = !isLoggingOut,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            shape = RoundedCornerShape(TpCornerRadius.Medium),
            border = BorderStroke(1.dp, TpColors.Error),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = TpColors.Background,
                contentColor = TpColors.Error
            )
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Logout,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(TpSpacing.Sm))
            Text(
                text = if (isLoggingOut) "Keluar..." else "Keluar",
                style = MaterialTheme.typography.labelLarge
            )
        }

        Spacer(modifier = Modifier.height(TpSpacing.Lg))
    }

    if (showLogoutDialog) {
        AdminConfirmDialog(
            title = "Keluar dari Akun Admin?",
            message = "Sesi administrator akan diakhiri dan Anda akan kembali ke mode pengunjung.",
            confirmLabel = "Keluar",
            isDestructive = true,
            onConfirm = {
                showLogoutDialog = false
                onLogout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
}

@Composable
private fun AdminMenuRow(
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = TpSpacing.Lg),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
            color = TpColors.TextPrimary
        )
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = label,
            tint = TpColors.PrimaryBronze,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AdminProfileScreenPreview() {
    TPLaboratoryTheme {
        AdminProfileScreen(
            admin = AdminProfile(
                id = 1,
                email = "admin@tplab.com",
                fullName = "Administrator Utama",
                role = "Administrator",
                accessEnabled = true,
                lastLogin = null
            ),
            isLoggingOut = false,
            statusMessage = null,
            onManageResearch = {},
            onManagePublications = {},
            onManageNews = {},
            onManageAchievements = {},
            onLogout = {}
        )
    }
}
