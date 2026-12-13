package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

private val DroidShellColorScheme = darkColorScheme(
    primary = PhosphorEmerald,
    onPrimary = Color(0xFF04140B),
    primaryContainer = Color(0xFF0A3320),
    onPrimaryContainer = PhosphorEmerald,
    secondary = ElectricCyan,
    onSecondary = Color(0xFF04131D),
    secondaryContainer = Color(0xFF0E293D),
    onSecondaryContainer = ElectricCyan,
    tertiary = AmberSignal,
    onTertiary = Color(0xFF1F1402),
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = BorderSubtle,
    outlineVariant = Color(0xFF1E2736),
    error = CoralError,
    onError = Color(0xFF26060C),
    errorContainer = Color(0xFF3A121B),
    onErrorContainer = CoralError
)

private val DroidShellShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp)
)

@Composable
fun DroidShellTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DroidShellColorScheme,
        typography = Typography,
        shapes = DroidShellShapes,
        content = content
    )
}
