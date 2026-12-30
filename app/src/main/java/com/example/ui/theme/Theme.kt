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
    primary = MintPrimaryDark,               // Color(0xFF4ADE80) - Vibrant mint green
    onPrimary = Color(0xFF052E16),           // Deep contrast text on primary
    primaryContainer = Color(0xFF14532D),    // Deep emerald container
    onPrimaryContainer = Color(0xFFDCFCE7),  // Mint text
    secondary = TealSecondaryDark,           // Color(0xFF2DD4BF) - Crisp teal mint
    onSecondary = Color(0xFF042F2E),
    secondaryContainer = TealSecondaryContainerDark,  // Color(0xFF114B46)
    onSecondaryContainer = TealOnSecondaryContainerDark, // Color(0xFFCCFBF1)
    tertiary = HarvestAmberDark,             // Color(0xFFFBBF24) - Harvest gold
    onTertiary = Color(0xFF451A03),
    tertiaryContainer = HarvestAmberContainerDark, // Color(0xFF78350F)
    onTertiaryContainer = HarvestOnAmberContainerDark, // Color(0xFFFEF3C7)
    background = DarkVelvetBg,               // Color(0xFF0D1C12)
    surface = DarkSurfaceElevated,           // Color(0xFF162B1E)
    onBackground = Color(0xFFF0FDF4),
    onSurface = Color(0xFFF0FDF4),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFF9CA3AF),
    outline = DarkBorder
  )

private val LightColorScheme =
  lightColorScheme(
    primary = DeepPinePrimary,               // Color(0xFF1B6D32) - Rich emerald green
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE8F5E9),    // Crisp soft mint container
    onPrimaryContainer = Color(0xFF052E16),    // Deep forest text
    secondary = SageSecondaryLight,          // Color(0xFF0F766E) - Deep teal-sage
    onSecondary = Color.White,
    secondaryContainer = SageSecondaryContainerLight,  // Color(0xFFE0F2EC)
    onSecondaryContainer = SageOnSecondaryContainerLight,// Color(0xFF042F2E)
    tertiary = HarvestAmberLight,            // Color(0xFFD97706) - Harvest amber
    onTertiary = Color.White,
    tertiaryContainer = HarvestAmberContainerLight,   // Color(0xFFFEF3C7)
    onTertiaryContainer = HarvestOnAmberContainerLight, // Color(0xFF78350F)
    background = LightLinenBg,               // Color(0xFFF8FAF7)
    onBackground = TextEarthyPrimary,
    surface = LightSurface,
    onSurface = TextEarthyPrimary,
    surfaceVariant = LightLinenVariant,
    onSurfaceVariant = TextEarthySecondary,
    outline = LightBorder
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  isIndianLanguage: Boolean = true,
  // Disable dynamic color by default to preserve the custom Professional Polish theme branding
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

  val selectedTypography = if (isIndianLanguage) IndianLanguageTypography else EnglishTypography

  MaterialTheme(colorScheme = colorScheme, typography = selectedTypography, content = content)
}
