package com.jisanbro.ai.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object JisanColors {
    val Navy = Color(0xFF050B1F)
    val NavyLight = Color(0xFF0B1636)
    val Cyan = Color(0xFF00E5FF)
    val Blue = Color(0xFF2979FF)
    val Purple = Color(0xFF7C4DFF)
    val Glass = Color(0x1AFFFFFF)
}

private val scheme = darkColorScheme(
    primary = JisanColors.Cyan,
    secondary = JisanColors.Blue,
    tertiary = JisanColors.Purple,
    background = JisanColors.Navy,
    surface = JisanColors.NavyLight,
    onBackground = Color.White,
    onSurface = Color.White,
)

@Composable
fun JisanTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = scheme, content = content)
