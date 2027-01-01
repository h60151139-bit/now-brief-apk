package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.data.model.BriefTimeBlock
import com.example.data.model.BriefTimePeriod
import com.example.data.model.SpecialBriefMode

@Immutable
data class BriefThemePalette(
  val period: BriefTimePeriod,
  val timeBlock: BriefTimeBlock = BriefTimeBlock.fromPeriod(period),
  val isLight: Boolean,
  val bgTop: Color,
  val bgBottom: Color,
  val bgGlowPrimary: Color,
  val bgGlowSecondary: Color,
  val bgGlowAccent: Color,
  val cardSurface: Color,
  val cardBorder: Color,
  val cardDivider: Color,
  val bannerSurface: Color,
  val bannerBorder: Color,
  val sheetSurface: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val textMuted: Color,
  val tipHeader: Color,
  val learnHowAccent: Color,
  val iconCircleBg: Color,
  val iconCircleBorder: Color,
  val selectedHourBg: Color,
  val selectedHourBorder: Color,
  val accentColor: Color,
  val rippleColor: Color,
  val moteColor: Color,
)

// ==================== LIGHT-MODE PASTEL PALETTES (7 SHARED TIME BLOCKS) ====================

// Time to shine (03:00–04:59): Warm gold → coral-rose pastel
val LightTimeToShinePalette =
  BriefThemePalette(
    period = BriefTimePeriod.MORNING,
    timeBlock = BriefTimeBlock.TIME_TO_SHINE,
    isLight = true,
    bgTop = Color(0xFFFFF0C7),
    bgBottom = Color(0xFFFFDCE2),
    bgGlowPrimary = Color(0xFFFFE29A).copy(alpha = 0.78f),
    bgGlowSecondary = Color(0xFFFFC9C9).copy(alpha = 0.72f),
    bgGlowAccent = Color(0xFFFFF6DE).copy(alpha = 0.68f),
    cardSurface = Color(0xFFFFFFFF).copy(alpha = 0.88f),
    cardBorder = Color(0xFF3A2420).copy(alpha = 0.08f),
    cardDivider = Color(0xFF3A2420).copy(alpha = 0.10f),
    bannerSurface = Color(0xFFFFFFFF).copy(alpha = 0.88f),
    bannerBorder = Color(0xFF3A2420).copy(alpha = 0.06f),
    sheetSurface = Color(0xFFFFF9F5),
    textPrimary = Color(0xFF1C2026),
    textSecondary = Color(0xFF282D35),
    textMuted = Color(0xFF665A5C),
    tipHeader = Color(0xFFEAF3FF),
    learnHowAccent = Color(0xFF3A82D9),
    iconCircleBg = Color(0xFFFFFFFF).copy(alpha = 0.88f),
    iconCircleBorder = Color(0xFF3A2420).copy(alpha = 0.08f),
    selectedHourBg = Color(0xFFFFFFFF).copy(alpha = 0.22f),
    selectedHourBorder = Color(0xFFFFFFFF).copy(alpha = 0.56f),
    accentColor = Color(0xFFE86787),
    rippleColor = Color(0xFF1A2230).copy(alpha = 0.12f),
    moteColor = Color(0xFFFFF7E6).copy(alpha = 0.85f),
  )

// Morning brief (05:00–11:29): Sky-blue → mint-aqua pastel
val LightMorningPalette =
  BriefThemePalette(
    period = BriefTimePeriod.MORNING,
    timeBlock = BriefTimeBlock.MORNING_BRIEF,
    isLight = true,
    bgTop = Color(0xFFC8ECFF),
    bgBottom = Color(0xFFD9F8EE),
    bgGlowPrimary = Color(0xFFAEF3E6).copy(alpha = 0.82f),
    bgGlowSecondary = Color(0xFFC2E3FF).copy(alpha = 0.72f),
    bgGlowAccent = Color(0xFFEBFBFF).copy(alpha = 0.68f),
    cardSurface = Color(0xFFFFFFFF).copy(alpha = 0.88f),
    cardBorder = Color(0xFF1A2230).copy(alpha = 0.08f),
    cardDivider = Color(0xFF1A2230).copy(alpha = 0.10f),
    bannerSurface = Color(0xFFFFFFFF).copy(alpha = 0.88f),
    bannerBorder = Color(0xFF1A2230).copy(alpha = 0.06f),
    sheetSurface = Color(0xFFF6FAFF),
    textPrimary = Color(0xFF1C2026),
    textSecondary = Color(0xFF282D35),
    textMuted = Color(0xFF5D6675),
    tipHeader = Color(0xFFEAF3FF),
    learnHowAccent = Color(0xFF3A82D9),
    iconCircleBg = Color(0xFFFFFFFF).copy(alpha = 0.88f),
    iconCircleBorder = Color(0xFF1A2230).copy(alpha = 0.08f),
    selectedHourBg = Color(0xFFFFFFFF).copy(alpha = 0.22f),
    selectedHourBorder = Color(0xFFFFFFFF).copy(alpha = 0.56f),
    accentColor = Color(0xFF5B9BE8),
    rippleColor = Color(0xFF1A2230).copy(alpha = 0.12f),
    moteColor = Color(0xFFFFFFFF).copy(alpha = 0.85f),
  )

