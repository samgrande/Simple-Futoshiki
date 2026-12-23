package com.hexcorp.futoshiki.ui.screens.landing

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hexcorp.futoshiki.game.Difficulty
import com.hexcorp.futoshiki.audio.Sound
import com.hexcorp.futoshiki.ui.components.shared.BigButton
import com.hexcorp.futoshiki.ui.components.shared.ExpandableStartButton
import com.hexcorp.futoshiki.ui.components.shared.HelpPanel
import com.hexcorp.futoshiki.ui.theme.FutoshikiColors
import com.hexcorp.futoshiki.ui.theme.PixelF

internal val landingTips = listOf(
    "Don't like the top scene? You can disable SAMURAI EXPERIENCE in Customisation.",
    "You can swipe the NEW GAME button to quick start a puzzle with your last saved difficulty.",
    "Stuck in a puzzle? Hold RESET, then tap SOLVE to reveal the answer.",
    "Long press an empty cell to clear the number you entered.",
    "Completing a row or column correctly resets your mistake counter."
)

@Composable
fun LandingMenuContent(
    state: String,
    isDark: Boolean,
    selectedSize: Int,
    onSizeSelected: (Int) -> Unit,
    selectedDifficulty: Difficulty,
    onDifficultyChange: (Difficulty) -> Unit,
    currentDifficulty: Difficulty,
    onDifficultySave: (Difficulty) -> Unit,
    startExpanded: Boolean,
    onStartToggle: () -> Unit,
    onStart: () -> Unit,
    onTheming: () -> Unit,
    onQuit: () -> Unit,
    onShowHelp: () -> Unit,
    onHideHelp: () -> Unit,
    onHideConfirmQuit: () -> Unit,
    tipIndex: Int = 0,
    modifier: Modifier = Modifier,
    isSmallScreen: Boolean = false
) {
    val buttonSpacing = if (isSmallScreen) 28.dp else 35.dp
    val topSpacing = if (isSmallScreen) 32.dp else 48.dp

    when (state) {
        "confirm" -> {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = modifier
            ) {
                Spacer(Modifier.height(32.dp))
                Text(
                    text          = "Q U I T   T H E   G A M E  ?",
                    fontSize      = 13.sp,
                    fontWeight    = FontWeight.SemiBold,
                    fontFamily    = PixelF,
                    color         = if (isDark) Color(0xFF888888) else Color(0xFF999999),
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.height(32.dp))
                BigButton(
                    label = "Y E S",
                    onClick = onQuit,
                    inverted = true,
                    isDark = isDark,
                    sound = Sound.START
                )
                Spacer(Modifier.height(35.dp))
                BigButton(
                    label = "N O",
                    onClick = onHideConfirmQuit,
                    isDark = isDark
                )
            }
        }
        else -> {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = modifier
            ) {
                Spacer(Modifier.height(topSpacing))
                
                ExpandableStartButton(
                    label = "NEW GAME",
                    isExpanded = startExpanded,
                    onExpandToggle = onStartToggle,
                    selectedSize = selectedSize,
                    onSizeSelected = onSizeSelected,
                    selectedDifficulty = selectedDifficulty,
                    onDifficultyChange = onDifficultyChange,
                    onStart = onStart,
                    isDark = isDark,
                    onDifficultySave = onDifficultySave,
                    currentSize = selectedSize,
                    currentDifficulty = selectedDifficulty,
                    isSmallScreen = isSmallScreen
                )

                AnimatedVisibility(
                    visible = !startExpanded,
                    enter = fadeIn(tween(300)),
                    exit = fadeOut(tween(200))
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Spacer(Modifier.height(buttonSpacing))
                        BigButton(
                            label = "HELP",
                            onClick = onShowHelp,
                            isDark = isDark,
                            height = 64.dp
                        )
                        Spacer(Modifier.height(buttonSpacing))
                        BigButton(
                            label = "CUSTOMISATION",
                            onClick = onTheming,
                            isDark = isDark,
                            height = 64.dp
                        )
                        Spacer(Modifier.height(if (isSmallScreen) 42.dp else 54.dp))
                        Text(
                            text = "Tip : ${landingTips[((tipIndex % landingTips.size) + landingTips.size) % landingTips.size]}",
                            fontSize = 10.sp,
                            fontFamily = PixelF,
                            color = FutoshikiColors.onSurface().copy(alpha = 0.6f),
                            textAlign = TextAlign.Center,
                            lineHeight = 14.sp,
                            modifier = Modifier
                                .fillMaxWidth(0.86f)
                                .padding(horizontal = 8.dp)
                        )
                    }
                }
            }
        }
    }
}
