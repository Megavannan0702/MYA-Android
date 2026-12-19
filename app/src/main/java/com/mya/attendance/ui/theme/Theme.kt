package com.mya.attendance.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object MyaColors {
    val Salt = Color(0xFFFFFFFF)
    val Bg = Color(0xFFF4F5F7)
    val Gray100 = Color(0xFFECEEF1)
    val Gray200 = Color(0xFFDFE2E7)
    val Gray400 = Color(0xFF9AA1AD)
    val Gray600 = Color(0xFF5F6672)
    val Pepper = Color(0xFF1F2328)
    val PepperSoft = Color(0xFF343A42)
    val Green = Color(0xFF1FAA59)
    val GreenSoft = Color(0x1F1FAA59)
    val GreenDark = Color(0xFF0F7A3E)
    val Red = Color(0xFFE5484D)
    val RedSoft = Color(0x1CE5484D)
    val RedDark = Color(0xFFC2272D)
}

private val LightColors = lightColorScheme(
    primary = MyaColors.Pepper,
    onPrimary = MyaColors.Salt,
    secondary = MyaColors.PepperSoft,
    onSecondary = MyaColors.Salt,
    background = MyaColors.Bg,
    onBackground = MyaColors.Pepper,
    surface = MyaColors.Salt,
    onSurface = MyaColors.Pepper,
    surfaceVariant = MyaColors.Gray100,
    onSurfaceVariant = MyaColors.Gray600,
    outline = MyaColors.Gray200,
    error = MyaColors.Red,
    onError = MyaColors.Salt
)

@Composable
fun MyaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content
    )
}
