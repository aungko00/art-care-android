package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightGrayColorScheme = lightColorScheme(
    primary = SlatePrimary,
    onPrimary = Color.White,
    primaryContainer = GrayContainer,
    onPrimaryContainer = OnGrayContainer,
    secondary = SlateDeep,
    onSecondary = Color.White,
    secondaryContainer = GrayContainerStrong,
    onSecondaryContainer = InkPrimary,
    tertiary = SlateBright,
    onTertiary = Color.White,
    background = LightGrayBackground,
    onBackground = InkPrimary,
    surface = CardWhite,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = CardWhite,
    surfaceContainerLow = Color(0xFFFAFBFB),
    surfaceContainer = SurfaceMuted,
    surfaceContainerHigh = SurfaceHigh,
    surfaceContainerHighest = GrayContainerStrong,
    outline = OutlineStrong,
    outlineVariant = OutlineSoft,
    error = Color(0xFF913241),
    onError = Color.White,
    errorContainer = Color(0xFFF6ECEE),
    onErrorContainer = Color(0xFF621D28)
)

private val DarkGrayColorScheme = darkColorScheme(
    primary = DarkSilverPrimary,
    onPrimary = DarkOnSilverPrimary,
    primaryContainer = DarkGrayContainer,
    onPrimaryContainer = DarkOnGrayContainer,
    secondary = Color(0xFFBEC5CE),
    onSecondary = Color(0xFF191C21),
    secondaryContainer = DarkSurfaceHigh,
    onSecondaryContainer = DarkInkPrimary,
    tertiary = Color(0xFFA0A8B3),
    onTertiary = Color(0xFF191C21),
    background = DarkBackground,
    onBackground = DarkInkPrimary,
    surface = DarkSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkSurfaceMuted,
    onSurfaceVariant = DarkInkSecondary,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceMuted,
    surfaceContainerHigh = DarkSurfaceHigh,
    surfaceContainerHighest = Color(0xFF333944),
    outline = DarkOutline,
    outlineVariant = Color(0xFF282D35),
    error = Color(0xFFE5A4AF),
    onError = Color(0xFF3B1219),
    errorContainer = Color(0xFF321B20),
    onErrorContainer = Color(0xFFF6ECEE)
)

private val ArtCareShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ArtCareTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    isMyanmar: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkGrayColorScheme else LightGrayColorScheme
    val statusPalette = if (darkTheme) DarkStatusPalette else LightStatusPalette

    CompositionLocalProvider(LocalStatusPalette provides statusPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = artCareTypography(isMyanmar = isMyanmar),
            shapes = ArtCareShapes,
            content = content
        )
    }
}

val MaterialTheme.statusColors: StatusPalette
    @Composable
    @ReadOnlyComposable
    get() = LocalStatusPalette.current
