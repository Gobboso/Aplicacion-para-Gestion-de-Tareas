package com.example.actividadparcialseria.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.actividadparcialseria.data.api.ApiTask
import com.example.actividadparcialseria.data.api.RetrofitInstance
import kotlinx.coroutines.launch
import retrofit2.Response

// 🧠 ViewModel encargado de manejar la lógica de las tareas API
class ApiTasksViewModel : ViewModel() {
    var tasks by mutableStateOf<List<ApiTask>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun loadTasks() {
        viewModelScope.launch {
            try {
                isLoading = true
                errorMessage = null
                val response: Response<List<ApiTask>> = RetrofitInstance.api.getTasks()
                isLoading = false

                if (response.isSuccessful && response.body() != null) {
                    tasks = response.body()!!
                } else {
                    errorMessage = "Error ${response.code()}: ${response.message()}"
                }
            } catch (e: Exception) {
                isLoading = false
                errorMessage = "Error de conexión: ${e.localizedMessage ?: "desconocido"}"
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApiTasksScreen(viewModel: ApiTasksViewModel = androidx.lifecycle.viewmodel.compose.viewModel()) {
    val tasks by remember { derivedStateOf { viewModel.tasks } }
    val isLoading by remember { derivedStateOf { viewModel.isLoading } }
    val errorMessage by remember { derivedStateOf { viewModel.errorMessage } }

    var currentPage by remember { mutableIntStateOf(1) }
    val itemsPerPage = 50

    val totalPages = if (tasks.isEmpty()) 1 else (tasks.size + itemsPerPage - 1) / itemsPerPage
    val pagedTasks = tasks.drop((currentPage - 1) * itemsPerPage).take(itemsPerPage)

    LaunchedEffect(Unit) {
        viewModel.loadTasks()
    }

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
                isLoading -> AnimatedVisibility(visible = true) {
                    CircularProgressIndicator(modifier = Modifier.size(60.dp))
                }

                errorMessage != null -> Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = errorMessage ?: "Error desconocido",
                        color = Color.Red,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = { viewModel.loadTasks() }) {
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

                    // 🔄 Controles de paginación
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
