package com.example.mishistorias

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.mishistorias.datos.Personaje
import com.example.mishistorias.datos.Relacion
import com.example.mishistorias.ui.theme.Crema
import com.example.mishistorias.ui.theme.Jaini
import kotlin.math.roundToInt


// tipos de relacion que se pueden escoger (y "Otra" para escribirla)
val tiposRelacion = listOf("Amigos", "Familia", "Pareja", "Aliados", "Mentor / Alumno", "Rivales", "Enemigos")


const val TAM_FICHA = 78 // dp


// =====================================================================
// MAPA DE RELACIONES
// se sacan las fichas de los personajes, se arrastran con el dedo
// y tocando dos fichas se escoge que relacion tienen
// =====================================================================
@Composable
fun PantallaMapa(nav: NavController, vm: HistoriasViewModel, historiaInicial: Int) {
    val context = LocalContext.current
    val historias by vm.historias.collectAsState()
    var historiaId by rememberSaveable { mutableIntStateOf(historiaInicial) }


    // si no hay historia escogida (o ya no existe) agarro la primera
    LaunchedEffect(historias) {
        if (historias.isNotEmpty() && historias.none { it.id == historiaId }) {
            historiaId = historias.first().id
        }
    }
    LaunchedEffect(historiaId) {
        if (historiaId != -1) {
            Preferencias.ultimaHistoria = historiaId
            Preferencias.guardar(context)
        }
    }


    val personajes by remember(historiaId) { vm.personajes(historiaId) }.collectAsState(initial = emptyList())
    val relaciones by remember(historiaId) { vm.relaciones(historiaId) }.collectAsState(initial = emptyList())
    val enMapa = personajes.filter { it.enMapa }
    val fuera = personajes.filter { !it.enMapa }


    var bandeja by rememberSaveable { mutableStateOf(false) }
    val seleccion = remember { mutableStateListOf<Int>() }
    var fichaMenu by remember { mutableStateOf<Personaje?>(null) }
    var relacionEditar by remember { mutableStateOf<Relacion?>(null) }
    var menuHistorias by remember { mutableStateOf(false) }
    // posiciones mientras se arrastra (en dp), para que se mueva suave sin esperar a la base
    val posiciones = remember(historiaId) { mutableStateMapOf<Int, Offset>() }


    // atras: primero cierra la bandeja o quita la seleccion
    BackHandler(enabled = bandeja || seleccion.isNotEmpty()) {
        if (seleccion.isNotEmpty()) seleccion.clear() else bandeja = false
    }


    MarcoPiel(
        titulo = "Mapa",
        nav = nav,
        seccion = 0,
        barraAbajo = {
            BarraMapa(
                bandejaAbierta = bandeja,
                onFlecha = { bandeja = !bandeja },
                onMas = {
                    if (historiaId == -1) avisar(context, "Primero crea una historia")
                    else nav.navigate("crear/$historiaId?mapa=true")
                }
            )
        }
    ) {
        if (historias.isEmpty()) {
            Text(
                "No hay historias todavía.\nCrea una historia y sus personajes para hacer su mapa.",
                fontFamily = Jaini, fontSize = 20.sp, color = colorTextoHoja(), textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center).padding(20.dp)
            )
            return@MarcoPiel
        }


        BoxWithConstraints(Modifier.fillMaxSize()) {
            val anchoDp = maxWidth.value
            val altoDp = maxHeight.value
            val densidad = LocalDensity.current


            val enMedio = Offset(anchoDp / 2f - TAM_FICHA / 2f, altoDp / 2f - TAM_FICHA / 2f)
            fun posDe(p: Personaje): Offset = posiciones[p.id] ?: if (p.mapaX < 0f) enMedio else Offset(p.mapaX, p.mapaY)


            // las que se acaban de crear desde el mapa vienen con -1, las pongo en medio de la hoja
            LaunchedEffect(enMapa.map { it.id }) {
                enMapa.filter { it.mapaX < 0f }.forEach { vm.moverFicha(it.id, enMedio.x, enMedio.y) }
            }


            // ---- las rayitas de las relaciones (van atras de las fichas) ----
            val colorRaya = colorTexto()
            Canvas(Modifier.fillMaxSize()) {
                for (r in relaciones) {
                    val a = enMapa.find { it.id == r.personajeA } ?: continue
                    val b = enMapa.find { it.id == r.personajeB } ?: continue
                    val pa = posDe(a)
                    val pb = posDe(b)
                    val mitad = TAM_FICHA / 2f
                    val inicio = Offset((pa.x + mitad).dp.toPx(), (pa.y + mitad).dp.toPx())
                    val fin = Offset((pb.x + mitad).dp.toPx(), (pb.y + mitad).dp.toPx())
                    // los rivales/enemigos con raya punteada para que se distingan sin depender del color
                    val punteada = r.tipo == "Rivales" || r.tipo == "Enemigos"
                    drawLine(
                        colorRaya.copy(alpha = 0.85f), inicio, fin, strokeWidth = 3.dp.toPx(),
                        pathEffect = if (punteada) PathEffect.dashPathEffect(floatArrayOf(18f, 12f)) else null
                    )
                }
            }
            // ---- las fichas ----
            for (p in enMapa) {
                val pos = posDe(p)
                FichaPersonaje(
                    personaje = p,
                    seleccionada = p.id in seleccion,
                    modifier = Modifier
                        .offset { IntOffset(pos.x.dp.roundToPx(), pos.y.dp.roundToPx()) }
                        .pointerInput(p.id, anchoDp, altoDp) {
                            detectDragGestures(
                                onDrag = { cambio, arrastre ->
                                    cambio.consume()
                                    val actual = posiciones[p.id] ?: posDe(p)
                                    // paso de pixeles a dp y no dejo que se salga de la hoja
                                    val nx = (actual.x + arrastre.x / densidad.density).coerceIn(0f, anchoDp - TAM_FICHA)
                                    val ny = (actual.y + arrastre.y / densidad.density).coerceIn(0f, altoDp - TAM_FICHA - 20f)
                                    posiciones[p.id] = Offset(nx, ny)
                                },
                                onDragEnd = {
                                    posiciones[p.id]?.let { vm.moverFicha(p.id, it.x, it.y) }
                                }
                            )
                        }
                        .pointerInput(p.id) {
                            detectTapGestures(
                                onTap = {
                                    // tocar = seleccionar, con dos seleccionadas se pregunta la relacion
                                    if (p.id in seleccion) seleccion.remove(p.id)
                                    else if (seleccion.size < 2) seleccion.add(p.id)
                                },
                                onLongPress = { fichaMenu = p }
                            )
                        }
                )
            }


            // etiquetas de las relaciones (se pueden tocar para cambiarlas)
            // van despues de las fichas para que queden encima y no se tapen
            for (r in relaciones) {
                val a = enMapa.find { it.id == r.personajeA } ?: continue
                val b = enMapa.find { it.id == r.personajeB } ?: continue
                val pa = posDe(a)
                val pb = posDe(b)
                val mx = (pa.x + pb.x) / 2f + TAM_FICHA / 2f
                val my = (pa.y + pb.y) / 2f + TAM_FICHA / 2f
                Box(
                    Modifier
                        .offset { IntOffset((mx - 50).dp.roundToPx(), (my - 12).dp.roundToPx()) }
                        .width(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        r.tipo,
                        fontFamily = Jaini,
                        fontSize = 14.sp,
                        color = colorTexto(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(colorPanel())
                            .border(1.dp, colorRaya.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .clickable { relacionEditar = r }
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }


            // ---- textos de ayuda arriba ----
            Column(Modifier.fillMaxWidth().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                // selector de historia
                Box {
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF3F3F3F))
                            .clickable { menuHistorias = true }
                            .padding(start = 14.dp, end = 6.dp, top = 2.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            historias.find { it.id == historiaId }?.nombre ?: "Escoge una historia",
                            fontFamily = Jaini, fontSize = 17.sp, color = Crema, maxLines = 1, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 220.dp)
                        )
                        Icon(Icons.Default.ArrowDropDown, null, tint = Crema)
                    }
                    DropdownMenu(expanded = menuHistorias, onDismissRequest = { menuHistorias = false }) {
                        historias.forEach { h ->
                            DropdownMenuItem(
                                text = { Text(h.nombre, fontFamily = Jaini, fontSize = 18.sp) },
                                onClick = {
                                    historiaId = h.id
                                    seleccion.clear()
                                    menuHistorias = false
                                }
                            )
                        }
                    }
                }
                if (seleccion.size == 1) {
                    Spacer(Modifier.height(4.dp))
                    Text("Ahora toca otra ficha para relacionarlas", fontFamily = Jaini, fontSize = 16.sp, color = colorTextoHoja())
                }
            }


            // ---- tutorial con la manita si no hay fichas ----
            if (enMapa.isEmpty()) {
                ManitaTutorial(Modifier.align(Alignment.Center), hayPersonajes = personajes.isNotEmpty())
            }


            // ---- bandeja con los personajes que no estan en el mapa ----
            AnimatedVisibility(
                visible = bandeja,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.72f))
                        .padding(vertical = 8.dp)
                ) {
                    Text(
                        if (fuera.isEmpty()) "Todos los personajes ya están en el mapa (con el + creas otro)" else "Toca una ficha para ponerla en el mapa",
                        fontFamily = Jaini, fontSize = 16.sp, color = Crema,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    LazyRow(
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(fuera, key = { it.id }) { p ->
                            FichaPersonaje(
                                personaje = p,
                                seleccionada = false,
                                textoClaro = true,
                                modifier = Modifier.clickable {
                                    // la pongo en un lugar mas o menos libre segun cuantas hay
                                    val n = enMapa.size
                                    val x = (20f + (n * 97f) % (anchoDp - TAM_FICHA - 20f)).coerceAtLeast(0f)
                                    val y = (60f + ((n * 97f) / (anchoDp - TAM_FICHA)).toInt() * 110f) % (altoDp - TAM_FICHA - 40f).coerceAtLeast(1f)
                                    vm.ponerEnMapa(p.id, x, y)
                                    if (fuera.size == 1) bandeja = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }


    // ---- cuando hay dos seleccionadas se pregunta la relacion ----
    if (seleccion.size == 2) {
        val a = personajes.find { it.id == seleccion[0] }
        val b = personajes.find { it.id == seleccion[1] }
        if (a != null && b != null) {
            val actual = relaciones.find { (it.personajeA == a.id && it.personajeB == b.id) || (it.personajeA == b.id && it.personajeB == a.id) }
            DialogoRelacion(
                titulo = "¿Qué relación tienen ${a.nombre} y ${b.nombre}?",
                inicial = actual?.tipo,
                onCancelar = { seleccion.clear() },
                onBorrar = if (actual != null) ({ vm.borrarRelacion(actual); seleccion.clear() }) else null,
                onAceptar = { tipo ->
                    vm.relacionar(historiaId, a.id, b.id, tipo)
                    seleccion.clear()
                }
            )
        } else {
            seleccion.clear()
        }
    }
    relacionEditar?.let { r ->
        val a = personajes.find { it.id == r.personajeA }?.nombre ?: "?"
        val b = personajes.find { it.id == r.personajeB }?.nombre ?: "?"
        DialogoRelacion(
            titulo = "Relación entre $a y $b",
            inicial = r.tipo,
            onCancelar = { relacionEditar = null },
            onBorrar = { vm.borrarRelacion(r); relacionEditar = null },
            onAceptar = { tipo -> vm.cambiarRelacion(r, tipo); relacionEditar = null }
        )
    }
    fichaMenu?.let { p ->
        AlertDialog(
            onDismissRequest = { fichaMenu = null },
            title = { Text(p.nombre, fontFamily = Jaini, fontSize = 26.sp) },
            text = {
                Column {
                    Text("Color: ${nombreColor(p.color)}", fontFamily = Jaini, fontSize = 17.sp)
                    if (p.personalidad.isNotBlank()) Text("Personalidad: ${p.personalidad}", fontFamily = Jaini, fontSize = 17.sp)
                    if (p.biografia.isNotBlank()) Text("Biografía: ${p.biografia}", fontFamily = Jaini, fontSize = 17.sp, maxLines = 4, overflow = TextOverflow.Ellipsis)
                    val cuantas = relaciones.count { it.personajeA == p.id || it.personajeB == p.id }
                    Text("Relaciones en el mapa: $cuantas", fontFamily = Jaini, fontSize = 17.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { nav.navigate("personajes/$historiaId"); fichaMenu = null }) { Text("Ver credencial", fontFamily = Jaini, fontSize = 18.sp) }
            },
            dismissButton = {
                TextButton(onClick = {
                    vm.quitarDelMapa(p.id)
                    posiciones.remove(p.id)
                    seleccion.remove(p.id)
                    fichaMenu = null
                }) { Text("Quitar del mapa", color = Color(0xFFD32F2F), fontFamily = Jaini, fontSize = 18.sp) }
            }
        )
    }
}


// la ficha redonda plateada con la foto y el "halo" del color del personaje
@Composable
fun FichaPersonaje(personaje: Personaje, seleccionada: Boolean, modifier: Modifier = Modifier, textoClaro: Boolean = false) {
    val escala by animateFloatAsState(if (seleccionada) 1.15f else 1f, label = "escalaFicha")
    val color = colorPersonaje(personaje.color)
    Column(modifier.width(TAM_FICHA.dp + 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(TAM_FICHA.dp)
                .scale(escala)
                .drawBehind {
                    // halo de color
                    drawCircle(
                        Brush.radialGradient(
                            listOf(color.copy(alpha = 0.9f), color.copy(alpha = 0f)),
                            center = center,
                            radius = size.minDimension * 0.72f
                        ),
                        radius = size.minDimension * 0.72f
                    )
                    if (seleccionada) drawCircle(Color.Black, radius = size.minDimension * 0.52f, style = androidx.compose.ui.graphics.drawscope.Stroke(3.dp.toPx()))
                },
            contentAlignment = Alignment.Center
        ) {
            // adentro: la foto o la inicial
            Box(
                Modifier
                    .size((TAM_FICHA * 0.8f).dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center
            ) {
                if (personaje.foto != null) {
                    FotoArchivo(personaje.foto, Modifier.fillMaxSize())
                } else {
                    Text(personaje.nombre.take(1).uppercase(), fontFamily = Jaini, fontSize = 30.sp, color = Color.Black)
                }
            }
            // el aro plateado con el hueco en medio (le hice el hueco para que se vea la foto)
            Image(painterResource(R.drawable.aro_hueco), null, Modifier.fillMaxSize())
        }
        Text(
            personaje.nombre,
            fontFamily = Jaini,
            fontSize = 15.sp,
            color = if (textoClaro) Crema else colorTexto(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}


// la barra de abajo del mapa: la flechita ^ y el boton +
@Composable
fun BarraMapa(bandejaAbierta: Boolean, onFlecha: () -> Unit, onMas: () -> Unit) {
    val giro by animateFloatAsState(if (bandejaAbierta) 180f else 0f, label = "giroFlecha")
    Column(
        Modifier
            .fillMaxWidth()
            .height(96.dp)
            .fondoPiel(0.1f)
            // deslizar hacia arriba tambien abre la bandeja
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, arrastre ->
                    if (arrastre < -12 && !bandejaAbierta) onFlecha()
                    if (arrastre > 12 && bandejaAbierta) onFlecha()
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.KeyboardArrowUp, contentDescription = "Personajes",
            tint = d(Color(0xFFFFE7A8)),
            modifier = Modifier.size(width = 70.dp, height = 34.dp).rotate(giro).clickable(onClick = onFlecha)
        )
        BotonMas(54, onMas)
    }
}


// la manita del figma que enseña como arrastrar
@Composable
fun ManitaTutorial(modifier: Modifier, hayPersonajes: Boolean) {
    val anim = rememberInfiniteTransition(label = "manita")
    val mover by anim.animateFloat(0f, 1f, infiniteRepeatable(tween(1400), RepeatMode.Reverse), label = "mover")
    Column(modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(200.dp, 150.dp)) {
            Box(
                Modifier
                    .offset(x = (20 + 90 * mover).dp, y = (20 + 20 * mover).dp)
                    .size(60.dp)
            ) {
                Image(painterResource(R.drawable.aro_plata), null, Modifier.fillMaxSize())
            }
            IconoNegro(
                R.drawable.mano, null,
                Modifier
                    .offset(x = (50 + 90 * mover).dp, y = (50 + 20 * mover).dp)
                    .size(70.dp)
            )
        }
        Text(
            if (hayPersonajes) "Toca la flechita ^ de abajo para sacar a tus personajes y arrástralos con el dedo"
            else "Esta historia no tiene personajes. Toca el + de abajo para crear uno",
            fontFamily = Jaini, fontSize = 18.sp, color = colorTextoHoja(), textAlign = TextAlign.Center
        )
    }
}


// lista para escoger el tipo de relacion
@Composable
fun DialogoRelacion(
    titulo: String,
    inicial: String?,
    onCancelar: () -> Unit,
    onBorrar: (() -> Unit)?,
    onAceptar: (String) -> Unit
) {
    var elegido by remember { mutableStateOf(if (inicial == null || inicial in tiposRelacion) (inicial ?: tiposRelacion[0]) else "Otra") }
    var otra by remember { mutableStateOf(if (inicial != null && inicial !in tiposRelacion) inicial else "") }
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(titulo, fontFamily = Jaini, fontSize = 22.sp) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                (tiposRelacion + "Otra").forEach { t ->
                    Row(
                        Modifier.fillMaxWidth().selectable(selected = elegido == t, onClick = { elegido = t }),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = elegido == t, onClick = { elegido = t })
                        Text(t, fontFamily = Jaini, fontSize = 19.sp)
                    }
                }
                if (elegido == "Otra") {
                    OutlinedTextField(
                        value = otra, onValueChange = { otra = it },
                        label = { Text("¿Cuál?", fontFamily = Jaini) },
                        singleLine = true,
                        textStyle = TextStyle(fontFamily = Jaini, fontSize = 18.sp)
                    )
                }
                if (onBorrar != null) {
                    TextButton(onClick = onBorrar) { Text("Borrar relación", color = Color(0xFFD32F2F), fontFamily = Jaini, fontSize = 18.sp) }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val tipo = if (elegido == "Otra") otra.trim() else elegido
                if (tipo.isNotEmpty()) onAceptar(tipo)
            }) { Text("Guardar", fontFamily = Jaini, fontSize = 18.sp) }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar", fontFamily = Jaini, fontSize = 18.sp) } }
    )
}
