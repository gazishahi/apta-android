package com.gazi.apta.ui.prayer

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gazi.apta.data.AppDataStore
import com.gazi.apta.models.PrayerSettings
import com.gazi.apta.models.TimeFormat
import com.gazi.apta.ui.design.AptaGray
import com.gazi.apta.ui.settings.SettingsSheet
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Date
import kotlin.math.abs
import kotlinx.coroutines.launch

private val HIJRI_MONTHS = listOf(
    "Muharram", "Safar", "Rabi' I", "Rabi' II",
    "Jumada I", "Jumada II", "Rajab", "Sha'ban",
    "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerTimesScreen(dataStore: AppDataStore) {
    val application = LocalContext.current.applicationContext as android.app.Application
    val vm: PrayerTimesViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return PrayerTimesViewModel(application, dataStore) as T
            }
        }
    )

    val entries        by vm.prayerEntries.collectAsStateWithLifecycle()
    val nextPrayer     by vm.nextPrayer.collectAsStateWithLifecycle()
    val countdown      by vm.countdown.collectAsStateWithLifecycle()
    val cityName       by vm.cityName.collectAsStateWithLifecycle()
    val selectedDate   by vm.selectedDate.collectAsStateWithLifecycle()
    val isLoading      by vm.isLoading.collectAsStateWithLifecycle()
    val settings       by vm.dataStore.prayerSettings.collectAsStateWithLifecycle(PrayerSettings())
    val deviceHeading  by vm.deviceHeading.collectAsStateWithLifecycle()
    val qiblaDirection by vm.qiblaDirection.collectAsStateWithLifecycle()

    var showSettings   by remember { mutableStateOf(false) }
    var showQibla      by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val bgColor  = MaterialTheme.colorScheme.background
    val isToday  = selectedDate == LocalDate.now()
    val isFuture = selectedDate.isAfter(LocalDate.now())

    val featuredPrayer = if (isToday) nextPrayer else null
    val featuredEntry  = entries.find { it.name == featuredPrayer }
    val listEntries    = if (featuredPrayer != null) entries.filter { it.name != featuredPrayer } else entries

    val (hijriDay, hijriMonth, hijriYear) = remember(selectedDate, settings.hijriOffset) {
        val javaDate = Date.from(selectedDate.atStartOfDay(ZoneId.systemDefault()).toInstant())
        val cal = android.icu.util.IslamicCalendar()
        cal.time = javaDate
        val day   = cal.get(android.icu.util.Calendar.DAY_OF_MONTH) + settings.hijriOffset
        val month = cal.get(android.icu.util.Calendar.MONTH)
        val year  = cal.get(android.icu.util.Calendar.YEAR)
        Triple(day.coerceIn(1, 30), month, year)
    }
    val hijriMonthName = HIJRI_MONTHS.getOrElse(hijriMonth) { "" }
    val gregorianStr   = selectedDate.format(DateTimeFormatter.ofPattern("EEE, MMM d")).uppercase()

    val use24h = settings.timeFormat == TimeFormat.HOUR_24
    val featuredTimeNumber = featuredEntry?.time?.let { t ->
        if (use24h) t.format(DateTimeFormatter.ofPattern("HH:mm"))
        else        t.format(DateTimeFormatter.ofPattern("h:mm"))
    } ?: ""
    val featuredAmPm = if (!use24h) featuredEntry?.time?.format(DateTimeFormatter.ofPattern("a")) ?: "" else ""

    val isQiblaAligned = remember(deviceHeading, qiblaDirection) {
        abs(((deviceHeading - qiblaDirection + 540) % 360) - 180) < 2f
    }

    // ── Swipe animation for the content section only ──────────────────────────
    val swipeOffset = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .statusBarsPadding()
            .navigationBarsPadding()
            .pointerInput(Unit) {
                var totalDrag = 0f
                detectHorizontalDragGestures(
                    onHorizontalDrag = { _, delta ->
                        totalDrag += delta
                        scope.launch { swipeOffset.snapTo(swipeOffset.value + delta) }
                    },
                    onDragEnd = {
                        val drag = totalDrag
                        totalDrag = 0f
                        scope.launch {
                            if (abs(drag) > 80f) {
                                val exit = if (drag < 0f) -600f else 600f
                                swipeOffset.animateTo(exit, tween(180))
                                if (drag < 0f) vm.goToNextDay() else vm.goToPreviousDay()
                                swipeOffset.snapTo(-exit)
                                swipeOffset.animateTo(0f, tween(200))
                            } else {
                                swipeOffset.animateTo(
                                    0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow)
                                )
                            }
                        }
                    },
                    onDragCancel = {
                        totalDrag = 0f
                        scope.launch { swipeOffset.animateTo(0f, spring()) }
                    }
                )
            }
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = AptaGray
            )
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // ── Top bar (static, not affected by swipe) ───────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = cityName.ifEmpty { "—" },
                        color = AptaGray.copy(alpha = 0.55f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal
                    )
                    IconButton(onClick = { showSettings = true }) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Settings",
                            tint = AptaGray.copy(alpha = 0.55f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                // ── Date + navigation (static) ────────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .clickable { vm.goToPreviousDay() }
                            .padding(start = 10.dp, end = 10.dp, top = 0.dp, bottom = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Previous",
                            tint = AptaGray.copy(alpha = 0.5f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable { showDatePicker = true }
                            .padding(horizontal = 4.dp)
                    ) {
                        Text(
                            text = "$hijriDay ${hijriMonthName.uppercase()} $hijriYear",
                            color = AptaGray,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal,
                            letterSpacing = 1.5.sp
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = gregorianStr,
                            color = AptaGray.copy(alpha = 0.6f),
                            fontSize = 10.sp,
                            letterSpacing = 1.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clickable { vm.goToNextDay() }
                            .padding(start = 10.dp, end = 10.dp, top = 0.dp, bottom = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Next",
                            tint = AptaGray.copy(alpha = 0.5f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // ── TODAY button (static) ─────────────────────────────────────
                if (!isToday) {
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .clickable { vm.goToToday() }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isFuture) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = null,
                                tint = AptaGray.copy(alpha = 0.6f),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(2.dp))
                        }
                        Text("TODAY", color = AptaGray.copy(alpha = 0.6f), fontSize = 10.sp, letterSpacing = 1.5.sp)
                        if (!isFuture) {
                            Spacer(Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = AptaGray.copy(alpha = 0.6f),
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                // ── Flex space above content (centers the swipeable block) ────
                Spacer(modifier = Modifier.weight(1f))

                // ── Swipeable content: featured prayer + list ─────────────────
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer { translationX = swipeOffset.value },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (featuredPrayer != null && featuredEntry != null) {
                        Text(
                            text = featuredPrayer.displayName.uppercase(),
                            color = AptaGray,
                            fontSize = 11.sp,
                            letterSpacing = 2.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = featuredTimeNumber,
                                color = Color.White,
                                fontSize = 76.sp,
                                fontWeight = FontWeight.Light,
                                lineHeight = 76.sp
                            )
                            if (featuredAmPm.isNotEmpty()) {
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = featuredAmPm,
                                    color = AptaGray,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Light,
                                    modifier = Modifier.padding(bottom = 10.dp)
                                )
                            }
                        }
                        if (countdown.isNotEmpty()) {
                            Spacer(Modifier.height(4.dp))
                            Text(text = countdown, color = AptaGray, fontSize = 13.sp)
                        }
                        Spacer(Modifier.height(20.dp))
                    }

                    HorizontalDivider(
                        modifier = Modifier.width(48.dp),
                        color = AptaGray.copy(alpha = 0.25f),
                        thickness = 0.5.dp
                    )
                    Spacer(Modifier.height(8.dp))

                    PrayerDayView(
                        entries = listEntries,
                        timeFormat = settings.timeFormat,
                        fontSize = settings.fontSize
                    )
                }

                // ── Flex space below content ──────────────────────────────────
                Spacer(modifier = Modifier.weight(1f))

                // ── Qibla compass (above label) ───────────────────────────────
                AnimatedVisibility(
                    visible = showQibla,
                    enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
                    exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        QiblaStripCompass(
                            deviceHeading = deviceHeading,
                            qiblaDirection = qiblaDirection,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(2.dp))
                        // Small gray upward triangle between compass and QIBLA label
                        Canvas(modifier = Modifier.size(width = 10.dp, height = 6.dp)) {
                            val path = Path().apply {
                                moveTo(size.width / 2f, 0f)
                                lineTo(0f, size.height)
                                lineTo(size.width, size.height)
                                close()
                            }
                            drawPath(path, color = Color.White.copy(alpha = 0.30f), style = Fill)
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                }

                // ── QIBLA / FOUND label ───────────────────────────────────────
                Box(
                    modifier = Modifier
                        .clickable { showQibla = !showQibla }
                        .padding(horizontal = 24.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (showQibla && isQiblaAligned) "FOUND" else "QIBLA",
                        color = when {
                            showQibla && isQiblaAligned -> Color.White
                            showQibla                   -> AptaGray.copy(alpha = 0.8f)
                            else                        -> AptaGray.copy(alpha = 0.5f)
                        },
                        fontSize = 13.sp,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Normal
                    )
                }

                Spacer(Modifier.height(8.dp))
            }
        }
    }

    // ── Date picker dialog ────────────────────────────────────────────────────
    if (showDatePicker) {
        val initialMillis = selectedDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        vm.goToDate(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showSettings) {
        SettingsSheet(dataStore = dataStore, onDismiss = { showSettings = false })
    }
}
