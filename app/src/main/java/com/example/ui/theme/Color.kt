package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Executive Royal Navy + Burnished Construction Gold Palette
val NavyPrimary = Color(0xFF0F2942)
val NavyDeep = Color(0xFF081B2E)
val NavyAccent = Color(0xFF1E4E79)
val NavyContainer = Color(0xFFDCEAFB)
val OnNavyContainer = Color(0xFF07213B)

// Keep aliases so all screens seamlessly inherit the upgraded Royal Navy brand
val TealPrimary = NavyPrimary
val TealDark = NavyDeep
val TealLight = Color(0xFFBAE6FD)
val TealContainer = NavyContainer
val OnTealContainer = OnNavyContainer

// Burnished Construction Gold / Amber Accent
val AmberSecondary = Color(0xFFD97706)
val GoldHighlight = Color(0xFFF59E0B)
val AmberContainer = Color(0xFFFEF3C7)
val OnAmberContainer = Color(0xFF78350F)

// High-Contrast Daylight Surfaces (Light Mode)
val ConcreteBg = Color(0xFFF3F6FA)
val CardWhite = Color(0xFFFFFFFF)
val SlateSurfaceVariant = Color(0xFFE2E8F0)
val InkCharcoal = Color(0xFF0B1320)
val SlateMuted = Color(0xFF475569)
val SlateOutline = Color(0xFFCBD5E1)

// Semantic Financial Colors
val SurplusGreen = Color(0xFF059669)
val SurplusBg = Color(0xFFECFDF5)
val DeficitRed = Color(0xFFDC2626)
val DeficitBg = Color(0xFFFEF2F2)
val PendingAmber = Color(0xFFD97706)
val PendingBg = Color(0xFFFFFBEB)
val BankBlue = Color(0xFF2563EB)
val BankBg = Color(0xFFEFF6FF)

// Executive Obsidian Blueprint Surfaces (Dark Mode)
val DarkPrimaryAccent = Color(0xFF38BDF8)
val DarkOnPrimary = Color(0xFF041C2C)
val DarkPrimaryContainer = Color(0xFF12324F)
val DarkAmber = Color(0xFFFBBF24)
val DarkBg = Color(0xFF070E17)
val DarkSurface = Color(0xFF0F1C2C)
val DarkSurfaceVariant = Color(0xFF1A2B40)
val DarkInk = Color(0xFFF1F5F9)
val DarkMuted = Color(0xFF94A3B8)
val DarkOutline = Color(0xFF293F59)

// 12 Construction Category Chart Colors (Vibrant & Distinguishable in Light + Dark)
val CategoryPalette = listOf(
    Color(0xFF0EA5E9), // 1. Cement & Concrete
    Color(0xFF2563EB), // 2. Steel / Saria
    Color(0xFFEA580C), // 3. Bricks / Awwal Eintein
    Color(0xFFF59E0B), // 4. Sand / Rait
    Color(0xFF64748B), // 5. Crush / Bajri
    Color(0xFF10B981), // 6. Labor / Mistri & Mazdoor
    Color(0xFF8B5CF6), // 7. Contractor / Thekedar
    Color(0xFF06B6D4), // 8. Electrical & Plumbing
    Color(0xFFEC4899), // 9. Woodwork & Marble/Tiles
    Color(0xFF84CC16), // 10. Transport & Cartage
    Color(0xFFA855F7), // 11. Commission / Registry & Legal
    Color(0xFF94A3B8)  // 12. Others
)
