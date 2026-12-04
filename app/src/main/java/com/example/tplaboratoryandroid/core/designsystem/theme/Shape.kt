package com.example.tplaboratoryandroid.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object TpCornerRadius {
    val ExtraSmall = 4.dp
    val Small = 8.dp
    val Medium = 12.dp
    val Card = 16.dp
    val Chip = 24.dp
    val Pill = 32.dp
}

object TpSpacing {
    val Xs = 4.dp
    val Sm = 8.dp
    val Md = 12.dp
    val Lg = 16.dp
    val Xl = 20.dp
    val Xxl = 24.dp
}

val TpShapes = Shapes(
    extraSmall = RoundedCornerShape(TpCornerRadius.ExtraSmall),
    small = RoundedCornerShape(TpCornerRadius.Small),
    medium = RoundedCornerShape(TpCornerRadius.Medium),
    large = RoundedCornerShape(TpCornerRadius.Card),
    extraLarge = RoundedCornerShape(TpCornerRadius.Chip)
)
