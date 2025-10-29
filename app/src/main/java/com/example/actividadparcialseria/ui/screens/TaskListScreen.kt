package com.example.actividadparcialseria.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.actividadparcialseria.data.TaskEntity
import com.example.actividadparcialseria.viewmodel.TaskViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(
    navController: NavController,
    viewModel: TaskViewModel
) {
    val tasks by viewModel.tasks.collectAsState(initial = emptyList())

    LaunchedEffect(Unit) { viewModel.loadAllTasks() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Tareas", fontWeight = FontWeight.Bold) }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { navController.navigate("create_step1") }) {
                Icon(Icons.Default.Add, contentDescription = "Agregar tarea")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "Tareas (${tasks.size})",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (tasks.isEmpty()) {
                EmptyTaskListMessage()
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(tasks) { task ->
                        TaskCard(
                            task = task,
                            onEdit = { navController.navigate("edit_task/${task.id}") },
                            onToggleCompleted = {
                                viewModel.toggleCompleted(task.id, !task.completada)
                            },
                            onDelete = { viewModel.deleteTask(task) }
                        )
                    }
                }
            }
        }
    }
}

/* ---------------------- COMPONENTES REUTILIZABLES ---------------------- */

@Composable
private fun EmptyTaskListMessage() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "No hay tareas aún 😴",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Gray
        )
    }
}

@Composable
private fun TaskCard(
    task: TaskEntity,
    onEdit: () -> Unit,
    onToggleCompleted: () -> Unit,
    onDelete: () -> Unit
) {
    val backgroundColor = when (task.prioridad) {
        "Alta" -> Color(0xFFFFEBEE)
        "Media" -> Color(0xFFFFFDE7)
        "Baja" -> Color(0xFFE8F5E9)
        else -> Color(0xFFF5F5F5)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onEdit() },
        // 👇 Sin sombra, solo un borde suave y fondo claro
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f)),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TaskInfoColumn(
                task = task,
                modifier = Modifier.weight(1f)
            )
            TaskActions(onEdit, onToggleCompleted, onDelete)
        }
    }
}



@Composable
private fun TaskInfoColumn(task: TaskEntity, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = task.titulo,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )
        Spacer(Modifier.height(4.dp))
        Text(text = task.descripcion, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(6.dp))
        Text("Prioridad: ${task.prioridad}", style = MaterialTheme.typography.bodySmall)
        Text("Límite: ${task.fechaLimite}", style = MaterialTheme.typography.bodySmall)
        Text(
            text = if (task.completada) "✅ Completada" else "⏳ Pendiente",
            color = if (task.completada) Color(0xFF4CAF50) else Color(0xFFD32F2F),
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium)
        )
    }
}



@Composable
private fun TaskActions(
    onEdit: () -> Unit,
    onToggleCompleted: () -> Unit,
    onDelete: () -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        IconButton(onClick = onEdit) {
            Icon(Icons.Default.Edit, contentDescription = "Editar", tint = Color(0xFF1976D2))
        }
        IconButton(onClick = onToggleCompleted) {
            Icon(Icons.Default.Done, contentDescription = "Marcar completada", tint = Color(0xFF4CAF50))
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color(0xFFD32F2F))
        }
    }
}
