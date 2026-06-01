package cr.una.example.pai.presentation.navigation

import cr.una.example.pai.domain.model.auth.UserRole

sealed class NavRoute(val route: String) {
    // Auth
    object Login : NavRoute("login")
    object Register : NavRoute("register")

    // Tabs principales (con BottomBar)
    object Home : NavRoute("home")
    object Tasks : NavRoute("tasks")
    object Materias : NavRoute("materias")
    object Calendario : NavRoute("calendario")
    object Settings : NavRoute("settings")
    object Profile : NavRoute("profile")
    object ChangePassword : NavRoute("change_password")
    object Admin : NavRoute("admin")


    // Detalles
    object TaskDetail : NavRoute("task/{taskId}") {
        fun build(id: String) = "task/$id"
    }

    // Rutas donde se debe mostrar la BottomBar
    companion object {
        private val baseBottomRoutes = listOf(
            Home,
            Tasks,
            Materias,
            Calendario,
            Settings
        )

        fun bottomDestinationsFor(role: UserRole): List<NavRoute> = when (role) {
            UserRole.ADMIN -> baseBottomRoutes + Admin
            else -> baseBottomRoutes
        }

        fun bottomRoutesFor(role: UserRole): Set<String> =
            bottomDestinationsFor(role).map { it.route }.toSet()
    }
}
