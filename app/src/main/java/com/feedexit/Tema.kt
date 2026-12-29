package com.feedexit

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Marinho = Color(0xFF26324A)
val Coral = Color(0xFFFF7A59)
val TextoNoMarinho = Color(0xFFC3CCDD)

private val Claro = lightColorScheme(
    primary = Color(0xFFB83F24),
    onPrimary = Color.White,
    background = Color(0xFFF3F5F9),
    onBackground = Color(0xFF161C29),
    surface = Color(0xFFF3F5F9),
    onSurface = Color(0xFF161C29),
    onSurfaceVariant = Color(0xFF566076),
    surfaceContainer = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainerHighest = Color(0xFFE4E8F0),
    outline = Color(0xFF7A859B),
    outlineVariant = Color(0x1A161C29),
)

private val Escuro = darkColorScheme(
    primary = Color(0xFFFF8F72),
    onPrimary = Color(0xFF3A1006),
    background = Color(0xFF0E121A),
    onBackground = Color(0xFFE8ECF4),
    surface = Color(0xFF0E121A),
    onSurface = Color(0xFFE8ECF4),
    onSurfaceVariant = Color(0xFFA3AEC2),
    surfaceContainer = Color(0xFF181F2D),
    surfaceContainerLow = Color(0xFF1D2535),
    surfaceContainerHighest = Color(0xFF2D3850),
    outline = Color(0xFF7F8BA3),
    outlineVariant = Color(0x1FE8ECF4),
)

@Composable
fun Tema(conteudo: @Composable () -> Unit) =
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Escuro else Claro, content = conteudo)
