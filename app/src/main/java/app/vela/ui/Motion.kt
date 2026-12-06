package app.vela.ui

import androidx.compose.animation.core.DurationBasedAnimationSpec
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween

/**
 * A tween that is not one on E Ink: every animated value lands at once, since each intermediate
 * frame is a partial refresh the panel draws as ghosting. Off E-ink mode it is the plain tween.
 * Every tween in the app goes through this, so the mode is one check here.
 */
fun <T> einkTween(
    durationMillis: Int = 300,
    delayMillis: Int = 0,
    easing: Easing = FastOutSlowInEasing,
): DurationBasedAnimationSpec<T> =
    if (EinkMode.on.value) snap(delayMillis) else tween(durationMillis, delayMillis, easing)
