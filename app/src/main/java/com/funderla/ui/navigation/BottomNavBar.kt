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

sealed class FunderlaTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Beranda : FunderlaTab("beranda", "Beranda", Icons.Rounded.Home)
    data object Statistik : FunderlaTab("statistik", "Statistik", Icons.Rounded.BarChart)
    data object Target : FunderlaTab("target", "Target", Icons.Rounded.Flag)
    data object Eksplorasi : FunderlaTab("eksplorasi", "Eksplorasi", Icons.Rounded.Explore)
    data object Profil : FunderlaTab("profil", "Profil", Icons.Rounded.Person)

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

    NavigationBar(
        modifier = modifier,
        containerColor = colors.surface,
        tonalElevation = 4.dp
    ) {
        FunderlaTab.items.forEach { tab ->
            val selected = currentRoute == tab.route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(tab.route) },
                icon = {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label
                    )
                },
                label = {
                    Text(
                        text = tab.label,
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
