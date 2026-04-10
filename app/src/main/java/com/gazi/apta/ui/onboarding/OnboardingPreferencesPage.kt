package com.gazi.apta.ui.onboarding

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gazi.apta.models.AsrMethod
import com.gazi.apta.models.HighLatitudeRule
import com.gazi.apta.models.PrayerSettings

@Composable
fun OnboardingPreferencesPage(
    settings: PrayerSettings,
    onSettingsChanged: (PrayerSettings) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.weight(1f))

        Text(
            text = "Preferences",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Fine-tune how prayer times are calculated.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )
        Spacer(Modifier.height(32.dp))

        Text(
            text = "ASR CALCULATION",
            style = MaterialTheme.typography.labelSmall,
            color = Color.Gray
        )
        Spacer(Modifier.height(8.dp))
        SelectionRow(
            label = "Standard (Shafi'i)",
            selected = settings.asrMethod == AsrMethod.STANDARD,
            onClick = { onSettingsChanged(settings.copy(asrMethod = AsrMethod.STANDARD)) }
        )
        SelectionRow(
            label = "Hanafi",
            selected = settings.asrMethod == AsrMethod.HANAFI,
            onClick = { onSettingsChanged(settings.copy(asrMethod = AsrMethod.HANAFI)) }
        )

        Spacer(Modifier.height(24.dp))

        Text(
            text = "HIGH LATITUDE",
            style = MaterialTheme.typography.labelSmall,
            color = Color.Gray
        )
        Spacer(Modifier.height(8.dp))
        SelectionRow(
            label = "Middle of the Night",
            selected = settings.highLatitudeRule == HighLatitudeRule.MIDDLE_OF_NIGHT,
            onClick = { onSettingsChanged(settings.copy(highLatitudeRule = HighLatitudeRule.MIDDLE_OF_NIGHT)) }
        )
        SelectionRow(
            label = "Seventh of the Night",
            selected = settings.highLatitudeRule == HighLatitudeRule.SEVENTH_OF_NIGHT,
            onClick = { onSettingsChanged(settings.copy(highLatitudeRule = HighLatitudeRule.SEVENTH_OF_NIGHT)) }
        )
        SelectionRow(
            label = "Twilight Angle",
            selected = settings.highLatitudeRule == HighLatitudeRule.TWILIGHT_ANGLE,
            onClick = { onSettingsChanged(settings.copy(highLatitudeRule = HighLatitudeRule.TWILIGHT_ANGLE)) }
        )
        SelectionRow(
            label = "None",
            selected = settings.highLatitudeRule == HighLatitudeRule.NONE,
            onClick = { onSettingsChanged(settings.copy(highLatitudeRule = HighLatitudeRule.NONE)) }
        )

        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun SelectionRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = Color.White)
        if (selected) {
            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
        }
    }
    HorizontalDivider(color = Color.DarkGray)
}
