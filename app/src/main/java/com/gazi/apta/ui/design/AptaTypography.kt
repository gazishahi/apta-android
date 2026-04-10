package com.gazi.apta.ui.design

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val AptaTypography = Typography(
    // Large prayer time display (88sp light)
    displayLarge = TextStyle(
        fontSize = 88.sp,
        fontWeight = FontWeight.W300,
        letterSpacing = (-2).sp
    ),
    // Current prayer name label (13sp medium, 4sp tracking)
    labelMedium = TextStyle(
        fontSize = 13.sp,
        fontWeight = FontWeight.W500,
        letterSpacing = 4.sp
    ),
    // Upcoming prayer rows
    bodyLarge = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.W400),
    bodyMedium = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.W400),
    bodySmall = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.W400),
    // Onboarding title
    headlineLarge = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.W700),
    headlineMedium = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.W600),
    headlineSmall = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.W600),
    // Settings section header
    labelSmall = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.W500),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.W600),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.W500),
    titleSmall = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.W500)
)
