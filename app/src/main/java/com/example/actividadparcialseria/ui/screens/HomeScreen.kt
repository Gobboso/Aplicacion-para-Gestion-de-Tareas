package com.example.actividadparcialseria.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.actividadparcialseria.data.TaskEntity
import com.example.actividadparcialseria.viewmodel.TaskViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: TaskViewModel
) {
    // Observa el flujo de tareas en tiempo real
    val tasks by viewModel.tasks.collectAsState(initial = emptyList())

    // Carga inicial de tareas
    LaunchedEffect(Unit) { viewModel.loadAllTasks() }

    // Métricas del resumen
    val totalTasks = tasks.size
    val completedTasks = tasks.count { it.completada }
    val pendingTasks = totalTasks - completedTasks

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestión de Tareas", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {

            // 🔹 Título de sección
            Text(
                text = "Resumen de tus tareas",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
            )

            // 🔹 Card de resumen
            SummaryCard(
                total = totalTasks,
                pending = pendingTasks,
                completed = completedTasks
            )

            // 🔹 Acciones principales
            ActionButton(
                text = "📝 Crear Nueva Tarea",
                onClick = { navController.navigate("create_step1") }
            )

            ActionButton(
                text = "📋 Ver Mis Tareas",
                onClick = { navController.navigate("task_list") }
            )

            ActionButton(
                text = "🌐 Tareas de la API",
                onClick = { navController.navigate("api_tasks") }
            )
        }
    }
}

/* ------------------- COMPONENTES REUTILIZABLES ------------------- */

@Composable
private fun SummaryCard(total: Int, pending: Int, completed: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("Total: $total", fontWeight = FontWeight.Medium)
            Text("Pendientes: $pending", color = Color(0xFFD32F2F))
            Text("Completadas: $completed", color = Color(0xFF4CAF50))
        }
    }
}

@Composable
private fun ActionButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium
    ) {
        Text(text)
    }
}
