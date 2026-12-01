package com.example.mishistorias.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.mishistorias.R

// las fuentes del figma (son de google fonts)
val Jacquard = FontFamily(Font(R.font.jacquard24))   // titulos
val Jaini = FontFamily(Font(R.font.jaini_purva))     // casi todo lo demas
val Itim = FontFamily(Font(R.font.itim))             // texto largo (descripcion)

// Set of Material typography styles to start with
val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = Jaini,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = Jaini,
        fontSize = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = Jaini,
        fontSize = 18.sp
    ),
    titleLarge = TextStyle(
        fontFamily = Jaini,
        fontSize = 24.sp
    )
    /* Other default text styles to override
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
    */
)
