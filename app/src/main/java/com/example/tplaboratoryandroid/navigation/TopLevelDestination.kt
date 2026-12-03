package com.example.tplaboratoryandroid.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector

enum class TopLevelDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    BERANDA(
        route = AppRoutes.HOME,
        label = "Beranda",
        icon = Icons.Outlined.Home
    ),
    RISET(
        route = AppRoutes.RESEARCH_CATALOG,
        label = "Riset",
        icon = Icons.Outlined.WbSunny
    ),
    PUBLIKASI(
        route = AppRoutes.PUBLICATIONS,
        label = "Publikasi",
        icon = Icons.AutoMirrored.Outlined.MenuBook
    ),
    KABAR(
        route = AppRoutes.NEWS,
        label = "Kabar",
        icon = Icons.Outlined.Newspaper
    ),
    AKUN(
        route = AppRoutes.ACCOUNT,
        label = "Akun",
        icon = Icons.Outlined.Person
    )
}
