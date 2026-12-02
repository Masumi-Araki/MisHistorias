package com.example.mishistorias


import android.app.DatePickerDialog
import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import com.example.mishistorias.ui.theme.Crema
import com.example.mishistorias.ui.theme.HojaOscura
import com.example.mishistorias.ui.theme.Jacquard
import com.example.mishistorias.ui.theme.Jaini
import com.example.mishistorias.ui.theme.PanelClaro
import com.example.mishistorias.ui.theme.PanelOscuro
import com.example.mishistorias.ui.theme.Vino
import com.example.mishistorias.ui.theme.coloresDalton
import com.example.mishistorias.ui.theme.coloresFondo
import com.example.mishistorias.ui.theme.coloresPersonaje
import com.example.mishistorias.ui.theme.nombresColor
import com.example.mishistorias.ui.theme.nombresDalton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale


// =====================================================================
// aqui van cosas que uso en varias pantallas
// =====================================================================


// si la pantalla es ancha (tablet o celular acostado) uso el diseño de tablet
@Composable
fun esTablet(): Boolean = LocalConfiguration.current.screenWidthDp >= 600


// ----------------- colores segun los ajustes -----------------


// matriz para el modo daltonismo, junta el rojo con el verde (asi se ve el figma de daltonismo, todo verde olivo)
val matrizDalton = floatArrayOf(
    0.5f, 0.5f, 0.1f, 0f, 0f,
    0.5f, 0.5f, 0.1f, 0f, 0f,
    0.25f, 0.25f, 0.6f, 0f, 0f,
    0f, 0f, 0f, 1f, 0f
)


fun daltonizar(c: Color): Color {
    val r = (0.5f * c.red + 0.5f * c.green + 0.1f * c.blue).coerceIn(0f, 1f)
    val b = (0.25f * c.red + 0.25f * c.green + 0.6f * c.blue).coerceIn(0f, 1f)
    return Color(r, r, b, c.alpha)
}


// pasa un color por el filtro si esta prendido el daltonismo
fun d(c: Color): Color = if (Preferencias.dalton) daltonizar(c) else c


fun vino(): Color = d(Vino)


// filtro para las imagenes (piel, sello, carpeta...)
fun filtroImagen(): ColorFilter? = if (Preferencias.dalton) ColorFilter.colorMatrix(ColorMatrix(matrizDalton)) else null


// los iconos negros en modo oscuro se pintan crema para que se vean
fun filtroIcono(): ColorFilter? = if (Preferencias.oscuro) ColorFilter.tint(Crema) else null


fun colorHoja(): Color {
    val base = coloresFondo[Preferencias.colorFondo.coerceIn(0, coloresFondo.size - 1)]
    return if (Preferencias.oscuro) lerp(base, HojaOscura, 0.85f) else base
}


fun colorPuntos(): Color = if (Preferencias.oscuro) Color(0x55FFFFFF) else Color(0x77000000)


fun colorTextoHoja(): Color = if (Preferencias.oscuro) Crema else vino()


fun colorTexto(): Color = if (Preferencias.oscuro) Crema else Color.Black


fun colorPanel(): Color = if (Preferencias.oscuro) PanelOscuro else PanelClaro


fun colorPersonaje(i: Int): Color {
    val lista = if (Preferencias.dalton) coloresDalton else coloresPersonaje
    return lista[i.coerceIn(0, lista.size - 1)]
}
fun nombreColor(i: Int): String {
    val lista = if (Preferencias.dalton) nombresDalton else nombresColor
    return lista[i.coerceIn(0, lista.size - 1)]
}


// ----------------- fondos -----------------


// la piel se repite como azulejo (en espejo para que no se noten las uniones)
@Composable
fun Modifier.fondoPiel(oscurecer: Float = 0f): Modifier {
    val img = ImageBitmap.imageResource(R.drawable.piel)
    val filtro = filtroImagen()
    return this.drawBehind {
        drawRect(ShaderBrush(ImageShader(img, TileMode.Mirror, TileMode.Mirror)), colorFilter = filtro)
        if (oscurecer > 0f) drawRect(Color.Black.copy(alpha = oscurecer))
    }
}


// la hoja con puntitos del figma, los puntitos los dibujo a mano
fun Modifier.hojaPunteada(fondo: Color, puntos: Color, separacion: Dp = 18.dp): Modifier = this.drawBehind {
    drawRect(fondo)
    val paso = separacion.toPx()
    val radio = 1.3.dp.toPx()
    var y = paso / 2
    while (y < size.height) {
        var x = paso / 2
        while (x < size.width) {
            drawCircle(puntos, radio, androidx.compose.ui.geometry.Offset(x, y))
            x += paso
        }
        y += paso
    }
}


