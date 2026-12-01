package com.example.mishistorias.ui.theme

import androidx.compose.ui.graphics.Color

// los de la plantilla (casi no los uso)
val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

// colores sacados del figma
val Vino = Color(0xFF91312B)        // botones y letras
val Crema = Color(0xFFFCF7D9)       // letras encima de la piel
val PielColor = Color(0xFF4F1E18)   // promedio de la imagen de piel
val PanelClaro = Color(0xFFFEF9F2)  // el papelito de adentro de la carpeta
val GrisCredencial = Color(0xFFD4D4D4)
val Cuadrito = Color(0xFFD9D9D9)    // checkbox de ajustes
val AmarilloCarpeta = Color(0xFFF6C761)

// modo oscuro (en el figma la hoja se ve gris oscuro)
val HojaOscura = Color(0xFF3A3A3A)
val PanelOscuro = Color(0xFF2B2B2B)
val GrisOscuroCredencial = Color(0xFF555555)

// colores para la hoja (ajustes -> color fondo)
val coloresFondo = listOf(
    Color(0xFFFFFFFF),
    Color(0xFFFFF6DC),
    Color(0xFFFDE4EC),
    Color(0xFFE2F0FD),
    Color(0xFFE6F4E4),
    Color(0xFFEDE6F6)
)
val nombresFondo = listOf("Blanco", "Crema", "Rosa", "Azul", "Verde", "Lila")

// colores que se le pueden asignar a un personaje
// los primeros 3 son los del figma (verde, morado, rojo)
val coloresPersonaje = listOf(
    Color(0xFF00FF80),
    Color(0xFF9900FF),
    Color(0xFFFF0004),
    Color(0xFF00A2FF),
    Color(0xFFFFC400),
    Color(0xFFFF7A00),
    Color(0xFFFF4FA3),
    Color(0xFF8D6E63)
)
val nombresColor = listOf("Verde", "Morado", "Rojo", "Azul", "Amarillo", "Naranja", "Rosa", "Café")

// para daltonismo uso una paleta que se distingue mejor (Okabe-Ito)
// van en el mismo orden que la de arriba para que cada personaje conserve su numero
val coloresDalton = listOf(
    Color(0xFF009E73),
    Color(0xFFCC79A7),
    Color(0xFFD55E00),
    Color(0xFF0072B2),
    Color(0xFFF0E442),
    Color(0xFFE69F00),
    Color(0xFF56B4E9),
    Color(0xFF999999)
)
val nombresDalton = listOf("Verde azulado", "Rosa", "Bermellón", "Azul", "Amarillo", "Naranja", "Celeste", "Gris")
