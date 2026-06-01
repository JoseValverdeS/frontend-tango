package cr.una.example.pai.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import cr.una.example.pai.domain.model.auth.UserRole
import cr.una.example.pai.presentation.ui.screens.AddAvailableTimeScreen
import cr.una.example.pai.presentation.ui.screens.AddSubjectScreen
import cr.una.example.pai.presentation.ui.screens.AddTaskScreen
import cr.una.example.pai.presentation.ui.screens.CalendarioScreen
import cr.una.example.pai.presentation.ui.screens.ConfiguracionScreen
import cr.una.example.pai.presentation.ui.screens.HomeScreen
import cr.una.example.pai.presentation.ui.screens.LoginScreen
import cr.una.example.pai.presentation.ui.screens.MateriasScreen
import cr.una.example.pai.presentation.ui.screens.RegisterScreen
import cr.una.example.pai.presentation.ui.screens.TaskDetailScreen
import cr.una.example.pai.presentation.ui.screens.TaskListScreen
import cr.una.example.pai.presentation.ui.screens.ProfileScreen
import cr.una.example.pai.presentation.ui.screens.ChangePasswordScreen
import cr.una.example.pai.presentation.ui.screens.AdminScreen

@Composable
fun AppNavGraph(
    navController: NavHostController,
    start: String,
    onLogout: () -> Unit,
    onLoggedIn: () -> Unit,
    userRole: UserRole,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = start
    ) {
        // Auth
        composable(NavRoute.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    onLoggedIn()
                    navController.navigate(NavRoute.Home.route) {
                        popUpTo(NavRoute.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onGoToRegister = { navController.navigate(NavRoute.Register.route) }
            )
        }
        composable(NavRoute.Register.route) {
            RegisterScreen(
                onRegisterSuccess = { navController.popBackStack() },
                onGoToLogin = { navController.popBackStack() }
            )
        }

        // Tabs (estos se muestran dentro del Scaffold con BottomBar)
        composable(NavRoute.Home.route) {
            HomeScreen(
                modifier = modifier,
                onOpenTask = { id -> navController.navigate(NavRoute.TaskDetail.build(id)) },
                onSeeAllTasks = { navController.navigate(NavRoute.Tasks.route) },
                onSeeAllSubjects = { navController.navigate(NavRoute.Materias.route) }
            )
        }
        composable(NavRoute.Tasks.route) {
            TaskListScreen(
                onOpenTask = { id -> navController.navigate(NavRoute.TaskDetail.build(id)) },
                modifier = modifier,
                navController = navController
            )
        }
        composable(NavRoute.Materias.route) {
            MateriasScreen(
                modifier = modifier,
                navController = navController // Se pasa navController
            )
        }
        composable(NavRoute.Calendario.route) {
            CalendarioScreen(navController = navController, modifier = modifier)
        }
        composable(NavRoute.Settings.route) {
            ConfiguracionScreen(
                navController = navController,
                onLogout = onLogout,
                modifier = modifier
            )
        }

        composable(NavRoute.Admin.route) {
            if (userRole == UserRole.ADMIN) {
                AdminScreen(navController = navController, modifier = modifier)
            } else {
                LaunchedEffect(userRole) {
                    navController.navigate(NavRoute.Home.route) {
                        popUpTo(NavRoute.Home.route) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            }
        }

        // ---------- NUEVA RUTA: PERFIL ----------
        composable("profile") {
            ProfileScreen(navController = navController)
        }

        composable(NavRoute.ChangePassword.route) {
            ChangePasswordScreen(navController = navController)
        }


        // Detalle
        composable(NavRoute.TaskDetail.route) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("taskId").orEmpty()
            TaskDetailScreen(
                taskId = id,
                navController = navController, // ✅ pásalo aquí
                modifier = modifier
            )
        }

        // Agregar ruta para agregar materia
        composable("add_subject") {
            AddSubjectScreen(
                onBack = { navController.popBackStack() },
                onSave = { /* Puedes implementar lógica aquí si usas ViewModel global, o simplemente dejarlo vacío si no es necesario */ },
                navController = navController,
                userRole = userRole
            )
        }
        // Agregar ruta para agregar tarea
        composable("add_task") {
            AddTaskScreen(
                onBack = { navController.popBackStack() },
                navController = navController,
                userRole = userRole
            )
        }

        // Agregar ruta para agregar tiempo disponible
        composable("add_time") {
            AddAvailableTimeScreen(
                onBack = { navController.popBackStack() },
                navController = navController,
                userRole = userRole
            )
        }

    }
}
