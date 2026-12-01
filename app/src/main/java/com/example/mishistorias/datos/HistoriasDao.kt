package com.example.mishistorias.datos

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoriasDao {

    // ---- historias ----
    @Query("SELECT * FROM historias ORDER BY id")
    fun obtenerHistorias(): Flow<List<Historia>>

    @Query("SELECT * FROM historias WHERE id = :id")
    fun obtenerHistoria(id: Int): Flow<Historia?>

    @Query("SELECT COUNT(*) FROM historias")
    suspend fun contarHistorias(): Int

    @Insert
    suspend fun insertarHistoria(historia: Historia): Long

    @Update
    suspend fun actualizarHistoria(historia: Historia)

    @Delete
    suspend fun borrarHistoria(historia: Historia)

    // ---- personajes ----
    @Query("SELECT * FROM personajes WHERE historiaId = :historiaId ORDER BY id")
    fun obtenerPersonajes(historiaId: Int): Flow<List<Personaje>>

    @Query("SELECT * FROM personajes WHERE id = :id")
    suspend fun buscarPersonaje(id: Int): Personaje?

    @Insert
    suspend fun insertarPersonaje(personaje: Personaje): Long

    @Update
    suspend fun actualizarPersonaje(personaje: Personaje)

    @Delete
    suspend fun borrarPersonaje(personaje: Personaje)

    @Query("UPDATE personajes SET mapaX = :x, mapaY = :y WHERE id = :id")
    suspend fun moverFicha(id: Int, x: Float, y: Float)

    @Query("UPDATE personajes SET enMapa = :enMapa, mapaX = :x, mapaY = :y WHERE id = :id")
    suspend fun ponerEnMapa(id: Int, enMapa: Boolean, x: Float, y: Float)

    // ---- galeria mundo ----
    @Query("SELECT * FROM fotos_mundo WHERE historiaId = :historiaId ORDER BY id")
    fun obtenerFotos(historiaId: Int): Flow<List<FotoMundo>>

    @Insert
    suspend fun insertarFoto(foto: FotoMundo)

    @Delete
    suspend fun borrarFoto(foto: FotoMundo)

    // ---- relaciones ----
    @Query("SELECT * FROM relaciones WHERE historiaId = :historiaId")
    fun obtenerRelaciones(historiaId: Int): Flow<List<Relacion>>

    @Query("SELECT * FROM relaciones WHERE (personajeA = :a AND personajeB = :b) OR (personajeA = :b AND personajeB = :a) LIMIT 1")
    suspend fun buscarRelacion(a: Int, b: Int): Relacion?

    @Insert
    suspend fun insertarRelacion(relacion: Relacion)

    @Update
    suspend fun actualizarRelacion(relacion: Relacion)

    @Delete
    suspend fun borrarRelacion(relacion: Relacion)

    @Query("DELETE FROM relaciones WHERE personajeA = :id OR personajeB = :id")
    suspend fun borrarRelacionesDe(id: Int)
}
