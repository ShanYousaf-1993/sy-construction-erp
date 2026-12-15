package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Stylish Architectural Obsidian Charcoal & Champagne Gold Palette (No Blue!)
val ObsidianPrimary = Color(0xFF1C1917)   // Rich Matte Charcoal
val ObsidianDeep = Color(0xFF12100E)      // Deep Onyx Header
val ObsidianWarm = Color(0xFF2E2722)      // Warm Espresso-Bronze
val ChampagneGold = Color(0xFFD99B26)     // Signature Champagne Gold
val GoldHighlight = Color(0xFFF5C451)     // Luminous Gold Accent
val GoldContainer = Color(0xFFFEF3C7)
val OnGoldContainer = Color(0xFF6B3E06)

// Backward-compatible semantic aliases across screens
val NavyPrimary = ObsidianPrimary
val NavyDeep = ObsidianDeep
val NavyAccent = ObsidianWarm
val TealPrimary = ObsidianPrimary
val TealDark = ObsidianDeep
val TealLight = Color(0xFFFDE68A)
val TealContainer = Color(0xFFF3ECE2)
val OnTealContainer = Color(0xFF29211B)

// Secondary Warm Copper / Amber Accent
val AmberSecondary = Color(0xFFB45309)
val AmberContainer = Color(0xFFFEF3C7)
val OnAmberContainer = Color(0xFF78350F)

// Light Mode Surfaces (Warm Architectural Limestone & Crisp Ivory)
val LimestoneBg = Color(0xFFF6F4F0)
val CardIvory = Color(0xFFFFFFFF)
val StoneSurfaceVariant = Color(0xFFEBE6DF)
val InkCharcoal = Color(0xFF171412)
val StoneMuted = Color(0xFF57534E)
val StoneOutline = Color(0xFFD6D0C8)

// Semantic Financial Colors
val SurplusGreen = Color(0xFF047857)
val SurplusBg = Color(0xFFECFDF5)
val DeficitRed = Color(0xFFDC2626)
val DeficitBg = Color(0xFFFEF2F2)
val PendingAmber = Color(0xFFB45309)
val PendingBg = Color(0xFFFFFBEB)
val BankBlue = Color(0xFF0F766E)         // Architectural Emerald-Teal for Bank (No harsh blue!)
val BankBg = Color(0xFFF0FDFA)

// Dark Mode Surfaces (Matte Obsidian & Warm Graphite)
val DarkGoldPrimary = Color(0xFFF5C451)
val DarkOnGold = Color(0xFF1B1408)
val DarkGoldContainer = Color(0xFF362A17)
val DarkCopper = Color(0xFFFB923C)
val DarkBg = Color(0xFF0C0B0A)
val DarkSurface = Color(0xFF171513)
val DarkSurfaceVariant = Color(0xFF24201C)
val DarkInk = Color(0xFFFAF8F5)
val DarkMuted = Color(0xFFA8A29E)
val DarkOutline = Color(0xFF332D27)

// 12 Construction Category Chart Colors (Editorial Earth, Emerald, Copper & Gold)
val CategoryPalette = listOf(
    Color(0xFFD99B26), // 1. Cement & Concrete
    Color(0xFF0F766E), // 2. Steel / Saria
    Color(0xFFC2410C), // 3. Bricks / Awwal Eintein
    Color(0xFFF59E0B), // 4. Sand / Rait
    Color(0xFF57534E), // 5. Crush / Bajri
    Color(0xFF059669), // 6. Labor / Mistri & Mazdoor
    Color(0xFF9333EA), // 7. Contractor / Thekedar
    Color(0xFF0D9488), // 8. Electrical & Plumbing
    Color(0xFFBE185D), // 9. Woodwork & Marble/Tiles
    Color(0xFF65A30D), // 10. Transport & Cartage
    Color(0xFFB45309), // 11. Commission / Registry & Legal
    Color(0xFF78716C)  // 12. Others
)
