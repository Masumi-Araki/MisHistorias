package com.example.mishistorias


import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.mishistorias.datos.Personaje
import com.example.mishistorias.ui.theme.Crema
import com.example.mishistorias.ui.theme.GrisCredencial
import com.example.mishistorias.ui.theme.GrisOscuroCredencial
import com.example.mishistorias.ui.theme.Jaini
import com.example.mishistorias.ui.theme.coloresPersonaje
import kotlinx.coroutines.launch


// =====================================================================
// LISTA DE PERSONAJES (las credenciales de colores)
// =====================================================================
@Composable
fun PantallaPersonajes(nav: NavController, vm: HistoriasViewModel, historiaId: Int) {
    val historia by vm.historia(historiaId).collectAsState(initial = null)
    val personajes by vm.personajes(historiaId).collectAsState(initial = emptyList())
    val tablet = esTablet()
    var abierto by rememberSaveable { mutableIntStateOf(-1) } // id de la credencial abierta
    var borrar by remember { mutableStateOf<Personaje?>(null) }


    MarcoPiel(titulo = "Personajes", nav = nav, seccion = -1) {
        if (personajes.isEmpty()) {
            // "en caso de que no se tengan personajes creados saldra asi la pantalla con un boton para crearlos"
            Column(
                Modifier.fillMaxSize().padding(top = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BotonMas(70) { nav.navigate("crear/$historiaId") }
                Spacer(Modifier.height(12.dp))
                Text("Aún no hay personajes en esta historia.\nToca el + para crear uno", textAlign = TextAlign.Center, fontFamily = Jaini, fontSize = 20.sp, color = colorTextoHoja())
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(if (tablet) 2 else 1),
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(personajes, key = { it.id }) { p ->
                    Credencial(
                        personaje = p,
                        nombreHistoria = historia?.nombre ?: "",
                        abierta = abierto == p.id,
                        onTocar = { abierto = if (abierto == p.id) -1 else p.id },
                        vm = vm,
                        onBorrar = { borrar = p },
                        modifier = Modifier.animateItem()
                    )
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Box(Modifier.fillMaxWidth().padding(8.dp), contentAlignment = Alignment.Center) {
                        BotonMas(56) { nav.navigate("crear/$historiaId") }
                    }
                }
            }
        }
    }


    borrar?.let { p ->
        AlertDialog(
            onDismissRequest = { borrar = null },
            title = { Text("¿Borrar a ${p.nombre}?", fontFamily = Jaini, fontSize = 22.sp) },
            text = { Text("También se borran sus relaciones del mapa.", fontFamily = Jaini, fontSize = 18.sp) },
            confirmButton = { TextButton(onClick = { vm.borrarPersonaje(p); borrar = null; abierto = -1 }) { Text("Borrar", color = Color(0xFFD32F2F), fontFamily = Jaini, fontSize = 18.sp) } },
            dismissButton = { TextButton(onClick = { borrar = null }) { Text("Cancelar", fontFamily = Jaini, fontSize = 18.sp) } }
        )
    }
}


// el boton de + plateado
@Composable
fun BotonMas(tam: Int, onClick: () -> Unit) {
    Box(Modifier.size(tam.dp).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Image(painterResource(R.drawable.aro_plata), null, Modifier.fillMaxSize())
        Image(painterResource(R.drawable.ic_mas), "Agregar", Modifier.size((tam * 0.5f).dp))
    }
}


// fondo de la credencial: el color del personaje al 50% (asi dice el figma)
fun fondoCredencial(color: Int): Color {
    val c = colorPersonaje(color)
    return if (Preferencias.oscuro) lerp(Color(0xFF262626), c, 0.45f) else lerp(Color.White, c, 0.5f)
}


@Composable
fun Credencial(
    personaje: Personaje,
    nombreHistoria: String,
    abierta: Boolean,
    onTocar: () -> Unit,
    vm: HistoriasViewModel,
    onBorrar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val giroFlecha by animateFloatAsState(if (abierta) 180f else 0f, label = "flechaCredencial")
    val pedirFoto = selectorDeFoto(vm) { ruta -> vm.guardarPersonaje(personaje.copy(foto = ruta)) }
    // copias para editar (se reinician si cambia el personaje)
    var nombre by remember(personaje) { mutableStateOf(personaje.nombre) }
    var color by remember(personaje) { mutableIntStateOf(personaje.color) }
    var genero by remember(personaje) { mutableIntStateOf(personaje.genero) }
    var bio by remember(personaje) { mutableStateOf(personaje.biografia) }
    var forma by remember(personaje) { mutableStateOf(personaje.personalidad) }


    Column(
        modifier
            .fillMaxWidth()
            .shadow(3.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(fondoCredencial(personaje.color))
    ) {
        Column(Modifier.fillMaxWidth().clickable(onClick = onTocar).padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Historia correspondiente: $nombreHistoria", fontFamily = Jaini, fontSize = 14.sp, color = colorTexto(), maxLines = 1, modifier = Modifier.weight(1f))
                IconoNegro(R.drawable.ic_masculino, "Masculino", Modifier.size(16.dp).alpha(if (personaje.genero == 1) 1f else 0.25f))
                Spacer(Modifier.width(6.dp))
                IconoNegro(R.drawable.ic_femenino, "Femenino", Modifier.size(16.dp).alpha(if (personaje.genero == 2) 1f else 0.25f))
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                CuadroFoto(personaje.foto, 70, onClick = pedirFoto)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Nombre del personaje: ${personaje.nombre}", fontFamily = Jaini, fontSize = 17.sp, color = colorTexto())
                    Text("Fecha de creación: ${formatoFecha(personaje.fecha)}", fontFamily = Jaini, fontSize = 15.sp, color = colorTexto())
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Color asignado: ", fontFamily = Jaini, fontSize = 15.sp, color = colorTexto())
                        Box(Modifier.size(11.dp).clip(CircleShape).background(colorPersonaje(personaje.color)).border(1.dp, Color.Black.copy(alpha = 0.4f), CircleShape))
                        Text(" ${nombreColor(personaje.color)}", fontFamily = Jaini, fontSize = 15.sp, color = colorTexto())
                    }
                }
            }
        }
        // ---- "mas informacion" ----
        Column(
            Modifier
                .fillMaxWidth()
                .background(if (Preferencias.oscuro) Color(0xFF1E1E1E) else Color.White)
        ) {
            Row(
                Modifier.fillMaxWidth().clickable(onClick = onTocar).padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (abierta) "Menos información" else "Más información", fontFamily = Jaini, fontSize = 14.sp, color = colorTexto())
                Icon(Icons.Default.KeyboardArrowDown, null, tint = colorTexto(), modifier = Modifier.size(22.dp).rotate(giroFlecha))
            }
            AnimatedVisibility(abierta, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Etiqueta("Nombre del personaje:")
                    CampoGris(nombre, { nombre = it }, Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Etiqueta("Género:")
                        Spacer(Modifier.width(10.dp))
                        SelectorGenero(genero) { genero = it }
                    }
                    Etiqueta("Color asignado:")
                    SelectorColor(color) { color = it }
                    Spacer(Modifier.height(6.dp))
                    Etiqueta("Biografía:")
                    CampoGris(bio, { bio = it }, Modifier.fillMaxWidth(), unaLinea = false)
                    Spacer(Modifier.height(6.dp))
                    Etiqueta("Personalidad:")
                    CampoGris(forma, { forma = it }, Modifier.fillMaxWidth(), unaLinea = false)
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = onBorrar) { Text("Borrar", color = Color(0xFFD32F2F), fontFamily = Jaini, fontSize = 18.sp) }
                        Spacer(Modifier.weight(1f))
                        BotonVino("Guardar Cambios", onClick = {
                            if (nombre.isBlank()) {
                                avisar(context, "El nombre no puede ir vacío")
                            } else {
                                vm.guardarPersonaje(
                                    personaje.copy(nombre = nombre.trim(), color = color, genero = genero, biografia = bio, personalidad = forma)
                                )
                                avisar(context, "Cambios guardados")
                                onTocar() // se cierra
                            }
                        })
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }
        }
    }
}


