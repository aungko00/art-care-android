package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Shared hover, focus, and press feedback state for tactile button/card micro-interactions.
 * Works smoothly across pointer devices (mouse/trackpad/tablet) and touchscreens.
 */
data class InteractiveVisualState(
    val interactionSource: MutableInteractionSource,
    val isHovered: Boolean,
    val isPressed: Boolean,
    val isFocused: Boolean,
    val scale: Float,
    val elevation: Dp,
    val borderColor: Color
)

@Composable
fun rememberHoverPressState(
    baseElevation: Dp = 0.dp,
    hoverElevation: Dp = 6.dp,
    hoverScale: Float = 1.02f,
    pressScale: Float = 0.965f,
    baseBorderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    hoverBorderColor: Color = MaterialTheme.colorScheme.primary
): InteractiveVisualState {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()

    val targetScale = when {
        isPressed -> pressScale
        isHovered || isFocused -> hoverScale
        else -> 1f
    }
    val scale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "hover_press_scale"
    )

    val targetElevation = when {
        isPressed -> baseElevation
        isHovered || isFocused -> hoverElevation
        else -> baseElevation
    }
    val elevation by animateDpAsState(
        targetValue = targetElevation,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "hover_press_elevation"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isHovered || isPressed || isFocused) hoverBorderColor else baseBorderColor,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "hover_border_color"
    )

    return InteractiveVisualState(
        interactionSource = interactionSource,
        isHovered = isHovered,
        isPressed = isPressed,
        isFocused = isFocused,
        scale = scale,
        elevation = elevation,
        borderColor = borderColor
    )
}

fun Modifier.hoverScaleAndCursor(state: InteractiveVisualState): Modifier = this
    .pointerHoverIcon(PointerIcon.Hand)
    .graphicsLayer {
        scaleX = state.scale
        scaleY = state.scale
    }

fun InteractiveVisualState.animatedBorder(width: Dp = 1.dp): BorderStroke =
    BorderStroke(if (isHovered || isPressed || isFocused) width + 0.5.dp else width, borderColor)
