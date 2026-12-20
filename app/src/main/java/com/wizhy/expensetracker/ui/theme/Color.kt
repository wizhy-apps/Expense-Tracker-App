package com.wizhy.expensetracker.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class WizhyColorTokens(
    val backgroundPrimary: Color,
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val borderSubtle: Color,
    val accentPrimary: Color,
    val accentGlow: Color,
    val incomeMint: Color,
    val expenseCoral: Color,
    val warningAmber: Color,
    val transferCyan: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val isDark: Boolean,
    // Extended Lavender Fintech tokens
    val heroGradientStart: Color,
    val heroGradientMid: Color,
    val heroGradientEnd: Color,
    val incomeSoftBg: Color,
    val expenseSoftBg: Color,
    val accentSoftBg: Color,
    val chartPurple: Color,
    val chartBlue: Color,
    val chartGreen: Color,
    val chartOrange: Color,
    val darkBannerBg: Color,
)

val WizhyLightTokens = WizhyColorTokens(
    backgroundPrimary = Color(0xFFF6F6FA),
    surfaceCard = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFF0EFF5),
    borderSubtle = Color(0xFFEAEAF0),
    accentPrimary = Color(0xFF7C5CFC),
    accentGlow = Color(0x247C5CFC),
    incomeMint = Color(0xFF10B981),
    expenseCoral = Color(0xFFEF4444),
    warningAmber = Color(0xFFF97316),
    transferCyan = Color(0xFF2E90FA),
    textPrimary = Color(0xFF111318),
    textSecondary = Color(0xFF6B7280),
    isDark = false,
    heroGradientStart = Color(0xFF8B5CF6),
    heroGradientMid = Color(0xFFB59CFF),
    heroGradientEnd = Color(0xFFECE6FF),
    incomeSoftBg = Color(0xFFE8F5FF),
    expenseSoftBg = Color(0xFFFFEFEA),
    accentSoftBg = Color(0xFFF2EEFF),
    chartPurple = Color(0xFF8B5CF6),
    chartBlue = Color(0xFF2E90FA),
    chartGreen = Color(0xFF22C55E),
    chartOrange = Color(0xFFF97316),
    darkBannerBg = Color(0xFF111318),
)

val WizhyDarkTokens = WizhyColorTokens(
    backgroundPrimary = Color(0xFF0F0E17),
    surfaceCard = Color(0xFF1A1826),
    surfaceElevated = Color(0xFF242134),
    borderSubtle = Color(0xFF2E2A42),
    accentPrimary = Color(0xFF9D84FF),
    accentGlow = Color(0x2E9D84FF),
    incomeMint = Color(0xFF34D399),
    expenseCoral = Color(0xFFF87171),
    warningAmber = Color(0xFFFB923C),
    transferCyan = Color(0xFF60A5FA),
    textPrimary = Color(0xFFF5F3FF),
    textSecondary = Color(0xFFA1A1B5),
    isDark = true,
    heroGradientStart = Color(0xFF4C35B5),
    heroGradientMid = Color(0xFF6D51D9),
    heroGradientEnd = Color(0xFF1A1826),
    incomeSoftBg = Color(0xFF1A2A3A),
    expenseSoftBg = Color(0xFF332024),
    accentSoftBg = Color(0xFF261F42),
    chartPurple = Color(0xFFA78BFA),
    chartBlue = Color(0xFF60A5FA),
    chartGreen = Color(0xFF4ADE80),
    chartOrange = Color(0xFFFB923C),
    darkBannerBg = Color(0xFF26223B),
)

val LocalWizhyColors = staticCompositionLocalOf { WizhyLightTokens }
