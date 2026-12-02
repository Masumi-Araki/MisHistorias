package com.example.mishistorias

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mishistorias.ui.theme.Itim
import com.example.mishistorias.ui.theme.Jaini
import kotlinx.coroutines.delay

// =====================================================================
// CONTADOR (va dentro de Ajustes, como una opcion mas)
// le das a "Contador" y se abre un cuadro con:
//   - cuanto falta para el siguiente recordatorio (la notificacion de cada 5 min)
//   - cuanto tiempo llevas usando la app
// =====================================================================
@Composable
fun SeccionContador() {
    val context = LocalContext.current
    var verContador by rememberSaveable { mutableStateOf(false) }
    var faltan by remember { mutableLongStateOf(Recordatorios.segundosParaElSiguiente(context)) }
    var enApp by remember { mutableLongStateOf(Recordatorios.segundosEnApp()) }
    var hayPermiso by remember { mutableStateOf(Recordatorios.notificacionesPermitidas(context)) }

    // el reloj: solo corre mientras el contador esta abierto
    LaunchedEffect(verContador) {
        while (verContador) {
            faltan = Recordatorios.segundosParaElSiguiente(context)
            enApp = Recordatorios.segundosEnApp()
            hayPermiso = Recordatorios.notificacionesPermitidas(context) // por si las prendio y regreso
            delay(1000)
        }
    }

    Column(Modifier.fillMaxWidth()) {
        // la fila igualita a las otras de ajustes (cuadrito + texto + icono)
        FilaAjuste("Contador", verContador, { verContador = !verContador }) {
            IconoNegro(R.drawable.ic_reloj, null, Modifier.size(44.dp))
        }
        AnimatedVisibility(verContador, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 8.dp, bottom = 12.dp)
                    .background(colorPanel(), RoundedCornerShape(10.dp))
                    .border(1.5.dp, colorTextoHoja(), RoundedCornerShape(10.dp))
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Siguiente recordatorio en", fontFamily = Jaini, fontSize = 18.sp, color = colorTextoHoja())
                Text(formatoReloj(faltan), fontFamily = Jaini, fontSize = 46.sp, color = colorTextoHoja())
                Spacer(Modifier.height(6.dp))
                Text("Tiempo en la app", fontFamily = Jaini, fontSize = 18.sp, color = colorTextoHoja())
                Text(formatoReloj(enApp), fontFamily = Jaini, fontSize = 32.sp, color = colorTextoHoja())
                Spacer(Modifier.height(8.dp))
                if (hayPermiso) {
                    Text(
                        "Los recordatorios te llegan como notificación del celular cada 5 minutos, aunque la app esté cerrada.",
                        fontFamily = Itim, fontSize = 14.sp, color = colorTexto(), textAlign = TextAlign.Center
                    )
                } else {
                    // si le dio "no permitir" le explico y le doy el boton para prenderlas
                    Text(
                        "Las notificaciones de la app están apagadas, por eso no te llegan los recordatorios.",
                        fontFamily = Itim, fontSize = 14.sp, color = colorTexto(), textAlign = TextAlign.Center
                    )
                    TextButton(onClick = {
                        val intent = if (Build.VERSION.SDK_INT >= 26) {
                            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        } else {
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + context.packageName))
                        }
                        context.startActivity(intent)
                    }) { Text("Activar notificaciones", fontFamily = Jaini, fontSize = 18.sp, color = vino()) }
                }
            }
        }
    }
}

// 75 -> "1:15", 3725 -> "1:02:05"
fun formatoReloj(segundos: Long): String {
    val h = segundos / 3600
    val m = (segundos % 3600) / 60
    val s = segundos % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
}
