package com.example.mishistorias


import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import com.example.mishistorias.datos.FotoMundo
import com.example.mishistorias.datos.Historia
import com.example.mishistorias.ui.theme.AmarilloCarpeta
import com.example.mishistorias.ui.theme.Crema
import com.example.mishistorias.ui.theme.Itim
import com.example.mishistorias.ui.theme.Jacquard
import com.example.mishistorias.ui.theme.Jaini
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


// =====================================================================
// PANTALLA DE INICIO (bienvenid@ + poner tu nombre)
// =====================================================================
@Composable
fun PantallaInicio(nav: NavController) {
    val context = LocalContext.current
    val tablet = esTablet()
    var pidiendoNombre by rememberSaveable { mutableStateOf(false) }
    var nombre by rememberSaveable { mutableStateOf(Preferencias.usuario) }
    var error by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val foco = LocalFocusManager.current


    // animaciones del sello
    val escalaSello = remember { Animatable(0f) }
    val giroSello = remember { Animatable(-25f) }
    val temblor = remember { Animatable(0f) }
    val subir = remember { Animatable(0f) } // para que todo se deslice hacia arriba al entrar


    LaunchedEffect(Unit) {
        launch { escalaSello.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy)) }
        giroSello.animateTo(0f, tween(700))
        delay(900)
        pidiendoNombre = true // si no toca nada igual sale lo del nombre
    }
    // cuando se abre lo del nombre el sello se "estira" un poquito
    val estirar by animateFloatAsState(if (pidiendoNombre) 1.08f else 1f, tween(400), label = "estirar")


    fun entrar() {
        if (nombre.isBlank()) {
            error = true
            scope.launch {
                // que tiemble el campo
                for (x in listOf(18f, -18f, 12f, -12f, 6f, 0f)) temblor.animateTo(x, tween(45))
            }
            return
        }
        foco.clearFocus()
        Preferencias.usuario = nombre.trim()
        Preferencias.guardar(context)
        scope.launch {
            subir.animateTo(-1f, tween(450))
            nav.navigate("historias") {
                popUpTo("inicio") { inclusive = true }
            }
            avisar(context, "Bienvenid@, ${Preferencias.usuario}")
        }
    }


    Box(
        Modifier
            .fillMaxSize()
            .fondoPiel()
            .pointerInput(Unit) { detectTapGestures { pidiendoNombre = true } }
            .graphicsLayer { translationY = subir.value * size.height }
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        if (tablet) {
            // en tablet: el sello a la izquierda y la tarjeta a la derecha
            Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    SelloGrande(escalaSello.value * estirar, giroSello.value, 200)
                    FranjaBienvenida(if (pidiendoNombre) 48 else 60)
                }
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    TarjetaNombre(pidiendoNombre, nombre, { nombre = it; error = false }, error, temblor.value) { entrar() }
                }
            }
        } else {
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(if (pidiendoNombre) 40.dp else 90.dp))
                // franja oscura de atras del sello
                Box(Modifier.fillMaxWidth().height(200.dp).fondoPiel(0.22f), contentAlignment = Alignment.Center) {
                    SelloGrande(escalaSello.value * estirar, giroSello.value, 210)
                }
                Spacer(Modifier.height(if (pidiendoNombre) 24.dp else 60.dp))
                FranjaBienvenida(if (pidiendoNombre) 50 else 64)
                TarjetaNombre(pidiendoNombre, nombre, { nombre = it; error = false }, error, temblor.value) { entrar() }
            }
        }
    }
}


@Composable
fun SelloGrande(escala: Float, giro: Float, tam: Int) {
    Image(
        painterResource(R.drawable.sello), contentDescription = "Logo",
        modifier = Modifier.size(tam.dp).scale(escala).rotate(giro),
        colorFilter = filtroImagen()
    )
}


@Composable
fun FranjaBienvenida(tamLetra: Int) {
    Row(
        Modifier.fillMaxWidth().fondoPiel(0.22f).padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Bienvenid@", fontFamily = Jacquard, fontSize = tamLetra.sp, color = Color.White)
        Spacer(Modifier.width(10.dp))
        Image(painterResource(R.drawable.tachuela), null, Modifier.size(28.dp), colorFilter = filtroImagen())
    }
}


