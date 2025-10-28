package com.example.stepcounter.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "steps") //indica que esta clase será una tabla llamada steps.
data class StepEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0, //genera el id automáticamente
    val date: String,  // Ejemplo: "2025-10-27"
    val steps: Int //Guarda el conteo diario
)
