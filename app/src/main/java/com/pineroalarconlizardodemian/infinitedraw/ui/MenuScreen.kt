package com.pineroalarconlizardodemian.infinitedraw.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pineroalarconlizardodemian.infinitedraw.data.HojaRepository
import com.pineroalarconlizardodemian.infinitedraw.model.Hoja
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(
    repo: HojaRepository,
    onAbrirHoja: (String) -> Unit,
    onNuevaHoja: (String) -> Unit
) {
    var hojas by remember { mutableStateOf(repo.listar()) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Infinite Draw") }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    val nueva = Hoja(id = UUID.randomUUID().toString(), nombre = "Hoja ${hojas.size + 1}")
                    repo.guardar(nueva)
                    hojas = repo.listar()
                    onNuevaHoja(nueva.id)
                },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Crear nueva hoja") }
            )
        }
    ) { padding ->
        if (hojas.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Aún no hay hojas. Pulsa \"Crear nueva hoja\".")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(hojas, key = { it.id }) { hoja ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAbrirHoja(hoja.id) }
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(hoja.nombre, style = MaterialTheme.typography.titleMedium)
                            Text("${hoja.trazos.size} trazos", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
