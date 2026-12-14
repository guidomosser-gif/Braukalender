package com.braukalender.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val BrauLight = lightColorScheme(
    primary = Color(0xFF6D4C41),
    onPrimary = Color.White,
    secondary = Color(0xFFFFB300),
    onSecondary = Color.Black,
    tertiary = Color(0xFF4E342E)
)

private val BrauDark = darkColorScheme(
    primary = Color(0xFFD7A88E),
    onPrimary = Color.Black,
    secondary = Color(0xFFFFB300),
    onSecondary = Color.Black,
    tertiary = Color(0xFFBCAAA4)
)

@Composable
fun BraukalenderTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> BrauDark
        else -> BrauLight
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}
