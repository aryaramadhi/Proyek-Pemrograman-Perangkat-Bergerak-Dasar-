package com.example.tplaboratoryandroid.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tplaboratoryandroid.core.designsystem.theme.TPLaboratoryTheme
import com.example.tplaboratoryandroid.core.designsystem.theme.TpColors
import com.example.tplaboratoryandroid.navigation.TopLevelDestination

@Composable
fun AppBottomNavigation(
    selectedDestination: TopLevelDestination,
    onDestinationSelected: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier,
    destinations: List<TopLevelDestination> = TopLevelDestination.entries,
    windowInsets: WindowInsets = NavigationBarDefaults.windowInsets
) {
    Column(modifier = modifier) {
        HorizontalDivider(thickness = 1.dp, color = TpColors.Divider)
        NavigationBar(
            containerColor = TpColors.Background,
            tonalElevation = 0.dp,
            windowInsets = windowInsets
        ) {
            destinations.forEach { destination ->
                val isSelected = destination == selectedDestination
                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onDestinationSelected(destination) },
                    icon = {
                        Icon(
                            imageVector = destination.icon,
                            contentDescription = destination.label
                        )
                    },
                    label = {
                        Text(
                            text = destination.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = TpColors.PrimaryBronze,
                        selectedTextColor = TpColors.PrimaryBronze,
                        indicatorColor = TpColors.Cream,
                        unselectedIconColor = TpColors.TextSecondary,
                        unselectedTextColor = TpColors.TextSecondary
                    )
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AppBottomNavigationPreview() {
    TPLaboratoryTheme {
        AppBottomNavigation(
            selectedDestination = TopLevelDestination.BERANDA,
            onDestinationSelected = {}
        )
    }
}
