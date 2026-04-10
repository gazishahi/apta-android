package com.gazi.apta.ui.design

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.gazi.apta.models.AppTheme
import com.gazi.apta.models.BackgroundTheme
import com.gazi.apta.models.BackgroundVariant
import com.gazi.apta.models.PrayerSettings

@Composable
fun AptaTheme(
    settings: PrayerSettings = PrayerSettings(),
    backgroundTheme: BackgroundTheme = BackgroundTheme(),
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()

    val useDark = when (settings.theme) {
        AppTheme.LIGHT  -> false
        AppTheme.DARK   -> true
        AppTheme.SYSTEM -> systemDark
        AppTheme.AUTO   -> systemDark
    }

    val preset = backgroundTheme.preset
    val colorScheme = if (preset != null) {
        val effectiveDark = when (backgroundTheme.variant) {
            BackgroundVariant.ADAPTIVE -> useDark
            BackgroundVariant.LIGHT    -> false
            BackgroundVariant.DARK     -> true
        }
        val base = if (effectiveDark) AptaDarkScheme else AptaLightScheme
        val bgColor = if (effectiveDark) preset.darkColor else preset.lightColor
        base.copy(background = bgColor, surface = bgColor)
    } else {
        if (useDark) AptaDarkScheme else AptaLightScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AptaTypography,
        content = content
    )
}
