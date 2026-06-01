package cr.una.example.pai.presentation.ui.layout

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import cr.una.example.pai.domain.model.auth.UserRole
import cr.una.example.pai.presentation.navigation.NavRoute
import cr.una.example.pai.presentation.ui.components.BottomBar

@Composable
fun MainLayout(
    navController: NavController,
    userRole: UserRole,
    content: @Composable (Modifier) -> Unit
) {
    val backStack = navController.currentBackStackEntryAsState().value
    val currentRoute = backStack?.destination?.route
    val showBottom = currentRoute?.let { route ->
        NavRoute.bottomRoutesFor(userRole).any { bottomRoute -> route.startsWith(bottomRoute) }
    } == true

    Scaffold(
        bottomBar = {
            if (showBottom) BottomBar(navController = navController, userRole = userRole)
        }
    ) { inner ->
        content(Modifier.padding(inner))
    }
}
