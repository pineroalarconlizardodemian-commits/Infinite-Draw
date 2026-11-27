package com.pineroalarconlizardodemian.infinitedraw.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Esquema = lightColorScheme(
    primary = Color(0xFFE91E63),
    secondary = Color(0xFFF8BBD0)
)

@Composable
fun InfiniteDrawTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Esquema, content = content)
}
