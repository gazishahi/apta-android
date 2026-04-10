package com.gazi.apta.ui.design

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Apta accent colors
val AptaGreen     = Color(0xFF10B981)
val AptaGreenDark = Color(0xFF059669)
val AptaBlue      = Color(0xFF3B82F6) // settings value accent
val AptaGray      = Color(0xFF9CA3AF) // secondary text / icons

val AptaLightScheme = lightColorScheme(
    primary = AptaGreen,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = Color(0xFF6B7280),
    onSecondary = Color.White,
    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF111827),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFF3F4F6),
    onSurfaceVariant = Color(0xFF6B7280),
    outline = Color(0xFF9CA3AF),
    outlineVariant = Color(0xFFE5E7EB),
)

val AptaDarkScheme = darkColorScheme(
    primary = AptaGreen,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF064E3B),
    onPrimaryContainer = Color(0xFFD1FAE5),
    secondary = AptaGray,
    onSecondary = Color.Black,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color(0xFF0F0F0F),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1C1C1E),
    onSurfaceVariant = AptaGray,
    outline = Color(0xFF6B7280),
    outlineVariant = Color(0xFF38383A),
)
