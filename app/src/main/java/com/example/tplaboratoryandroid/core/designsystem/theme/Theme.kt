package com.example.tplaboratoryandroid.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

// Light-only theme with dynamic color disabled to keep brand colors consistent across Android 12+.
@Composable
fun TPLaboratoryTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TpLightColorScheme,
        typography = TpTypography,
        shapes = TpShapes,
        content = content
    )
}
