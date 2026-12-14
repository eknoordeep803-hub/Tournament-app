package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class ArenaExtendedColors(
    val gold: Color = TrophyGold,
    val goldContainer: Color = TrophyGoldContainer,
    val emerald: Color = VictoryEmerald,
    val emeraldContainer: Color = VictoryEmeraldContainer,
    val cyan: Color = CyberCyan,
    val subtleBorder: Color = ArenaOutline,
    val mutedText: Color = TextMuted
)

val LocalArenaColors = staticCompositionLocalOf { ArenaExtendedColors() }

private val ArenaDarkColorScheme = darkColorScheme(
    primary = BooyahOrange,
    onPrimary = Color(0xFF1A0900),
    primaryContainer = BooyahOrangeContainer,
    onPrimaryContainer = Color(0xFFFFD8C4),
    secondary = TrophyGold,
    onSecondary = Color(0xFF1C1300),
    secondaryContainer = TrophyGoldContainer,
    onSecondaryContainer = Color(0xFFFFE5A3),
    tertiary = VictoryEmerald,
    onTertiary = Color(0xFF002116),
    tertiaryContainer = VictoryEmeraldContainer,
    onTertiaryContainer = Color(0xFF9DFCE0),
    background = ArenaObsidian,
    onBackground = TextPrimary,
    surface = ArenaSurface,
    onSurface = TextPrimary,
    surfaceVariant = ArenaSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainer = ArenaSurfaceElevated,
    surfaceContainerHigh = ArenaSurfaceHigh,
    outline = ArenaOutline,
    outlineVariant = Color(0xFF222A3D),
    error = CrimsonAlert,
    onError = Color(0xFF260008),
    errorContainer = CrimsonAlertContainer,
    onErrorContainer = Color(0xFFFFCCD5)
)

private val ArenaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BooyahArenaTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalArenaColors provides ArenaExtendedColors()) {
        MaterialTheme(
            colorScheme = ArenaDarkColorScheme,
            typography = ArenaTypography,
            shapes = ArenaShapes,
            content = content
        )
    }
}
