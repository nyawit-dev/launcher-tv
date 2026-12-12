package dev.nyawit.core.ui.designsystem

import android.provider.Settings
import androidx.compose.animation.core.snap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing

/**
 * Motion tokens: the single source of truth for animation physics in the launcher.
 *
 * Interactive motion is modelled as damped springs so retargeting (rapid remote
 * presses) carries velocity instead of restarting from rest. Fixed-duration
 * tweens are reserved for fades and choreographed entrances, where there is no
 * gesture velocity to preserve.
 */
object Motion {

    /**
     * Focus scale: stiff enough to track the remote without lag, damping below
     * 1.0 so the tile settles with a slight, alive overshoot.
     */
    val focusSpring: SpringSpec<Float> = spring(
        dampingRatio = 0.80f,
        stiffness = 550f,
    )

    /**
     * Press squash: faster and critically damped — a physical button press
     * compresses and returns without bouncing.
     */
    val pressSpring: SpringSpec<Float> = spring(
        dampingRatio = 1.0f,
        stiffness = 900f,
    )

    /**
     * List slide: near-critical damping so rows glide one pitch and settle
     * without oscillation; interruption carries the current offset/velocity.
     */
    val slideSpring: SpringSpec<Float> = spring(
        dampingRatio = 0.92f,
        stiffness = 520f,
    )

    /** Carousel ring rotation: the established feel, now named in one place. */
    val carouselSpring: SpringSpec<Float> = spring(
        dampingRatio = 0.90f,
        stiffness = Spring.StiffnessMedium,
    )

    /** Color transitions follow the same spring family as focus. */
    val colorSpring: SpringSpec<androidx.compose.ui.graphics.Color> = spring(
        dampingRatio = 0.90f,
        stiffness = Spring.StiffnessMedium,
    )

    /** Fades and crossfades: short, eased, no physics to preserve. */
    val fadeSpec: TweenSpec<Float> = tween(
        durationMillis = 180,
        easing = FastOutSlowInEasing,
    )

    /** Directional slide companion to [fadeSpec] (IntOffset-typed). */
    val slideFadeSpec: TweenSpec<androidx.compose.ui.unit.IntOffset> = tween(
        durationMillis = 180,
        easing = FastOutSlowInEasing,
    )

    /** Pressed scale factor: a hint of squash, volume-feel preserved by the spring return. */
    const val pressedScale: Float = 0.96f
}

/**
 * True when the user disabled animations system-wide
 * (Settings.Global.ANIMATOR_DURATION_SCALE == 0). Interactive components
 * snap instead of springing, respecting vestibular safety.
 */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) == 0f
        }.getOrDefault(false)
    }
}

/** Focus spring, or an instant snap when reduced motion is on. */
@Composable
fun focusSpec(): androidx.compose.animation.core.AnimationSpec<Float> =
    if (rememberReducedMotion()) snap() else Motion.focusSpring
