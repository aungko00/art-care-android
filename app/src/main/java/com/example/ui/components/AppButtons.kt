package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ArtCareLineHeightStyle
import com.example.ui.theme.ArtCarePlatformTextStyle
import com.example.ui.theme.NunitoBodyFamily
import com.example.ui.theme.isPureAscii

/**
 * Returns true when the active theme uses a dark background surface.
 */
@Composable
fun isArtDarkTheme(): Boolean = MaterialTheme.colorScheme.background.luminance() < 0.4f

/**
 * Soft-3D Embossed Pearl vertical fill gradient matched to Screenshot 1:
 * sculpted luminous white->cool-pearl on light themes, satin graphite on dark theme.
 */
fun soft3DFillBrush(
    isDark: Boolean,
    tint: Color? = null,
    tintStrength: Float = 0f,
    enabled: Boolean = true
): Brush {
    if (!enabled) {
        return if (isDark) {
            Brush.verticalGradient(listOf(Color(0xFF252A32), Color(0xFF1E2229)))
        } else {
            Brush.verticalGradient(listOf(Color(0xFFF0F2F5), Color(0xFFE6EAF0)))
        }
    }
    val baseTop = if (isDark) Color(0xFF353C48) else Color(0xFFFFFFFF)
    val baseBottom = if (isDark) Color(0xFF222731) else Color(0xFFECEFF4)
    val effectiveTint = if (tint != null && tintStrength > 0f) {
        val topMix = lerp(baseTop, tint, (tintStrength * 0.45f).coerceIn(0f, 0.25f))
        val bottomMix = lerp(baseBottom, tint, tintStrength.coerceIn(0f, 0.35f))
        listOf(topMix, bottomMix)
    } else {
        listOf(baseTop, baseBottom)
    }
    return Brush.verticalGradient(effectiveTint)
}

/**
 * Crisp sculpted bevel border highlight: bright white top specular edge fading to soft shadow rim.
 */
fun soft3DBorderBrush(
    isDark: Boolean,
    accent: Color? = null,
    accentStrength: Float = 0f
): Brush {
    val top = if (isDark) Color.White.copy(alpha = 0.24f) else Color(0xFFFFFFFF)
    val bottom = if (isDark) Color.Black.copy(alpha = 0.42f) else Color(0xFFCFD6E2)
    return if (accent != null && accentStrength > 0f) {
        Brush.verticalGradient(
            listOf(
                lerp(top, accent, (accentStrength * 0.5f).coerceIn(0f, 0.6f)),
                lerp(bottom, accent, accentStrength.coerceIn(0f, 0.85f))
            )
        )
    } else {
        Brush.verticalGradient(listOf(top, bottom))
    }
}

/**
 * Neutral soft border color for floating inset Settings row cards (no harsh straight theme line).
 */
@Composable
fun neutralRowBorderColor(): Color = if (isArtDarkTheme()) {
    Color(0xFF333A46)
} else {
    Color(0xFFE2E6EE)
}

@Composable
fun neutralRowSurfaceColor(): Color = if (isArtDarkTheme()) {
    Color(0xFF242A33)
} else {
    Color(0xFFFFFFFF)
}

/**
 * Reusable Soft-3D Embossed Pearl capsule/squircle/circle container matching Screenshot 1.
 */
