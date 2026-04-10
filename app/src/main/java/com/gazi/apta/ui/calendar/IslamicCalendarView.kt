package com.gazi.apta.ui.calendar

import android.icu.util.IslamicCalendar
import androidx.compose.material3.*
import androidx.compose.runtime.*
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date

fun LocalDate.toHijri(offset: Int = 0): String {
    val islamicCal = IslamicCalendar()
    islamicCal.time = Date.from(
        this.plusDays(offset.toLong()).atStartOfDay(ZoneId.systemDefault()).toInstant()
    )
    val day   = islamicCal.get(IslamicCalendar.DAY_OF_MONTH)
    val month = islamicCal.get(IslamicCalendar.MONTH)
    val year  = islamicCal.get(IslamicCalendar.YEAR)
    return "$day ${islamicMonthName(month)} $year AH"
}

private fun islamicMonthName(month: Int): String = when (month) {
    0  -> "Muharram"
    1  -> "Safar"
    2  -> "Rabi' al-Awwal"
    3  -> "Rabi' al-Thani"
    4  -> "Jumada al-Awwal"
    5  -> "Jumada al-Thani"
    6  -> "Rajab"
    7  -> "Sha'ban"
    8  -> "Ramadan"
    9  -> "Shawwal"
    10 -> "Dhu al-Qi'dah"
    11 -> "Dhu al-Hijjah"
    else -> ""
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IslamicCalendarDialog(
    initialDate: LocalDate,
    hijriOffset: Int = 0,
    onDateSelected: (LocalDate) -> Unit,
    onDismiss: () -> Unit
) {
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initialDate
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                state.selectedDateMillis?.let { millis ->
                    val selected = java.time.Instant.ofEpochMilli(millis)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                    onDateSelected(selected)
                }
                onDismiss()
            }) { Text("OK") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    ) {
        DatePicker(
            state = state,
            title = {
                state.selectedDateMillis?.let { millis ->
                    val date = java.time.Instant.ofEpochMilli(millis)
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate()
                    Text(date.toHijri(hijriOffset), style = MaterialTheme.typography.bodySmall)
                }
            }
        )
    }
}
