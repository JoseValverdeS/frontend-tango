package cr.una.example.pai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.rememberNavController
import cr.una.example.pai.presentation.navigation.AppNavGraph
import cr.una.example.pai.presentation.navigation.NavRoute
import cr.una.example.pai.presentation.ui.layout.MainLayout
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            val sessionState by sessionManager.sessionState.collectAsState(initial = AuthSession())

            LaunchedEffect(sessionState.isLoggedIn) {
                if (sessionState.isLoggedIn) {
                    navController.navigate(NavRoute.Home.route) {
                        popUpTo(NavRoute.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                } else {
                    navController.navigate(NavRoute.Login.route) {
                        popUpTo(0)
                        launchSingleTop = true
                    }
                }
            }

            MaterialTheme {
                Surface {
                    MainLayout(
                        navController = navController,
                        userRole = sessionState.role
                    ) { modifier ->
                        AppNavGraph(
                            navController = navController,
                            start = NavRoute.Login.route,
                            onLoggedIn = { /* manejado por SessionManager */ },
                            onLogout = {
                                // La sesión se limpia desde la pantalla de configuración y la navegación
                                // se resuelve al observar los cambios en SessionManager.
                            },
                            userRole = sessionState.role,
                            modifier = modifier
                        )
                    }
                }
            }
        }
    }
}

