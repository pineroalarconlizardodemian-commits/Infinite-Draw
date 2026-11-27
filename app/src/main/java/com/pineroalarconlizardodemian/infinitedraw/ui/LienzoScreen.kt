package com.pineroalarconlizardodemian.infinitedraw.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pineroalarconlizardodemian.infinitedraw.data.HojaRepository
import com.pineroalarconlizardodemian.infinitedraw.model.Hoja
import com.pineroalarconlizardodemian.infinitedraw.model.Trazo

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
                    // Contenedor relativo para el botón y su flechita
                    Box {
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
                        
                        // Tutorial flotante más pequeño y con flechita
                        if (mostrarTutorial) {
                            Card(
                                modifier = Modifier
                                    .padding(top = 48.dp, end = 8.dp)
                                    .width(140.dp), // Más angosto
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.inverseSurface),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    // Flechita apuntando hacia arriba
                                    Text(
                                        text = "⬆️",
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.inverseOnSurface,
                                        modifier = Modifier.padding(end = 4.dp)
                                    )
                                    Text(
                                        "Lápiz: dibujar. Mano: mover y zoom.",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.inverseOnSurface,
                                        textAlign = TextAlign.End,
                                        lineHeight = 12.sp
                                    )
                                    TextButton(
                                        onClick = { mostrarTutorial = false },
                                        contentPadding = PaddingValues(0.dp),
                                        modifier = Modifier.height(24.dp)
                                    ) {
                                        Text("Entendido", fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            LienzoInfinito(
                trazos = trazos,
                onNuevoTrazo = { agregarTrazo(it) },
                colorActual = if (modoBorrador) 0xFFFFFFFF.toInt() else colorActual,
                grosorActual = if (modoBorrador) grosorBorrador else grosorLapiz,
                modoMano = modoMano
            )

            // Botones flotantes (Deshacer, Rehacer, Borrar Todo)
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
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
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Borrador",
                            modifier = Modifier.size(16.dp),
                            tint = if (modoBorrador) Color.White else Color.Black
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Borrador",
                            color = if (modoBorrador) Color.White else Color.Black,
                            fontSize = 12.sp
                        )
                    }

                    RuedaColor(
                        colorActual = if (modoBorrador) 0xFFFFFFFF.toInt() else colorActual,
                        onColor = { 
                            colorActual = it
                            modoBorrador = false 
                        }
                    )
                }

                if (!modoBorrador) {
                    HexColorField(
                        colorActual = colorActual,
                        onColor = { 
                            colorActual = it
                            modoBorrador = false
                        }
                    )
                } else {
                    Spacer(modifier = Modifier.width(130.dp))
                }

                Column(horizontalAlignment = Alignment.End) {
                    val valorActual = if (modoBorrador) grosorBorrador else grosorLapiz
                    Text(
                        text = if (modoBorrador) "Grosor borrador: ${valorActual.toInt()}" else "Grosor: ${valorActual.toInt()}", 
                        color = Color.Gray, 
                        fontSize = 12.sp
                    )
                    Slider(
                        value = valorActual,
                        onValueChange = { 
                            if (modoBorrador) grosorBorrador = it else grosorLapiz = it 
                        },
                        valueRange = 1f..100f,
                        modifier = Modifier.width(140.dp)
                    )
                }
            }
        }
    }
}
