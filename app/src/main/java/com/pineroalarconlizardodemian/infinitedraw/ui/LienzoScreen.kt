package com.pineroalarconlizardodemian.infinitedraw.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pineroalarconlizardodemian.infinitedraw.data.HojaRepository
import com.pineroalarconlizardodemian.infinitedraw.model.Hoja
import com.pineroalarconlizardodemian.infinitedraw.model.Trazo
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LienzoScreen(
    repo: HojaRepository,
    hojaId: String,
    onSalir: () -> Unit
) {
    val hojaInicial = remember { repo.cargar(hojaId) ?: Hoja(id = hojaId) }
    
    var trazos by remember { mutableStateOf(hojaInicial.trazos) }
    var historialDeshacer by remember { mutableStateOf(listOf<List<Trazo>>()) }
    var historialRehacer by remember { mutableStateOf(listOf<List<Trazo>>()) }

    var colorActual by remember { mutableStateOf(0xFF000000.toInt()) }
    var grosorLapiz by remember { mutableStateOf(6f) }
    var grosorBorrador by remember { mutableStateOf(30f) }
    
    var modoMano by remember { mutableStateOf(false) }
    var modoBorrador by remember { mutableStateOf(false) }
    var mostrarTutorial by remember { mutableStateOf(true) }

    // --- NUEVO: Variables para controlar el zoom desde los botones ---
    var zoomStep by remember { mutableStateOf(1f) }
    var botonPresionado by remember { mutableStateOf<Int?>(null) } // 1 = zoomIn, -1 = zoomOut

    // Este efecto hace que, si mantienes presionado, el zoom se repita
    LaunchedEffect(botonPresionado) {
        if (botonPresionado != null) {
            // Hacemos el primer cambio rápido
            zoomStep = if (botonPresionado == 1) 1.2f else 0.8f
            
            // Luego esperamos y si sigue presionado, se acelera
            while (true) {
                delay(100) // Espera entre pasos (más bajo = más rápido)
                zoomStep = if (botonPresionado == 1) 1.05f else 0.95f
            }
        }
    }

    fun guardarYSalir() {
        repo.guardar(hojaInicial.copy(trazos = trazos))
        onSalir()
    }

    fun agregarTrazo(nuevoTrazo: Trazo) {
        historialDeshacer = historialDeshacer + listOf(trazos)
        historialRehacer = emptyList()
        trazos = trazos + nuevoTrazo
    }

    fun deshacer() {
        if (historialDeshacer.isNotEmpty()) {
            val anterior = historialDeshacer.last()
            historialRehacer = historialRehacer + listOf(trazos)
            trazos = anterior
            historialDeshacer = historialDeshacer.dropLast(1)
        }
    }

    fun rehacer() {
        if (historialRehacer.isNotEmpty()) {
            val siguiente = historialRehacer.last()
            historialDeshacer = historialDeshacer + listOf(trazos)
            trazos = siguiente
            historialRehacer = historialRehacer.dropLast(1)
        }
    }

    fun borrarTodo() {
        if (trazos.isNotEmpty()) {
            historialDeshacer = historialDeshacer + listOf(trazos)
            historialRehacer = emptyList()
            trazos = emptyList()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(hojaInicial.nombre) },
                navigationIcon = {
                    IconButton(onClick = { guardarYSalir() }) {
                        Icon(Icons.Default.Download, contentDescription = "Guardar y salir")
                    }
                },
                actions = {
                    IconButton(onClick = { 
                        modoMano = !modoMano 
                        if (modoMano) modoBorrador = false
                        mostrarTutorial = false 
                    }) {
                        Icon(
                            imageVector = if (modoMano) Icons.Default.PanTool else Icons.Default.Edit,
                            contentDescription = "Alternar Mano/Lápiz",
                            tint = if (modoMano) MaterialTheme.colorScheme.primary else Color.Unspecified
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            
            // Mandamos el zoomStep al lienzo
            LienzoInfinito(
                trazos = trazos,
                onNuevoTrazo = { agregarTrazo(it) },
                colorActual = if (modoBorrador) 0xFFFFFFFF.toInt() else colorActual,
                grosorActual = if (modoBorrador) grosorBorrador else grosorLapiz,
                modoMano = modoMano,
                zoomStep = zoomStep,
                onZoomConsumido = { zoomStep = 1f } // Se reinicia después de aplicarse
            )

            // --- NUEVO: Botones de Zoom (+ y -) a la izquierda ---
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Botón de alejar (-)
                FloatingActionButton(
                    onClick = { /* Se maneja en el onPress */ },
                    modifier = Modifier
                        .size(40.dp)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    botonPresionado = -1
                                    zoomStep = 0.8f // Un paso inicial
                                    tryAwaitRelease() // Espera a que sueltes el dedo
                                    botonPresionado = null
                                    zoomStep = 1f // Se reinicia
                                }
                            )
                        },
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f)
                ) {
                    Text("-", fontSize = 20.sp, color = Color.Black)
                }

                // Botón de acercar (+)
                FloatingActionButton(
                    onClick = { /* Se maneja en el onPress */ },
                    modifier = Modifier
                        .size(40.dp)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onPress = {
                                    botonPresionado = 1
                                    zoomStep = 1.2f // Un paso inicial
                                    tryAwaitRelease()
                                    botonPresionado = null
                                    zoomStep = 1f
                                }
                            )
                        },
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f)
                ) {
                    Text("+", fontSize = 20.sp, color = Color.Black)
                }
            }

            // Botones superiores (Deshacer, Rehacer, Borrar Todo)
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 16.dp, end = 16.dp)
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f), RoundedCornerShape(50))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(onClick = { deshacer() }, enabled = historialDeshacer.isNotEmpty()) {
                    Icon(Icons.Default.Undo, contentDescription = "Deshacer", tint = if (historialDeshacer.isNotEmpty()) Color.Black else Color.Gray)
                }
                IconButton(onClick = { rehacer() }, enabled = historialRehacer.isNotEmpty()) {
                    Icon(Icons.Default.Redo, contentDescription = "Rehacer", tint = if (historialRehacer.isNotEmpty()) Color.Black else Color.Gray)
                }
                IconButton(onClick = { borrarTodo() }, enabled = trazos.isNotEmpty()) {
                    Icon(Icons.Default.Delete, contentDescription = "Borrar todo", tint = if (trazos.isNotEmpty()) Color.Red else Color.Gray)
                }
            }

            // El tutorial (igual que antes)
            if (mostrarTutorial) {
                Card(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 80.dp, end = 16.dp) 
                        .width(160.dp), 
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.inverseSurface),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text("↗️", fontSize = 16.sp, color = MaterialTheme.colorScheme.inverseOnSurface, modifier = Modifier.padding(end = 4.dp))
                        Text("Lápiz: dibujar.\nMano: mover y zoom.", fontSize = 11.sp, color = MaterialTheme.colorScheme.inverseOnSurface, textAlign = TextAlign.End, lineHeight = 14.sp)
                        TextButton(onClick = { mostrarTutorial = false }, contentPadding = PaddingValues(0.dp), modifier = Modifier.height(24.dp)) {
                            Text("Entendido", fontSize = 10.sp)
                        }
                    }
                }
            }

            // Barra inferior
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { 
                            modoBorrador = !modoBorrador 
                            if (modoBorrador) modoMano = false 
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (modoBorrador) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Borrador", modifier = Modifier.size(16.dp), tint = if (modoBorrador) Color.White else Color.Black)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Borrador", color = if (modoBorrador) Color.White else Color.Black, fontSize = 12.sp)
                    }

                    RuedaColor(
                        colorActual = if (modoBorrador) 0xFFFFFFFF.toInt() else colorActual,
                        onColor = { colorActual = it; modoBorrador = false }
                    )
                }

                if (!modoBorrador) {
                    HexColorField(colorActual = colorActual, onColor = { colorActual = it; modoBorrador = false })
                } else {
                    Spacer(modifier = Modifier.width(130.dp))
                }

                Column(horizontalAlignment = Alignment.End) {
                    val valorActual = if (modoBorrador) grosorBorrador else grosorLapiz
                    Text(
                        text = if (modoBorrador) "Grosor borrador: ${valorActual.toInt()}" else "Grosor: ${valorActual.toInt()}", 
                        color = Color.Gray, fontSize = 12.sp
                    )
                    Slider(
                        value = valorActual,
                        onValueChange = { if (modoBorrador) grosorBorrador = it else grosorLapiz = it },
                        valueRange = 1f..100f,
                        modifier = Modifier.width(140.dp)
                    )
                }
            }
        }
    }
}
