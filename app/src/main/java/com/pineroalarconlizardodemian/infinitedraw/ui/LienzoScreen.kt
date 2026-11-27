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
    
    // Estados para los trazos y el historial (Deshacer/Rehacer)
    var trazos by remember { mutableStateOf(hojaInicial.trazos) }
    var historialDeshacer by remember { mutableStateOf(listOf<List<Trazo>>()) }
    var historialRehacer by remember { mutableStateOf(listOf<List<Trazo>>()) }

    var colorActual by remember { mutableStateOf(0xFF000000.toInt()) }
    var grosorLapiz by remember { mutableStateOf(6f) }
    var grosorBorrador by remember { mutableStateOf(30f) }
    
    var modoMano by remember { mutableStateOf(false) }
    var modoBorrador by remember { mutableStateOf(false) }

    // Estado para mostrar el tutorial la primera vez
    var mostrarTutorial by remember { mutableStateOf(true) }

    fun guardarYSalir() {
        repo.guardar(hojaInicial.copy(trazos = trazos))
        onSalir()
    }

    // Función para añadir un trazo nuevo guardando el historial
    fun agregarTrazo(nuevoTrazo: Trazo) {
        historialDeshacer = historialDeshacer + listOf(trazos)
        historialRehacer = emptyList() // Al dibujar algo nuevo, se borra el rehacer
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
                    // Botón Lápiz / Mano con tutorial integrado
                    Box {
                        IconButton(onClick = { 
                            modoMano = !modoMano 
                            if (modoMano) modoBorrador = false
                            mostrarTutorial = false // Al tocarlo, el tutorial desaparece
                        }) {
                            Icon(
                                imageVector = if (modoMano) Icons.Default.PanTool else Icons.Default.Edit,
                                contentDescription = "Alternar Mano/Lápiz",
                                tint = if (modoMano) MaterialTheme.colorScheme.primary else Color.Unspecified
                            )
                        }
                        
                        // Tutorial flotante
                        if (mostrarTutorial) {
                            Card(
                                modifier = Modifier
                                    .padding(top = 48.dp, end = 8.dp)
                                    .width(200.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.inverseSurface)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        "💡 Toca el lápiz para activar el modo Mano. Arrastra con un dedo para moverte y usa dos dedos para hacer zoom.",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.inverseOnSurface
                                    )
                                    TextButton(
                                        onClick = { mostrarTutorial = false },
                                        modifier = Modifier.align(Alignment.End)
                                    ) {
                                        Text("Entendido", fontSize = 11.sp)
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

            // Botones de acción (Deshacer, Rehacer, Borrar Todo) flotando arriba a la derecha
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