// el papelito donde se escribe el nombre (se despliega hacia abajo)
@Composable
fun TarjetaNombre(
    visible: Boolean,
    nombre: String,
    onNombre: (String) -> Unit,
    error: Boolean,
    temblor: Float,
    onEntrar: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(tween(500), expandFrom = Alignment.Top) + fadeIn(tween(500)),
        exit = shrinkVertically() + fadeOut()
    ) {
        Column(
            Modifier
                .padding(top = 18.dp)
                .widthIn(max = 340.dp)
                .fillMaxWidth(0.82f)
                .shadow(8.dp)
                .hojaPunteada(colorHoja(), colorPuntos())
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("¿Cómo te llamas?", fontFamily = Jaini, fontSize = 20.sp, color = colorTextoHoja())
            Spacer(Modifier.height(8.dp))
            CampoGris(
                valor = nombre,
                onCambio = onNombre,
                placeholder = "++++++",
                estilo = TextStyle(fontFamily = Jacquard, fontSize = 28.sp),
                modifier = Modifier.fillMaxWidth().offset(x = temblor.dp)
            )
            AnimatedVisibility(error) {
                Text("Escribe tu nombre para entrar", color = Color(0xFFD32F2F), fontFamily = Jaini, fontSize = 16.sp)
            }
            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                // la pluma del figma
                Image(
                    painterResource(R.drawable.pluma), null,
                    Modifier.size(70.dp).border(1.dp, Color.Gray),
                    colorFilter = filtroIcono()
                )
                Spacer(Modifier.width(8.dp))
                BotonVino("Iniciar", onClick = onEntrar, grande = true)
            }
        }
    }
}


// =====================================================================
// PANTALLA DE HISTORIAS (las carpetas)
// =====================================================================
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PantallaHistorias(nav: NavController, vm: HistoriasViewModel) {
    val historias by vm.historias.collectAsState()
    val tablet = esTablet()
    var mostrarNueva by remember { mutableStateOf(false) }
    var historiaMenu by remember { mutableStateOf<Historia?>(null) }
    var renombrando by remember { mutableStateOf<Historia?>(null) }
    var borrando by remember { mutableStateOf<Historia?>(null) }


    MarcoPiel(
        titulo = "Historias",
        nav = nav,
        seccion = 1,
        onAtras = {
            // la flechita aqui regresa a la pantalla de bienvenida (para cambiar de usuario)
            nav.navigate("inicio") { popUpTo("historias") { inclusive = true } }
        }
    ) {
        if (historias.isEmpty()) {
            // asi sale en el figma cuando no hay nada, nomas el boton de agregar
            Column(
                Modifier.fillMaxSize().padding(top = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IconoNegro(R.drawable.ic_nuevo_archivo, "Nueva historia", Modifier.size(70.dp).clickable { mostrarNueva = true })
                Spacer(Modifier.height(12.dp))
                Text("Todavía no tienes historias,\ntoca el botón para crear una", textAlign = TextAlign.Center, fontFamily = Jaini, fontSize = 20.sp, color = colorTextoHoja())
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(if (tablet) 200.dp else 150.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(historias, key = { it.id }) { h ->
                    CarpetaHistoria(
                        historia = h,
                        modifier = Modifier.animateItem(),
                        onAbrir = {
                            Preferencias.ultimaHistoria = h.id
                            nav.navigate("historia/${h.id}")
                        },
                        onMantener = { historiaMenu = h }
                    )
                }
                item {
                    // boton de agregar al final
                    Box(Modifier.aspectRatio(1.1f), contentAlignment = Alignment.Center) {
                        IconoNegro(R.drawable.ic_nuevo_archivo, "Nueva historia", Modifier.size(60.dp).clickable { mostrarNueva = true })
                    }
                }
            }
        }
    }


    if (mostrarNueva) {
        DialogoTexto(
            titulo = "Nueva historia",
            etiqueta = "Nombre de la historia",
            inicial = "",
            onCancelar = { mostrarNueva = false },
            onAceptar = {
                vm.agregarHistoria(it)
                mostrarNueva = false
            }
        )
    }
    historiaMenu?.let { h ->
        AlertDialog(
            onDismissRequest = { historiaMenu = null },
            title = { Text(h.nombre, fontFamily = Jaini, fontSize = 24.sp) },
            text = { Text("¿Qué quieres hacer con esta historia?", fontFamily = Jaini, fontSize = 18.sp) },
            confirmButton = {
                TextButton(onClick = { renombrando = h; historiaMenu = null }) { Text("Cambiar nombre", fontFamily = Jaini, fontSize = 18.sp) }
            },
            dismissButton = {
                TextButton(onClick = { borrando = h; historiaMenu = null }) { Text("Borrar", color = Color(0xFFD32F2F), fontFamily = Jaini, fontSize = 18.sp) }
            }
        )
    }
    renombrando?.let { h ->
        DialogoTexto("Cambiar nombre", "Nombre de la historia", h.nombre, { renombrando = null }) {
            vm.guardarHistoria(h.copy(nombre = it))
            renombrando = null
        }
    }
    borrando?.let { h ->
        AlertDialog(
            onDismissRequest = { borrando = null },
            title = { Text("¿Borrar \"${h.nombre}\"?", fontFamily = Jaini, fontSize = 22.sp) },
            text = { Text("Se borran también sus personajes, fotos y el mapa. No se puede deshacer.", fontFamily = Jaini, fontSize = 18.sp) },
            confirmButton = {
                TextButton(onClick = { vm.borrarHistoria(h); borrando = null }) { Text("Sí, borrar", color = Color(0xFFD32F2F), fontFamily = Jaini, fontSize = 18.sp) }
            },
            dismissButton = { TextButton(onClick = { borrando = null }) { Text("Cancelar", fontFamily = Jaini, fontSize = 18.sp) } }
        )
    }
}


// la carpeta amarilla, al abrirla se gira (como dice en las aclaraciones del figma)
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CarpetaHistoria(historia: Historia, modifier: Modifier, onAbrir: () -> Unit, onMantener: () -> Unit) {
    val giro = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { giro.snapTo(0f) } // cuando regresas que ya este derecha
    Box(
        modifier
            .aspectRatio(1.1f)
            .graphicsLayer {
                rotationY = giro.value
                cameraDistance = 14f * density
            }
            .combinedClickable(
                onClick = {
                    scope.launch {
                        giro.animateTo(90f, tween(280))
                        onAbrir()
                        giro.snapTo(0f)
                    }
                },
                onLongClick = onMantener
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painterResource(R.drawable.carpeta), contentDescription = null,
            modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit,
            colorFilter = filtroImagen()
        )
        Text(
            historia.nombre,
            fontFamily = Jaini,
            fontSize = 24.sp,
            lineHeight = 24.sp,
            color = vino(),
            textAlign = TextAlign.Center,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 22.dp)
        )
    }
}


// dialogo para escribir un nombre (lo uso varias veces)
@Composable
fun DialogoTexto(titulo: String, etiqueta: String, inicial: String, onCancelar: () -> Unit, onAceptar: (String) -> Unit) {
    var texto by remember { mutableStateOf(inicial) }
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(titulo, fontFamily = Jaini, fontSize = 24.sp) },
        text = {
            OutlinedTextField(
                value = texto,
                onValueChange = { texto = it },
                label = { Text(etiqueta, fontFamily = Jaini) },
                singleLine = true,
                textStyle = TextStyle(fontFamily = Jaini, fontSize = 20.sp)
            )
        },
        confirmButton = {
            TextButton(onClick = { if (texto.isNotBlank()) onAceptar(texto.trim()) }, enabled = texto.isNotBlank()) {
                Text("Guardar", fontFamily = Jaini, fontSize = 18.sp)
            }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar", fontFamily = Jaini, fontSize = 18.sp) } }
    )
}


