package cr.una.example.pai.presentation.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import cr.una.example.pai.domain.model.auth.UserRole
import cr.una.example.pai.presentation.navigation.NavRoute

@Composable
fun BottomBar(
    navController: NavController,
    userRole: UserRole,
    modifier: Modifier = Modifier
) {
    val items = NavRoute.bottomDestinationsFor(userRole).mapNotNull { destination ->
        when (destination) {
            NavRoute.Home -> BottomItem("Inicio", destination.route, Icons.Filled.Home)
            NavRoute.Tasks -> BottomItem("Tareas", destination.route, Icons.Filled.List)
            NavRoute.Materias -> BottomItem("Materias", destination.route, Icons.Filled.MenuBook)
            NavRoute.Calendario -> BottomItem("Calendario", destination.route, Icons.Filled.CalendarMonth)
            NavRoute.Settings -> BottomItem("Ajustes", destination.route, Icons.Filled.Settings)
            NavRoute.Admin -> BottomItem("Admin", destination.route, Icons.Filled.AdminPanelSettings)
            else -> null
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        modifier = modifier,
        containerColor = Color(0xFF00C853) // 💚 Verde PAI para el fondo
    ) {
        items.forEach { item ->
            val selected = currentRoute?.startsWith(item.route) == true
            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (!selected) {
                        navController.navigate(item.route) {
                            popUpTo(NavRoute.Home.route) { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = if (selected) Color.White else Color(0xFFE0F2F1) // Ícono blanco si está activo
                    )
                },
                label = {
                    Text(
                        item.label,
                        color = if (selected) Color.White else Color(0xFFE0F2F1)
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = Color(0x33000000) // fondo sutil al seleccionar
                )
            )
        }
    }
}

private data class BottomItem(
    val label: String,
    val route: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)
