package com.amit.deskhub.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Apple StandBy-inspired dynamic palette.
 * EveningDusk runs all day (6:00 AM - 10:00 PM),
 * StandByNight activates automatically at 10:00 PM (22:00 - 06:00).
 */
data class DeskHubPalette(
    val isNight: Boolean,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val orbPrimary: Color,
    val orbSecondary: Color,
    val orbTertiary: Color,
    val glassSurface: Color,
    val glassBorder: Color,
    val pillSurface: Color,
    val pillBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val accentSoft: Color,
    val okButtonBg: Color,
    val okButtonText: Color,
    val calendarHighlight: Color,
    val statusGreen: Color,
    val statusBlue: Color
)

val EveningDuskPalette = DeskHubPalette(
    isNight = false,
    bgTop = Color(0xFF17152B),
    bgMid = Color(0xFF241B35),
    bgBottom = Color(0xFF331D2C),
    orbPrimary = Color(0x596366F1),
    orbSecondary = Color(0x52F97316),
    orbTertiary = Color(0x38EC4899),
    glassSurface = Color(0x941C182C),
    glassBorder = Color(0x26FFFFFF),
    pillSurface = Color(0x1AFFFFFF),
    pillBorder = Color(0x18FFFFFF),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFFCBD5E1),
    accent = Color(0xFFFB923C),
    accentSoft = Color(0x33FB923C),
    okButtonBg = Color(0xFFEA580C),
    okButtonText = Color(0xFFFFFFFF),
    calendarHighlight = Color(0xFFFB923C),
    statusGreen = Color(0xFF10B981),
    statusBlue = Color(0xFF3B82F6)
)

val StandByNightPalette = DeskHubPalette(
    isNight = true,
    bgTop = Color(0xFF000000),
    bgMid = Color(0xFF000000),
    bgBottom = Color(0xFF050202),
    orbPrimary = Color(0x18DC2626),
    orbSecondary = Color(0x14B45309),
    orbTertiary = Color(0x00000000),
    glassSurface = Color(0xD9141416),
    glassBorder = Color(0x29FF453A),
    pillSurface = Color(0x1AFF453A),
    pillBorder = Color(0x29FF453A),
    textPrimary = Color(0xFFFF453A),
    textSecondary = Color(0xFFB9382E),
    accent = Color(0xFFFF453A),
    accentSoft = Color(0x29FF453A),
    okButtonBg = Color(0x38FF453A),
    okButtonText = Color(0xFFFF6961),
    calendarHighlight = Color(0xFFFF453A),
    statusGreen = Color(0xFFFF6961),
    statusBlue = Color(0xFFB9382E)
)