// Midday brief (11:30–12:59): Aqua-blue → golden-amber pastel
val LightMiddayBriefPalette =
  BriefThemePalette(
    period = BriefTimePeriod.AFTERNOON,
    timeBlock = BriefTimeBlock.MIDDAY_BRIEF,
    isLight = true,
    bgTop = Color(0xFFC9F0FA),
    bgBottom = Color(0xFFFFEFC7),
    bgGlowPrimary = Color(0xFFC5F0EA).copy(alpha = 0.82f),
    bgGlowSecondary = Color(0xFFFFE4A8).copy(alpha = 0.72f),
    bgGlowAccent = Color(0xFFF7FBE8).copy(alpha = 0.68f),
    cardSurface = Color(0xFFFFFFFF).copy(alpha = 0.88f),
    cardBorder = Color(0xFF1A2630).copy(alpha = 0.08f),
    cardDivider = Color(0xFF1A2630).copy(alpha = 0.10f),
    bannerSurface = Color(0xFFFFFFFF).copy(alpha = 0.88f),
    bannerBorder = Color(0xFF1A2630).copy(alpha = 0.06f),
    sheetSurface = Color(0xFFF8FBF7),
    textPrimary = Color(0xFF1C2026),
    textSecondary = Color(0xFF282D35),
    textMuted = Color(0xFF5A656B),
    tipHeader = Color(0xFFEAF3FF),
    learnHowAccent = Color(0xFF3E88D4),
    iconCircleBg = Color(0xFFFFFFFF).copy(alpha = 0.88f),
    iconCircleBorder = Color(0xFF1A2630).copy(alpha = 0.08f),
    selectedHourBg = Color(0xFFFFFFFF).copy(alpha = 0.22f),
    selectedHourBorder = Color(0xFFFFFFFF).copy(alpha = 0.56f),
    accentColor = Color(0xFF47B3D6),
    rippleColor = Color(0xFF1A2230).copy(alpha = 0.12f),
    moteColor = Color(0xFFFFFBEA).copy(alpha = 0.85f),
  )

// Good Afternoon (13:00–14:59): Golden-amber → sage-teal pastel
val LightAfternoonPalette =
  BriefThemePalette(
    period = BriefTimePeriod.AFTERNOON,
    timeBlock = BriefTimeBlock.GOOD_AFTERNOON,
    isLight = true,
    bgTop = Color(0xFFFBF0C9),
    bgBottom = Color(0xFFCDECE2),
    bgGlowPrimary = Color(0xFFF5E3A8).copy(alpha = 0.82f),
    bgGlowSecondary = Color(0xFFBFE7D8).copy(alpha = 0.74f),
    bgGlowAccent = Color(0xFFF2FAF3).copy(alpha = 0.68f),
    cardSurface = Color(0xFFFFFFFF).copy(alpha = 0.88f),
    cardBorder = Color(0xFF1A2230).copy(alpha = 0.08f),
    cardDivider = Color(0xFF1A2230).copy(alpha = 0.10f),
    bannerSurface = Color(0xFFFFFFFF).copy(alpha = 0.88f),
    bannerBorder = Color(0xFF1A2230).copy(alpha = 0.06f),
    sheetSurface = Color(0xFFF9FAF4),
    textPrimary = Color(0xFF1C2026),
    textSecondary = Color(0xFF282D35),
    textMuted = Color(0xFF5D6670),
    tipHeader = Color(0xFFEAF3FF),
    learnHowAccent = Color(0xFF3E88D4),
    iconCircleBg = Color(0xFFFFFFFF).copy(alpha = 0.88f),
    iconCircleBorder = Color(0xFF1A2230).copy(alpha = 0.08f),
    selectedHourBg = Color(0xFFFFFFFF).copy(alpha = 0.22f),
    selectedHourBorder = Color(0xFFFFFFFF).copy(alpha = 0.56f),
    accentColor = Color(0xFF5B9BE8),
    rippleColor = Color(0xFF1A2230).copy(alpha = 0.12f),
    moteColor = Color(0xFFFFF8EC).copy(alpha = 0.85f),
  )

// Afternoon energy (15:00–17:59): Deep orange → soft peach-amber pastel
val LightAfternoonEnergyPalette =
  BriefThemePalette(
    period = BriefTimePeriod.AFTERNOON,
    timeBlock = BriefTimeBlock.AFTERNOON_ENERGY,
    isLight = true,
    bgTop = Color(0xFFFFD8B8),
    bgBottom = Color(0xFFFFF1DA),
    bgGlowPrimary = Color(0xFFFFBE91).copy(alpha = 0.72f),
    bgGlowSecondary = Color(0xFFFFE2B3).copy(alpha = 0.76f),
    bgGlowAccent = Color(0xFFFFF5E6).copy(alpha = 0.68f),
    cardSurface = Color(0xFFFFFFFF).copy(alpha = 0.88f),
    cardBorder = Color(0xFF3D2314).copy(alpha = 0.08f),
    cardDivider = Color(0xFF3D2314).copy(alpha = 0.10f),
    bannerSurface = Color(0xFFFFFFFF).copy(alpha = 0.88f),
    bannerBorder = Color(0xFF3D2314).copy(alpha = 0.06f),
    sheetSurface = Color(0xFFFFFAF5),
    textPrimary = Color(0xFF1C2026),
    textSecondary = Color(0xFF282D35),
    textMuted = Color(0xFF695B52),
    tipHeader = Color(0xFFEAF3FF),
    learnHowAccent = Color(0xFF3A82D9),
    iconCircleBg = Color(0xFFFFFFFF).copy(alpha = 0.88f),
    iconCircleBorder = Color(0xFF3D2314).copy(alpha = 0.08f),
    selectedHourBg = Color(0xFFFFFFFF).copy(alpha = 0.22f),
    selectedHourBorder = Color(0xFFFFFFFF).copy(alpha = 0.56f),
    accentColor = Color(0xFFE86A2C),
    rippleColor = Color(0xFF1A2230).copy(alpha = 0.12f),
    moteColor = Color(0xFFFFF6E8).copy(alpha = 0.85f),
  )

