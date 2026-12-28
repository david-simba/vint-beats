package com.davidsimba.vintbeats.navigation.navbar

import com.davidsimba.vintbeats.core.designsystem.theme.TextSize
import com.davidsimba.vintbeats.core.designsystem.theme.VintTheme
import com.davidsimba.vintbeats.core.designsystem.theme.Spacing
import com.davidsimba.vintbeats.core.designsystem.theme.Radius
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.davidsimba.vintbeats.R
import com.davidsimba.vintbeats.navigation.Screen
import com.davidsimba.vintbeats.core.designsystem.R as DsR

/** Cada pestaña tiene un icono de contorno y otro relleno para cuando está seleccionada. */
data class BottomNavBarItem(
    val screen: Screen,
    @StringRes val label: Int,
    val icon: ImageVector? = null,
    val selectedIcon: ImageVector? = null,
    @DrawableRes val iconRes: Int? = null,
    @DrawableRes val selectedIconRes: Int? = null,
)

val bottomNavItems = listOf(
    BottomNavBarItem(Screen.Home, DsR.string.nav_home, iconRes = R.drawable.ic_nav_home, selectedIconRes = R.drawable.ic_nav_home_filled),
    BottomNavBarItem(Screen.Search, R.string.nav_search, iconRes = R.drawable.ic_nav_search, selectedIconRes = R.drawable.ic_nav_search_filled),
    BottomNavBarItem(Screen.Jam, R.string.nav_jam, icon = Icons.Outlined.Group, selectedIcon = Icons.Rounded.Group),
    BottomNavBarItem(Screen.Dj, R.string.nav_dj, iconRes = DsR.drawable.ic_vint_logo_outline, selectedIconRes = DsR.drawable.ic_vint_logo),
    BottomNavBarItem(Screen.Library, R.string.nav_library, iconRes = R.drawable.ic_nav_library, selectedIconRes = R.drawable.ic_nav_library_filled),
)

@Composable
fun BottomNavBar(navController: NavController, djLive: Boolean = false) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(VintTheme.colors.page)
            .padding(top = Spacing.md)
            .navigationBarsPadding(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        bottomNavItems.forEach { item ->
            val selected = currentRoute == item.screen.route
            val tint = if (selected) VintTheme.colors.ink else VintTheme.colors.muted
            val label = stringResource(item.label)
            val onAir = djLive && item.screen == Screen.Dj
            val onAirDescription = if (onAir) stringResource(R.string.nav_dj_live) else null

            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(Radius.md))
                    .heightIn(min = 40.dp)
                    .clickable(role = Role.Tab) {
                        if (currentRoute != item.screen.route) {
                            // Si la pestaña ya está en la pila (p. ej. estamos en una playlist abierta desde ella),
                            // se vuelve a su raíz; restaurar el estado guardado reabriría esa misma playlist.
                            if (!navController.popBackStack(item.screen.route, inclusive = false)) {
                                navController.navigate(item.screen.route) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        }
                    }
                    .weight(1f)
                    .semantics { onAirDescription?.let { contentDescription = it } },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box {
                val iconRes = if (selected) item.selectedIconRes else item.iconRes
                val icon = if (selected) item.selectedIcon else item.icon
                if (iconRes != null) {
                    Icon(
                        painter = painterResource(iconRes),
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                } else if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                }
                }
                Text(
                    text = label,
                    color = tint,
                    fontSize = TextSize.xs,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}
