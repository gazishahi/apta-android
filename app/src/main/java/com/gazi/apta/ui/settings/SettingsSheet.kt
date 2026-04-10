package com.gazi.apta.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gazi.apta.data.AppDataStore
import com.gazi.apta.models.*
import com.gazi.apta.services.NotificationScheduler
import kotlinx.coroutines.launch

private val CardBg    = Color(0xFF1C1C1E)
private val DivColor  = Color(0xFF38383A)
private val LabelClr  = Color.White
private val ValueClr  = Color(0xFF3B82F6)
private val HeaderClr = Color(0xFF6B7280)
private val SwitchOn  = Color(0xFF34C759)
private val SwitchOff = Color(0xFF636366)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    dataStore: AppDataStore,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope   = rememberCoroutineScope()

    val settings  by dataStore.prayerSettings.collectAsStateWithLifecycle(PrayerSettings())
    val isProUser by dataStore.isProUser.collectAsStateWithLifecycle(false)
    val cachedLoc by dataStore.cachedLocation.collectAsStateWithLifecycle(null)
    val bgTheme   by dataStore.backgroundTheme.collectAsStateWithLifecycle(BackgroundTheme())

    var showBackgroundSheet by remember { mutableStateOf(false) }

    fun save(new: PrayerSettings) {
        scope.launch {
            dataStore.savePrayerSettings(new)
            cachedLoc?.let { loc ->
                NotificationScheduler(context).scheduleNotifications(new, loc.first, loc.second)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.Black,
        dragHandle = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BottomSheetDefaults.DragHandle()
                Text(
                    text = "Settings",
                    color = LabelClr,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
        }
    ) {
        val notifPrayers = PrayerName.entries.filter { it != PrayerName.SUNRISE && it != PrayerName.ISHRAQ }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            // ── APPEARANCE ──────────────────────────────────────────────────
            item { SectionHeader("Appearance") }
            item {
                SettingsCard {
                    DropdownCardRow(
                        label = "Theme",
                        options = AppTheme.entries.map { it.name.lowercase().replaceFirstChar { c -> c.uppercase() } },
                        selectedIndex = AppTheme.entries.indexOf(settings.theme),
                        onSelected = { save(settings.copy(theme = AppTheme.entries[it])) }
                    )
                    CardDivider()
                    ToggleCardRow(
                        label = "24-Hour Time",
                        checked = settings.timeFormat == TimeFormat.HOUR_24,
                        onCheckedChange = {
                            save(settings.copy(timeFormat = if (it) TimeFormat.HOUR_24 else TimeFormat.HOUR_12))
                        }
                    )
                    CardDivider()
                    DropdownCardRow(
                        label = "Font Size",
                        options = PrayerFontSize.entries.map { it.name.lowercase().replaceFirstChar { c -> c.uppercase() } },
                        selectedIndex = PrayerFontSize.entries.indexOf(settings.fontSize),
                        onSelected = { save(settings.copy(fontSize = PrayerFontSize.entries[it])) }
                    )
                    CardDivider()
                    ToggleCardRow(
                        label = "Simple Mode",
                        checked = settings.simpleMode,
                        onCheckedChange = { save(settings.copy(simpleMode = it)) }
                    )
                    CardDivider()
                    ToggleCardRow(
                        label = "Show Ishraq",
                        checked = settings.showIshraq,
                        onCheckedChange = { save(settings.copy(showIshraq = it)) }
                    )
                    CardDivider()
                    // Background nav row
                    val bgLabel = bgTheme.preset?.displayName ?: "Default"
                    NavCardRow(
                        label = "Background",
                        value = bgLabel,
                        onClick = { showBackgroundSheet = true }
                    )
                }
            }

            // ── PRAYER CALCULATION ────────────────────────────────────────────
            item { SectionHeader("Prayer Calculation") }
            item {
                SettingsCard {
                    DropdownCardRow(
                        label = "Method",
                        options = CalculationMethod.entries.map { it.displayName },
                        selectedIndex = CalculationMethod.entries.indexOf(settings.calculationMethod),
                        onSelected = { save(settings.copy(calculationMethod = CalculationMethod.entries[it])) }
                    )
                    CardDivider()
                    DropdownCardRow(
                        label = "Asr Method",
                        options = listOf("Standard (Shafi'i)", "Hanafi"),
                        selectedIndex = if (settings.asrMethod == AsrMethod.STANDARD) 0 else 1,
                        onSelected = { save(settings.copy(asrMethod = if (it == 0) AsrMethod.STANDARD else AsrMethod.HANAFI)) }
                    )
                    CardDivider()
                    DropdownCardRow(
                        label = "High Latitude Rule",
                        options = HighLatitudeRule.entries.map {
                            it.name.lowercase().replace('_', ' ')
                                .split(" ").joinToString(" ") { w -> w.replaceFirstChar { c -> c.uppercase() } }
                        },
                        selectedIndex = HighLatitudeRule.entries.indexOf(settings.highLatitudeRule),
                        onSelected = { save(settings.copy(highLatitudeRule = HighLatitudeRule.entries[it])) }
                    )
                    if (settings.calculationMethod == CalculationMethod.OTHER) {
                        CardDivider()
                        AngleCardRow(
                            label = "Fajr Angle",
                            value = settings.customFajrAngle,
                            onDecrement = { save(settings.copy(customFajrAngle = (settings.customFajrAngle - 0.5).coerceIn(10.0, 25.0))) },
                            onIncrement = { save(settings.copy(customFajrAngle = (settings.customFajrAngle + 0.5).coerceIn(10.0, 25.0))) }
                        )
                        CardDivider()
                        AngleCardRow(
                            label = "Isha Angle",
                            value = settings.customIshaAngle,
                            onDecrement = { save(settings.copy(customIshaAngle = (settings.customIshaAngle - 0.5).coerceIn(10.0, 25.0))) },
                            onIncrement = { save(settings.copy(customIshaAngle = (settings.customIshaAngle + 0.5).coerceIn(10.0, 25.0))) }
                        )
                    }
                    CardDivider()
                    HijriStepperRow(
                        value = settings.hijriOffset,
                        onDecrement = { if (settings.hijriOffset > -3) save(settings.copy(hijriOffset = settings.hijriOffset - 1)) },
                        onIncrement = { if (settings.hijriOffset < 3)  save(settings.copy(hijriOffset = settings.hijriOffset + 1)) }
                    )
                }
            }

            // ── NOTIFICATIONS ─────────────────────────────────────────────────
            item { SectionHeader("Notifications") }
            item {
                SettingsCard {
                    DropdownCardRow(
                        label = "Style",
                        options = listOf("Fun", "Simple"),
                        selectedIndex = if (settings.notificationStyle == NotificationStyle.FUN) 0 else 1,
                        onSelected = { save(settings.copy(notificationStyle = if (it == 0) NotificationStyle.FUN else NotificationStyle.SIMPLE)) }
                    )
                    notifPrayers.forEach { prayer ->
                        val enabled = settings.prayerNotifications[prayer.name]?.enabled != false
                        CardDivider()
                        ToggleCardRow(
                            label = prayer.displayName,
                            checked = enabled,
                            onCheckedChange = { on ->
                                val updated = settings.prayerNotifications.toMutableMap()
                                updated[prayer.name] = PrayerNotificationPref(enabled = on)
                                save(settings.copy(prayerNotifications = updated))
                            }
                        )
                    }
                }
            }

            // ── RAMADAN ───────────────────────────────────────────────────────
            item { SectionHeader("Ramadan") }
            item {
                SettingsCard {
                    ToggleCardRow(
                        label = "Suhoor Reminder",
                        checked = settings.ramadan.suhoorEnabled,
                        onCheckedChange = { save(settings.copy(ramadan = settings.ramadan.copy(suhoorEnabled = it))) }
                    )
                    if (settings.ramadan.suhoorEnabled) {
                        val suhoorOptions = (10..60 step 5).map { "$it min" }
                        val suhoorIdx = ((settings.ramadan.suhoorOffsetMinutes - 10) / 5).coerceIn(0, suhoorOptions.size - 1)
                        CardDivider()
                        DropdownCardRow(
                            label = "Before Fajr",
                            options = suhoorOptions,
                            selectedIndex = suhoorIdx,
                            onSelected = { idx ->
                                val minutes = 10 + idx * 5
                                save(settings.copy(ramadan = settings.ramadan.copy(suhoorOffsetMinutes = minutes)))
                            }
                        )
                    }
                    CardDivider()
                    ToggleCardRow(
                        label = "Iftar Reminder",
                        checked = settings.ramadan.iftarEnabled,
                        onCheckedChange = { save(settings.copy(ramadan = settings.ramadan.copy(iftarEnabled = it))) }
                    )
                }
            }

            // ── APP INFO ──────────────────────────────────────────────────────
            item { SectionHeader("App Info") }
            item {
                SettingsCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Version", color = LabelClr, fontSize = 16.sp)
                        Text("1.0", color = HeaderClr, fontSize = 16.sp)
                    }
                }
            }

            item { Spacer(Modifier.height(32.dp)) }
        }
    }

    if (showBackgroundSheet) {
        BackgroundSettingsSheet(
            dataStore = dataStore,
            isProUser = isProUser,
            onDismiss = { showBackgroundSheet = false },
            onUnlockPro = { /* TODO: trigger purchase flow */ }
        )
    }
}

