package com.example.mishistorias.datos

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Historia::class, Personaje::class, FotoMundo::class, Relacion::class],
    version = 1,
    exportSchema = false
)
abstract class BaseDeDatos : RoomDatabase() {

    abstract fun dao(): HistoriasDao

    companion object {
        @Volatile
        private var instancia: BaseDeDatos? = null

        // solo se crea una vez la base (singleton)
        fun obtener(context: Context): BaseDeDatos {
            return instancia ?: synchronized(this) {
                val db = Room.databaseBuilder(
                    context.applicationContext,
                    BaseDeDatos::class.java,
                    "mis_historias.db"
                )
                    .fallbackToDestructiveMigration(true) // si cambio las tablas mejor que la borre
                    .build()
                instancia = db
                db
            }
        }
    }
}