// Evening brief (18:00–20:59): Periwinkle-lavender → soft rose-pink pastel
val LightEveningPalette =
  BriefThemePalette(
    period = BriefTimePeriod.EVENING,
    timeBlock = BriefTimeBlock.EVENING_BRIEF,
    isLight = true,
    bgTop = Color(0xFFDCE0FA),
    bgBottom = Color(0xFFFADEEB),
    bgGlowPrimary = Color(0xFFCFCFF8).copy(alpha = 0.82f),
    bgGlowSecondary = Color(0xFFF5CFE4).copy(alpha = 0.74f),
    bgGlowAccent = Color(0xFFF3ECF9).copy(alpha = 0.66f),
    cardSurface = Color(0xFFFFFFFF).copy(alpha = 0.88f),
    cardBorder = Color(0xFF1A2230).copy(alpha = 0.08f),
    cardDivider = Color(0xFF1A2230).copy(alpha = 0.10f),
    bannerSurface = Color(0xFFFFFFFF).copy(alpha = 0.88f),
    bannerBorder = Color(0xFF1A2230).copy(alpha = 0.06f),
    sheetSurface = Color(0xFFFAF7FB),
    textPrimary = Color(0xFF1C2026),
    textSecondary = Color(0xFF282D35),
    textMuted = Color(0xFF5E6576),
    tipHeader = Color(0xFFEAF3FF),
    learnHowAccent = Color(0xFF3A82D9),
    iconCircleBg = Color(0xFFFFFFFF).copy(alpha = 0.88f),
    iconCircleBorder = Color(0xFF1A2230).copy(alpha = 0.08f),
    selectedHourBg = Color(0xFFFFFFFF).copy(alpha = 0.22f),
    selectedHourBorder = Color(0xFFFFFFFF).copy(alpha = 0.56f),
    accentColor = Color(0xFF7B8BF4),
    rippleColor = Color(0xFF1A2230).copy(alpha = 0.12f),
    moteColor = Color(0xFFFFFFFF).copy(alpha = 0.82f),
  )

// Late night recap (21:00–02:59): Royal indigo → violet pastel
val LightNightPalette =
  BriefThemePalette(
    period = BriefTimePeriod.NIGHT,
    timeBlock = BriefTimeBlock.LATE_NIGHT_RECAP,
    isLight = true,
    bgTop = Color(0xFFD5DAFA),
    bgBottom = Color(0xFFE4D8FA),
    bgGlowPrimary = Color(0xFFC4CDF8).copy(alpha = 0.84f),
    bgGlowSecondary = Color(0xFFD9C8F5).copy(alpha = 0.82f),
    bgGlowAccent = Color(0xFFECEEF9).copy(alpha = 0.68f),
    cardSurface = Color(0xFFFFFFFF).copy(alpha = 0.88f),
    cardBorder = Color(0xFF1A2230).copy(alpha = 0.08f),
    cardDivider = Color(0xFF1A2230).copy(alpha = 0.10f),
    bannerSurface = Color(0xFFFFFFFF).copy(alpha = 0.88f),
    bannerBorder = Color(0xFF1A2230).copy(alpha = 0.06f),
    sheetSurface = Color(0xFFF7F6FC),
    textPrimary = Color(0xFF1C2026),
    textSecondary = Color(0xFF282D35),
    textMuted = Color(0xFF5D6670),
    tipHeader = Color(0xFFEAF3FF),
    learnHowAccent = Color(0xFF3A82D9),
    iconCircleBg = Color(0xFFFFFFFF).copy(alpha = 0.88f),
    iconCircleBorder = Color(0xFF1A2230).copy(alpha = 0.08f),
    selectedHourBg = Color(0xFFFFFFFF).copy(alpha = 0.22f),
    selectedHourBorder = Color(0xFFFFFFFF).copy(alpha = 0.56f),
    accentColor = Color(0xFF4349C4),
    rippleColor = Color(0xFF1A2230).copy(alpha = 0.12f),
    moteColor = Color(0xFFFFFCEB).copy(alpha = 0.88f),
  )

// ==================== DARK-MODE PALETTES ====================

val DarkMorningPalette =
  BriefThemePalette(
    period = BriefTimePeriod.MORNING,
    isLight = false,
    bgTop = Color(0xFF0E1424),
    bgBottom = Color(0xFF121A30),
    bgGlowPrimary = Color(0xFF1B3A4B).copy(alpha = 0.42f),
    bgGlowSecondary = Color(0xFF284266).copy(alpha = 0.25f),
    bgGlowAccent = Color(0xFF1B2B45).copy(alpha = 0.20f),
    cardSurface = Color(0xFF222A3E).copy(alpha = 0.86f),
    cardBorder = Color(0xFFFFFFFF).copy(alpha = 0.09f),
    cardDivider = Color(0xFFFFFFFF).copy(alpha = 0.11f),
    bannerSurface = Color(0xFF0C1220).copy(alpha = 0.88f),
    bannerBorder = Color(0xFFFFFFFF).copy(alpha = 0.07f),
    sheetSurface = Color(0xFF141C30),
    textPrimary = Color(0xFFF5F7FB),
    textSecondary = Color(0xFFE3E8F2),
    textMuted = Color(0xFF9EAAC0),
    tipHeader = Color(0xFF9DB0CA),
    learnHowAccent = Color(0xFF8ABAC6),
    iconCircleBg = Color(0xFF1F2A40).copy(alpha = 0.65f),
    iconCircleBorder = Color(0xFFFFFFFF).copy(alpha = 0.22f),
    selectedHourBg = Color(0xFFFFFFFF).copy(alpha = 0.09f),
    selectedHourBorder = Color(0xFF8ABAC6).copy(alpha = 0.45f),
    accentColor = Color(0xFF6FA8FF),
    rippleColor = Color(0xFFFFFFFF).copy(alpha = 0.22f),
    moteColor = Color(0xFFB5E3F8).copy(alpha = 0.80f),
  )