@Composable
fun Etiqueta(texto: String) {
    Text(texto, fontFamily = Jaini, fontSize = 16.sp, color = colorTexto(), modifier = Modifier.padding(vertical = 2.dp))
}


// cuadrito blanco con la camara o la foto
@Composable
fun CuadroFoto(ruta: String?, tam: Int, onClick: () -> Unit) {
    Box(
        Modifier
            .size(tam.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color.White)
            .border(1.dp, Color.Black, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (ruta == null) {
            Image(painterResource(R.drawable.ic_camara), "Agregar foto", Modifier.size((tam * 0.7f).dp))
        } else {
            FotoArchivo(ruta, Modifier.fillMaxSize())
        }
    }
}


// circulitos de colores para escoger
@Composable
fun SelectorColor(seleccionado: Int, onElegir: (Int) -> Unit) {
    Column {
        Row(
            Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (i in coloresPersonaje.indices) {
                Box(
                    Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(colorPersonaje(i))
                        .border(if (i == seleccionado) 3.dp else 1.dp, if (i == seleccionado) colorTexto() else Color.Black.copy(alpha = 0.3f), CircleShape)
                        .clickable { onElegir(i) },
                    contentAlignment = Alignment.Center
                ) {
                    if (i == seleccionado) Icon(Icons.Default.Check, null, tint = Color.Black, modifier = Modifier.size(20.dp))
                }
            }
        }
        // pongo el nombre del color para que no dependa solo de verlo (por lo del daltonismo)
        Text(nombreColor(seleccionado), fontFamily = Jaini, fontSize = 15.sp, color = colorTexto())
    }
}


// ♂ / ♀
@Composable
fun SelectorGenero(genero: Int, onCambio: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (genero == 1) colorPersonaje(3).copy(alpha = 0.5f) else Color.Transparent)
                .clickable { onCambio(if (genero == 1) 0 else 1) },
            contentAlignment = Alignment.Center
        ) { IconoNegro(R.drawable.ic_masculino, "Masculino", Modifier.size(26.dp)) }
        Text(" / ", fontFamily = Jaini, fontSize = 24.sp, color = colorTexto())
        Box(
            Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (genero == 2) colorPersonaje(6).copy(alpha = 0.5f) else Color.Transparent)
                .clickable { onCambio(if (genero == 2) 0 else 2) },
            contentAlignment = Alignment.Center
        ) { IconoNegro(R.drawable.ic_femenino, "Femenino", Modifier.size(28.dp)) }
    }
}


