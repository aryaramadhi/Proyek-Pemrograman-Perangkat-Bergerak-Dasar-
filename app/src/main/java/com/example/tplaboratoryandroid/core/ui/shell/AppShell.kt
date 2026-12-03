package com.example.tplaboratoryandroid.core.ui.shell

import android.app.Activity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.view.WindowCompat
import com.example.tplaboratoryandroid.core.designsystem.component.AppBottomNavigation
import com.example.tplaboratoryandroid.core.designsystem.component.AppTopBar
import com.example.tplaboratoryandroid.core.designsystem.component.AppTopBarStyle
import com.example.tplaboratoryandroid.core.designsystem.theme.TPLaboratoryTheme
import com.example.tplaboratoryandroid.core.designsystem.theme.TpColors
import com.example.tplaboratoryandroid.navigation.TopLevelDestination

@Composable
fun AppShell(
    modifier: Modifier = Modifier,
    darkStatusBarContent: Boolean = true,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    contentWindowInsets: WindowInsets = ScaffoldDefaults.contentWindowInsets,
    content: @Composable (PaddingValues) -> Unit
) {
    ConfigureSystemBarAppearance(darkStatusBarContent = darkStatusBarContent)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = TpColors.Background,
        contentColor = TpColors.TextPrimary,
        topBar = topBar,
        bottomBar = bottomBar,
        floatingActionButton = floatingActionButton,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = contentWindowInsets,
        content = content
    )
}

@Composable
private fun ConfigureSystemBarAppearance(darkStatusBarContent: Boolean) {
    if (LocalInspectionMode.current) return
    val view = LocalView.current
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.isAppearanceLightStatusBars = darkStatusBarContent
        controller.isAppearanceLightNavigationBars = true
    }
}

@Preview(showBackground = true)
@Composable
private fun AppShellPreview() {
    TPLaboratoryTheme {
        AppShell(
            darkStatusBarContent = false,
            topBar = {
                AppTopBar(
                    title = "TP Laboratory",
                    style = AppTopBarStyle.HomeDark
                )
            },
            bottomBar = {
                AppBottomNavigation(
                    selectedDestination = TopLevelDestination.BERANDA,
                    onDestinationSelected = {}
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "AppShell Preview")
            }
        }
    }
}