// ----------------- marco de todas las pantallas -----------------
// piel de fondo, titulo arriba con la flechita, la hoja en medio y la barra de abajo
// seccion: 0 = mapa, 1 = historias, 2 = ajustes, -1 = ninguna
@Composable
fun MarcoPiel(
    titulo: String,
    nav: NavController,
    seccion: Int,
    onAtras: () -> Unit = { nav.popBackStack() },
    barraAbajo: (@Composable () -> Unit)? = null,
    contenido: @Composable BoxScope.() -> Unit
) {
    val tablet = esTablet()
    Column(
        Modifier
            .fillMaxSize()
            .fondoPiel()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // ---- encabezado ----
        Row(
            Modifier
                .fillMaxWidth()
                .height(if (tablet) 70.dp else 88.dp)
                .fondoPiel(0.18f)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onAtras) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Atrás", tint = d(Crema), modifier = Modifier.size(40.dp))
            }
            Text(
                titulo,
                fontFamily = Jacquard,
                fontSize = if (tablet) 46.sp else 50.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Image(
                painterResource(R.drawable.tachuela), contentDescription = null,
                modifier = Modifier.size(34.dp).shadow(4.dp, RoundedCornerShape(50)),
                colorFilter = filtroImagen()
            )
            Spacer(Modifier.width(10.dp))
        }
        // ---- la hoja ----
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = if (tablet) 40.dp else 26.dp)
                .shadow(8.dp)
                .hojaPunteada(colorHoja(), colorPuntos()),
            content = contenido
        )
        // ---- barra de abajo ----
        if (barraAbajo != null) {
            barraAbajo()
        } else {         BarraAbajo(nav, seccion)
        }
    }
}


@Composable
fun BarraAbajo(nav: NavController, seccion: Int) {
    val tablet = esTablet()
    Box(
        Modifier
            .fillMaxWidth()
            .height(if (tablet) 76.dp else 92.dp)
            .fondoPiel(0.1f)
    ) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = if (tablet) 120.dp else 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // mapa (el de la izquierda)
            BotonBarra(seleccionado = seccion == 0, modifier = Modifier.weight(1f), onClick = { irAlMapa(nav) }) {
                Image(painterResource(R.drawable.ic_mapa), "Mapa", Modifier.size(46.dp), colorFilter = filtroImagen())
            }
            // el sello es el boton de historias
            BotonBarra(seleccionado = seccion == 1, modifier = Modifier.weight(1f), onClick = { irA(nav, "historias") }) {
                Image(
                    painterResource(R.drawable.sello), "Historias",
                    Modifier.size(if (tablet) 84.dp else 100.dp).offset(y = (-18).dp),
                    colorFilter = filtroImagen()
                )
            }
            // ajustes
            BotonBarra(seleccionado = seccion == 2, modifier = Modifier.weight(1f), onClick = { irA(nav, "ajustes") }) {
                Image(painterResource(R.drawable.ic_engrane), "Ajustes", Modifier.size(48.dp), colorFilter = filtroImagen())
            }
        }
    }
}


@Composable
fun BotonBarra(seleccionado: Boolean, modifier: Modifier, onClick: () -> Unit, icono: @Composable () -> Unit) {
    val origen = remember { MutableInteractionSource() }
    val apretado by origen.collectIsPressedAsState()
    val escala by animateFloatAsState(if (apretado) 0.85f else 1f, label = "escalaBarra")
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(84.dp, 92.dp)
                .then(if (seleccionado) Modifier.background(Color.Black.copy(alpha = 0.3f)) else Modifier)
                .clickable(interactionSource = origen, indication = null, onClick = onClick)
                .scale(escala),
            contentAlignment = Alignment.Center
        ) { icono() }
    }
}


// navegar sin que se apilen mil pantallas iguales
fun irA(nav: NavController, ruta: String) {
    nav.navigate(ruta) {
        popUpTo("historias")
        launchSingleTop = true
    }
}


fun irAlMapa(nav: NavController) {
    irA(nav, "mapa/${Preferencias.ultimaHistoria}")
}


// ----------------- botones y campos -----------------


