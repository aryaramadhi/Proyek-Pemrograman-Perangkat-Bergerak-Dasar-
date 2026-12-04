package com.example.tplaboratoryandroid

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.example.tplaboratoryandroid.core.designsystem.component.LoadingIndicator
import com.example.tplaboratoryandroid.core.designsystem.theme.TPLaboratoryTheme
import com.example.tplaboratoryandroid.navigation.TpLaboratoryApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        val appContainer = (application as TpLaboratoryApplication).appContainer
        setContent {
            TPLaboratoryTheme {
                var isReady by remember { mutableStateOf(!shouldRequestLocalNetworkPermission()) }
                var hasPrompted by rememberSaveable { mutableStateOf(false) }
                val localNetworkLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) {
                    isReady = true
                }

                LaunchedEffect(isReady, hasPrompted) {
                    if (!isReady && !hasPrompted) {
                        hasPrompted = true
                        localNetworkLauncher.launch(Manifest.permission.ACCESS_LOCAL_NETWORK)
                    }
                }

                if (isReady) {
                    TpLaboratoryApp(appContainer = appContainer)
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        LoadingIndicator(message = "Menyiapkan akses jaringan lokal...")
                    }
                }
            }
        }
    }

    private fun shouldRequestLocalNetworkPermission(): Boolean {
        if (!BuildConfig.DEBUG || Build.VERSION.SDK_INT < Build.VERSION_CODES.CINNAMON_BUN) {
            return false
        }
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_LOCAL_NETWORK
        ) != PackageManager.PERMISSION_GRANTED
    }
}
