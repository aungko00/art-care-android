package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * Refined modern tactile button with crisp rounded rectangle silhouette (16.dp),
 * soft top-to-bottom depth gradient, subtle shadow elevation, and smooth hover/press scale.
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
    val hover = rememberHoverPressState(
        baseElevation = 4.dp,
        hoverElevation = 8.dp,
        hoverScale = 1.01f,
        pressScale = 0.97f
    )
    val shape = RoundedCornerShape(16.dp)
    val activeTop = if (enabled) {
        containerColor.copy(alpha = 0.92f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val activeBottom = if (enabled) {
        containerColor
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val effectiveFg = if (enabled) contentColor else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        modifier = modifier
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
            .heightIn(min = 52.dp)
            .hoverScaleAndCursor(hover)
            .clip(shape)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        shape = shape,
        color = Color.Transparent,
        shadowElevation = if (enabled) hover.elevation else 0.dp,
        border = if (enabled) BorderStroke(0.5.dp, Color.White.copy(alpha = 0.22f)) else null
    ) {
        Box(
            modifier = Modifier
                .background(Brush.verticalGradient(colors = listOf(activeTop, activeBottom)))
                .clickable(
                    enabled = enabled && !isLoading,
                    interactionSource = hover.interactionSource,
                    indication = ripple(color = contentColor),
                    onClick = onClick
                )
                .padding(horizontal = 20.dp, vertical = 13.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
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
                    style = MaterialTheme.typography.titleSmall,
                    color = effectiveFg,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Clean secondary tonal button with matching 16.dp geometry, high-contrast ink,
 * and subtle hairline stroke for crisp clarity on light and dark themes.
 */
@Composable
fun ArtSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    fullWidth: Boolean = true,
    testTag: String? = null
) {
    val hover = rememberHoverPressState(
        baseElevation = 0.dp,
        hoverElevation = 2.dp,
        hoverScale = 1.01f,
        pressScale = 0.97f
    )
    val shape = RoundedCornerShape(16.dp)
    val effectiveFg = if (enabled) contentColor else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        modifier = modifier
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
            .heightIn(min = 48.dp)
            .hoverScaleAndCursor(hover)
            .clip(shape)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        shape = shape,
        color = if (enabled) containerColor else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.2.dp, if (enabled) borderColor else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(
            modifier = Modifier
                .clickable(
                    enabled = enabled,
                    interactionSource = hover.interactionSource,
                    indication = ripple(color = contentColor),
                    onClick = onClick
                )
                .padding(horizontal = 16.dp, vertical = 11.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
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
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge,
                    color = effectiveFg,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
