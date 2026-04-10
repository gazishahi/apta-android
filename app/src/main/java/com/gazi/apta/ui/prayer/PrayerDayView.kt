package com.gazi.apta.ui.prayer

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gazi.apta.models.PrayerFontSize
import com.gazi.apta.models.PrayerTimeEntry
import com.gazi.apta.models.TimeFormat
import com.gazi.apta.ui.design.AptaGray
import java.time.format.DateTimeFormatter

@Composable
fun PrayerDayView(
    entries: List<PrayerTimeEntry>,
    timeFormat: TimeFormat,
    fontSize: PrayerFontSize,
    modifier: Modifier = Modifier
) {
    val use24h = timeFormat == TimeFormat.HOUR_24
    val nameSp = when (fontSize) {
        PrayerFontSize.SMALL  -> 14.sp
        PrayerFontSize.MEDIUM -> 16.sp
        PrayerFontSize.LARGE  -> 18.sp
    }
    val timeSp = when (fontSize) {
        PrayerFontSize.SMALL  -> 14.sp
        PrayerFontSize.MEDIUM -> 16.sp
        PrayerFontSize.LARGE  -> 18.sp
    }

    Column(modifier = modifier.fillMaxWidth()) {
        entries.forEach { entry ->
            PrayerRow(entry = entry, use24h = use24h, nameSp = nameSp, timeSp = timeSp)
        }
    }
}

@Composable
private fun PrayerRow(
    entry: PrayerTimeEntry,
    use24h: Boolean,
    nameSp: androidx.compose.ui.unit.TextUnit,
    timeSp: androidx.compose.ui.unit.TextUnit
) {
    val timeNumber = if (use24h)
        entry.time.format(DateTimeFormatter.ofPattern("HH:mm"))
    else
        entry.time.format(DateTimeFormatter.ofPattern("h:mm"))
    val amPm = if (!use24h) entry.time.format(DateTimeFormatter.ofPattern("a")) else ""

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 56.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = entry.name.displayName,
            color = AptaGray,
            fontSize = nameSp
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = timeNumber,
                color = Color.White,
                fontSize = timeSp
            )
            if (amPm.isNotEmpty()) {
                Spacer(Modifier.width(4.dp))
                Text(
                    text = amPm,
                    color = AptaGray,
                    fontSize = (timeSp.value * 0.72f).sp
                )
            }
        }
    }
}
