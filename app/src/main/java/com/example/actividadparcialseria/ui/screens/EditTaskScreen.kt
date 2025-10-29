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
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * 📝 Pantalla: Editar Tarea
 * Permite editar los campos de una tarea existente, con selector de fecha y prioridad.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditTaskScreen(
    navController: NavController,
    viewModel: TaskViewModel,
    taskId: Int
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }

    // --- Estados ---
    var task by remember { mutableStateOf<TaskEntity?>(null) }
    var titulo by rememberSaveable { mutableStateOf("") }
    var descripcion by rememberSaveable { mutableStateOf("") }
    var prioridad by rememberSaveable { mutableStateOf("Media") }
    var fechaLimite by rememberSaveable { mutableStateOf("") }
    var completada by rememberSaveable { mutableStateOf(false) }
    var showDateError by remember { mutableStateOf(false) }

    // --- Lista de prioridades ---
    val prioridades = listOf("Alta", "Media", "Baja")
    var expanded by remember { mutableStateOf(false) }

    // --- Cargar la tarea al iniciar ---
    LaunchedEffect(taskId) {
        val loadedTask = viewModel.getTaskByIdDirect(taskId)
        task = loadedTask
        loadedTask?.let {
            titulo = it.titulo
            descripcion = it.descripcion
            prioridad = it.prioridad
            fechaLimite = it.fechaLimite
            completada = it.completada
        }
    }

    // --- DatePickerDialog para la fecha límite ---
    val calendar = Calendar.getInstance()
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val chosenDate = Calendar.getInstance().apply {
                set(year, month, dayOfMonth)
            }
            fechaLimite = dateFormat.format(chosenDate.time)
            showDateError = chosenDate.before(Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            })
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    Scaffold(
        topBar = { TopAppBar(title = { Text("Editar Tarea") }) }
    ) { paddingValues ->

        if (task == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // --- Título ---
            OutlinedTextField(
                value = titulo,
                onValueChange = { titulo = it },
                label = { Text("Título") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // --- Descripción ---
            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 4
            )

            // --- Selector de prioridad ---
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = prioridad,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Prioridad") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                    },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    prioridades.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                prioridad = option
                                expanded = false
                            }
                        )
                    }
                }
            }

            // --- Selector de fecha ---
            Button(
                onClick = { datePickerDialog.show() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Seleccionar Fecha Límite")
            }

            Text("Fecha seleccionada: $fechaLimite")

            if (showDateError) {
                Text(
                    "⚠️ La fecha no puede ser anterior a hoy",
                    color = MaterialTheme.colorScheme.error
                )
            }

            // --- Checkbox: completada ---
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = completada,
                    onCheckedChange = { completada = it }
                )
                Text("Completada")
            }

            Spacer(modifier = Modifier.height(8.dp))

            // --- Botón: guardar cambios ---
            Button(
                onClick = {
                    scope.launch {
                        task?.let {
                            val updatedTask = it.copy(
                                titulo = titulo.trim(),
                                descripcion = descripcion.trim(),
                                prioridad = prioridad,
                                fechaLimite = fechaLimite,
                                completada = completada
                            )
                            viewModel.updateTask(updatedTask)
                            navController.popBackStack()
                        }
                    }
                },
                enabled = !showDateError,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar Cambios")
            }

            // --- Botón: cancelar ---
            TextButton(
                onClick = { navController.popBackStack() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancelar")
            }
        }
    }
}
