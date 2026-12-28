package com.cacaofarm.assistant.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.cacaofarm.assistant.data.preferences.ThemeMode

private val LightColors = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = SecondaryGreenSoft,
    onPrimaryContainer = ForestGreenDark,
    secondary = SecondaryGreen,
    onSecondary = Color.White,
    secondaryContainer = HarvestGoldSoft,
    onSecondaryContainer = CacaoBrown,
    tertiary = CacaoBrown,
    onTertiary = Color.White,
    tertiaryContainer = CacaoBrownSoft,
    onTertiaryContainer = CacaoBrown,
    background = CreamBackground,
    onBackground = TextPrimaryLight,
    surface = SurfaceWhite,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = TextSecondaryLight,
    outline = OutlineWarm,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = ErrorRed
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7CB98C),
    onPrimary = Color(0xFF0C2A17),
    primaryContainer = ForestGreen,
    onPrimaryContainer = SecondaryGreenSoft,
    secondary = HarvestGold,
    onSecondary = Color(0xFF2B1C06),
    secondaryContainer = Color(0xFF453618),
    onSecondaryContainer = HarvestGoldSoft,
    tertiary = Color(0xFFD1A486),
    onTertiary = Color(0xFF2D1B10),
    tertiaryContainer = CacaoBrown,
    onTertiaryContainer = CacaoBrownSoft,
    background = DarkBackground,
    onBackground = TextPrimaryDark,
    surface = DarkSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = TextSecondaryDark,
    outline = DarkOutline,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

val CacaoShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CacaoFarmTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(
        colorScheme = if (useDark) DarkColors else LightColors,
        typography = CacaoTypography,
        shapes = CacaoShapes,
        content = content
    )
}