// =====================================================================
// CREAR PERSONAJE
// =====================================================================
@Composable
fun PantallaCrear(nav: NavController, vm: HistoriasViewModel, historiaId: Int, desdeMapa: Boolean) {
    val historia by vm.historia(historiaId).collectAsState(initial = null)
    val context = LocalContext.current
    val tablet = esTablet()
    var foto by rememberSaveable { mutableStateOf<String?>(null) }
    var nombre by rememberSaveable { mutableStateOf("") }
    var genero by rememberSaveable { mutableIntStateOf(0) }
    var color by rememberSaveable { mutableIntStateOf(0) }
    var bio by rememberSaveable { mutableStateOf("") }
    var forma by rememberSaveable { mutableStateOf("") }
    var fecha by rememberSaveable { mutableLongStateOf(System.currentTimeMillis()) }
    var error by remember { mutableStateOf(false) }
    val temblor = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val pedirFoto = selectorDeFoto(vm) { foto = it }


    fun guardar() {
        if (nombre.isBlank()) {
            error = true
            scope.launch { for (x in listOf(16f, -16f, 10f, -10f, 0f)) temblor.animateTo(x, tween(45)) }
            return
        }
        // si lo crea desde el mapa ya aparece en el mapa para arrastrarlo
        vm.agregarPersonaje(
            Personaje(
                historiaId = historiaId, nombre = nombre.trim(), genero = genero, fecha = fecha, color = color,
                biografia = bio, personalidad = forma, foto = foto,
                enMapa = desdeMapa, mapaX = -1f, mapaY = -1f // -1 = que el mapa la ponga en medio
            )
        ) {
            avisar(context, "Personaje guardado")
            nav.popBackStack()
        }
    }


    // en el figma "Crear" tiene marcado el boton del mapa
    MarcoPiel(titulo = "Crear", nav = nav, seccion = if (desdeMapa) 0 else -1) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier
                    .padding(14.dp)
                    .widthIn(max = 760.dp)
                    .shadow(4.dp, RoundedCornerShape(20.dp))
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (Preferencias.oscuro) GrisOscuroCredencial else GrisCredencial)
                    .verticalScroll(rememberScrollState())
            ) {
                // ---- parte de arriba: foto, historia, genero, fecha ----
                val parteArriba = @Composable {
                    Row(verticalAlignment = Alignment.Top) {
                        CuadroFoto(foto, 104, onClick = pedirFoto)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Historia: ${historia?.nombre ?: ""}", fontFamily = Jaini, fontSize = 20.sp, color = colorTexto(), maxLines = 2)
                            SelectorGenero(genero) { genero = it }
                            Text(
                                "Fecha creación:\n${formatoFecha(fecha)}",
                                fontFamily = Jaini, fontSize = 14.sp, lineHeight = 16.sp, color = colorTexto(),
                                modifier = Modifier.clickable { abrirCalendario(context, fecha) { fecha = it } }
                            )
                        }
                    }
                }
                val campoNombre = @Composable {
                    Etiqueta("Nombre del personaje:")
                    CampoGris(nombre, { nombre = it; error = false }, Modifier.fillMaxWidth().offset(x = temblor.value.dp))
                    AnimatedVisibility(error) {
                        Text("Ponle un nombre a tu personaje", color = Color(0xFFD32F2F), fontFamily = Jaini, fontSize = 15.sp)
                    }
                    Spacer(Modifier.height(6.dp))
                    Etiqueta("Color asignado:")
                    SelectorColor(color) { color = it }
                }
                val camposTexto = @Composable {
                    Etiqueta("Biografía:")
                    CampoGris(bio, { bio = it }, Modifier.fillMaxWidth(), unaLinea = false)
                    Spacer(Modifier.height(6.dp))
                    Etiqueta("Personalidad:")
                    CampoGris(forma, { forma = it }, Modifier.fillMaxWidth(), unaLinea = false)
                }


                if (tablet) {
                    // en tablet en dos columnas porque si no queda larguisimo
                    Row(Modifier.padding(16.dp)) {
                        Column(Modifier.weight(1f)) {
                            parteArriba()
                            Spacer(Modifier.height(8.dp))
                            campoNombre()
                        }
                        Spacer(Modifier.width(20.dp))
                        Column(Modifier.weight(1f)) { camposTexto() }
                    }
                } else {
                    Column(Modifier.padding(14.dp)) {
                        parteArriba()
                        Spacer(Modifier.height(8.dp))
                        campoNombre()
                        Spacer(Modifier.height(6.dp))
                        camposTexto()
                    }
                }
                // franja blanca de abajo con el boton (como en el figma)
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(if (Preferencias.oscuro) Color(0xFF1E1E1E) else Color.White)
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    BotonVino("Guardar personaje", onClick = { guardar() })
                }
            }
        }
    }
}


// para que se vea bonito el texto encima del papel (no lo uso mucho)
@Composable
fun TextoCrema(texto: String) {
    Text(texto, color = Crema, fontFamily = Jaini, fontSize = 16.sp)
}
