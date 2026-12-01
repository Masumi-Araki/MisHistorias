package com.example.mishistorias.datos

import androidx.room.Entity
import androidx.room.PrimaryKey

// cada historia es una "carpeta" en la pantalla principal
@Entity(tableName = "historias")
data class Historia(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val fecha: Long = System.currentTimeMillis(), // fecha de elaboracion
    val foto: String? = null, // ruta del archivo de la foto (o null si no tiene)
    val descripcion: String = ""
)
