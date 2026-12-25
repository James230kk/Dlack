package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DlackRose
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Centralized 120Hz-friendly spring and easing curves used across Dlack.
 * All visual motion uses GPU-composited graphicsLayer properties wherever possible.
 */
object DlackMotion {
    val FluidEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
    val CrispOutEasing = FastOutSlowInEasing

    val SnappySpring = spring<Float>(
        dampingRatio = 0.72f,
        stiffness = 480f,
    )

    val GentleSpring = spring<Float>(
        dampingRatio = 0.82f,
        stiffness = 280f,
    )

    val BouncySpring = spring<Float>(
        dampingRatio = 0.44f,
        stiffness = 380f,
    )

    val LiquidLeadSpring = spring<Float>(
        dampingRatio = 0.68f,
        stiffness = 340f,
    )

    val LiquidTrailSpring = spring<Float>(
        dampingRatio = 0.54f,
        stiffness = 165f,
    )

    const val StandardDurationMs = 260
    const val QuickDurationMs = 180
}

/**
 * Tactile press-down scale modifier using GPU graphicsLayer for silky 120Hz feedback.
 */
fun Modifier.pressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.94f,
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = if (isPressed) {
            tween(durationMillis = 90, easing = DlackMotion.CrispOutEasing)
        } else {
            DlackMotion.BouncySpring
        },
        label = "pressScale",
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Subtle one-shot GPU-accelerated entrance animation for cards, messages, and headers.
 */
@Composable
fun AnimatedEntranceItem(
    itemKey: Any,
    modifier: Modifier = Modifier,
    delayMillis: Int = 0,
    offsetY: Dp = 18.dp,
    initialScale: Float = 0.96f,
    content: @Composable () -> Unit,
) {
    val progress = remember(itemKey) { Animatable(0f) }
    LaunchedEffect(itemKey) {
        if (delayMillis > 0) delay(delayMillis.toLong())
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.80f,
                stiffness = 310f,
            ),
        )
    }
    Box(
        modifier = modifier.graphicsLayer {
            val p = progress.value.coerceIn(0f, 1.08f)
            alpha = progress.value.coerceIn(0f, 1f)
            translationY = (1f - p) * offsetY.toPx()
            val s = initialScale + (1f - initialScale) * p
            scaleX = s
            scaleY = s
        },
    ) {
        content()
    }
}

/**
 * Spring slide + fade + pop animation tailored for chat bubbles (sent & received).
 */
@Composable
fun AnimatedMessageBubble(
    messageKey: Any,
    isOutgoing: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val progress = remember(messageKey) { Animatable(0f) }
    LaunchedEffect(messageKey) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.70f,
                stiffness = 360f,
            ),
        )
    }
    Box(
        modifier = modifier.graphicsLayer {
            val p = progress.value
            val clamped = p.coerceIn(0f, 1f)
            alpha = clamped
            translationY = (1f - p) * 26.dp.toPx()
            val dir = if (isOutgoing) 1f else -1f
            translationX = (1f - p) * 18.dp.toPx() * dir
            val s = 0.88f + 0.12f * p
            scaleX = s
            scaleY = s
        },
    ) {
        content()
    }
}

/**
 * Rolling odometer-style animated counter for likes and comments.
 */
@Composable
fun RollingCounterText(
    count: Long,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        targetState = count,
        transitionSpec = {
            val up = targetState >= initialState
            val enter = slideInVertically(
                animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
            ) { height -> if (up) height else -height } + fadeIn(tween(150))
            val exit = slideOutVertically(
                animationSpec = tween(160, easing = DlackMotion.FluidEasing),
            ) { height -> if (up) -height else height } + fadeOut(tween(120))
            enter togetherWith exit
        },
        modifier = modifier,
        label = "rollingCounter",
    ) { value ->
        Text(
            text = value.toString(),
            style = style,
            color = color,
        )
    }
}

/**
 * Floating spring heart burst triggered by double-tapping a post or reel.
 */
@Composable
fun HeartBurstOverlay(
    trigger: Int,
    modifier: Modifier = Modifier,
    heartSize: Dp = 88.dp,
    tint: Color = DlackRose,
) {
    if (trigger <= 0) return

    val scale = remember(trigger) { Animatable(0.2f) }
    val alpha = remember(trigger) { Animatable(0f) }
    val rise = remember(trigger) { Animatable(0f) }
    val tilt = remember(trigger) {
        if (trigger % 2 == 0) -10f else 10f
    }

    LaunchedEffect(trigger) {
        alpha.snapTo(0.95f)
        launch {
            scale.animateTo(
                targetValue = 1.18f,
                animationSpec = spring(
                    dampingRatio = 0.36f,
                    stiffness = 380f,
                ),
            )
            delay(180)
            scale.animateTo(1.45f, tween(280, easing = DlackMotion.FluidEasing))
        }
        launch {
            rise.animateTo(
                targetValue = -34f,
                animationSpec = tween(680, easing = DlackMotion.FluidEasing),
            )
        }
        delay(290)
        alpha.animateTo(0f, tween(340, easing = DlackMotion.FluidEasing))
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.Favorite,
            contentDescription = null,
            tint = Color.White.copy(alpha = (alpha.value * 0.35f).coerceIn(0f, 1f)),
            modifier = Modifier
                .size(heartSize + 10.dp)
                .offset(y = rise.value.dp)
                .graphicsLayer {
                    scaleX = scale.value * 1.06f
                    scaleY = scale.value * 1.06f
                    rotationZ = tilt
                },
        )
        Icon(
            imageVector = Icons.Filled.Favorite,
            contentDescription = null,
            tint = tint.copy(alpha = alpha.value.coerceIn(0f, 1f)),
            modifier = Modifier
                .size(heartSize)
                .offset(y = rise.value.dp)
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                    rotationZ = tilt
                },
        )
    }
}

/**
 * Reusable pop-in wrapper for icons (e.g. Like Heart / Bookmark / Tab Icon).
 */
@Composable
fun BouncyIconScale(
    active: Boolean,
    modifier: Modifier = Modifier,
    activeScale: Float = 1.24f,
    content: @Composable () -> Unit,
) {
    val scale = remember { Animatable(1f) }
    LaunchedEffect(active) {
        if (active) {
            scale.snapTo(0.76f)
            scale.animateTo(
                targetValue = activeScale,
                animationSpec = spring(dampingRatio = 0.40f, stiffness = 500f),
            )
            scale.animateTo(
                targetValue = 1.08f,
                animationSpec = spring(dampingRatio = 0.55f, stiffness = 360f),
            )
        } else {
            scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 400f))
        }
    }
    Box(
        modifier = modifier.graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
        },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
