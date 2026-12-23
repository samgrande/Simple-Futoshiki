package com.hexcorp.futoshiki.ui.screens.theming

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hexcorp.futoshiki.audio.Sound
import com.hexcorp.futoshiki.audio.SoundManager
import com.hexcorp.futoshiki.ui.theme.FutoshikiColors
import com.hexcorp.futoshiki.ui.theme.PixelF
import com.hexcorp.futoshiki.ui.theme.accentColor
import com.hexcorp.futoshiki.ui.theme.tweenOrSnap

/**
 * Labelled ON/OFF pill matching the game's custom toggle style.
 * The whole row is toggleable and exposed to accessibility as a switch.
 */
@Composable
fun SettingPillRow(
    label: String,
    isOn: Boolean,
    onToggle: (Boolean) -> Unit,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    hint: String? = null
) {
    val accent = accentColor()
    val containerBg = if (isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color.Black.copy(alpha = 0.06f)
    }

    val pillWidth = 104.dp
    val padding = 3.dp
    val indicatorWidth = (pillWidth - padding * 2) / 2
    val indicatorOffset by animateDpAsState(
        targetValue = if (isOn) indicatorWidth else 0.dp,
        animationSpec = tweenOrSnap(250),
        label = "settingPillOffset"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = label }
            .toggleable(
                value = isOn,
                role = Role.Switch,
                onValueChange = {
                    onToggle(it)
                    SoundManager.play(Sound.TOGGLE)
                }
            )
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 10.sp,
                fontFamily = PixelF,
                fontWeight = FontWeight.Bold,
                color = FutoshikiColors.onSurface().copy(alpha = 0.7f),
                letterSpacing = 1.sp
            )
            if (hint != null) {
                Text(
                    text = hint,
                    fontSize = 7.sp,
                    fontFamily = PixelF,
                    color = FutoshikiColors.onSurface().copy(alpha = 0.4f),
                    letterSpacing = 0.5.sp
                )
            }
        }

        Box(
            modifier = Modifier
                .width(pillWidth)
                .height(32.dp)
                .clip(CircleShape)
                .background(containerBg)
                .padding(padding)
                .clearAndSetSemantics { }
        ) {
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(indicatorWidth)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(accent)
            )
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PillOption("OFF", !isOn, Modifier.weight(1f))
                PillOption("ON", isOn, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PillOption(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxHeight(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = PixelF,
            fontWeight = FontWeight.Bold,
            fontSize = 8.sp,
            color = if (selected) Color.White else FutoshikiColors.onSurface().copy(alpha = 0.45f),
            letterSpacing = 1.sp
        )
    }
}
