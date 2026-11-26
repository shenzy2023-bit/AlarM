package com.efe.alarm.ui.theme

import android.animation.ValueAnimator
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay

/**
 * Central motion language for AlarM.
 *
 * Rules (keep every screen on the same rhythm):
 * 1. One signature movement per screen; everything else stays quiet.
 * 2. Forward = in from the right, back = out to the right.
 * 3. Springs only for physical, finger-driven elements (dock blob, toggle thumb).
 * 4. Nothing on the critical path (dismiss, PIN, permissions) may delay a tap.
 * 5. Nothing longer than [Slow].
 */
object Motion {
    /** 90ms - color flashes, press-in. */
    const val Instant = 90

    /** 160ms - small fades, digit swaps. */
    const val Fast = 160

    /** 240ms - the default for cards, chips and small reveals. */
    const val Base = 240

    /** 320ms - screen/modal choreography and theme palette cross-fades. */
    const val Emphasized = 320

    /** 420ms - the longest allowed movement (ringing entrance, theme reveal). */
    const val Slow = 420

    /** Enter/exit easing used for almost every layout transition. */
    val Standard: Easing = CubicBezierEasing(0.20f, 0f, 0f, 1f)

    /** Decelerating easing for things that arrive (never bounce at the end). */
    val Decelerate: Easing = CubicBezierEasing(0.05f, 0.70f, 0.10f, 1f)

    /** Accelerating easing for things that leave (get out of the way quickly). */
    val Accelerate: Easing = CubicBezierEasing(0.30f, 0f, 0.80f, 0.15f)

    /** Press feedback: quick squash in, springy release. */
    fun <T> press(): FiniteAnimationSpec<T> = spring(
        dampingRatio = 0.55f,
        stiffness = 900f
    )

    /** General settle for cards, pills and dock elements. */
    fun <T> settle(): FiniteAnimationSpec<T> = spring(
        dampingRatio = 0.82f,
        stiffness = Spring.StiffnessLow
    )

    /** Very soft drift used by decorative loops (floating moon, flame). */
    fun <T> gentle(): FiniteAnimationSpec<T> = spring(
        dampingRatio = 0.90f,
        stiffness = 220f
    )

    /** Stagger step between sibling elements of a list or modal. */
    const val Stagger = 32

    /** Maximum number of children that get an individual stagger delay. */
    const val MaxStaggeredChildren = 8
}

/**
 * `true` while the system is allowed to animate. Wired to Android's "Remove animations"
 * accessibility setting through [ValueAnimator.areAnimatorsEnabled].
 */
val LocalMotionEnabled = compositionLocalOf { true }

/** Snapshot of the system animation scale; safe to call from tests and Robolectric. */
fun areSystemAnimationsEnabled(): Boolean = runCatching {
    ValueAnimator.areAnimatorsEnabled()
}.getOrDefault(true)

/** Resolves [spec] to a snap when motion is disabled, so reduced-motion users get instant UI. */
@Composable
fun <T> motionSpec(spec: FiniteAnimationSpec<T>): FiniteAnimationSpec<T> {
    val enabled = LocalMotionEnabled.current
    return if (enabled) spec else snap()
}

/** Convenience: a tween that already respects the reduced-motion setting. */
@Composable
fun motionTween(
    durationMillis: Int = Motion.Base,
    easing: Easing = Motion.Standard
): AnimationSpec<Float> = motionSpec(tween(durationMillis, easing = easing))

/**
 * Adds a calm press-in / spring-release scale to any clickable surface.
 *
 * Compose's default ripple is intentionally left in place; this only layers the tactile
 * squish on top, and it never intercepts the click.
 */
fun Modifier.pressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.975f
): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val enabled = LocalMotionEnabled.current

    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) pressedScale else 1f,
        animationSpec = if (pressed) tween(Motion.Instant) else Motion.press(),
        label = "pressScale"
    )

    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Entrance for staggered children (modal sections, permission rows, calendar cells).
 *
 * [revealed] is driven by the caller so it can be tied to `AnimatedVisibility` or to a
 * screen-level `LaunchedEffect`. When motion is disabled the child is simply visible.
 */
@Composable
fun staggeredEntrance(
    index: Int,
    revealed: Boolean,
    offsetY: Float = 14f,
    baseDelayMillis: Int = 40,
    stepMillis: Int = Motion.Stagger
): StaggeredEntranceState {
    val enabled = LocalMotionEnabled.current
    val clamped = index.coerceIn(0, Motion.MaxStaggeredChildren - 1)
    val delay = baseDelayMillis + clamped * stepMillis

    var started by remember(revealed, enabled) { mutableStateOf(!enabled) }
    LaunchedEffect(revealed, enabled) {
        if (!enabled) {
            started = true
        } else if (revealed) {
            delay(delay.toLong())
            started = true
        } else {
            started = false
        }
    }

    val progress by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(Motion.Base, easing = Motion.Decelerate),
        label = "stagger_$index"
    )

    return StaggeredEntranceState(
        alpha = if (enabled) progress else 1f,
        translationY = if (enabled) (1f - progress) * offsetY else 0f
    )
}

/** Result holder for [staggeredEntrance]; apply with [Modifier.staggered]. */
data class StaggeredEntranceState(val alpha: Float, val translationY: Float)

/** Applies a [StaggeredEntranceState] through the graphics layer only (no relayout). */
fun Modifier.staggered(state: StaggeredEntranceState): Modifier = graphicsLayer {
    alpha = state.alpha
    translationY = state.translationY
}
