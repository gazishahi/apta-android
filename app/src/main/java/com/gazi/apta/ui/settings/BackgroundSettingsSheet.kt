package com.gazi.apta.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gazi.apta.data.AppDataStore
import com.gazi.apta.models.BackgroundPreset
import com.gazi.apta.models.BackgroundTheme
import com.gazi.apta.models.BackgroundVariant
import kotlinx.coroutines.launch

private val BgSheetBg   = Color(0xFF0F0F0F)
private val BgCardBg    = Color(0xFF1C1C1E)
private val BgHeaderClr = Color(0xFF6B7280)
private val BgValueClr  = Color(0xFF3B82F6)
private val BgLabelClr  = Color.White
private val BgDivClr    = Color(0xFF38383A)
private val SwitchOnClr = Color(0xFF34C759)
private val SwitchOffClr= Color(0xFF636366)
private val ProBadgeBg  = Color(0xFFD97706)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackgroundSettingsSheet(
    dataStore: AppDataStore,
    isProUser: Boolean,
    onDismiss: () -> Unit,
    onUnlockPro: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val currentTheme by dataStore.backgroundTheme.collectAsStateWithLifecycle(BackgroundTheme())

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        dragHandle = null,
        containerColor = BgSheetBg,
        modifier = Modifier.fillMaxHeight(0.92f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
        ) {
            // ── Navigation bar ────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 12.dp)
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Back",
                        tint = BgValueClr
                    )
                }
                Text(
                    text = "Background",
                    color = BgLabelClr,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.align(Alignment.Center)
                )
                if (!isProUser) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 16.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(ProBadgeBg)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "apta pro",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            HorizontalDivider(color = BgDivClr, thickness = 0.5.dp)

            Spacer(Modifier.height(16.dp))

            // ── Section header ────────────────────────────────────────────────
            Text(
                text = "BACKGROUND COLOR",
                color = BgHeaderClr,
                fontSize = 12.sp,
                letterSpacing = 0.8.sp,
                modifier = Modifier.padding(start = 20.dp, bottom = 10.dp)
            )

            // ── Color grid ────────────────────────────────────────────────────
            val allPresets = BackgroundPreset.entries

            // 4-column grid — render as rows of 4 to avoid nested scroll issues
            val rows = (allPresets.size + 3) / 4
            Column(modifier = Modifier.padding(horizontal = 12.dp)) {
                // "None" row element + up to 3 presets in first row
                val firstRowItems = listOf(null) + allPresets.take(3)
                SwatchRow(
                    items = firstRowItems,
                    currentTheme = currentTheme,
                    isProUser = isProUser,
                    onSelectNone = {
                        scope.launch { dataStore.saveBackgroundTheme(BackgroundTheme()) }
                    },
                    onSelectPreset = { preset ->
                        scope.launch {
                            dataStore.saveBackgroundTheme(currentTheme.copy(presetName = preset.name))
                        }
                    },
                    onUnlockPro = onUnlockPro
                )
                // Remaining rows
                for (rowIdx in 1 until (allPresets.size + 3) / 4 + 1) {
                    val start = rowIdx * 4 - 1
                    val end   = (start + 4).coerceAtMost(allPresets.size)
                    if (start >= allPresets.size) break
                    val rowPresets = allPresets.subList(start, end)
                    SwatchRow(
                        items = rowPresets.map { it },
                        currentTheme = currentTheme,
                        isProUser = isProUser,
                        onSelectNone = {},
                        onSelectPreset = { preset ->
                            scope.launch {
                                dataStore.saveBackgroundTheme(currentTheme.copy(presetName = preset.name))
                            }
                        },
                        onUnlockPro = onUnlockPro
                    )
                }
            }

            // ── Adaptive toggle (only when a preset is active) ────────────────
            if (currentTheme.presetName != null) {
                Spacer(Modifier.height(24.dp))
                Text(
                    text = "DISPLAY",
                    color = BgHeaderClr,
                    fontSize = 12.sp,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.padding(start = 20.dp, bottom = 10.dp)
                )
                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(BgCardBg)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Adaptive", color = BgLabelClr, fontSize = 16.sp)
                            Text(
                                text = "Automatically switch between light and dark based on system theme",
                                color = BgHeaderClr,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Switch(
                            checked = currentTheme.variant == BackgroundVariant.ADAPTIVE,
                            onCheckedChange = { on ->
                                scope.launch {
                                    dataStore.saveBackgroundTheme(
                                        currentTheme.copy(
                                            variant = if (on) BackgroundVariant.ADAPTIVE else BackgroundVariant.DARK
                                        )
                                    )
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = SwitchOnClr,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = SwitchOffClr
                            )
                        )
                    }
                    if (currentTheme.variant != BackgroundVariant.ADAPTIVE) {
                        HorizontalDivider(color = BgDivClr, thickness = 0.5.dp, modifier = Modifier.padding(start = 16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Dark Mode", color = BgLabelClr, fontSize = 16.sp)
                            Switch(
                                checked = currentTheme.variant == BackgroundVariant.DARK,
                                onCheckedChange = { dark ->
                                    scope.launch {
                                        dataStore.saveBackgroundTheme(
                                            currentTheme.copy(
                                                variant = if (dark) BackgroundVariant.DARK else BackgroundVariant.LIGHT
                                            )
                                        )
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = SwitchOnClr,
                                    uncheckedThumbColor = Color.White,
                                    uncheckedTrackColor = SwitchOffClr
                                )
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

/**
 * A row of up to 4 swatch items. Items can be null (for the "None" swatch) or BackgroundPreset.
 */
@Composable
private fun SwatchRow(
    items: List<Any?>,
    currentTheme: BackgroundTheme,
    isProUser: Boolean,
    onSelectNone: () -> Unit,
    onSelectPreset: (BackgroundPreset) -> Unit,
    onUnlockPro: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { item ->
            when (item) {
                null -> {
                    // "None" swatch
                    val isSelected = currentTheme.presetName == null
                    SwatchItem(
                        color = Color(0xFF2C2C2E),
                        label = "None",
                        isSelected = isSelected,
                        isEnabled = true,
                        onClick = onSelectNone,
                        modifier = Modifier.weight(1f)
                    )
                }
                is BackgroundPreset -> {
                    val isSelected = currentTheme.presetName == item.name
                    SwatchItem(
                        color = item.darkColor,
                        label = item.displayName,
                        isSelected = isSelected,
                        isEnabled = isProUser,
                        onClick = { if (isProUser) onSelectPreset(item) else onUnlockPro() },
                        modifier = Modifier.weight(1f)
                    )
                }
                else -> Spacer(Modifier.weight(1f))
            }
        }
        // Pad remaining slots to maintain 4-column grid
        repeat(4 - items.size) {
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun SwatchItem(
    color: Color,
    label: String,
    isSelected: Boolean,
    isEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .aspectRatio(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(color)
                .then(
                    if (isSelected)
                        Modifier.border(2.dp, Color(0xFF3B82F6), RoundedCornerShape(10.dp))
                    else
                        Modifier
                )
                .clickable(onClick = onClick)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            color = if (isEnabled || label == "None") Color(0xFF9CA3AF) else Color(0xFF4B5563),
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
