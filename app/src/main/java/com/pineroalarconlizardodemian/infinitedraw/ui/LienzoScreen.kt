package com.pineroalarconlizardodemian.infinitedraw.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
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
    var grosorActual by remember { mutableStateOf(6f) }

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
                }
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            LienzoInfinito(
                trazos = trazos,
                onNuevoTrazo = { trazos = trazos + it },
                colorActual = colorActual,
                grosorActual = grosorActual
            )

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                RuedaColor(colorActual = colorActual, onColor = { colorActual = it })
                HexColorField(colorActual = colorActual, onColor = { colorActual = it })
                Column(horizontalAlignment = Alignment.End) {
                    Text("Grosor: ${grosorActual.toInt()}", color = Color.Gray, fontSize = 12.sp)
                    Slider(
                        value = grosorActual,
                        onValueChange = { grosorActual = it },
                        valueRange = 1f..50f,
                        modifier = Modifier.width(140.dp)
                    )
                }
            }
        }
    }
}
