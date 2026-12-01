package com.example.mishistorias.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Crema,
    onPrimary = Vino,
    secondary = PurpleGrey80,
    tertiary = Pink80,
    surface = Color(0xFF2E2E2E),
    onSurface = Crema
)

private val LightColorScheme = lightColorScheme(
    primary = Vino,
    onPrimary = Crema,
    secondary = PurpleGrey40,
    tertiary = Pink40,
    surface = PanelClaro,
    onSurface = Color(0xFF1C1B1F)

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    */
)

// quite lo de dynamicColor porque me cambiaba los colores del figma
@Composable
fun MisHistoriasTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
