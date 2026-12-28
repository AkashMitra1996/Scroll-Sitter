package com.scrollsitter.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.fillMaxSize

private val Navy = Color(0xFF1B2745)
private val Mist = Color(0xFFEAF0F7)

// surfaceVariant is the floor Nook stands on; tertiaryContainer is the warning card.
private val Light = lightColorScheme(
    primary = Color(0xFF2F56C6), onPrimary = Color.White,
    secondaryContainer = Color(0xFFD3DFF8), onSecondaryContainer = Navy,
    tertiaryContainer = Color(0xFFFBE3AE), onTertiaryContainer = Navy,
    background = Mist, onBackground = Navy,
    surface = Mist, onSurface = Navy,
    surfaceVariant = Color(0xFFC9D6E8), onSurfaceVariant = Color(0xFF43506E),
    outline = Color(0xFF66738F),
)
private val Dark = darkColorScheme(
    primary = Color(0xFF9DB6FF), onPrimary = Color(0xFF0E1B42),
    secondaryContainer = Color(0xFF2E3D66), onSecondaryContainer = Mist,
    tertiaryContainer = Color(0xFF574316), onTertiaryContainer = Color(0xFFFFEBC2),
    background = Color(0xFF141C31), onBackground = Mist,
    surface = Color(0xFF141C31), onSurface = Mist,
    surfaceVariant = Color(0xFF26324E), onSurfaceVariant = Color(0xFFBAC5DC),
    outline = Color(0xFF8A97B4),
)

val chartColor: Color
    @Composable get() = if (isSystemInDarkTheme()) Color(0xFF6F93F5) else Color(0xFF2F56C6)

@Composable
fun ScrollsitterTheme(content: @Composable () -> Unit) {
    MaterialTheme(if (isSystemInDarkTheme()) Dark else Light) {
        Surface(Modifier.fillMaxSize(), content = content)
    }
}
