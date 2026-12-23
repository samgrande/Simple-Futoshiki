package com.hexcorp.futoshiki.ui.screens.game

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.hexcorp.futoshiki.ui.theme.FutoshikiColors
import com.hexcorp.futoshiki.ui.theme.LocalAnimationsEnabled
import com.hexcorp.futoshiki.ui.theme.Midorima
import com.hexcorp.futoshiki.ui.theme.accentColor
import com.hexcorp.futoshiki.ui.theme.LocalIsDark
import com.hexcorp.futoshiki.audio.Sound
import com.hexcorp.futoshiki.audio.SoundManager
import kotlinx.coroutines.delay

private const val DIGIT_DURATION_MS = 1000L
private const val GO_HOLD_MS        = 300L
private const val MIN_COUNTDOWN_MS  = 2500L // 3 * 700ms

@Composable
fun CountdownOverlay(
    ninjaRunning: Boolean,
    onDone: () -> Unit,
    forceFullCountdown: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val accent  = accentColor()
    val isDark  = LocalIsDark.current
    val animationsEnabled = LocalAnimationsEnabled.current

    var label by remember { mutableStateOf("3") }
    var goneDone by remember { mutableStateOf(false) }
    var countdownStartedTime by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        label = "3"
        SoundManager.play(Sound.TAP)
        countdownStartedTime = System.currentTimeMillis()
        delay(DIGIT_DURATION_MS)
        if (!goneDone) {
            label = "2"
            SoundManager.play(Sound.TAP)
        }
        delay(DIGIT_DURATION_MS)
        if (!goneDone) {
            label = "1"
            SoundManager.play(Sound.TAP)
        }
    }

    LaunchedEffect(ninjaRunning, animationsEnabled) {
        // With animations disabled the KorGE scene is frozen and never signals
        // "running", so treat it as running and rely on the minimum digit time.
        val shouldRun = ninjaRunning || !animationsEnabled
        if (shouldRun && !goneDone) {
            // If forceFullCountdown is true (or animations are off), only show GO
            // after the minimum countdown time so the pacing is preserved.
            if (forceFullCountdown || !animationsEnabled) {
                val elapsed = System.currentTimeMillis() - countdownStartedTime
                if (elapsed < MIN_COUNTDOWN_MS) {
                    delay(MIN_COUNTDOWN_MS - elapsed)
                }
            }
            if (!goneDone) {
                goneDone = true
                label    = "GO!"
                SoundManager.play(Sound.START)
                delay(GO_HOLD_MS)
                onDone()
            }
        }
    }

    val isGo  = label == "GO!"
    val pulseState = if (!isGo && animationsEnabled) {
        val infiniteTransition = rememberInfiniteTransition(label = "pulse")
        infiniteTransition.animateFloat(
            initialValue  = 1f,
            targetValue   = 1.07f,
            animationSpec = infiniteRepeatable(
                animation  = tween(380, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse"
        )
    } else null
    val textColor = when {
        isGo   -> accent
        isDark -> Color.White
        else   -> Color(0xFF1A1A1A)
    }

    Box(
        modifier         = modifier.background(FutoshikiColors.background().copy(alpha = 0.70f)),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState  = label,
            transitionSpec = {
                if (animationsEnabled) {
                    scaleIn(tween(200)) togetherWith scaleOut(tween(200))
                } else {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                }
            },
            label = "countdownLabel"
        ) { lbl ->
            Text(
                text       = lbl,
                fontFamily = Midorima,
                fontSize   = if (lbl == "GO!") 84.sp else 110.sp,
                fontWeight = FontWeight.Normal,
                color      = textColor,
                modifier   = Modifier.graphicsLayer {
                    val s = pulseState?.value ?: 1f
                    scaleX = s
                    scaleY = s
                }
            )
        }
    }
}