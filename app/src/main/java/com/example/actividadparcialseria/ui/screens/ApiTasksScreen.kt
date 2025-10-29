package com.example.actividadparcialseria.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.actividadparcialseria.data.api.RetrofitInstance
import com.example.actividadparcialseria.data.api.ApiTask // ✅ Usa la clase original del paquete data.api
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApiTasksScreen() {
    val scope = rememberCoroutineScope()

    var tasks by remember { mutableStateOf<List<ApiTask>>(emptyList()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    // Estado para paginación
    var currentPage by remember { mutableIntStateOf(1) }
    val itemsPerPage = 50

    // Cargar tareas de la API
    LaunchedEffect(Unit) {
        loadTasks(
            onLoading = { isLoading = it },
            onSuccess = { tasks = it; errorMessage = null },
            onError = { errorMessage = it }
        )
    }

    val totalPages = if (tasks.isEmpty()) 1 else (tasks.size + itemsPerPage - 1) / itemsPerPage
    val pagedTasks = tasks.drop((currentPage - 1) * itemsPerPage).take(itemsPerPage)

    Scaffold(
        topBar = { TopAppBar(title = { Text("Tareas desde API (JSONPlaceholder)") }) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {
            when {
                isLoading -> CircularProgressIndicator()

                errorMessage != null -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Error de conexión: $errorMessage", color = Color.Red)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = {
                        scope.launch {
                            loadTasks(
                                onLoading = { isLoading = it },
                                onSuccess = { tasks = it; errorMessage = null },
                                onError = { errorMessage = it }
                            )
                        }
                    }) {
                        Text("Reintentar")
                    }
                }

                else -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(pagedTasks) { task ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (task.completed) Color(0xFFD8FAD4) else Color(0xFFFFE4E1)
                                )
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("• ${task.title}", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        "Completada: ${if (task.completed) "✅ Sí" else "❌ No"}",
                                        color = if (task.completed) Color(0xFF2E7D32) else Color(0xFFC62828),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }

                    // Controles de paginación
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { if (currentPage > 1) currentPage-- },
                            enabled = currentPage > 1
                        ) {
                            Text("← Anterior")
                        }

                        Text("Página $currentPage / $totalPages")

                        Button(
                            onClick = { if (currentPage < totalPages) currentPage++ },
                            enabled = currentPage < totalPages
                        ) {
                            Text("Siguiente →")
                        }
                    }
                }
            }
        }
    }
}

suspend fun loadTasks(
    onLoading: (Boolean) -> Unit,
    onSuccess: (List<ApiTask>) -> Unit,
    onError: (String) -> Unit
) {
    try {
        onLoading(true)
        val response = RetrofitInstance.api.getTasks()
        onLoading(false)

        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                onSuccess(body)
            } else {
                onError("Respuesta vacía del servidor")
            }
        } else {
            onError("Error ${response.code()}: ${response.message()}")
        }
    } catch (e: Exception) {
        onLoading(false)
        onError("Error de conexión: ${e.localizedMessage ?: "desconocido"}")
    }
}
