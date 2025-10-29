package com.example.actividadparcialseria.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Singleton responsable de proveer una instancia configurada de Retrofit.
 */
object RetrofitInstance {

    private const val BASE_URL = "https://jsonplaceholder.typicode.com/"

    /**
     * Instancia perezosa del servicio API.
     * Se crea una sola vez durante el ciclo de vida de la aplicación.
     */
    val api: ApiService by lazy {
        createRetrofit().create(ApiService::class.java)
    }

    /**
     * Construye y devuelve un objeto Retrofit configurado con la URL base y el convertidor JSON.
     */
    private fun createRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}
