package com.example.mishistorias.datos


import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey


// la rayita que une a dos personajes en el mapa
@Entity(
    tableName = "relaciones",
    foreignKeys = [
        ForeignKey(entity = Personaje::class, parentColumns = ["id"], childColumns = ["personajeA"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Personaje::class, parentColumns = ["id"], childColumns = ["personajeB"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("personajeA"), Index("personajeB"), Index("historiaId")]
)
data class Relacion(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val historiaId: Int,
    val personajeA: Int,
    val personajeB: Int,
    val tipo: String // "Amigos", "Familia", "Rivales"...
)