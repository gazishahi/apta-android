package com.gazi.apta.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gazi.apta.data.AppDataStore
import com.gazi.apta.ui.onboarding.OnboardingScreen
import com.gazi.apta.ui.prayer.PrayerTimesScreen
import com.gazi.apta.ui.splash.SplashScreen

sealed class Screen(val route: String) {
    object Splash     : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Main       : Screen("main")
}

@Composable
fun RootNavGraph(dataStore: AppDataStore) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Screen.Splash.route) {

        composable(Screen.Splash.route) {
            SplashScreen(
                dataStore = dataStore,
                onComplete = { isFirstLaunch ->
                    val dest = if (isFirstLaunch) Screen.Onboarding.route else Screen.Main.route
                    navController.navigate(dest) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                dataStore = dataStore,
                onComplete = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Main.route) {
            PrayerTimesScreen(dataStore = dataStore)
        }
    }
}
