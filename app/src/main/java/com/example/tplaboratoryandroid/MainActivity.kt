package com.example.tplaboratoryandroid

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
                TpLaboratoryApp(appContainer = appContainer)
            }
        }
    }
}
