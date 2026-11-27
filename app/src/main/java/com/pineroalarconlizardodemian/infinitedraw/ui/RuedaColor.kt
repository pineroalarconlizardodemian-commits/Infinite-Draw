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
import kotlin.math.sin

@Composable
fun RuedaColor(
    colorActual: Int,
    onColor: (Int) -> Unit
) {
    var matiz by remember { mutableStateOf(0f) }

    LaunchedEffect(colorActual) {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(colorActual, hsv)
        matiz = hsv[0]
    }

    Canvas(
        modifier = Modifier
            .size(110.dp)
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    val centro = Offset(size.width / 2f, size.height / 2f)
                    val dx = change.position.x - centro.x
                    val dy = change.position.y - centro.y
                    matiz = (Math.toDegrees(atan2(dy, dx).toDouble()).toFloat() + 360f) % 360f
                    onColor(Color.hsv(matiz, 1f, 1f).toArgb())
                }
            }
    ) {
        val colores = List(37) { i -> Color.hsv(i * 10f, 1f, 1f) }
        drawCircle(brush = Brush.sweepGradient(colores))

        val ang = Math.toRadians(matiz.toDouble())
        val r = size.width / 2f - 8f
        val cx = center.x + cos(ang).toFloat() * r
        val cy = center.y + sin(ang).toFloat() * r
        drawCircle(Color.White, radius = 6f, center = Offset(cx, cy))
    }
}
