package com.example.mishistorias.datos

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// fotos de la "Galeria Mundo" de cada historia
@Entity(
    tableName = "fotos_mundo",
    foreignKeys = [ForeignKey(
        entity = Historia::class,
        parentColumns = ["id"],
        childColumns = ["historiaId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("historiaId")]
)
data class FotoMundo(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val historiaId: Int,
    val ruta: String
)
