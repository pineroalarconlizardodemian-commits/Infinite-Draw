package com.pineroalarconlizardodemian.infinitedraw.ui

import androidx.compose.foundation.Canvas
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
    grosorActual: Float
) {
    var offset by remember { mutableStateOf(Offset.Zero) }
    var scale by remember { mutableStateOf(1f) }
    var trazoEnCurso by remember { mutableStateOf<List<Punto>>(emptyList()) }

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(colorActual, grosorActual) {
                // Este gestor unificado nos permite dibujar con 1 dedo y hacer zoom con 2
                detectTransformGestures { centroid, pan, zoom, _ ->
                    if (zoom != 1f || pan != Offset.Zero) {
                        // Si hay zoom o movimiento, movemos la cámara
                        scale = (scale * zoom).coerceIn(0.05f, 100f)
                        offset += pan
                    }
                }
            }
            .pointerInput(colorActual, grosorActual) {
                // Este gestor es para dibujar, pero solo reacciona si hay un solo dedo
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        if (event.changes.size == 1) {
                            val change = event.changes[0]
                            if (change.pressed) {
                                if (trazoEnCurso.isEmpty()) {
                                    trazoEnCurso = listOf(pantallaAMundo(change.position, offset, scale))
                                } else {
                                    trazoEnCurso = trazoEnCurso + pantallaAMundo(change.position, offset, scale)
                                }
                            } else if (!change.pressed && trazoEnCurso.isNotEmpty()) {
                                if (trazoEnCurso.size > 1) {
                                    onNuevoTrazo(Trazo(trazoEnCurso, colorActual, grosorActual))
                                }
                                trazoEnCurso = emptyList()
                            }
                        } else if (event.changes.size > 1) {
                            // Si hay más de un dedo, cancelamos el trazo actual para no dejar líneas raras
                            trazoEnCurso = emptyList()
                        }
                    }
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
