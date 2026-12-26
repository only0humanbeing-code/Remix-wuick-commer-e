package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

/**
 * Shared silky deceleration easing matching DMart Ready / native iOS-style push & pop slides.
 */
val SlideNavEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

/**
 * Adds a left-edge finger-tracking horizontal swipe-to-go-back gesture.
 * Only captures drags that begin inside [edgeWidth] on the left edge so horizontal
 * chip strips, carousels, and vertical scrolling are never disturbed.
 */
fun Modifier.edgeSwipeBack(
    enabled: Boolean = true,
    edgeWidth: Dp = 28.dp,
    onBack: () -> Unit
): Modifier = composed {
    if (!enabled) return@composed this

    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val edgeWidthPx = with(density) { edgeWidth.toPx() }
    val touchSlopPx = with(density) { 10.dp.toPx() }
    val offsetX = remember { Animatable(0f) }
    var containerWidthPx by remember { mutableFloatStateOf(0f) }

    this
        .onSizeChanged { size ->
            containerWidthPx = size.width.toFloat()
        }
        .graphicsLayer {
            translationX = offsetX.value
        }
        .pointerInput(enabled, edgeWidthPx) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                if (down.position.x > edgeWidthPx) return@awaitEachGesture

                var totalDx = 0f
                var totalDy = 0f
                var isDraggingBack = false
                val startTime = System.currentTimeMillis()

                while (true) {
                    val event = awaitPointerEvent()
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    if (!change.pressed) {
                        if (isDraggingBack) {
                            val elapsedMs = (System.currentTimeMillis() - startTime).coerceAtLeast(1L)
                            val avgVelocityPxPerSec = (offsetX.value / elapsedMs) * 1000f
                            val width = containerWidthPx.coerceAtLeast(1f)
                            val shouldPop = offsetX.value > width * 0.28f || avgVelocityPxPerSec > 900f
                            scope.launch {
                                if (shouldPop) {
                                    offsetX.animateTo(
                                        targetValue = width,
                                        animationSpec = tween(durationMillis = 190, easing = SlideNavEasing)
                                    )
                                    onBack()
                                } else {
                                    offsetX.animateTo(
                                        targetValue = 0f,
                                        animationSpec = tween(durationMillis = 200, easing = SlideNavEasing)
                                    )
                                }
                            }
                        }
                        break
                    }

                    val delta = change.positionChange()
                    totalDx += delta.x
                    totalDy += delta.y

                    if (!isDraggingBack) {
                        if (kotlin.math.abs(totalDy) > touchSlopPx * 1.4f && kotlin.math.abs(totalDy) > kotlin.math.abs(totalDx)) {
                            // User is scrolling vertically — bail out so list scrolling stays fluid.
                            break
                        }
                        if (totalDx > touchSlopPx && totalDx > kotlin.math.abs(totalDy)) {
                            isDraggingBack = true
                        }
                    }

                    if (isDraggingBack) {
                        change.consume()
                        val next = (offsetX.value + delta.x).coerceIn(0f, containerWidthPx.coerceAtLeast(1f))
                        scope.launch {
                            offsetX.snapTo(next)
                        }
                    }
                }
            }
        }
}
