package com.example.actividadparcialseria.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

/**
 * 📝 Pantalla: Crear Tarea - Paso 1
 * Permite al usuario ingresar el título, descripción y prioridad de una tarea.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTaskStep1Screen(navController: NavController) {
    // --- Estados locales del formulario ---
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var priority by rememberSaveable { mutableStateOf("Media") }

    // --- Validaciones básicas ---
    val isTitleValid = title.isNotBlank()
    val isDescriptionValid = description.isNotBlank()
    val isFormValid = isTitleValid && isDescriptionValid

    val priorities = listOf("Alta", "Media", "Baja")

    // --- UI principal ---
    Scaffold(
        topBar = { TopAppBar(title = { Text("Nueva Tarea - Paso 1") }) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start
        ) {

            // 🟦 Campo: Título
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Título") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
                isError = !isTitleValid && title.isNotEmpty()
            )
            if (!isTitleValid && title.isNotEmpty()) {
                Text(
                    text = "El título no puede estar vacío",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 🟦 Campo: Descripción
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Descripción") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
                isError = !isDescriptionValid && description.isNotEmpty()
            )
            if (!isDescriptionValid && description.isNotEmpty()) {
                Text(
                    text = "La descripción no puede estar vacía",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 🟩 Selector: Prioridad
            Text("Prioridad", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))

            priorities.forEach { option ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    RadioButton(
                        selected = (priority == option),
                        onClick = { priority = option }
                    )
                    Text(
                        text = option,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 🟨 Botón: Siguiente paso
            Button(
                onClick = {
                    navController.navigate(
                        "create_step2/${title.trim()}/${description.trim()}/${priority}"
                    )
                },
                enabled = isFormValid,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Siguiente")
            }
        }
    }
}
