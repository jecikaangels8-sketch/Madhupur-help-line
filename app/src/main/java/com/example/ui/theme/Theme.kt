package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val RoktosebaLightColorScheme =
  lightColorScheme(
    primary = MedicalCrimson,
    onPrimary = Color.White,
    primaryContainer = MedicalRoseSoft,
    onPrimaryContainer = MedicalCrimsonDark,
    secondary = MedicalCrimsonLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFF0F0),
    onSecondaryContainer = InkPrimary,
    tertiary = AvailableGreen,
    onTertiary = Color.White,
    tertiaryContainer = AvailableGreenSoft,
    onTertiaryContainer = AvailableGreen,
    background = MedicalRoseTint,
    onBackground = InkPrimary,
    surface = MedicalSurfaceWhite,
    onSurface = InkPrimary,
    surfaceVariant = Color(0xFFFAF0F0),
    onSurfaceVariant = InkSecondary,
    outline = MedicalBorderSoft,
    outlineVariant = MedicalDivider,
    error = UrgencyCriticalBg,
    onError = Color.White,
  )

private val RoktosebaShapes =
  Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun RoktosebaTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = RoktosebaLightColorScheme,
    typography = RoktosebaTypography,
    shapes = RoktosebaShapes,
    content = content,
  )
}
