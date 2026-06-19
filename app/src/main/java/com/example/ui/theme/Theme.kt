package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = VarnikaAccentSage,
    onPrimary = VarnikaPrimaryBg,
    secondary = VarnikaAccentCream,
    onSecondary = VarnikaPrimaryBg,
    tertiary = VarnikaGold,
    onTertiary = VarnikaPrimaryBg,
    background = VarnikaPrimaryBg,
    onBackground = VarnikaTextOffWhite,
    surface = VarnikaSecondaryBg,
    onSurface = VarnikaTextOffWhite,
    surfaceVariant = VarnikaSurfaceVariant,
    onSurfaceVariant = VarnikaTextOffWhite,
    outline = VarnikaTextMuted
  )

private val LightColorScheme = DarkColorScheme // Forced dark luxury theme as requested by user

@Composable
fun VarnikaTheme(
  content: @Composable () -> Unit,
) {
  // Forced Dark Luxury Color scheme to respect the premium '#2F261F' background target.
  val colorScheme = DarkColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}

// Keep a backward compatible alias in case of references
@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = true,
  content: @Composable () -> Unit,
) {
  VarnikaTheme(content = content)
}