val DarkAfternoonPalette =
  BriefThemePalette(
    period = BriefTimePeriod.AFTERNOON,
    isLight = false,
    bgTop = Color(0xFF0E1424),
    bgBottom = Color(0xFF121A30),
    bgGlowPrimary = Color(0xFF1D4463).copy(alpha = 0.44f),
    bgGlowSecondary = Color(0xFF20536A).copy(alpha = 0.24f),
    bgGlowAccent = Color(0xFF1A314A).copy(alpha = 0.22f),
    cardSurface = Color(0xFF20283E).copy(alpha = 0.86f),
    cardBorder = Color(0xFFFFFFFF).copy(alpha = 0.10f),
    cardDivider = Color(0xFFFFFFFF).copy(alpha = 0.11f),
    bannerSurface = Color(0xFF0C1220).copy(alpha = 0.88f),
    bannerBorder = Color(0xFFFFFFFF).copy(alpha = 0.08f),
    sheetSurface = Color(0xFF141C30),
    textPrimary = Color(0xFFF6F8FC),
    textSecondary = Color(0xFFE4E9F3),
    textMuted = Color(0xFF9EAAC0),
    tipHeader = Color(0xFF9FB4CF),
    learnHowAccent = Color(0xFF88BCC8),
    iconCircleBg = Color(0xFF1E2940).copy(alpha = 0.68f),
    iconCircleBorder = Color(0xFFFFFFFF).copy(alpha = 0.22f),
    selectedHourBg = Color(0xFFFFFFFF).copy(alpha = 0.09f),
    selectedHourBorder = Color(0xFF88BCC8).copy(alpha = 0.48f),
    accentColor = Color(0xFF5FA8FF),
    rippleColor = Color(0xFFFFFFFF).copy(alpha = 0.22f),
    moteColor = Color(0xFFB5E3F8).copy(alpha = 0.80f),
  )

val DarkEveningPalette =
  BriefThemePalette(
    period = BriefTimePeriod.EVENING,
    isLight = false,
    bgTop = Color(0xFF11152B),
    bgBottom = Color(0xFF161D3A),
    bgGlowPrimary = Color(0xFF4B3749).copy(alpha = 0.34f),
    bgGlowSecondary = Color(0xFF2B3568).copy(alpha = 0.36f),
    bgGlowAccent = Color(0xFF232B52).copy(alpha = 0.22f),
    cardSurface = Color(0xFF21263F).copy(alpha = 0.84f),
    cardBorder = Color(0xFFFFFFFF).copy(alpha = 0.09f),
    cardDivider = Color(0xFFFFFFFF).copy(alpha = 0.11f),
    bannerSurface = Color(0xFF0C101F).copy(alpha = 0.88f),
    bannerBorder = Color(0xFFFFFFFF).copy(alpha = 0.07f),
    sheetSurface = Color(0xFF161B33),
    textPrimary = Color(0xFFF6F6FB),
    textSecondary = Color(0xFFE5E6F2),
    textMuted = Color(0xFFA7ACC4),
    tipHeader = Color(0xFFB0B3CE),
    learnHowAccent = Color(0xFF8EBEC9),
    iconCircleBg = Color(0xFF262D4B).copy(alpha = 0.62f),
    iconCircleBorder = Color(0xFFFFFFFF).copy(alpha = 0.22f),
    selectedHourBg = Color(0xFFFFFFFF).copy(alpha = 0.09f),
    selectedHourBorder = Color(0xFF8EBEC9).copy(alpha = 0.45f),
    accentColor = Color(0xFF9BA8FF),
    rippleColor = Color(0xFFFFFFFF).copy(alpha = 0.22f),
    moteColor = Color(0xFFEAF2FF).copy(alpha = 0.80f),
  )

val DarkNightPalette =
  BriefThemePalette(
    period = BriefTimePeriod.NIGHT,
    isLight = false,
    bgTop = Color(0xFF080B18),
    bgBottom = Color(0xFF0C1122),
    bgGlowPrimary = Color(0xFF151F3E).copy(alpha = 0.42f),
    bgGlowSecondary = Color(0xFF0F1830).copy(alpha = 0.35f),
    bgGlowAccent = Color(0xFF111B33).copy(alpha = 0.25f),
    cardSurface = Color(0xFF1B2030).copy(alpha = 0.88f),
    cardBorder = Color(0xFFFFFFFF).copy(alpha = 0.07f),
    cardDivider = Color(0xFFFFFFFF).copy(alpha = 0.09f),
    bannerSurface = Color(0xFF080B15).copy(alpha = 0.92f),
    bannerBorder = Color(0xFFFFFFFF).copy(alpha = 0.06f),
    sheetSurface = Color(0xFF101526),
    textPrimary = Color(0xFFEEF2F9),
    textSecondary = Color(0xFFD8DFED),
    textMuted = Color(0xFF8F9DB5),
    tipHeader = Color(0xFF8FA4C2),
    learnHowAccent = Color(0xFF82A8BA),
    iconCircleBg = Color(0xFF182034).copy(alpha = 0.7f),
    iconCircleBorder = Color(0xFFFFFFFF).copy(alpha = 0.20f),
    selectedHourBg = Color(0xFFFFFFFF).copy(alpha = 0.08f),
    selectedHourBorder = Color(0xFF82A8BA).copy(alpha = 0.42f),
    accentColor = Color(0xFF7D9FE8),
    rippleColor = Color(0xFFFFFFFF).copy(alpha = 0.22f),
    moteColor = Color(0xFFEAF2FF).copy(alpha = 0.85f),
  )

// ==================== LIGHT-MODE RAIN PASTEL PALETTES ====================

