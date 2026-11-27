package com.pineroalarconlizardodemian.infinitedraw.ui

import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.Locale

@Composable
fun HexColorField(
    colorActual: Int,
    onColor: (Int) -> Unit
) {
    var texto by remember { mutableStateOf(colorAHex(colorActual)) }

    LaunchedEffect(colorActual) {
        texto = colorAHex(colorActual)
    }

    OutlinedTextField(
        value = texto,
        onValueChange = { nuevo ->
            val limpio = nuevo.uppercase(Locale.ROOT)
                .filter { it.isDigit() || it in 'A'..'F' || it == '#' }
            if (limpio.length <= 7) {
                texto = limpio
                if (limpio.length == 7 && limpio.startsWith("#")) {
                    runCatching { onColor(android.graphics.Color.parseColor(limpio)) }
                }
            }
        },
        label = { Text("Hex") },
        placeholder = { Text("#FF69B4") },
        singleLine = true,
        modifier = Modifier.width(130.dp),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Characters,
            keyboardType = KeyboardType.Ascii
        )
    )
}

fun colorAHex(color: Int): String =
    String.format(Locale.ROOT, "#%06X", 0xFFFFFF and color)
