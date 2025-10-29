package com.example.actividadparcialseria.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Base de datos de Room que gestiona la entidad [TaskEntity].
 * Proporciona acceso al DAO [TaskDao].
 */
@Database(
    entities = [TaskEntity::class],
    version = 1,
    exportSchema = false
)
abstract class TaskDatabase : RoomDatabase() {

    /**
     * Devuelve el DAO para acceder a las operaciones CRUD de tareas.
     */
    abstract fun taskDao(): TaskDao

    companion object {

        @Volatile
        private var INSTANCE: TaskDatabase? = null

        /**
         * Obtiene una instancia única de [TaskDatabase].
         * Usa el patrón Singleton con bloqueo doble para evitar condiciones de carrera.
         *
         * @param context Contexto de la aplicación.
         * @return Instancia de [TaskDatabase].
         */
        fun getDatabase(context: Context): TaskDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = buildDatabase(context)
                INSTANCE = instance
                instance
            }
        }

        /**
         * Crea y configura la base de datos Room.
         * Puedes extenderla para incluir migraciones o configuraciones personalizadas.
         */
        private fun buildDatabase(context: Context): TaskDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                TaskDatabase::class.java,
                "task_database"
            )
                .fallbackToDestructiveMigration() // Elimina los datos si cambia la versión del esquema
                .build()
        }
    }
}
