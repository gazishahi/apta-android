package com.gazi.apta.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.gazi.apta.data.AppDataStore
import com.gazi.apta.models.PrayerSettings
import com.gazi.apta.models.suggestedCalculationMethod
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    dataStore: AppDataStore,
    onComplete: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val pageCount = 4
    val pagerState = rememberPagerState(pageCount = { pageCount })
    var settings by remember { mutableStateOf(PrayerSettings(calculationMethod = suggestedCalculationMethod())) }

    val isLastPage = pagerState.currentPage == pageCount - 1

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { page ->
            when (page) {
                0 -> OnboardingMethodPage(
                    selectedMethod = settings.calculationMethod,
                    onMethodSelected = { settings = settings.copy(calculationMethod = it) }
                )
                1 -> OnboardingPreferencesPage(
                    settings = settings,
                    onSettingsChanged = { settings = it }
                )
                2 -> OnboardingLocationPage(dataStore = dataStore)
                3 -> OnboardingNotificationPage()
            }
        }

        Button(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = Color.Black
            ),
            onClick = {
                if (isLastPage) {
                    scope.launch {
                        dataStore.savePrayerSettings(settings)
                        dataStore.setOnboardingComplete(true)
                        onComplete()
                    }
                } else {
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                }
            }
        ) {
            Text(if (isLastPage) "Get Started" else "Continue")
        }
    }
}