// ── Shared components ─────────────────────────────────────────────────────────

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        color = HeaderClr,
        fontSize = 12.sp,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(start = 4.dp, top = 20.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CardBg),
        content = content
    )
}

@Composable
private fun CardDivider() {
    HorizontalDivider(
        color = DivColor,
        thickness = 0.5.dp,
        modifier = Modifier.padding(start = 16.dp)
    )
}

@Composable
private fun ToggleCardRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = LabelClr, fontSize = 16.sp)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = SwitchOn,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = SwitchOff
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DropdownCardRow(
    label: String,
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = LabelClr, fontSize = 16.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = options.getOrNull(selectedIndex) ?: "",
                    color = ValueClr,
                    fontSize = 15.sp
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = HeaderClr,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEachIndexed { idx, option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = { onSelected(idx); expanded = false }
                )
            }
        }
    }
}

@Composable
private fun NavCardRow(label: String, value: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = LabelClr, fontSize = 16.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(value, color = ValueClr, fontSize = 15.sp)
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = HeaderClr,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun HijriStepperRow(value: Int, onDecrement: () -> Unit, onIncrement: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Hijri Offset", color = LabelClr, fontSize = 16.sp)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StepperButton("−", onClick = onDecrement)
            Text(
                text = if (value >= 0) "+$value" else "$value",
                color = ValueClr,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(min = 28.dp)
            )
            StepperButton("+", onClick = onIncrement)
        }
    }
}

@Composable
private fun AngleCardRow(
    label: String,
    value: Double,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = LabelClr, fontSize = 16.sp)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StepperButton("−", onClick = onDecrement)
            Text(
                text = "%.1f°".format(value),
                color = ValueClr,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(min = 40.dp)
            )
            StepperButton("+", onClick = onIncrement)
        }
    }
}

@Composable
private fun StepperButton(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .border(1.dp, ValueClr, RoundedCornerShape(6.dp))
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = ValueClr, fontSize = 16.sp, fontWeight = FontWeight.Light)
    }
}