val LightRainMorningPalette =
  LightMorningPalette.copy(
    bgTop = Color(0xFFD9E3F0),
    bgBottom = Color(0xFFE1E4F4),
    bgGlowPrimary = Color(0xFFC8D5EB).copy(alpha = 0.85f),
    bgGlowSecondary = Color(0xFFD4CEF0).copy(alpha = 0.72f),
    bgGlowAccent = Color(0xFFE6ECF7).copy(alpha = 0.65f),
    cardSurface = Color(0xFFF3F4FC).copy(alpha = 0.84f),
    cardBorder = Color(0xFF3E4A7A).copy(alpha = 0.14f),
    tipHeader = Color(0xFF4D5882),
    learnHowAccent = Color(0xFF4D6CC2),
    accentColor = Color(0xFF5670C9),
    moteColor = Color(0xFFBBD4F5).copy(alpha = 0.85f),
  )

val LightRainAfternoonPalette =
  LightAfternoonPalette.copy(
    bgTop = Color(0xFFE0E2F4),
    bgBottom = Color(0xFFD7E4F3),
    bgGlowPrimary = Color(0xFFD0C9EE).copy(alpha = 0.86f),
    bgGlowSecondary = Color(0xFFC3D7EC).copy(alpha = 0.74f),
    bgGlowAccent = Color(0xFFEAEBF8).copy(alpha = 0.65f),
    cardSurface = Color(0xFFF4F3FC).copy(alpha = 0.85f),
    cardBorder = Color(0xFF554A8A).copy(alpha = 0.14f),
    tipHeader = Color(0xFF5C5287),
    learnHowAccent = Color(0xFF6658B3),
    accentColor = Color(0xFF6658B3),
    moteColor = Color(0xFFC2CCF5).copy(alpha = 0.85f),
  )

val LightRainEveningPalette =
  LightEveningPalette.copy(
    bgTop = Color(0xFFD6DCEC),
    bgBottom = Color(0xFFE2E0EE),
    bgGlowPrimary = Color(0xFFC5CBE3).copy(alpha = 0.80f),
    bgGlowSecondary = Color(0xFFD1C9E6).copy(alpha = 0.72f),
    bgGlowAccent = Color(0xFFE3E7F2).copy(alpha = 0.60f),
    cardSurface = Color(0xFFF1F3FA).copy(alpha = 0.84f),
    cardBorder = Color(0xFF39426E).copy(alpha = 0.14f),
    tipHeader = Color(0xFF49527D),
    learnHowAccent = Color(0xFF4A62B0),
    accentColor = Color(0xFF4A62B0),
    moteColor = Color(0xFFC5D2EC).copy(alpha = 0.82f),
  )

val LightRainNightPalette =
  LightNightPalette.copy(
    bgTop = Color(0xFFCFD8E6),
    bgBottom = Color(0xFFD9E1EC),
    bgGlowPrimary = Color(0xFFBCCAE0).copy(alpha = 0.82f),
    bgGlowSecondary = Color(0xFFC7D0E4).copy(alpha = 0.75f),
    bgGlowAccent = Color(0xFFDCE4F0).copy(alpha = 0.65f),
    cardSurface = Color(0xFFEDF2F8).copy(alpha = 0.85f),
    cardBorder = Color(0xFF2D3C5E).copy(alpha = 0.14f),
    tipHeader = Color(0xFF405070),
    learnHowAccent = Color(0xFF3D65A6),
    accentColor = Color(0xFF3D65A6),
    moteColor = Color(0xFFC4D6EC).copy(alpha = 0.85f),
  )

// ==================== DARK-MODE RAIN & STORM PALETTES ====================

val DarkRainMorningPalette =
  DarkMorningPalette.copy(
    bgTop = Color(0xFF101326),
    bgBottom = Color(0xFF1A1B38),
    bgGlowPrimary = Color(0xFF3C3366).copy(alpha = 0.48f),
    bgGlowSecondary = Color(0xFF243A5E).copy(alpha = 0.34f),
    bgGlowAccent = Color(0xFF2B284C).copy(alpha = 0.28f),
    cardSurface = Color(0xFF302E52).copy(alpha = 0.88f),
    cardBorder = Color(0xFFC4B5FD).copy(alpha = 0.18f),
    tipHeader = Color(0xFFD1C4F7),
    learnHowAccent = Color(0xFF9FB4F8),
    accentColor = Color(0xFF8C9EFF),
  )

val DarkRainAfternoonPalette =
  DarkAfternoonPalette.copy(
    bgTop = Color(0xFF10162B),
    bgBottom = Color(0xFF1B1C3A),
    bgGlowPrimary = Color(0xFF4A3C78).copy(alpha = 0.46f),
    bgGlowSecondary = Color(0xFF233F66).copy(alpha = 0.34f),
    bgGlowAccent = Color(0xFF2E2854).copy(alpha = 0.28f),
    cardSurface = Color(0xFF6B5C9B).copy(alpha = 0.86f),
    cardBorder = Color(0xFFE0D7FF).copy(alpha = 0.20f),
    tipHeader = Color(0xFFEDE7FF),
    learnHowAccent = Color(0xFFB3C4FF),
    accentColor = Color(0xFFA78BFA),
  )

val DarkRainEveningPalette =
  DarkEveningPalette.copy(
    bgTop = Color(0xFF0E1228),
    bgBottom = Color(0xFF191D3D),
    bgGlowPrimary = Color(0xFF36356B).copy(alpha = 0.46f),
    bgGlowSecondary = Color(0xFF1F2B56).copy(alpha = 0.40f),
    bgGlowAccent = Color(0xFF282652).copy(alpha = 0.28f),
    cardSurface = Color(0xFF2A2F54).copy(alpha = 0.88f),
    cardBorder = Color(0xFFB8C4FF).copy(alpha = 0.16f),
    tipHeader = Color(0xFFC5CEF5),
    learnHowAccent = Color(0xFF95B8F5),
    accentColor = Color(0xFF8FA8FF),
  )

