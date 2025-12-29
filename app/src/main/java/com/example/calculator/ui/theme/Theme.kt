package com.example.calculator.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = PaleYellow,
    secondary = SoftOrange,
    tertiary = LeafGreen,
    background = MidnightBlue,
    surface = DeepTeal,
    onPrimary = MidnightBlue,
    onSecondary = MidnightBlue,
    onBackground = MistGray,
    onSurface = MistGray
)

private val LightColorScheme = lightColorScheme(
    primary = DeepTeal,
    secondary = SoftOrange,
    tertiary = LeafGreen,
    background = MistGray,
    surface = ColorWhite,
    onPrimary = MistGray,
    onSecondary = MistGray,
    onBackground = MidnightBlue,
    onSurface = MidnightBlue
)

private val ColorWhite = androidx.compose.ui.graphics.Color.White

@Composable
fun CalculatorTheme(
    useDarkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (useDarkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
