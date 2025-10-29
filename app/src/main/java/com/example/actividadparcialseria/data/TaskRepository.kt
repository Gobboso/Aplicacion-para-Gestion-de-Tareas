package com.example.actividadparcialseria.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TaskRepository(private val dao: TaskDao) {

    // CREATE
    suspend fun insertTask(task: TaskEntity) {
        withContext(Dispatchers.IO) {
            dao.insertTask(task)
        }
    }

    // READ
    suspend fun getAllTasks(): List<TaskEntity> = withContext(Dispatchers.IO) {
        dao.getAllTasks()
    }

    suspend fun getPendingTasks(): List<TaskEntity> = withContext(Dispatchers.IO) {
        dao.getPendingTasks()
    }

    suspend fun getCompletedTasks(): List<TaskEntity> = withContext(Dispatchers.IO) {
        dao.getCompletedTasks()
    }

    suspend fun getTasksByPriority(priority: String): List<TaskEntity> = withContext(Dispatchers.IO) {
        dao.getTasksByPriority(priority)
    }

    // UPDATE
    suspend fun updateTask(task: TaskEntity) {
        withContext(Dispatchers.IO) {
            dao.updateTask(task)
        }
    }

    suspend fun toggleCompleted(taskId: Int, isCompleted: Boolean) {
        withContext(Dispatchers.IO) {
            dao.toggleCompleted(taskId, isCompleted)
        }
    }

    // DELETE
    suspend fun deleteTask(task: TaskEntity) {
        withContext(Dispatchers.IO) {
            dao.deleteTask(task)
        }
    }

    suspend fun getTaskById(taskId: Int): TaskEntity? {
        return dao.getTaskById(taskId)
    }
}