val DarkRainNightPalette =
  DarkNightPalette.copy(
    bgTop = Color(0xFF060A16),
    bgBottom = Color(0xFF0C142B),
    bgGlowPrimary = Color(0xFF182A52).copy(alpha = 0.48f),
    bgGlowSecondary = Color(0xFF1C2047).copy(alpha = 0.40f),
    bgGlowAccent = Color(0xFF111C38).copy(alpha = 0.28f),
    cardSurface = Color(0xFF18223E).copy(alpha = 0.90f),
    cardBorder = Color(0xFF9DB8FF).copy(alpha = 0.14f),
    tipHeader = Color(0xFFA5BFE6),
    learnHowAccent = Color(0xFF82B1FF),
    accentColor = Color(0xFF7CA4F0),
  )

// ==================== SPECIAL ONE UI BRIEF PALETTES ====================

// Weekend wake-up: Soft misty lavender-blue pastel (light mode only)
val WeekendWakeupLightPalette =
  BriefThemePalette(
    period = BriefTimePeriod.MORNING,
    isLight = true,
    bgTop = Color(0xFFDCE6FA),
    bgBottom = Color(0xFFECEAF8),
    bgGlowPrimary = Color(0xFFD8D6F7).copy(alpha = 0.78f),
    bgGlowSecondary = Color(0xFFCEE3FC).copy(alpha = 0.72f),
    bgGlowAccent = Color(0xFFEAF0FF).copy(alpha = 0.65f),
    cardSurface = Color(0xFFFFFFFF).copy(alpha = 0.86f),
    cardBorder = Color(0xFF3E4A7A).copy(alpha = 0.12f),
    cardDivider = Color(0xFF1A2230).copy(alpha = 0.10f),
    bannerSurface = Color(0xFFF7F8FD).copy(alpha = 0.94f),
    bannerBorder = Color(0xFF1A2230).copy(alpha = 0.06f),
    sheetSurface = Color(0xFFF7F8FC),
    textPrimary = Color(0xFF1C2026),
    textSecondary = Color(0xFF282D35),
    textMuted = Color(0xFF5D6675),
    tipHeader = Color(0xFF4F5D82),
    learnHowAccent = Color(0xFF3A82D9),
    iconCircleBg = Color(0xFFF6F7FC).copy(alpha = 0.90f),
    iconCircleBorder = Color(0xFF1A2230).copy(alpha = 0.12f),
    selectedHourBg = Color(0xFF3A82D9).copy(alpha = 0.11f),
    selectedHourBorder = Color(0xFF3A82D9).copy(alpha = 0.42f),
    accentColor = Color(0xFF4C6EDB),
    rippleColor = Color(0xFF1A2230).copy(alpha = 0.12f),
    moteColor = Color(0xFFFFFFFF).copy(alpha = 0.85f),
  )

// Weekend nightcap: Airy cool sky-slate pastel (light mode only)
val WeekendNightcapLightPalette =
  BriefThemePalette(
    period = BriefTimePeriod.NIGHT,
    isLight = true,
    bgTop = Color(0xFFD6E6F4),
    bgBottom = Color(0xFFEAF0F7),
    bgGlowPrimary = Color(0xFFC7DFEE).copy(alpha = 0.80f),
    bgGlowSecondary = Color(0xFFD3E1F5).copy(alpha = 0.72f),
    bgGlowAccent = Color(0xFFE6F1FA).copy(alpha = 0.65f),
    cardSurface = Color(0xFFF3F7FC).copy(alpha = 0.88f),
    cardBorder = Color(0xFF2B4668).copy(alpha = 0.12f),
    cardDivider = Color(0xFF1A2230).copy(alpha = 0.10f),
    bannerSurface = Color(0xFFF7FAFD).copy(alpha = 0.94f),
    bannerBorder = Color(0xFF1A2230).copy(alpha = 0.06f),
    sheetSurface = Color(0xFFF5F8FC),
    textPrimary = Color(0xFF1C2026),
    textSecondary = Color(0xFF282D35),
    textMuted = Color(0xFF566374),
    tipHeader = Color(0xFF49627E),
    learnHowAccent = Color(0xFF3A82D9),
    iconCircleBg = Color(0xFFF5F8FC).copy(alpha = 0.90f),
    iconCircleBorder = Color(0xFF1A2230).copy(alpha = 0.12f),
    selectedHourBg = Color(0xFF3A82D9).copy(alpha = 0.11f),
    selectedHourBorder = Color(0xFF3A82D9).copy(alpha = 0.42f),
    accentColor = Color(0xFF3A82D9),
    rippleColor = Color(0xFF1A2230).copy(alpha = 0.12f),
    moteColor = Color(0xFFFFFFFF).copy(alpha = 0.85f),
  )

// End of the day: Calm soft blue-mist twilight pastel (light mode only)
val EndOfDayLightPalette =
  BriefThemePalette(
    period = BriefTimePeriod.NIGHT,
    isLight = true,
    bgTop = Color(0xFFD5E3F3),
    bgBottom = Color(0xFFEBF0F7),
    bgGlowPrimary = Color(0xFFC9DCF2).copy(alpha = 0.80f),
    bgGlowSecondary = Color(0xFFDADCEF).copy(alpha = 0.72f),
    bgGlowAccent = Color(0xFFEBF3FA).copy(alpha = 0.65f),
    cardSurface = Color(0xFFF2F6FC).copy(alpha = 0.88f),
    cardBorder = Color(0xFF2F4568).copy(alpha = 0.12f),
    cardDivider = Color(0xFF1A2230).copy(alpha = 0.10f),
    bannerSurface = Color(0xFFF7F9FD).copy(alpha = 0.94f),
    bannerBorder = Color(0xFF1A2230).copy(alpha = 0.06f),
    sheetSurface = Color(0xFFF6F8FC),
    textPrimary = Color(0xFF1C2026),
    textSecondary = Color(0xFF282D35),
    textMuted = Color(0xFF566275),
    tipHeader = Color(0xFF4A607D),
    learnHowAccent = Color(0xFF3A82D9),
    iconCircleBg = Color(0xFFF6F8FC).copy(alpha = 0.90f),
    iconCircleBorder = Color(0xFF1A2230).copy(alpha = 0.12f),
    selectedHourBg = Color(0xFF3A82D9).copy(alpha = 0.11f),
    selectedHourBorder = Color(0xFF3A82D9).copy(alpha = 0.42f),
    accentColor = Color(0xFF3A82D9),
    rippleColor = Color(0xFF1A2230).copy(alpha = 0.12f),
    moteColor = Color(0xFFFFFFFF).copy(alpha = 0.85f),
  )

