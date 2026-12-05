package com.funderla.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.funderla.ui.theme.FunderlaTheme
import com.funderla.ui.theme.appStrings

sealed class FunderlaTab(
    val route: String,
    val icon: ImageVector
) {
    data object Beranda : FunderlaTab("beranda", Icons.Rounded.Home)
    data object Statistik : FunderlaTab("statistik", Icons.Rounded.BarChart)
    data object Target : FunderlaTab("target", Icons.Rounded.Flag)
    data object Eksplorasi : FunderlaTab("eksplorasi", Icons.Rounded.Explore)
    data object Profil : FunderlaTab("profil", Icons.Rounded.Person)

    companion object {
        val items = listOf(Beranda, Statistik, Target, Eksplorasi, Profil)
    }
}

@Composable
fun BottomNavBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FunderlaTheme.colors
    val strings = appStrings

    NavigationBar(
        modifier = modifier,
        containerColor = colors.surface,
        tonalElevation = 4.dp
    ) {
        FunderlaTab.items.forEach { tab ->
            val label = when (tab) {
                FunderlaTab.Beranda -> strings.navHome
                FunderlaTab.Statistik -> strings.navStats
                FunderlaTab.Target -> strings.navGoals
                FunderlaTab.Eksplorasi -> strings.navExplore
                FunderlaTab.Profil -> strings.navProfile
            }
            val selected = currentRoute == tab.route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(tab.route) },
                icon = {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = label
                    )
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = if (colors.isDark) colors.textPrimary else colors.primary,
                    indicatorColor = colors.primary,
                    unselectedIconColor = colors.textSecondary,
                    unselectedTextColor = colors.textSecondary
                )
            )
        }
    }
}
