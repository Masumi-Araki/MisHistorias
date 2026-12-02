package com.example.mishistorias


import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.mishistorias.ui.theme.Cuadrito
import com.example.mishistorias.ui.theme.Jaini
import com.example.mishistorias.ui.theme.coloresFondo
import com.example.mishistorias.ui.theme.nombresFondo


// =====================================================================
// AJUSTES
// los cambios se aplican hasta que le das a "Guardar cambios" (como en el figma)
// =====================================================================
@Composable
fun PantallaAjustes(nav: NavController) {
    val context = LocalContext.current
    var oscuro by rememberSaveable { mutableStateOf(Preferencias.oscuro) }
    var dalton by rememberSaveable { mutableStateOf(Preferencias.dalton) }
    var fondo by rememberSaveable { mutableIntStateOf(Preferencias.colorFondo) }
    var verColores by rememberSaveable { mutableStateOf(false) }
    var ayuda by remember { mutableStateOf(false) }


    MarcoPiel(titulo = "Ajustes", nav = nav, seccion = 2) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(Modifier.widthIn(max = 480.dp)) {
                FilaAjuste("Modo oscuro", oscuro, { oscuro = !oscuro }) {
                    // la luna es de colores, esa no se pinta
                    Image(painterResource(R.drawable.ic_luna), null, Modifier.size(46.dp))
                }
                FilaAjuste("Daltonismo", dalton, { dalton = !dalton }) {
                    IconoNegro(R.drawable.ic_ojo, null, Modifier.size(44.dp))
                }
                FilaAjuste("Color fondo", fondo != 0, { verColores = !verColores }) {
                    IconoNegro(R.drawable.ic_carpeta_negra, null, Modifier.size(48.dp))
                }
// los colores para la hoja
                AnimatedVisibility(verColores, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(start = 8.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        coloresFondo.forEachIndexed { i, c ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(c)
                                        .border(if (fondo == i) 3.dp else 1.dp, if (fondo == i) colorTextoHoja() else Color.Gray, CircleShape)
                                        .clickable { fondo = i },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (fondo == i) Icon(Icons.Default.Check, null, tint = Color.Black)
                                }
                                Text(nombresFondo[i], fontFamily = Jaini, fontSize = 14.sp, color = colorTextoHoja())
                            }
                        }
                    }
                }
                SeccionContador() // la opcion del contador
                FilaAjuste("Ayuda", ayuda, { ayuda = true }) {
                    IconoNegro(R.drawable.ic_ayuda, null, Modifier.size(46.dp))
                }
            }
            Spacer(Modifier.height(26.dp))
            BotonVino("Guardar cambios", grande = true, onClick = {
                Preferencias.oscuro = oscuro
                Preferencias.dalton = dalton
                Preferencias.colorFondo = fondo
                Preferencias.guardar(context)
                verColores = false
                avisar(context, "Cambios guardados")
            })
            Spacer(Modifier.height(30.dp))
            // extra: quien esta usando la app
            Text("Usuario: ${Preferencias.usuario}", fontFamily = Jaini, fontSize = 17.sp, color = colorTextoHoja())
            TextButton(onClick = {
                nav.navigate("inicio") { popUpTo(nav.graph.id) { inclusive = true } }
            }) { Text("Cambiar de usuario", fontFamily = Jaini, fontSize = 17.sp, color = colorTextoHoja()) }
        }
    }


    if (ayuda) {
        AlertDialog(
            onDismissRequest = { ayuda = false },
            title = { Text("¿Cómo se usa?", fontFamily = Jaini, fontSize = 26.sp) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    TextoAyuda("• El sello de abajo te lleva a tus historias. Cada historia es una carpeta, tócala para abrirla o déjala apretada para cambiarle el nombre o borrarla.")
                    TextoAyuda("• Dentro de la historia abre cada barra para ver la fecha, la foto, la descripción, los personajes y la galería del mundo.")
                    TextoAyuda("• En Personajes cada credencial tiene el color que le asignaste. Toca \"Más información\" para editarla.")
                    TextoAyuda("• El botón de la izquierda abre el Mapa: sube la flechita ^, toca una ficha para ponerla y arrástrala con el dedo. Toca dos fichas para escoger su relación.")
                    TextoAyuda("• Aquí en Ajustes puedes poner modo oscuro, modo daltonismo (colores que se distinguen mejor y cada color con su nombre) y el color de la hoja.")
                }
            },
            confirmButton = { TextButton(onClick = { ayuda = false }) { Text("Entendido", fontFamily = Jaini, fontSize = 18.sp) } }
        )
    }
}


@Composable
fun TextoAyuda(texto: String) {
    Text(texto, fontFamily = Jaini, fontSize = 17.sp, modifier = Modifier.padding(bottom = 8.dp))
}


// una fila: cuadrito + texto + icono
@Composable
fun FilaAjuste(texto: String, marcado: Boolean, onClick: () -> Unit, icono: @Composable () -> Unit) {
    val escala by animateFloatAsState(if (marcado) 1f else 0f, label = "palomita")
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(42.dp)
                .background(Cuadrito, RoundedCornerShape(3.dp))
                .border(1.5.dp, Color(0xFF333333), RoundedCornerShape(3.dp)),
            contentAlignment = Alignment.Center
        ) {
            // la palomita aparece creciendo
            Icon(Icons.Default.Check, contentDescription = null, tint = vino(), modifier = Modifier.size(34.dp).scale(escala))
        }
        Spacer(Modifier.width(14.dp))
        Text(texto, fontFamily = Jaini, fontSize = 26.sp, color = colorTextoHoja(), modifier = Modifier.weight(1f))
        icono()
    }
}
