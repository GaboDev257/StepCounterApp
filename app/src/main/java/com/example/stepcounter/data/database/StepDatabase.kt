package com.example.stepcounter.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.stepcounter.data.dao.StepDao
import com.example.stepcounter.data.entity.StepEntry

@Database(entities = [StepEntry::class], version = 1) //Une las entidades y Daos, version = 1 indica la primera versión del esquema
abstract class StepDatabase : RoomDatabase() {
    abstract fun stepDao(): StepDao //Devuelve la interfaz DAO

    companion object {
        // Nombre del archivo de la base de datos
        private const val DATABASE_NAME = "step_database"

        // Volatile para visibilidad entre hilos
        @Volatile
        private var INSTANCE: StepDatabase? = null

        // Método para obtener la instancia singleton de la BD
        fun getDatabase(context: Context): StepDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StepDatabase::class.java,
                    DATABASE_NAME
                )
                    // Si se necesitan migraciones en el futuro, cambiar por addMigrations(...)
                    .fallbackToDestructiveMigration() // en desarrollo esto evita crashes por versionado
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
