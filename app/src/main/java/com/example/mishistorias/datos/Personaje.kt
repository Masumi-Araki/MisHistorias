package com.example.mishistorias.datos


import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey


// la "credencial" de cada personaje
// si se borra la historia se borran sus personajes (CASCADE)
@Entity(
    tableName = "personajes",
    foreignKeys = [ForeignKey(
        entity = Historia::class,
        parentColumns = ["id"],
        childColumns = ["historiaId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("historiaId")]
)
data class Personaje(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val historiaId: Int,
    val nombre: String,
    val genero: Int = 0, // 0 = no dice, 1 = masculino, 2 = femenino
    val fecha: Long = System.currentTimeMillis(),
    val color: Int = 0, // posicion en la lista de colores (ver Color.kt)
    val biografia: String = "",
    val personalidad: String = "",
    val foto: String? = null,
    // cosas del mapa
    val enMapa: Boolean = false,
    val mapaX: Float = 0f,
    val mapaY: Float = 0f
)