// Midday brief: Airy sky-blue pastel gradient matching One UI Midday brief
val MiddaySkyBluePalette =
  BriefThemePalette(
    period = BriefTimePeriod.AFTERNOON,
    isLight = true,
    bgTop = Color(0xFFC5DFF9),
    bgBottom = Color(0xFFEDF6FF),
    bgGlowPrimary = Color(0xFFC2E8F5).copy(alpha = 0.85f),
    bgGlowSecondary = Color(0xFFCAE3FF).copy(alpha = 0.78f),
    bgGlowAccent = Color(0xFFE3F5EC).copy(alpha = 0.70f),
    cardSurface = Color(0xFF4D90E2),
    cardBorder = Color(0xFF3A7BD5).copy(alpha = 0.22f),
    cardDivider = Color(0xFFFFFFFF).copy(alpha = 0.24f),
    bannerSurface = Color(0xFFF7FAFF).copy(alpha = 0.94f),
    bannerBorder = Color(0xFF1A2230).copy(alpha = 0.06f),
    sheetSurface = Color(0xFFF6FAFF),
    textPrimary = Color(0xFF1D232D),
    textSecondary = Color(0xFF28303D),
    textMuted = Color(0xFF566275),
    tipHeader = Color(0xFFE4F0FF),
    learnHowAccent = Color(0xFF357AE0),
    iconCircleBg = Color(0xFFF6F9FE).copy(alpha = 0.90f),
    iconCircleBorder = Color(0xFF1A2230).copy(alpha = 0.14f),
    selectedHourBg = Color(0xFFFFFFFF).copy(alpha = 0.20f),
    selectedHourBorder = Color(0xFFFFFFFF).copy(alpha = 0.55f),
    accentColor = Color(0xFF3E84E0),
    rippleColor = Color(0xFF1A2230).copy(alpha = 0.12f),
    moteColor = Color(0xFFFFFFFF).copy(alpha = 0.82f),
  )

// ==================== SPECIAL ONE UI DARK PALETTES ====================

val WeekendWakeupDarkPalette =
  DarkMorningPalette.copy(
    bgTop = Color(0xFF0E1428),
    bgBottom = Color(0xFF171E3A),
    bgGlowPrimary = Color(0xFF2B3566).copy(alpha = 0.42f),
    bgGlowSecondary = Color(0xFF1D3A5E).copy(alpha = 0.34f),
    bgGlowAccent = Color(0xFF232B52).copy(alpha = 0.24f),
    cardSurface = Color(0xFF242D47).copy(alpha = 0.88f),
    cardBorder = Color(0xFFFFFFFF).copy(alpha = 0.10f),
    learnHowAccent = Color(0xFF8FB4FF),
    accentColor = Color(0xFF7FA6FA),
  )

val WeekendNightcapDarkPalette =
  DarkNightPalette.copy(
    bgTop = Color(0xFF112130),
    bgBottom = Color(0xFF182A3B),
    bgGlowPrimary = Color(0xFF1E3F52).copy(alpha = 0.45f),
    bgGlowSecondary = Color(0xFF243B5C).copy(alpha = 0.36f),
    bgGlowAccent = Color(0xFF162738).copy(alpha = 0.28f),
    cardSurface = Color(0xFF334358).copy(alpha = 0.86f),
    cardBorder = Color(0xFFFFFFFF).copy(alpha = 0.11f),
    tipHeader = Color(0xFFB4C5DA),
    learnHowAccent = Color(0xFF7EC5C4),
    accentColor = Color(0xFF7EC5C4),
  )

val EndOfDayDarkPalette =
  DarkNightPalette.copy(
    bgTop = Color(0xFF121C2B),
    bgBottom = Color(0xFF1A2538),
    bgGlowPrimary = Color(0xFF1E354D).copy(alpha = 0.42f),
    bgGlowSecondary = Color(0xFF283454).copy(alpha = 0.35f),
    bgGlowAccent = Color(0xFF162336).copy(alpha = 0.28f),
    cardSurface = Color(0xFF2F3C50).copy(alpha = 0.88f),
    cardBorder = Color(0xFFFFFFFF).copy(alpha = 0.10f),
    tipHeader = Color(0xFFBAC8DC),
    learnHowAccent = Color(0xFF7AB8BF),
    accentColor = Color(0xFF7AB8BF),
  )

val MiddayDarkPalette =
  DarkAfternoonPalette.copy(
    bgTop = Color(0xFF0C1A33),
    bgBottom = Color(0xFF13264A),
    bgGlowPrimary = Color(0xFF1D4F85).copy(alpha = 0.46f),
    bgGlowSecondary = Color(0xFF24608F).copy(alpha = 0.34f),
    bgGlowAccent = Color(0xFF15325C).copy(alpha = 0.26f),
    cardSurface = Color(0xFF2B5EA8),
    cardBorder = Color(0xFFFFFFFF).copy(alpha = 0.16f),
    cardDivider = Color(0xFFFFFFFF).copy(alpha = 0.22f),
    tipHeader = Color(0xFFE4F0FF),
    learnHowAccent = Color(0xFF8CC0FF),
    accentColor = Color(0xFF6DAEFF),
  )

