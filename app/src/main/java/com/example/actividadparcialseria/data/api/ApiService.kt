package com.example.actividadparcialseria.data.api

import retrofit2.Response
import retrofit2.http.GET

/**
 * Representa una tarea obtenida desde la API.
 */
data class ApiTask(
    val userId: Int,
    val id: Int,
    val title: String,
    val completed: Boolean
)

/**
 * Servicio de Retrofit que define los endpoints del API.
 */
interface ApiService {

    /**
     * Obtiene la lista de tareas.
     *
     * @return Una respuesta HTTP con una lista de [ApiTask].
     */
    @GET("todos")
    suspend fun getTasks(): Response<List<ApiTask>>
}
