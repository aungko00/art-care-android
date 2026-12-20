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
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AppThemeMode(
    val id: String,
    val isDarkDefault: Boolean,
    val swatchCanvas: Color,
    val swatchSurface: Color,
    val swatchPrimary: Color,
    val notifAccentArgb: Int
) {
    LIGHT_GRAY(
        id = "light_gray",
        isDarkDefault = false,
        swatchCanvas = LightGrayBackground,
        swatchSurface = CardWhite,
        swatchPrimary = SlatePrimary,
        notifAccentArgb = 0xFF2E343B.toInt()
    ),
    DARK_GRAPHITE(
        id = "dark_graphite",
        isDarkDefault = true,
        swatchCanvas = DarkBackground,
        swatchSurface = DarkSurface,
        swatchPrimary = DarkSilverPrimary,
        notifAccentArgb = 0xFF343A44.toInt()
    ),
    WARM_OLIVE(
        id = "warm_olive",
        isDarkDefault = false,
        swatchCanvas = OliveBackground,
        swatchSurface = CardWhite,
        swatchPrimary = OlivePrimary,
        notifAccentArgb = 0xFF585D43.toInt()
    ),
    SOFT_INDIGO(
        id = "soft_indigo",
        isDarkDefault = false,
        swatchCanvas = IndigoBackground,
        swatchSurface = CardWhite,
        swatchPrimary = IndigoPrimary,
        notifAccentArgb = 0xFF3949AB.toInt()
    ),
    CALM_TEAL(
        id = "calm_teal",
        isDarkDefault = false,
        swatchCanvas = TealBackground,
        swatchSurface = CardWhite,
        swatchPrimary = TealPrimary,
        notifAccentArgb = 0xFF0D7A72.toInt()
    ),
    SYSTEM_AUTO(
        id = "system_auto",
        isDarkDefault = false,
        swatchCanvas = Color(0xFFE4E6EB),
        swatchSurface = CardWhite,
        swatchPrimary = Color(0xFF4B5563),
        notifAccentArgb = 0xFF2E343B.toInt()
    );

    companion object {
        fun fromId(id: String?): AppThemeMode =
            entries.firstOrNull { it.id == id } ?: LIGHT_GRAY
    }
}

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

private val WarmOliveColorScheme = lightColorScheme(
    primary = OlivePrimary,
    onPrimary = Color.White,
    primaryContainer = OliveContainer,
    onPrimaryContainer = OliveInkPrimary,
    secondary = OliveDeep,
    onSecondary = Color.White,
    secondaryContainer = OliveContainerStrong,
    onSecondaryContainer = OliveInkPrimary,
    tertiary = OliveBright,
    onTertiary = Color.White,
    background = OliveBackground,
    onBackground = OliveInkPrimary,
    surface = CardWhite,
    onSurface = OliveInkPrimary,
    surfaceVariant = OliveSurfaceMuted,
    onSurfaceVariant = OliveInkSecondary,
    surfaceContainerLowest = CardWhite,
    surfaceContainerLow = Color(0xFFFAF9F5),
    surfaceContainer = OliveSurfaceMuted,
    surfaceContainerHigh = OliveContainer,
    surfaceContainerHighest = OliveContainerStrong,
    outline = Color(0xFFC5C0B0),
    outlineVariant = OliveOutline,
    error = Color(0xFF963B3B),
    onError = Color.White,
    errorContainer = Color(0xFFF7EAEA),
    onErrorContainer = Color(0xFF5D1F1F)
)

private val SoftIndigoColorScheme = lightColorScheme(
    primary = IndigoPrimary,
    onPrimary = Color.White,
    primaryContainer = IndigoContainer,
    onPrimaryContainer = IndigoDeep,
    secondary = IndigoDeep,
    onSecondary = Color.White,
    secondaryContainer = IndigoContainerStrong,
    onSecondaryContainer = IndigoInkPrimary,
    tertiary = IndigoBright,
    onTertiary = Color.White,
    background = IndigoBackground,
    onBackground = IndigoInkPrimary,
    surface = CardWhite,
    onSurface = IndigoInkPrimary,
    surfaceVariant = IndigoSurfaceMuted,
    onSurfaceVariant = IndigoInkSecondary,
    surfaceContainerLowest = CardWhite,
    surfaceContainerLow = Color(0xFFF8F9FD),
    surfaceContainer = IndigoSurfaceMuted,
    surfaceContainerHigh = IndigoContainer,
    surfaceContainerHighest = IndigoContainerStrong,
    outline = Color(0xFFC0C8E4),
    outlineVariant = IndigoOutline,
    error = Color(0xFF9B2F4A),
    onError = Color.White,
    errorContainer = Color(0xFFF8EAEF),
    onErrorContainer = Color(0xFF5F1A2C)
)

private val CalmTealColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = Color.White,
    primaryContainer = TealContainer,
    onPrimaryContainer = TealDeep,
    secondary = TealDeep,
    onSecondary = Color.White,
    secondaryContainer = TealContainerStrong,
    onSecondaryContainer = TealInkPrimary,
    tertiary = TealBright,
    onTertiary = Color.White,
    background = TealBackground,
    onBackground = TealInkPrimary,
    surface = CardWhite,
    onSurface = TealInkPrimary,
    surfaceVariant = TealSurfaceMuted,
    onSurfaceVariant = TealInkSecondary,
    surfaceContainerLowest = CardWhite,
    surfaceContainerLow = Color(0xFFF7FCFB),
    surfaceContainer = TealSurfaceMuted,
    surfaceContainerHigh = TealContainer,
    surfaceContainerHighest = TealContainerStrong,
    outline = Color(0xFFB4D0CC),
    outlineVariant = TealOutline,
    error = Color(0xFF963442),
    onError = Color.White,
    errorContainer = Color(0xFFF7ECEE),
    onErrorContainer = Color(0xFF5F1E28)
)

private val ArtCareShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

fun resolveIsDark(themeMode: AppThemeMode, systemDark: Boolean): Boolean = when (themeMode) {
    AppThemeMode.DARK_GRAPHITE -> true
    AppThemeMode.SYSTEM_AUTO -> systemDark
    else -> false
}

@Composable
fun ArtCareTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT_GRAY,
    isMyanmar: Boolean = true,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val colorScheme: ColorScheme
    val statusPalette: StatusPalette

    when (themeMode) {
        AppThemeMode.LIGHT_GRAY -> {
            colorScheme = LightGrayColorScheme
            statusPalette = LightStatusPalette
        }
        AppThemeMode.DARK_GRAPHITE -> {
            colorScheme = DarkGrayColorScheme
            statusPalette = DarkStatusPalette
        }
        AppThemeMode.WARM_OLIVE -> {
            colorScheme = WarmOliveColorScheme
            statusPalette = OliveStatusPalette
        }
        AppThemeMode.SOFT_INDIGO -> {
            colorScheme = SoftIndigoColorScheme
            statusPalette = IndigoStatusPalette
        }
        AppThemeMode.CALM_TEAL -> {
            colorScheme = CalmTealColorScheme
            statusPalette = TealStatusPalette
        }
        AppThemeMode.SYSTEM_AUTO -> {
            if (systemDark) {
                colorScheme = DarkGrayColorScheme
                statusPalette = DarkStatusPalette
            } else {
                colorScheme = LightGrayColorScheme
                statusPalette = LightStatusPalette
            }
        }
    }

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
