package com.example.tplaboratoryandroid.core.designsystem.theme

import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Palette tokens preserved directly from the TP Laboratory mobile Hi-Fi design.
object TpColors {
    val Background = Color(0xFFFFFFFF)
    val SurfaceCard = Color(0xFFF7F6F3)
    val Cream = Color(0xFFF4EEE2)
    val DarkTopBar = Color(0xFF434343)
    val PrimaryBronze = Color(0xFF7F6A44)
    val Gold = Color(0xFFA98E5C)
    val TextPrimary = Color(0xFF242424)
    val TextSecondary = Color(0xFF73736E)
    val Placeholder = Color(0xFF898989)
    val Divider = Color(0xFFE6E3DD)
    val BorderSubtle = Color(0xFFA4A49F)
    val BadgeNeutral = Color(0xFFD6D6D6)
    val OnDark = Color(0xFFFFFFFF)
    val Error = Color(0xFFB3261E)
    val ErrorContainer = Color(0xFFFCEAE8)
    val OnErrorContainer = Color(0xFF410E0B)
}

val TpLightColorScheme = lightColorScheme(
    primary = TpColors.PrimaryBronze,
    onPrimary = TpColors.OnDark,
    primaryContainer = TpColors.Cream,
    onPrimaryContainer = TpColors.PrimaryBronze,
    secondary = TpColors.Gold,
    onSecondary = TpColors.OnDark,
    secondaryContainer = TpColors.Cream,
    onSecondaryContainer = TpColors.PrimaryBronze,
    tertiary = TpColors.DarkTopBar,
    onTertiary = TpColors.OnDark,
    background = TpColors.Background,
    onBackground = TpColors.TextPrimary,
    surface = TpColors.Background,
    onSurface = TpColors.TextPrimary,
    surfaceVariant = TpColors.SurfaceCard,
    onSurfaceVariant = TpColors.TextSecondary,
    surfaceContainerLowest = TpColors.Background,
    surfaceContainerLow = TpColors.SurfaceCard,
    surfaceContainer = TpColors.SurfaceCard,
    surfaceContainerHigh = TpColors.Cream,
    outline = TpColors.BorderSubtle,
    outlineVariant = TpColors.Divider,
    error = TpColors.Error,
    onError = TpColors.OnDark,
    errorContainer = TpColors.ErrorContainer,
    onErrorContainer = TpColors.OnErrorContainer
)
