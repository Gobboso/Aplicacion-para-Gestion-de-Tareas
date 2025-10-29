package com.example.actividadparcialseria.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.actividadparcialseria.data.TaskEntity
import com.example.actividadparcialseria.data.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray

class TaskViewModel(private val repository: TaskRepository) : ViewModel() {

    /* -------------------- ESTADOS -------------------- */

    private val _tasks = MutableStateFlow<List<TaskEntity>>(emptyList())
    val tasks: StateFlow<List<TaskEntity>> = _tasks

    private val _apiTasks = MutableStateFlow<List<TaskEntity>>(emptyList())
    val apiTasks: StateFlow<List<TaskEntity>> = _apiTasks

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage


    /* -------------------- FUNCIONES LOCALES -------------------- */

    fun loadAllTasks() = safeLaunch {
        _tasks.value = repository.getAllTasks()
    }

    fun addTask(task: TaskEntity) = safeLaunch {
        repository.insertTask(task)
        refreshLocalTasks()
    }

    fun updateTask(task: TaskEntity) = safeLaunch {
        repository.updateTask(task)
        refreshLocalTasks()
    }

    fun deleteTask(task: TaskEntity) = safeLaunch {
        repository.deleteTask(task)
        refreshLocalTasks()
    }

    fun toggleCompleted(taskId: Int, isCompleted: Boolean) = safeLaunch {
        repository.toggleCompleted(taskId, isCompleted)
        refreshLocalTasks()
    }

    fun getTaskById(id: Int): TaskEntity? {
        return tasks.value.find { it.id == id }
    }

    suspend fun getTaskByIdDirect(id: Int): TaskEntity? {
        return repository.getTaskById(id)
    }



    private suspend fun refreshLocalTasks() {
        _tasks.value = repository.getAllTasks()
    }


    /* -------------------- FUNCIONES API -------------------- */

    fun fetchApiTasks() = safeLaunch(showLoading = true) {
        val client = OkHttpClient()
        val request = Request.Builder()
            .url("https://jsonplaceholder.typicode.com/todos")
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful)
                throw Exception("Error de respuesta: código ${response.code}")

            val body = response.body?.string() ?: throw Exception("Respuesta vacía")
            val jsonArray = JSONArray(body)

            val fetched = List(jsonArray.length()) { i ->
                val obj = jsonArray.getJSONObject(i)
                TaskEntity(
                    titulo = obj.getString("title"),
                    descripcion = "Tarea externa de ejemplo",
                    prioridad = if (obj.getBoolean("completed")) "Baja" else "Alta",
                    fechaLimite = "2025-12-31",
                    completada = obj.getBoolean("completed")
                )
            }

            _apiTasks.value = fetched
        }
    }


    /* -------------------- UTILIDADES -------------------- */

    /**
     * Ejecuta una corrutina segura con manejo automático de errores y del indicador de carga.
     */
    private fun safeLaunch(
        showLoading: Boolean = false,
        block: suspend () -> Unit
    ) {
        viewModelScope.launch {
            try {
                if (showLoading) _isLoading.value = true
                block()
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Error desconocido"
            } finally {
                if (showLoading) _isLoading.value = false
            }
        }
    }
}
