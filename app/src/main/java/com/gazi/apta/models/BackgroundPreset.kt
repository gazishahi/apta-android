package com.gazi.apta.models

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable

enum class BackgroundPreset(
    val displayName: String,
    val lightColor: Color,
    val darkColor: Color
) {
    EMERALD("Emerald",   Color(0xFFD1FAE5), Color(0xFF166534)),
    INDIGO("Indigo",     Color(0xFFE0E7FF), Color(0xFF3730A3)),
    ROSE("Rose",         Color(0xFFFFE4E6), Color(0xFF9F1239)),
    AMBER("Amber",       Color(0xFFFEF3C7), Color(0xFF92400E)),
    TEAL("Teal",         Color(0xFFCCFBF1), Color(0xFF115E59)),
    SLATE("Slate",       Color(0xFFF1F5F9), Color(0xFF1E293B)),
    MIDNIGHT("Midnight", Color(0xFFDBEAFE), Color(0xFF1E3A8A)),
    PURPLE("Purple",     Color(0xFFF3E8FF), Color(0xFF6B21A8))
}

enum class BackgroundVariant { ADAPTIVE, LIGHT, DARK }

@Serializable
data class BackgroundTheme(
    val presetName: String? = null,
    val variant: BackgroundVariant = BackgroundVariant.ADAPTIVE
) {
    val preset: BackgroundPreset?
        get() = presetName?.let { name -> BackgroundPreset.entries.find { it.name == name } }
}
