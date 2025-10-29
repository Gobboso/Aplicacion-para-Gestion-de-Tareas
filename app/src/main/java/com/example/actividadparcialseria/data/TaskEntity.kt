package com.example.actividadparcialseria.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidad que representa una tarea dentro de la base de datos local.
 * Cada instancia corresponde a una fila en la tabla "tasks".
 */
@Entity(tableName = "tasks")
data class TaskEntity(

    /**
     * Identificador único autogenerado para cada tarea.
     */
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    /**
     * Título descriptivo de la tarea.
     */
    val titulo: String,

    /**
     * Descripción detallada o notas adicionales sobre la tarea.
     */
    val descripcion: String,

    /**
     * Nivel de prioridad de la tarea.
     * Posibles valores: "Alta", "Media", "Baja".
     */
    val prioridad: String,

    /**
     * Fecha límite de cumplimiento, en formato ISO (yyyy-MM-dd).
     */
    val fechaLimite: String,

    /**
     * Estado actual de la tarea.
     * `true` si está completada, `false` si está pendiente.
     */
    val completada: Boolean = false
)
