package com.example.ui.theme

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

private val DarkColorScheme =
  darkColorScheme(
    primary = LogiPurplePrimaryDark,
    secondary = LogiPurpleSecondaryDark,
    tertiary = LogiPurpleTertiaryDark,
    background = LogiBackgroundDark,
    surface = LogiSurfaceDark,
    onPrimary = Color(0xFF21005D),
    onSecondary = Color(0xFF21005D),
    onTertiary = Color(0xFF21005D),
    onBackground = LogiTextLight,
    onSurface = LogiTextLight,
    primaryContainer = LogiPurpleContainerDark,
    onPrimaryContainer = LogiTextLight
  )

private val LightColorScheme =
  lightColorScheme(
    primary = LogiPurplePrimary,
    secondary = LogiPurpleSecondary,
    tertiary = LogiPurpleTertiary,
    background = LogiBackgroundLight,
    surface = LogiSurfaceLight,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = LogiTextDark,
    onSurface = LogiTextDark,
    primaryContainer = LogiPurpleContainerLight,
    onPrimaryContainer = Color(0xFF21005D),
    surfaceVariant = LogiPurpleContainerLightAlt
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Disable dynamicColor by default to guarantee our Gorgeous Polish theme is used
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
