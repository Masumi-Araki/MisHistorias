package com.example.mishistorias


import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue


// aqui guardo los ajustes (modo oscuro, daltonismo, color de fondo) y el nombre del usuario
// lo hice object para poder leerlo desde cualquier pantalla sin pasarlo por todos lados
object Preferencias {
    var usuario by mutableStateOf("")
    var oscuro by mutableStateOf(false)
    var dalton by mutableStateOf(false)
    var colorFondo by mutableIntStateOf(0)
    var ultimaHistoria by mutableIntStateOf(-1) // para saber que mapa abrir


    fun cargar(context: Context) {
        val prefs = context.getSharedPreferences("ajustes", Context.MODE_PRIVATE)
        usuario = prefs.getString("usuario", "") ?: ""
        // si nunca lo ha cambiado agarro lo que tenga el celular
        val celularOscuro = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        oscuro = prefs.getBoolean("oscuro", celularOscuro)
        dalton = prefs.getBoolean("dalton", false)
        colorFondo = prefs.getInt("colorFondo", 0)
        ultimaHistoria = prefs.getInt("ultimaHistoria", -1)
    }


    fun guardar(context: Context) {
        context.getSharedPreferences("ajustes", Context.MODE_PRIVATE).edit()
            .putString("usuario", usuario)
            .putBoolean("oscuro", oscuro)
            .putBoolean("dalton", dalton)
            .putInt("colorFondo", colorFondo)
            .putInt("ultimaHistoria", ultimaHistoria)
            .apply()
    }
}
