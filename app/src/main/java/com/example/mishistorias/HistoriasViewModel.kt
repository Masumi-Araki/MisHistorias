package com.example.mishistorias


import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mishistorias.datos.BaseDeDatos
import com.example.mishistorias.datos.FotoMundo
import com.example.mishistorias.datos.Historia
import com.example.mishistorias.datos.Personaje
import com.example.mishistorias.datos.Relacion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Calendar


class HistoriasViewModel(app: Application) : AndroidViewModel(app) {


    private val dao = BaseDeDatos.obtener(app).dao()


    val historias: StateFlow<List<Historia>> = dao.obtenerHistorias()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())


    init {
        // la primera vez meto una historia de ejemplo para que no se vea vacio
        viewModelScope.launch(Dispatchers.IO) {
            if (dao.contarHistorias() == 0) {
                val cal = Calendar.getInstance()
                cal.set(2026, Calendar.NOVEMBER, 25)
                val id = dao.insertarHistoria(
                    Historia(nombre = "Nombre de la historia", fecha = cal.timeInMillis, descripcion = TEXTO_EJEMPLO)
                ).toInt()
                dao.insertarPersonaje(Personaje(historiaId = id, nombre = "Protagonista", genero = 1, color = 0, fecha = cal.timeInMillis,
                    biografia = "Una especie desconocida dentro del planeta que quiere descubrir su origen.", personalidad = "Curioso y valiente"))
                dao.insertarPersonaje(Personaje(historiaId = id, nombre = "Amiga", genero = 2, color = 1, fecha = cal.timeInMillis,
                    biografia = "Lo encontro primero y le ayuda a esconderse.", personalidad = "Alegre"))
                dao.insertarPersonaje(Personaje(historiaId = id, nombre = "Villano", genero = 1, color = 2, fecha = cal.timeInMillis,
                    biografia = "Quiere usar su poder para algo malo.", personalidad = "Frio y calculador"))
            }
        }
    }


    // ---------------- historias ----------------
    fun historia(id: Int): Flow<Historia?> = dao.obtenerHistoria(id)


    fun agregarHistoria(nombre: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertarHistoria(Historia(nombre = nombre.trim()))
        }
    }


    fun guardarHistoria(historia: Historia) {
        viewModelScope.launch(Dispatchers.IO) { dao.actualizarHistoria(historia) }
    }


    fun borrarHistoria(historia: Historia) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.borrarHistoria(historia)
            if (Preferencias.ultimaHistoria == historia.id) Preferencias.ultimaHistoria = -1
        }
    }


    // ---------------- personajes ----------------
    fun personajes(historiaId: Int): Flow<List<Personaje>> = dao.obtenerPersonajes(historiaId)


    fun agregarPersonaje(personaje: Personaje, alTerminar: () -> Unit = {}) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertarPersonaje(personaje)
            withContext(Dispatchers.Main) { alTerminar() }
        }
    }


    fun guardarPersonaje(personaje: Personaje) {
        viewModelScope.launch(Dispatchers.IO) { dao.actualizarPersonaje(personaje) }
    }


    fun borrarPersonaje(personaje: Personaje) {
        viewModelScope.launch(Dispatchers.IO) { dao.borrarPersonaje(personaje) } // sus relaciones se van solas (CASCADE)
    }


    // ---------------- mapa ----------------
    fun moverFicha(id: Int, x: Float, y: Float) {
        viewModelScope.launch(Dispatchers.IO) { dao.moverFicha(id, x, y) }
    }


    fun ponerEnMapa(id: Int, x: Float, y: Float) {
        viewModelScope.launch(Dispatchers.IO) { dao.ponerEnMapa(id, true, x, y) }
    }


    fun quitarDelMapa(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.ponerEnMapa(id, false, 0f, 0f)
            dao.borrarRelacionesDe(id) // si ya no esta en el mapa sus rayitas no tienen sentido
        }
    }


    fun relaciones(historiaId: Int): Flow<List<Relacion>> = dao.obtenerRelaciones(historiaId)


    // si ya existia una relacion entre esos dos nomas le cambio el tipo
    fun relacionar(historiaId: Int, a: Int, b: Int, tipo: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val existe = dao.buscarRelacion(a, b)
            if (existe != null) dao.actualizarRelacion(existe.copy(tipo = tipo))
            else dao.insertarRelacion(Relacion(historiaId = historiaId, personajeA = a, personajeB = b, tipo = tipo))
        }
    }


    fun cambiarRelacion(relacion: Relacion, tipo: String) {
        viewModelScope.launch(Dispatchers.IO) { dao.actualizarRelacion(relacion.copy(tipo = tipo)) }
    }


    fun borrarRelacion(relacion: Relacion) {
        viewModelScope.launch(Dispatchers.IO) { dao.borrarRelacion(relacion) }
    }


    // ---------------- galeria mundo ----------------
    fun fotos(historiaId: Int): Flow<List<FotoMundo>> = dao.obtenerFotos(historiaId)


    fun agregarFotoMundo(historiaId: Int, ruta: String) {
        viewModelScope.launch(Dispatchers.IO) { dao.insertarFoto(FotoMundo(historiaId = historiaId, ruta = ruta)) }
    }


    fun borrarFotoMundo(foto: FotoMundo) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.borrarFoto(foto)
            File(foto.ruta).delete()
        }
    }


    // ---------------- fotos ----------------
    // copio la foto a la carpeta de la app porque el uri de la galeria luego deja de servir
    fun guardarFotoDeUri(uri: Uri, alTerminar: (String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val ctx = getApplication<Application>()
            try {
                // primero solo leo el tamaño para no cargar una foto gigante
                val opciones = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opciones) }
                var escala = 1
                while (opciones.outWidth / escala > 1600 || opciones.outHeight / escala > 1600) escala *= 2
                val bmp = ctx.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = escala })
                }
                if (bmp != null) {
                    val ruta = guardarBitmap(bmp)
                    withContext(Dispatchers.Main) { alTerminar(ruta) }
                }
            } catch (e: Exception) {
                e.printStackTrace() // TODO: avisarle al usuario
            }
        }
    }


    private fun guardarBitmap(bmp: Bitmap): String {
        val carpeta = File(getApplication<Application>().filesDir, "fotos")
        carpeta.mkdirs()
        val archivo = File(carpeta, "foto_${System.currentTimeMillis()}.jpg")
        FileOutputStream(archivo).use { bmp.compress(Bitmap.CompressFormat.JPEG, 88, it) }
        return archivo.absolutePath
    }
}


// el texto que venia en el figma
const val TEXTO_EJEMPLO = "MI historia almenos la primera temporada ocurre en la dimension 1 la historia habla sobre el protagonista el cual es una especie desconocida dentro de el planeta, el cual sueña con descubrir su origen y el poder ayudar a los demás así como sus amigos lo han hecho por el, de ahí nacen los demás sucesos dentro de la serie en el cual enfrenta villanos de diferentes tipos, mientras usa su traje para buscar por algún lado alguien que sepa que especie es o simplemente buscar información."
