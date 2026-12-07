package com.example.tplaboratoryandroid.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tplaboratoryandroid.core.designsystem.theme.TPLaboratoryTheme
import com.example.tplaboratoryandroid.core.designsystem.theme.TpColors

enum class AppTopBarStyle {
    HomeDark,
    StandardLight
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String,
    modifier: Modifier = Modifier,
    style: AppTopBarStyle = AppTopBarStyle.StandardLight,
    onNavigateBack: (() -> Unit)? = null,
    navigationContentDescription: String = "Kembali",
    actions: @Composable RowScope.() -> Unit = {},
    windowInsets: WindowInsets = TopAppBarDefaults.windowInsets
) {
    val isDark = style == AppTopBarStyle.HomeDark
    val containerColor = if (isDark) TpColors.DarkTopBar else TpColors.Background
    val contentColor = if (isDark) TpColors.OnDark else TpColors.TextPrimary

    Column(modifier = modifier) {
        TopAppBar(
            title = {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            navigationIcon = {
                if (onNavigateBack != null) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = navigationContentDescription
                        )
                    }
                }
            },
            actions = actions,
            windowInsets = windowInsets,
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = containerColor,
                titleContentColor = contentColor,
                navigationIconContentColor = contentColor,
                actionIconContentColor = contentColor
            )
        )
        if (!isDark) {
            HorizontalDivider(thickness = 1.dp, color = TpColors.Divider)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AppTopBarHomeDarkPreview() {
    TPLaboratoryTheme {
        AppTopBar(
            title = "TP Laboratory",
            style = AppTopBarStyle.HomeDark,
            actions = {
                IconButton(onClick = {}) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = "Akun"
                    )
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AppTopBarStandardLightPreview() {
    TPLaboratoryTheme {
        AppTopBar(
            title = "Katalog Riset",
            style = AppTopBarStyle.StandardLight,
            onNavigateBack = {}
        )
    }
}
