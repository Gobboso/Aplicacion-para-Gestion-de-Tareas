package com.example.actividadparcialseria

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.example.actividadparcialseria.data.TaskDatabase
import com.example.actividadparcialseria.data.TaskRepository
import com.example.actividadparcialseria.navigation.AppNavHost
import com.example.actividadparcialseria.ui.theme.ActividadParcialSeriaTheme
import com.example.actividadparcialseria.viewmodel.TaskViewModel
import com.example.actividadparcialseria.viewmodel.TaskViewModelFactory

class MainActivity : ComponentActivity() {

    //  Usamos un ViewModel con Factory para inyectar dependencias manualmente
    private val viewModel: TaskViewModel by viewModels {
        val database = TaskDatabase.getDatabase(this)
        val repository = TaskRepository(database.taskDao())
        TaskViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ActividadParcialSeriaApp(viewModel)
        }
    }
}

/**
 * Punto de entrada principal de la UI de Compose.
 * Aplica el tema y configura la navegación principal.
 */
@Composable
fun ActividadParcialSeriaApp(viewModel: TaskViewModel) {
    ActividadParcialSeriaTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            val navController = rememberNavController()
            AppNavHost(navController = navController, viewModel = viewModel)
        }
    }
}
