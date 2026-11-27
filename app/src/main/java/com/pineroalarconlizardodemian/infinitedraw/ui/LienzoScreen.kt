package com.pineroalarconlizardodemian.infinitedraw.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pineroalarconlizardodemian.infinitedraw.data.HojaRepository
import com.pineroalarconlizardodemian.infinitedraw.model.Hoja

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LienzoScreen(
    repo: HojaRepository,
    hojaId: String,
    onSalir: () -> Unit
) {
    val hojaInicial = remember { repo.cargar(hojaId) ?: Hoja(id = hojaId) }
    var trazos by remember { mutableStateOf(hojaInicial.trazos) }
    var colorActual by remember { mutableStateOf(0xFF000000.toInt()) }
    
    // Grosores separados para lápiz y borrador
    var grosorLapiz by remember { mutableStateOf(6f) }
    var grosorBorrador by remember { mutableStateOf(30f) }
    
    // Estados de herramientas
    var modoMano by remember { mutableStateOf(false) }
    var modoBorrador by remember { mutableStateOf(false) }

    fun guardarYSalir() {
        repo.guardar(hojaInicial.copy(trazos = trazos))
        onSalir()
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
                    // Botón para cambiar entre Lápiz y Mano
                    IconButton(onClick = { 
                        modoMano = !modoMano 
                        if (modoMano) modoBorrador = false 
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
            LienzoInfinito(
                trazos = trazos,
                onNuevoTrazo = { trazos = trazos + it },
                // Si estamos en modo borrador, pintamos con blanco
                colorActual = if (modoBorrador) 0xFFFFFFFF.toInt() else colorActual,
                grosorActual = if (modoBorrador) grosorBorrador else grosorLapiz,
                modoMano = modoMano
            )

            // Barra inferior
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // COLUMNA IZQUIERDA: Borrador arriba de la rueda
                Column(
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Botón de Borrador con icono real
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

                // CENTRO: Hex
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

                // DERECHA: Grosor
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