@Composable
fun BotonVino(texto: String, onClick: () -> Unit, modifier: Modifier = Modifier, grande: Boolean = false) {
    val origen = remember { MutableInteractionSource() }
    val apretado by origen.collectIsPressedAsState()
    val escala by animateFloatAsState(if (apretado) 0.92f else 1f, label = "escalaBoton")
    Box(
        modifier
            .scale(escala)
            .shadow(4.dp, RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
            .background(vino())
            .clickable(interactionSource = origen, indication = null, onClick = onClick)
            .padding(horizontal = 22.dp, vertical = if (grande) 6.dp else 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            texto,
            color = Crema,
            fontFamily = if (grande) Jacquard else Jaini,
            fontSize = if (grande) 34.sp else 20.sp,
            lineHeight = if (grande) 34.sp else 22.sp
        )
    }
}


// los campos grises del figma (en el figma son negros con transparencia)
@Composable
fun CampoGris(
    valor: String,
    onCambio: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    unaLinea: Boolean = true,
    estilo: TextStyle = TextStyle(fontFamily = Jaini, fontSize = 18.sp)
) {
    TextField(
        value = valor,
        onValueChange = onCambio,
        modifier = modifier,
        singleLine = unaLinea,
        minLines = if (unaLinea) 1 else 3,
        textStyle = estilo,
        placeholder = { Text(placeholder, style = estilo, color = Color.White.copy(alpha = 0.6f)) },
        shape = RoundedCornerShape(10.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color(0xFF5E5E5E),
            unfocusedContainerColor = Color(0xFF6B6B6B),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            cursorColor = Crema,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        )
    )
}


// imagen negra del figma que se pinta crema en modo oscuro
@Composable
fun IconoNegro(res: Int, descripcion: String?, modifier: Modifier = Modifier) {
    Image(painterResource(res), descripcion, modifier, colorFilter = filtroIcono())
}


// ----------------- fotos -----------------


// carga la foto del archivo en segundo plano (si no, se traba la lista)
@Composable
fun FotoArchivo(ruta: String?, modifier: Modifier = Modifier, contentScale: ContentScale = ContentScale.Crop) {
    val imagen by produceState<ImageBitmap?>(null, ruta) {
        value = if (ruta == null) null else withContext(Dispatchers.IO) { cargarMiniatura(ruta) }
    }
    imagen?.let {
        Image(it, contentDescription = null, modifier = modifier, contentScale = contentScale)
    }
}


// cache bien sencillito para no leer la misma foto mil veces
private val cacheFotos = HashMap<String, ImageBitmap>()


fun cargarMiniatura(ruta: String): ImageBitmap? {
    cacheFotos[ruta]?.let { return it }
    return try {
        val bmp = BitmapFactory.decodeFile(ruta, BitmapFactory.Options().apply { inSampleSize = 2 }) ?: return null
        val img = bmp.asImageBitmap()
        if (cacheFotos.size > 40) cacheFotos.clear()
        cacheFotos[ruta] = img
        img
    } catch (e: Exception) {
        null
    }
}


// pregunta si de la galeria o de la camara y regresa la ruta de la foto ya guardada
// uso: val pedirFoto = selectorDeFoto(vm) { ruta -> ... }   y luego pedirFoto()
@Composable
fun selectorDeFoto(vm: HistoriasViewModel, alElegir: (String) -> Unit): () -> Unit {
    var preguntar by remember { mutableStateOf(false) }
    val context = LocalContext.current
    // aqui se guarda la ruta del archivo donde la camara va a dejar la foto
    var archivoCamara by rememberSaveable { mutableStateOf<String?>(null) }
    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) vm.guardarFotoDeUri(uri, alElegir)
    }
    // antes usaba TakePicturePreview pero la foto salia bien chiquita y borrosa
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val ruta = archivoCamara
        if (ok && ruta != null) {
            val original = File(ruta)
            // la hago mas chica para que no pese tanto y borro la original
            vm.guardarFotoDeUri(Uri.fromFile(original)) { nueva ->
                original.delete()
                alElegir(nueva)
            }
        }
    }
    if (preguntar) {
        AlertDialog(
            onDismissRequest = { preguntar = false },
            title = { Text("Agregar foto", fontFamily = Jaini, fontSize = 24.sp) },
            text = { Text("¿De dónde quieres sacar la foto?", fontFamily = Jaini, fontSize = 18.sp) },
            confirmButton = {
                TextButton(onClick = {
                    preguntar = false
                    galeria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Text("Galería", fontFamily = Jaini, fontSize = 18.sp) }
            },
            dismissButton = {
                TextButton(onClick = {
                    preguntar = false
                    try {
                        val carpeta = File(context.filesDir, "fotos")
                        carpeta.mkdirs()
                        val archivo = File(carpeta, "camara_${System.currentTimeMillis()}.jpg")
                        archivoCamara = archivo.absolutePath
                        val uri = FileProvider.getUriForFile(context, context.packageName + ".fotos", archivo)
                        camara.launch(uri)
                    } catch (e: Exception) {
                        Toast.makeText(context, "No se pudo abrir la cámara", Toast.LENGTH_SHORT).show()
                    }
                }) { Text("Cámara", fontFamily = Jaini, fontSize = 18.sp) }
            }
        )
    }
    return { preguntar = true }
}


// ----------------- fechas -----------------


fun formatoFecha(ms: Long): String = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(ms))


// el datepicker de siempre (el de material3 se me hizo muy complicado)
fun abrirCalendario(context: Context, fecha: Long, alElegir: (Long) -> Unit) {
    val cal = Calendar.getInstance()
    cal.timeInMillis = fecha
    DatePickerDialog(context, { _, a, m, d ->
        val nueva = Calendar.getInstance()
        nueva.set(a, m, d)
        alElegir(nueva.timeInMillis)
    }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
}


fun avisar(context: Context, texto: String) {
    Toast.makeText(context, texto, Toast.LENGTH_SHORT).show()
}

