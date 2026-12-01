package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

data class AxiomExtendedColors(
    val streak: Color,
    val streakContainer: Color,
    val onStreakContainer: Color,
    val mastery: Color,
    val masteryContainer: Color,
    val onMasteryContainer: Color,
    val hairline: Color
)

val LocalAxiomColors = staticCompositionLocalOf {
    AxiomExtendedColors(
        streak = AmberStreakLight,
        streakContainer = AmberContainerLight,
        onStreakContainer = OnAmberContainerLight,
        mastery = EmeraldMasteryLight,
        masteryContainer = EmeraldContainerLight,
        onMasteryContainer = OnEmeraldContainerLight,
        hairline = HairlineLight
    )
}

private val AxiomLightColorScheme: ColorScheme = lightColorScheme(
    primary = CobaltLight,
    onPrimary = Color.White,
    primaryContainer = CobaltContainerLight,
    onPrimaryContainer = OnCobaltContainerLight,
    secondary = AmberStreakLight,
    onSecondary = Color.White,
    secondaryContainer = AmberContainerLight,
    onSecondaryContainer = OnAmberContainerLight,
    tertiary = EmeraldMasteryLight,
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainerLight,
    onTertiaryContainer = OnEmeraldContainerLight,
    background = PaperLight,
    onBackground = InkPrimaryLight,
    surface = SurfaceLight,
    onSurface = InkPrimaryLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = InkSecondaryLight,
    outline = HairlineLight,
    outlineVariant = HairlineLight,
    error = CrimsonErrorLight,
    onError = Color.White,
    errorContainer = CrimsonContainerLight
)

private val AxiomDarkColorScheme: ColorScheme = darkColorScheme(
    primary = CobaltDark,
    onPrimary = Color(0xFF0C1838),
    primaryContainer = CobaltContainerDark,
    onPrimaryContainer = OnCobaltContainerDark,
    secondary = AmberStreakDark,
    onSecondary = Color(0xFF331405),
    secondaryContainer = AmberContainerDark,
    onSecondaryContainer = OnAmberContainerDark,
    tertiary = EmeraldMasteryDark,
    onTertiary = Color(0xFF07291A),
    tertiaryContainer = EmeraldContainerDark,
    onTertiaryContainer = OnEmeraldContainerDark,
    background = ObsidianDark,
    onBackground = InkPrimaryDark,
    surface = SurfaceDark,
    onSurface = InkPrimaryDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = InkSecondaryDark,
    outline = HairlineDark,
    outlineVariant = HairlineDark,
    error = CrimsonErrorDark,
    onError = Color(0xFF330B0B),
    errorContainer = CrimsonContainerDark
)

val AxiomShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AxiomTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (isDark) AxiomDarkColorScheme else AxiomLightColorScheme
    val extendedColors = if (isDark) {
        AxiomExtendedColors(
            streak = AmberStreakDark,
            streakContainer = AmberContainerDark,
            onStreakContainer = OnAmberContainerDark,
            mastery = EmeraldMasteryDark,
            masteryContainer = EmeraldContainerDark,
            onMasteryContainer = OnEmeraldContainerDark,
            hairline = HairlineDark
        )
    } else {
        AxiomExtendedColors(
            streak = AmberStreakLight,
            streakContainer = AmberContainerLight,
            onStreakContainer = OnAmberContainerLight,
            mastery = EmeraldMasteryLight,
            masteryContainer = EmeraldContainerLight,
            onMasteryContainer = OnEmeraldContainerLight,
            hairline = HairlineLight
        )
    }

    CompositionLocalProvider(LocalAxiomColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AxiomTypography,
            shapes = AxiomShapes,
            content = content
        )
    }
}