// =====================================================================
// DETALLE DE UNA HISTORIA (las secciones que se despliegan)
// =====================================================================
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PantallaDetalle(nav: NavController, vm: HistoriasViewModel, id: Int) {
    val historia by vm.historia(id).collectAsState(initial = null)
    val personajes by vm.personajes(id).collectAsState(initial = emptyList())
    val fotos by vm.fotos(id).collectAsState(initial = emptyList())
    val context = LocalContext.current
    var abierta by rememberSaveable { mutableIntStateOf(-1) } // que seccion esta abierta (solo una a la vez)
    var renombrar by remember { mutableStateOf(false) }
    var editandoDesc by rememberSaveable { mutableStateOf(false) }
    var textoDesc by rememberSaveable { mutableStateOf("") }
    var fotoGrande by remember { mutableStateOf<String?>(null) }
    var fotoBorrar by remember { mutableStateOf<FotoMundo?>(null) }
    var quitarPortada by remember { mutableStateOf(false) }


    // animacion de que la hoja se "despliega" al entrar
    val despliegue = remember { Animatable(-90f) }
    LaunchedEffect(Unit) {
        Preferencias.ultimaHistoria = id
        Preferencias.guardar(context)
        despliegue.animateTo(0f, tween(550))
    }


    val h = historia
    val pedirPortada = selectorDeFoto(vm) { ruta -> h?.let { vm.guardarHistoria(it.copy(foto = ruta)) } }
    val pedirFotoMundo = selectorDeFoto(vm) { ruta -> vm.agregarFotoMundo(id, ruta) }


    MarcoPiel(titulo = "Historias", nav = nav, seccion = 1) {
        if (h == null) return@MarcoPiel // todavia esta cargando (o la borraron)
        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // pestañita amarilla con el nombre (se puede tocar para cambiarlo)
            Box(
                Modifier
                    .padding(horizontal = 30.dp)
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 14.dp, bottomEnd = 14.dp))
                    .background(d(AmarilloCarpeta))
                    .clickable { renombrar = true }
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(h.nombre, fontFamily = Jaini, fontSize = 30.sp, lineHeight = 30.sp, color = vino(), textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(10.dp))
            // el papelito de adentro con scroll
            Column(
                Modifier
                    .weight(1f)
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .graphicsLayer {
                        rotationX = despliegue.value
                        transformOrigin = TransformOrigin(0.5f, 0f)
                        cameraDistance = 16f * density
                    }
                    .background(colorPanel())
                    .verticalScroll(rememberScrollState())
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // ---- 0. fecha ----
                SeccionDesplegable("Fecha elaboración", abierta == 0, { abierta = if (abierta == 0) -1 else 0 }) {
                    Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(formatoFecha(h.fecha), fontFamily = Jaini, fontSize = 22.sp, color = colorTexto(), modifier = Modifier.weight(1f))
                        BotonVino("Cambiar", onClick = {
                            abrirCalendario(context, h.fecha) { nueva -> vm.guardarHistoria(h.copy(fecha = nueva)) }
                        })
                    }
                }
                // ---- 1. foto ----
                SeccionDesplegable("Foto Historia", abierta == 1, { abierta = if (abierta == 1) -1 else 1 }) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .border(7.dp, Color(0xFF3F3F3F))
                            .padding(7.dp)
                            .background(Color.White)
                            .combinedClickable(onClick = pedirPortada, onLongClick = { if (h.foto != null) quitarPortada = true }),
                        contentAlignment = Alignment.Center
                    ) {
                        if (h.foto == null) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Image(painterResource(R.drawable.ic_subir_archivo), "Subir foto", Modifier.size(80.dp))
                                Text("Toca para subir una foto", fontFamily = Jaini, fontSize = 15.sp, color = Color.DarkGray)
                            }
                        } else {
                            FotoArchivo(h.foto, Modifier.fillMaxSize())
                        }
                    }
                }
                // ---- 2. descripcion ----
                SeccionDesplegable("Descripcion Historia", abierta == 2, { abierta = if (abierta == 2) -1 else 2 }) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .border(7.dp, Color(0xFF3F3F3F))
                            .padding(7.dp)
                            .background(if (Preferencias.oscuro) Color(0xFF1F1F1F) else Color.White)
                            .padding(10.dp)
                    ) {
                        if (editandoDesc) {
                            OutlinedTextField(
                                value = textoDesc,
                                onValueChange = { textoDesc = it },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 6,
                                textStyle = TextStyle(fontFamily = Itim, fontSize = 15.sp, color = colorTexto())
                            )
                            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.End) {
                                TextButton(onClick = { editandoDesc = false }) { Text("Cancelar", fontFamily = Jaini, fontSize = 18.sp, color = colorTextoHoja()) }
                                BotonVino("Guardar", onClick = {
                                    vm.guardarHistoria(h.copy(descripcion = textoDesc))
                                    editandoDesc = false
                                    avisar(context, "Descripción guardada")
                                })
                            }
                        } else {
                            Text(
                                if (h.descripcion.isBlank()) "Toca aquí para escribir de qué trata tu historia..." else h.descripcion,
                                fontFamily = Itim,
                                fontSize = 15.sp,
                                color = if (Preferencias.oscuro) Crema else vino(),
                                modifier = Modifier.fillMaxWidth().clickable {
                                    textoDesc = h.descripcion
                                    editandoDesc = true
                                }
                            )
                        }
                    }
                }
                // ---- 3. personajes (te manda a otra pantalla) ----
                SeccionDesplegable("Personajes", abierta == 3, { abierta = if (abierta == 3) -1 else 3 }) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .border(7.dp, Color(0xFF3F3F3F))
                            .padding(7.dp)
                            .background(if (Preferencias.oscuro) Color(0xFF1F1F1F) else Color.White)
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "*Este apartado te llevará a una parte diferente para desplegar mejor a los personajes*",
                            fontFamily = Jaini, fontSize = 18.sp, textAlign = TextAlign.Center, color = colorTexto()
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            if (personajes.size == 1) "1 personaje" else "${personajes.size} personajes",
                            fontFamily = Jaini, fontSize = 16.sp, color = colorTextoHoja()
                        )
                        Spacer(Modifier.height(8.dp))
                        BotonVino("Ver personajes", onClick = { nav.navigate("personajes/$id") })
                    }
                }
                // ---- 4. galeria mundo ----
                SeccionDesplegable("Galería Mundo", abierta == 4, { abierta = if (abierta == 4) -1 else 4 }) {
                    Column(Modifier.fillMaxWidth().padding(4.dp)) {
                        if (fotos.isEmpty()) {
                            Text("Aquí van fotos o dibujos de tu mundo (lugares, mapas, cosas)", fontFamily = Jaini, fontSize = 16.sp, color = colorTexto())
                            Spacer(Modifier.height(6.dp))
                        }
                        // no uso LazyVerticalGrid porque ya estoy dentro de un scroll y truena
                        val columnas = if (esTablet()) 5 else 3
                        val cuadritos: List<FotoMundo?> = fotos + listOf(null) // el null es el boton de agregar
                        cuadritos.chunked(columnas).forEach { fila ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                fila.forEach { foto ->
                                    Box(
                                        Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFFE0E0E0))
                                            .combinedClickable(
                                                onClick = { if (foto == null) pedirFotoMundo() else fotoGrande = foto.ruta },
                                                onLongClick = { if (foto != null) fotoBorrar = foto }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (foto == null) {
                                            Image(painterResource(R.drawable.ic_mas), "Agregar foto", Modifier.size(34.dp))
                                        } else {
                                            FotoArchivo(foto.ruta, Modifier.fillMaxSize())
                                        }
                                    }
                                }
                                // relleno para que no se estiren los de la ultima fila
                                repeat(columnas - fila.size) { Spacer(Modifier.weight(1f)) }
                            }
                            Spacer(Modifier.height(6.dp))
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }


    if (renombrar && h != null) {
        DialogoTexto("Cambiar nombre", "Nombre de la historia", h.nombre, { renombrar = false }) {
            vm.guardarHistoria(h.copy(nombre = it))
            renombrar = false
        }
    }
    if (quitarPortada && h != null) {
        AlertDialog(
            onDismissRequest = { quitarPortada = false },
            title = { Text("¿Quitar la foto?", fontFamily = Jaini, fontSize = 22.sp) },
            confirmButton = { TextButton(onClick = { vm.guardarHistoria(h.copy(foto = null)); quitarPortada = false }) { Text("Quitar", fontFamily = Jaini, fontSize = 18.sp) } },
            dismissButton = { TextButton(onClick = { quitarPortada = false }) { Text("Cancelar", fontFamily = Jaini, fontSize = 18.sp) } }
        )
    }
    fotoBorrar?.let { f ->
        AlertDialog(
            onDismissRequest = { fotoBorrar = null },
            title = { Text("¿Borrar esta foto de la galería?", fontFamily = Jaini, fontSize = 22.sp) },
            confirmButton = { TextButton(onClick = { vm.borrarFotoMundo(f); fotoBorrar = null }) { Text("Borrar", color = Color(0xFFD32F2F), fontFamily = Jaini, fontSize = 18.sp) } },
            dismissButton = { TextButton(onClick = { fotoBorrar = null }) { Text("Cancelar", fontFamily = Jaini, fontSize = 18.sp) } }
        )
    }
    // ver la foto en grande
    fotoGrande?.let { ruta ->
        Dialog(onDismissRequest = { fotoGrande = null }) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(Color.Black, RoundedCornerShape(12.dp))
                    .clickable { fotoGrande = null }
                    .padding(6.dp)
            ) {
                FotoArchivo(ruta, Modifier.fillMaxWidth().aspectRatio(0.8f), contentScale = ContentScale.Fit)
            }
        }
    }
}


// las barritas grises que se abren y se cierran
@Composable
fun SeccionDesplegable(titulo: String, abierta: Boolean, onTocar: () -> Unit, contenido: @Composable () -> Unit) {
    val giroFlecha by animateFloatAsState(if (abierta) 180f else 0f, label = "flecha")
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF3F3F3F))
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onTocar)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(titulo, fontFamily = Jaini, fontSize = 21.sp, color = Crema, modifier = Modifier.weight(1f))
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Crema, modifier = Modifier.size(30.dp).rotate(giroFlecha))
        }
        AnimatedVisibility(
            visible = abierta,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Box(Modifier.fillMaxWidth().background(colorPanel()).padding(top = 2.dp)) {
                contenido()
            }
        }
    }
}
