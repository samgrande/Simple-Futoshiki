package com.hexcorp.futoshiki.ui.theme

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable

/**
 * Returns the requested tween when animations are enabled, or a snap spec when
 * they are disabled (in-app toggle or system "Remove animations").
 */
@Composable
fun <T> tweenOrSnap(
    durationMillis: Int,
    delayMillis: Int = 0,
    easing: Easing = FastOutSlowInEasing
): AnimationSpec<T> =
    if (LocalAnimationsEnabled.current) tween(durationMillis, delayMillis, easing) else snap()