@Composable
fun Soft3DPillSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(50),
    elevation: Dp = 6.dp,
    borderWidth: Dp = 1.5.dp,
    tint: Color? = null,
    tintStrength: Float = 0f,
    borderAccent: Color? = null,
    borderAccentStrength: Float = 0f,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    rippleColor: Color = MaterialTheme.colorScheme.onSurface,
    testTag: String? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isArtDarkTheme()

    Box(
        modifier = modifier
            .then(
                if (enabled && elevation > 0.dp) {
                    Modifier.shadow(
                        elevation = elevation,
                        shape = shape,
                        clip = false
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .background(
                brush = soft3DFillBrush(
                    isDark = isDark,
                    tint = tint,
                    tintStrength = tintStrength,
                    enabled = enabled
                ),
                shape = shape
            )
            .border(
                width = borderWidth,
                brush = soft3DBorderBrush(
                    isDark = isDark,
                    accent = borderAccent,
                    accentStrength = borderAccentStrength
                ),
                shape = shape
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        enabled = enabled,
                        indication = ripple(color = rippleColor),
                        interactionSource = null,
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            )
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        contentAlignment = Alignment.Center,
        content = content
    )
}

/**
 * Circular Soft-3D Embossed Pearl icon button matching Screenshot 1's 4th circular button,
 * preserving a strict 48.dp minimum interactive touch target.
 */
@Composable
fun Soft3DCircleIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    visualSize: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    iconTint: Color? = null,
    tint: Color? = null,
    tintStrength: Float = 0f,
    borderAccent: Color? = null,
    borderAccentStrength: Float = 0f,
    testTag: String? = null
) {
    val isDark = isArtDarkTheme()
    val effectiveTint = iconTint ?: if (isDark) Color(0xFFF2F4F8) else Color(0xFF1A1F27)

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(
                enabled = enabled,
                indication = ripple(bounded = false, radius = 24.dp, color = effectiveTint),
                interactionSource = null,
                onClick = onClick
            )
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        Soft3DPillSurface(
            modifier = Modifier.size(visualSize),
            shape = CircleShape,
            elevation = if (enabled) 6.dp else 0.dp,
            borderWidth = 1.4.dp,
            tint = tint,
            tintStrength = tintStrength,
            borderAccent = borderAccent,
            borderAccentStrength = borderAccentStrength,
            enabled = enabled
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (enabled) effectiveTint else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

/**
 * Compact Soft-3D value pill used for metadata badges like "8:30 PM", "ART", "5 min", "Allowed".
 */
@Composable
fun Soft3DValuePill(
    text: String,
    modifier: Modifier = Modifier,
    textColor: Color? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    accentTint: Color? = null,
    tintStrength: Float = 0f,
    borderAccent: Color? = null,
    borderAccentStrength: Float = 0f
) {
    val isDark = isArtDarkTheme()
    val fg = textColor ?: if (isDark) Color(0xFFF0F3F8) else Color(0xFF1B212A)

    Soft3DPillSurface(
        modifier = modifier.height(32.dp),
        shape = RoundedCornerShape(50),
        elevation = 5.dp,
        borderWidth = 1.25.dp,
        tint = accentTint,
        tintStrength = tintStrength,
        borderAccent = borderAccent,
        borderAccentStrength = borderAccentStrength
    ) {
        val textStyle = if (isPureAscii(text)) {
            MaterialTheme.typography.labelLarge.copy(
                fontFamily = NunitoBodyFamily,
                fontSize = 13.sp,
                lineHeight = 16.sp,
                platformStyle = ArtCarePlatformTextStyle,
                lineHeightStyle = ArtCareLineHeightStyle
            )
        } else {
            MaterialTheme.typography.labelLarge.copy(
                platformStyle = ArtCarePlatformTextStyle,
                lineHeightStyle = ArtCareLineHeightStyle
            )
        }
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = text,
                style = textStyle,
                color = fg,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            if (trailingIcon != null) {
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/**
 * Floating inset row card for Settings sections — eliminates harsh straight theme-colored divider lines
 * by giving each row its own crisp neutral rounded capsule separated by airy spacing.
 */
@Composable
fun SettingsInsetRowCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    shape: Shape = RoundedCornerShape(20.dp),
    testTag: String? = null,
    content: @Composable () -> Unit
) {
    val isDark = isArtDarkTheme()
    Surface(
        shape = shape,
        color = neutralRowSurfaceColor(),
        border = BorderStroke(1.dp, neutralRowBorderColor()),
        shadowElevation = if (isDark) 4.dp else 3.5.dp,
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .clip(shape)
                        .clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        content()
    }
}

/**
 * Primary action button styled as Screenshot 1's Soft-3D Embossed Pearl Pill:
 * glossy white->pearl bevel surface on light themes (satin graphite on dark),
 * lifted ambient shadow, and crisp high-contrast semantic icon & label inside.
 */
@Composable
fun ArtPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    fullWidth: Boolean = true,
    testTag: String? = null
) {
    val isDark = isArtDarkTheme()
    val hover = rememberHoverPressState(
        baseElevation = 6.dp,
        hoverElevation = 8.dp,
        hoverScale = 1.012f,
        pressScale = 0.975f
    )
    val shape = RoundedCornerShape(50)

    // Pick crisp foreground color from the requested container semantic color against pearl surface
    val accentFg = resolvePearlAccent(containerColor, isDark)
    val effectiveFg = if (enabled) accentFg else MaterialTheme.colorScheme.onSurfaceVariant

    Soft3DPillSurface(
        modifier = modifier
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
            .height(50.dp)
            .hoverScaleAndCursor(hover),
        shape = shape,
        elevation = if (enabled) hover.elevation else 0.dp,
        borderWidth = 1.6.dp,
        tint = if (enabled) accentFg else null,
        tintStrength = if (isDark) 0.08f else 0.045f,
        borderAccent = if (enabled) accentFg else null,
        borderAccentStrength = if (isDark) 0.22f else 0.14f,
        enabled = enabled && !isLoading,
        onClick = onClick,
        rippleColor = effectiveFg,
        testTag = testTag
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.2.dp,
                    color = effectiveFg
                )
                Spacer(modifier = Modifier.width(10.dp))
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = effectiveFg,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = effectiveFg,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Secondary action button styled as Screenshot 1's pure neutral Soft-3D Embossed Pearl Pill.
 */
@Composable
fun ArtSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    borderColor: Color = Color.Transparent,
    fullWidth: Boolean = true,
    testTag: String? = null
) {
    val isDark = isArtDarkTheme()
    val hover = rememberHoverPressState(
        baseElevation = 6.dp,
        hoverElevation = 9.dp,
        hoverScale = 1.012f,
        pressScale = 0.975f
    )
    val shape = RoundedCornerShape(50)
    val neutralInk = if (isDark) Color(0xFFF0F3F8) else Color(0xFF1A2029)
    val effectiveFg = if (enabled) neutralInk else MaterialTheme.colorScheme.onSurfaceVariant

    Soft3DPillSurface(
        modifier = modifier
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
            .height(48.dp)
            .hoverScaleAndCursor(hover),
        shape = shape,
        elevation = if (enabled) hover.elevation else 0.dp,
        borderWidth = 1.5.dp,
        enabled = enabled,
        onClick = onClick,
        rippleColor = effectiveFg,
        testTag = testTag
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = effectiveFg,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(7.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = effectiveFg,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Ensures high contrast for semantic icon/text rendered on top of the pearl pill surface
 * across all 5 light and dark themes.
 */
private fun resolvePearlAccent(sourceColor: Color, isDark: Boolean): Color {
    val lum = sourceColor.luminance()
    return if (isDark) {
        if (lum < 0.35f) lerp(sourceColor, Color.White, 0.55f) else sourceColor
    } else {
        if (lum > 0.45f) lerp(sourceColor, Color(0xFF10161F), 0.48f) else sourceColor
    }
}
