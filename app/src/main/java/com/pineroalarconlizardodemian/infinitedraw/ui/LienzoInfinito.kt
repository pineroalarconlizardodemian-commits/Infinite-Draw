package com.pineroalarconlizardodemian.infinitedraw.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import com.pineroalarconlizardodemian.infinitedraw.model.Punto
import com.pineroalarconlizardodemian.infinitedraw.model.Trazo

@Composable
fun LienzoInfinito(
    trazos: List<Trazo>,
    onNuevoTrazo: (Trazo) -> Unit,
    colorActual: Int,
    grosorActual: Float,
    modoMano: Boolean,
    zoomStep: Float,            // <-- NUEVO
    onZoomConsumido: () -> Unit // <-- NUEVO
) {
    var offset by remember { mutableStateOf(Offset.Zero) }
    var scale by remember { mutableStateOf(1f) }
    var trazoEnCurso by remember { mutableStateOf<List<Punto>>(emptyList()) }

    // Reacciona cuando los botones cambian el valor de zoomStep
    LaunchedEffect(zoomStep) {
        if (zoomStep != 1f) {
            // Hacemos zoom en el centro de la pantalla
            val centroX = size.width / 2f
            val centroY = size.height / 2f
            // El offset se ajusta para que el zoom sea hacia el centro
            offset = offset * zoomStep // Ajusta la posición
            scale = (scale * zoomStep).coerceIn(0.05f, 100f)
            onZoomConsumido()
        }
    }

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    scale = (scale * zoom).coerceIn(0.05f, 100f)
                    offset += pan
                }
            }
            .pointerInput(colorActual, grosorActual, modoMano) {
                if (modoMano) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        offset += dragAmount
                    }
                } else {
                    detectDragGestures(
                        onDragStart = { pos ->
                            trazoEnCurso = listOf(pantallaAMundo(pos, offset, scale))
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            trazoEnCurso = trazoEnCurso + pantallaAMundo(change.position, offset, scale)
                        },
                        onDragEnd = {
                            if (trazoEnCurso.size > 1) {
                                onNuevoTrazo(Trazo(trazoEnCurso, colorActual, grosorActual))
                            }
                            trazoEnCurso = emptyList()
                        },
                        onDragCancel = { trazoEnCurso = emptyList() }
                    )
                }
            }
    ) {
        withTransform({
            translate(offset.x, offset.y)
            scale(scale, scale, pivot = Offset.Zero)
        }) {
            trazos.forEach { t -> dibujarTrazo(t) }
            if (trazoEnCurso.isNotEmpty()) {
                dibujarTrazo(Trazo(trazoEnCurso, colorActual, grosorActual))
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.dibujarTrazo(t: Trazo) {
    if (t.puntos.size < 2) return
    val path = Path().apply {
        moveTo(t.puntos[0].x, t.puntos[0].y)
        for (i in 1 until t.puntos.size) lineTo(t.puntos[i].x, t.puntos[i].y)
    }
    drawPath(path, Color(t.color), style = Stroke(t.grosor, cap = StrokeCap.Round))
}

private fun pantallaAMundo(pos: Offset, offset: Offset, scale: Float): Punto {
    return Punto((pos.x - offset.x) / scale, (pos.y - offset.y) / scale)
}
