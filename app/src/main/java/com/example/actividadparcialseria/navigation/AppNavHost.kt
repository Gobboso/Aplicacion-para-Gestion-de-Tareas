package com.example.actividadparcialseria.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.actividadparcialseria.ui.screens.*
import com.example.actividadparcialseria.viewmodel.TaskViewModel

/**
 * Configura la navegación principal de la aplicación.
 *
 * Define los destinos y sus argumentos dentro del [NavHost].
 */
@Composable
fun AppNavHost(
    navController: NavHostController,
    viewModel: TaskViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {

        // 🏠 Pantalla principal
        composable(Routes.HOME) {
            HomeScreen(navController, viewModel)
        }

        // ➕ Crear tarea - Paso 1
        composable(Routes.CREATE_STEP_1) {
            CreateTaskStep1Screen(navController)
        }

        // 📅 Crear tarea - Paso 2
        composable(
            route = "${Routes.CREATE_STEP_2}/{title}/{description}/{priority}"
        ) { backStackEntry ->
            val title = backStackEntry.arguments?.getString("title").orEmpty()
            val description = backStackEntry.arguments?.getString("description").orEmpty()
            val priority = backStackEntry.arguments?.getString("priority").orEmpty()

            CreateTaskStep2Screen(
                navController = navController,
                title = title,
                description = description,
                priority = priority,
                viewModel = viewModel
            )
        }

        // 📋 Lista de tareas
        composable(Routes.TASK_LIST) {
            TaskListScreen(navController, viewModel)
        }

        // ✏️ Editar tarea existente
        composable(
            route = "${Routes.EDIT_TASK}/{taskId}"
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getString("taskId")?.toIntOrNull() ?: 0
            EditTaskScreen(
                navController = navController,
                viewModel = viewModel,
                taskId = taskId
            )
        }

        // 🌐 Tareas desde la API
        composable(Routes.API_TASKS) {
            ApiTasksScreen()
        }
    }
}
