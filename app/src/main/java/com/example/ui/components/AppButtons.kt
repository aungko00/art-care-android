package com.example.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * Clean flat-modern Material 3 primary button: solid theme color, 14.dp corners,
 * zero white sheen border, crisp ripple, and subtle interactive elevation.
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
        baseElevation = 1.dp,
        hoverElevation = 3.dp,
        hoverScale = 1.008f,
        pressScale = 0.98f
    )
    val shape = RoundedCornerShape(14.dp)
    val effectiveBg = if (enabled) containerColor else MaterialTheme.colorScheme.surfaceVariant
    val effectiveFg = if (enabled) contentColor else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        modifier = modifier
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
            .heightIn(min = 50.dp)
            .hoverScaleAndCursor(hover)
            .clip(shape)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        shape = shape,
        color = effectiveBg,
        contentColor = effectiveFg,
        shadowElevation = if (enabled) hover.elevation else 0.dp
    ) {
        Box(
            modifier = Modifier
                .clickable(
                    enabled = enabled && !isLoading,
                    interactionSource = hover.interactionSource,
                    indication = ripple(color = effectiveFg),
                    onClick = onClick
                )
                .padding(horizontal = 18.dp, vertical = 12.dp),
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
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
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

/**
 * Clean tonal Material 3 secondary button matched to the active theme palette
 * (primaryContainer / onPrimaryContainer), with matching 14.dp geometry.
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
    val hover = rememberHoverPressState(
        baseElevation = 0.dp,
        hoverElevation = 1.dp,
        hoverScale = 1.008f,
        pressScale = 0.98f
    )
    val shape = RoundedCornerShape(14.dp)
    val effectiveBg = if (enabled) containerColor else MaterialTheme.colorScheme.surfaceVariant
    val effectiveFg = if (enabled) contentColor else MaterialTheme.colorScheme.onSurfaceVariant
    val effectiveBorder = if (enabled && borderColor != Color.Transparent) {
        BorderStroke(1.dp, borderColor)
    } else {
        null
    }

    Surface(
        modifier = modifier
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
            .heightIn(min = 48.dp)
            .hoverScaleAndCursor(hover)
            .clip(shape)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        shape = shape,
        color = effectiveBg,
        contentColor = effectiveFg,
        border = effectiveBorder
    ) {
        Box(
            modifier = Modifier
                .clickable(
                    enabled = enabled,
                    interactionSource = hover.interactionSource,
                    indication = ripple(color = effectiveFg),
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
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
