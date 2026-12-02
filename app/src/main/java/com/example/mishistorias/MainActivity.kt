package com.example.mishistorias


import android.content.pm.ActivityInfo
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mishistorias.ui.theme.MisHistoriasTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // en celular solo vertical (asi esta el figma), en tablet si se puede acostar
        if (resources.configuration.smallestScreenWidthDp < 600) {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        Preferencias.cargar(this)
        Recordatorios.activar(this) // recordatorio cada 5 minutos (notificacion del celular)
        // la barra de arriba transparente para que se vea la piel atras
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            MisHistoriasTheme(darkTheme = Preferencias.oscuro) {
                AppHistorias()
            }
        }
    }
}


@Composable
fun AppHistorias() {
    val nav = rememberNavController()
    val vm: HistoriasViewModel = viewModel()


    NavHost(
        navController = nav,
        startDestination = "inicio",
        enterTransition = { fadeIn(tween(300)) + slideInHorizontally(tween(300)) { it / 4 } },
        exitTransition = { fadeOut(tween(200)) },
        popEnterTransition = { fadeIn(tween(300)) + slideInHorizontally(tween(300)) { -it / 4 } },
        popExitTransition = { fadeOut(tween(200)) + slideOutHorizontally(tween(300)) { it / 4 } }
    ) {
        composable("inicio") { PantallaInicio(nav) }
        // historias entra desde abajo (como que el sello se desliza hacia arriba)
        composable("historias", enterTransition = { slideInVertically(tween(450)) { it } + fadeIn() }) {
            PantallaHistorias(nav, vm)
        }
        composable("historia/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) {
            PantallaDetalle(nav, vm, it.arguments?.getInt("id") ?: 0)
        }
        composable("personajes/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) {
            PantallaPersonajes(nav, vm, it.arguments?.getInt("id") ?: 0)
        }
        composable(
            "crear/{id}?mapa={mapa}",
            arguments = listOf(
                navArgument("id") { type = NavType.IntType },
                navArgument("mapa") { type = NavType.BoolType; defaultValue = false }
            )
        ) {
            PantallaCrear(nav, vm, it.arguments?.getInt("id") ?: 0, it.arguments?.getBoolean("mapa") ?: false)
        }
        composable("mapa/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) {
            PantallaMapa(nav, vm, it.arguments?.getInt("id") ?: -1)
        }
        composable("ajustes") { PantallaAjustes(nav) }
    }
}
