package com.example.actividadparcialseria.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.actividadparcialseria.data.TaskEntity
import com.example.actividadparcialseria.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.*

/**
 * 🗓️ Pantalla: Crear Tarea - Paso 2
 * Permite al usuario seleccionar una fecha límite y guardar la tarea en la base de datos local.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTaskStep2Screen(
    navController: NavController,
    title: String,
    description: String,
    priority: String,
    viewModel: TaskViewModel
) {
    // --- Contexto y formateo de fecha ---
    val context = LocalContext.current
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val today = remember { Calendar.getInstance().apply { resetTime() } }

    // --- Estados ---
    var selectedDate by rememberSaveable { mutableStateOf(dateFormat.format(today.time)) }
    var isDateInvalid by rememberSaveable { mutableStateOf(false) }

    // --- DatePickerDialog ---
    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, day ->
                val chosenDate = Calendar.getInstance().apply {
                    set(year, month, day)
                    resetTime()
                }
                selectedDate = dateFormat.format(chosenDate.time)
                isDateInvalid = chosenDate.before(today)
            },
            today.get(Calendar.YEAR),
            today.get(Calendar.MONTH),
            today.get(Calendar.DAY_OF_MONTH)
        )
    }

    // --- UI principal ---
    Scaffold(
        topBar = { TopAppBar(title = { Text("Nueva Tarea - Paso 2") }) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // 🟦 Instrucción
            Text("Selecciona la fecha límite", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))

            // 🟩 Botón: abrir calendario
            Button(onClick = { datePickerDialog.show() }) {
                Text("Elegir fecha")
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 📅 Fecha actual seleccionada
            Text("Fecha seleccionada: $selectedDate")

            // ⚠️ Error si la fecha es inválida
            if (isDateInvalid) {
                Text(
                    "⚠️ La fecha no puede ser anterior a hoy",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 🟨 Botón: guardar tarea
            Button(
                onClick = {
                    if (!isDateInvalid) {
                        val newTask = TaskEntity(
                            titulo = title.trim(),
                            descripcion = description.trim(),
                            prioridad = priority,
                            fechaLimite = selectedDate,
                            completada = false
                        )
                        viewModel.addTask(newTask)
                        navController.navigate("home") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                },
                enabled = !isDateInvalid,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar Tarea")
            }
        }
    }
}

/**
 * 🔧 Extensión auxiliar para limpiar la hora en instancias Calendar.
 * Evita errores al comparar fechas (solo se considera la fecha, no la hora).
 */
private fun Calendar.resetTime() {
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}
