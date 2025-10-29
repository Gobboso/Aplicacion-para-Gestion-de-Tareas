package com.example.actividadparcialseria.data

import androidx.room.*

/**
 * Data Access Object (DAO) para gestionar las operaciones sobre la tabla "tasks".
 * Define métodos para insertar, consultar, actualizar y eliminar tareas en la base de datos.
 */
@Dao
interface TaskDao {

    // ------------------------------
    // CREATE
    // ------------------------------

    /**
     * Inserta una tarea en la base de datos.
     * Si ya existe una con el mismo ID, la reemplaza.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    // ------------------------------
    // READ
    // ------------------------------

    /**
     * Obtiene todas las tareas ordenadas por ID descendente.
     */
    @Query("SELECT * FROM tasks ORDER BY id DESC")
    suspend fun getAllTasks(): List<TaskEntity>

    /**
     * Obtiene todas las tareas pendientes (no completadas), ordenadas por fecha límite.
     */
    @Query("SELECT * FROM tasks WHERE completada = 0 ORDER BY fechaLimite ASC")
    suspend fun getPendingTasks(): List<TaskEntity>

    /**
     * Obtiene todas las tareas completadas, ordenadas por fecha límite.
     */
    @Query("SELECT * FROM tasks WHERE completada = 1 ORDER BY fechaLimite ASC")
    suspend fun getCompletedTasks(): List<TaskEntity>

    /**
     * Obtiene las tareas filtradas por prioridad.
     *
     * @param prioridad Nivel de prioridad a filtrar.
     */
    @Query("SELECT * FROM tasks WHERE prioridad = :prioridad ORDER BY fechaLimite ASC")
    suspend fun getTasksByPriority(prioridad: String): List<TaskEntity>

    /**
     * Obtiene una tarea por su ID.
     *
     * @param taskId Identificador único de la tarea.
     * @return [TaskEntity] si existe, o null si no se encuentra.
     */
    @Query("SELECT * FROM tasks WHERE id = :taskId LIMIT 1")
    suspend fun getTaskById(taskId: Int): TaskEntity?

    // ------------------------------
    // UPDATE
    // ------------------------------

    /**
     * Actualiza los datos de una tarea existente.
     */
    @Update
    suspend fun updateTask(task: TaskEntity)

    /**
     * Cambia el estado de completada de una tarea específica.
     *
     * @param taskId ID de la tarea a modificar.
     * @param isCompleted Nuevo estado de completada.
     */
    @Query("UPDATE tasks SET completada = :isCompleted WHERE id = :taskId")
    suspend fun toggleCompleted(taskId: Int, isCompleted: Boolean)

    // ------------------------------
    // DELETE
    // ------------------------------

    /**
     * Elimina una tarea específica de la base de datos.
     */
    @Delete
    suspend fun deleteTask(task: TaskEntity)
}
