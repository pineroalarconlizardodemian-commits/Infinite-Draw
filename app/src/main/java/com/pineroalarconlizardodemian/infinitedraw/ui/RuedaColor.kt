package com.pineroalarconlizardodemian.infinitedraw.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun RuedaColor(
    colorActual: Int,
    onColor: (Int) -> Unit
) {
    var matiz by remember { mutableStateOf(0f) }
    // Estado para guardar dónde está el anillo (radio y ángulo)
    var ringOffset by remember { mutableStateOf(Offset.Zero) }
    var radius by remember { mutableStateOf(0f) }

    LaunchedEffect(colorActual) {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(colorActual, hsv)
        matiz = hsv[0]
        // Si cambia el color desde el hex, actualizamos el anillo
        if (radius == 0f) {
            radius = 1f // Un valor por defecto para que se dibuje
        }
    }

    Canvas(
        modifier = Modifier
            .size(110.dp)
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    val centro = Offset(size.width / 2f, size.height / 2f)
                    val dx = change.position.x - centro.x
                    val dy = change.position.y - centro.y
                    
                    // Calculamos el ángulo (matiz) y la distancia (radio)
                    matiz = (Math.toDegrees(atan2(dy, dx).toDouble()).toFloat() + 360f) % 360f
                    val distancia = hypot(dx.toDouble(), dy.toDouble()).toFloat()
                    
                    // Limitamos el radio para que no se salga de la rueda
                    val maxRadius = size.width / 2f
                    radius = distancia.coerceIn(0f, maxRadius)
                    
                    // Calculamos la nueva posición del anillo
                    val ang = Math.toRadians(matiz.toDouble())
                    ringOffset = Offset(
                        centro.x + cos(ang).toFloat() * radius,
                        centro.y + sin(ang).toFloat() * radius
                    )

                    onColor(Color.hsv(matiz, 1f, 1f).toArgb())
                }
            }
    ) {
        val colores = List(37) { i -> Color.hsv(i * 10f, 1f, 1f) }
        drawCircle(brush = Brush.sweepGradient(colores))
        
        // Si el radio no se ha calculado, lo inicializamos en el borde
        if (ringOffset == Offset.Zero) {
            val ang = Math.toRadians(matiz.toDouble())
            val r = size.width / 2f - 8f
            ringOffset = Offset(
                center.x + cos(ang).toFloat() * r,
                center.y + sin(ang).toFloat() * r
            )
        }

        // Dibujamos el anillo donde toques
        drawCircle(Color.White, radius = 6f, center = ringOffset)
    }
}
