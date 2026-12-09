package com.example.ucp_2.ui.theme

import android.app.Activity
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

private val DarkColorScheme = darkColorScheme(
    primary = Green80,
    onPrimary = GreenGelap,
    primaryContainer = Green40,
    onPrimaryContainer = GreenMuda,
    secondary = Brown80,
    onSecondary = BrownGelap,
    secondaryContainer = BrownSedang,
    onSecondaryContainer = BrownMuda,
    tertiary = Amber80,
    onTertiary = AmberGelap
)

private val LightColorScheme = lightColorScheme(
    primary = Green40,
    onPrimary = Color.White,
    primaryContainer = GreenMuda,
    onPrimaryContainer = GreenGelap,
    secondary = Brown40,
    onSecondary = Color.White,
    secondaryContainer = BrownMuda,
    onSecondaryContainer = BrownGelap,
    tertiary = Amber40,
    onTertiary = AmberGelap
)

@Composable
fun UCP_2Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}