// Shared icon pigment constants
val SunGoldCore = Color(0xFFFFCA3A)
val SunGoldOuter = Color(0xFFF6A623)
val MoonGold = Color(0xFFFEE072)
val MoonCream = Color(0xFFF7E7A9)
val CloudLight = Color(0xFFF1F5FB)
val CloudShadow = Color(0xFFD3DCEB)
val RainBlue = Color(0xFF6BB7FF)
val MistGrey = Color(0xFFB5C4D8)
val StarSparkle = Color(0xFFFDF3C6)
val MiniBadgeBlue = Color(0xFF6BA2FF)

// ==================== DARK-MODE EXTRA BLOCK PALETTES ====================

val DarkTimeToShinePalette =
  DarkMorningPalette.copy(
    timeBlock = BriefTimeBlock.TIME_TO_SHINE,
    bgTop = Color(0xFF261A10),
    bgBottom = Color(0xFF2B1520),
    bgGlowPrimary = Color(0xFF5A3B1E).copy(alpha = 0.42f),
    bgGlowSecondary = Color(0xFF542234).copy(alpha = 0.36f),
    accentColor = Color(0xFFF18C6D),
  )

val DarkMiddayBriefPalette =
  DarkAfternoonPalette.copy(
    timeBlock = BriefTimeBlock.MIDDAY_BRIEF,
    bgTop = Color(0xFF0E202B),
    bgBottom = Color(0xFF241E12),
    bgGlowPrimary = Color(0xFF1C4E63).copy(alpha = 0.44f),
    bgGlowSecondary = Color(0xFF54431D).copy(alpha = 0.34f),
    accentColor = Color(0xFF54CBEB),
  )

val DarkAfternoonEnergyPalette =
  DarkAfternoonPalette.copy(
    timeBlock = BriefTimeBlock.AFTERNOON_ENERGY,
    bgTop = Color(0xFF29140D),
    bgBottom = Color(0xFF241A10),
    bgGlowPrimary = Color(0xFF6B3014).copy(alpha = 0.42f),
    bgGlowSecondary = Color(0xFF5E3F1E).copy(alpha = 0.34f),
    accentColor = Color(0xFFFF7E33),
  )

fun paletteFor(
  period: BriefTimePeriod,
  isLight: Boolean,
  isRaining: Boolean = false,
  specialMode: SpecialBriefMode = SpecialBriefMode.STANDARD,
  timeBlock: BriefTimeBlock = BriefTimeBlock.fromPeriod(period),
): BriefThemePalette {
  val base =
    if (isLight) {
      when {
        isRaining && timeBlock == BriefTimeBlock.MORNING_BRIEF -> LightRainMorningPalette.copy(timeBlock = timeBlock)
        isRaining && timeBlock == BriefTimeBlock.MIDDAY_BRIEF -> LightRainAfternoonPalette.copy(timeBlock = timeBlock)
        isRaining && timeBlock == BriefTimeBlock.GOOD_AFTERNOON -> LightRainAfternoonPalette.copy(timeBlock = timeBlock)
        isRaining && timeBlock == BriefTimeBlock.AFTERNOON_ENERGY -> LightRainAfternoonPalette.copy(timeBlock = timeBlock)
        isRaining && timeBlock == BriefTimeBlock.EVENING_BRIEF -> LightRainEveningPalette.copy(timeBlock = timeBlock)
        isRaining && timeBlock == BriefTimeBlock.LATE_NIGHT_RECAP -> LightRainNightPalette.copy(timeBlock = timeBlock)
        timeBlock == BriefTimeBlock.TIME_TO_SHINE -> LightTimeToShinePalette
        timeBlock == BriefTimeBlock.MORNING_BRIEF -> LightMorningPalette
        timeBlock == BriefTimeBlock.MIDDAY_BRIEF -> LightMiddayBriefPalette
        timeBlock == BriefTimeBlock.GOOD_AFTERNOON -> LightAfternoonPalette
        timeBlock == BriefTimeBlock.AFTERNOON_ENERGY -> LightAfternoonEnergyPalette
        timeBlock == BriefTimeBlock.EVENING_BRIEF -> LightEveningPalette
        else -> LightNightPalette
      }
    } else {
      when {
        isRaining && timeBlock == BriefTimeBlock.MORNING_BRIEF -> DarkRainMorningPalette.copy(timeBlock = timeBlock)
        isRaining && timeBlock == BriefTimeBlock.MIDDAY_BRIEF -> DarkRainAfternoonPalette.copy(timeBlock = timeBlock)
        isRaining && timeBlock == BriefTimeBlock.GOOD_AFTERNOON -> DarkRainAfternoonPalette.copy(timeBlock = timeBlock)
        isRaining && timeBlock == BriefTimeBlock.AFTERNOON_ENERGY -> DarkRainAfternoonPalette.copy(timeBlock = timeBlock)
        isRaining && timeBlock == BriefTimeBlock.EVENING_BRIEF -> DarkRainEveningPalette.copy(timeBlock = timeBlock)
        isRaining && timeBlock == BriefTimeBlock.LATE_NIGHT_RECAP -> DarkRainNightPalette.copy(timeBlock = timeBlock)
        timeBlock == BriefTimeBlock.TIME_TO_SHINE -> DarkTimeToShinePalette
        timeBlock == BriefTimeBlock.MORNING_BRIEF -> DarkMorningPalette
        timeBlock == BriefTimeBlock.MIDDAY_BRIEF -> DarkMiddayBriefPalette
        timeBlock == BriefTimeBlock.GOOD_AFTERNOON -> DarkAfternoonPalette
        timeBlock == BriefTimeBlock.AFTERNOON_ENERGY -> DarkAfternoonEnergyPalette
        timeBlock == BriefTimeBlock.EVENING_BRIEF -> DarkEveningPalette
        else -> DarkNightPalette
      }
    }
  return base.copy(period = timeBlock.period, timeBlock = timeBlock)
}
