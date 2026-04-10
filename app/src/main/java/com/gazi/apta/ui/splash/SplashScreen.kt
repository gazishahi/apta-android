package com.gazi.apta.ui.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gazi.apta.data.AppDataStore
import com.gazi.apta.ui.design.AnimationConstants
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    dataStore: AppDataStore,
    onComplete: (isFirstLaunch: Boolean) -> Unit
) {
    val letters  = listOf("a", "p", "t", "a")
    val suffixes = listOf("nother", "rayer", "ime", "pp")

    val overallAlpha  = remember { Animatable(0f) }
    val letterAlphas  = List(4) { remember { Animatable(0f) } }
    val letterOffsets = List(4) { remember { Animatable(-20f) } }
    val suffixAlphas  = List(4) { remember { Animatable(0f) } }
    val suffixOffsets = List(4) { remember { Animatable(-30f) } }

    val isOnboardingComplete by dataStore.isOnboardingComplete.collectAsStateWithLifecycle(false)
    var ready by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        launch { overallAlpha.animateTo(1f, tween(AnimationConstants.SPLASH_FADE_IN_DURATION_MS)) }

        for (i in 0..3) {
            launch {
                kotlinx.coroutines.delay(i * AnimationConstants.SPLASH_LETTER_STAGGER_MS)
                launch { letterAlphas[i].animateTo(1f, spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMedium)) }
                launch { letterOffsets[i].animateTo(0f, spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMedium)) }
            }
        }

        kotlinx.coroutines.delay(AnimationConstants.SPLASH_SUFFIX_START_DELAY_MS)

        for (i in 0..3) {
            launch {
                kotlinx.coroutines.delay(i * AnimationConstants.SPLASH_SUFFIX_STAGGER_MS)
                launch { suffixAlphas[i].animateTo(1f, tween(AnimationConstants.SPLASH_SUFFIX_DURATION_MS)) }
                launch { suffixOffsets[i].animateTo(0f, tween(AnimationConstants.SPLASH_SUFFIX_DURATION_MS, easing = EaseOut)) }
            }
        }

        kotlinx.coroutines.delay(
            3 * AnimationConstants.SPLASH_SUFFIX_STAGGER_MS +
            AnimationConstants.SPLASH_SUFFIX_DURATION_MS +
            AnimationConstants.SPLASH_FADE_OUT_DELAY_MS
        )
        overallAlpha.animateTo(0f, tween(AnimationConstants.SPLASH_FADE_OUT_DURATION_MS))
        ready = true
    }

    LaunchedEffect(ready, isOnboardingComplete) {
        if (ready) onComplete(!isOnboardingComplete)
    }

    val textMeasurer = rememberTextMeasurer()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .graphicsLayer { alpha = overallAlpha.value }
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
        ) {
            val availableWidthPx = with(androidx.compose.ui.platform.LocalDensity.current) {
                (maxWidth).toPx()
            }

            // Binary search for largest font size where "another" fits
            val fontSize = remember(maxWidth) {
                var lo = 1f
                var hi = 200f
                while (hi - lo > 0.5f) {
                    val mid = (lo + hi) / 2f
                    val measured = textMeasurer.measure(
                        "another",
                        TextStyle(fontSize = mid.sp, fontWeight = FontWeight.Light)
                    )
                    if (measured.size.width <= availableWidthPx) lo = mid else hi = mid
                }
                lo.sp
            }

            Column(modifier = Modifier.fillMaxSize()) {
                for (i in 0..3) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clipToBounds(),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row {
                            Text(
                                text = letters[i],
                                modifier = Modifier
                                    .graphicsLayer { alpha = letterAlphas[i].value }
                                    .offset(y = letterOffsets[i].value.dp),
                                fontSize = fontSize,
                                fontWeight = FontWeight.Light,
                                color = Color.White
                            )
                            Text(
                                text = suffixes[i],
                                modifier = Modifier
                                    .graphicsLayer { alpha = suffixAlphas[i].value }
                                    .offset(x = suffixOffsets[i].value.dp),
                                fontSize = fontSize,
                                fontWeight = FontWeight.Light,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
