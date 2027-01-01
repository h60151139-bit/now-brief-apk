package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp
import com.example.data.model.BriefTimeBlock
import com.example.data.model.BriefTimePeriod
import com.example.data.model.SpecialBriefMode

val LocalBriefPalette = staticCompositionLocalOf { LightMorningPalette }

private val NowBriefShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun NowBriefTheme(
  period: BriefTimePeriod = BriefTimePeriod.MORNING,
  timeBlock: BriefTimeBlock = BriefTimeBlock.fromPeriod(period),
  isRaining: Boolean = false,
  specialMode: SpecialBriefMode = SpecialBriefMode.STANDARD,
  content: @Composable () -> Unit,
) {
  val target = paletteFor(
    period = period,
    isLight = true,
    isRaining = isRaining,
    specialMode = specialMode,
    timeBlock = timeBlock,
  )
  val animSpec = tween<androidx.compose.ui.graphics.Color>(durationMillis = 550)

  val animatedPalette =
    BriefThemePalette(
      period = timeBlock.period,
      timeBlock = timeBlock,
      isLight = true,
      bgTop = animateColorAsState(target.bgTop, animSpec, label = "bgTop").value,
      bgBottom = animateColorAsState(target.bgBottom, animSpec, label = "bgBottom").value,
      bgGlowPrimary = animateColorAsState(target.bgGlowPrimary, animSpec, label = "glow1").value,
      bgGlowSecondary = animateColorAsState(target.bgGlowSecondary, animSpec, label = "glow2").value,
      bgGlowAccent = animateColorAsState(target.bgGlowAccent, animSpec, label = "glow3").value,
      cardSurface = animateColorAsState(target.cardSurface, animSpec, label = "cardSurf").value,
      cardBorder = animateColorAsState(target.cardBorder, animSpec, label = "cardBorder").value,
      cardDivider = animateColorAsState(target.cardDivider, animSpec, label = "cardDiv").value,
      bannerSurface = animateColorAsState(target.bannerSurface, animSpec, label = "bannerSurf").value,
      bannerBorder = animateColorAsState(target.bannerBorder, animSpec, label = "bannerBorder").value,
      sheetSurface = animateColorAsState(target.sheetSurface, animSpec, label = "sheetSurf").value,
      textPrimary = animateColorAsState(target.textPrimary, animSpec, label = "txtPrim").value,
      textSecondary = animateColorAsState(target.textSecondary, animSpec, label = "txtSec").value,
      textMuted = animateColorAsState(target.textMuted, animSpec, label = "txtMute").value,
      tipHeader = animateColorAsState(target.tipHeader, animSpec, label = "tipHdr").value,
      learnHowAccent = animateColorAsState(target.learnHowAccent, animSpec, label = "learnAcc").value,
      iconCircleBg = animateColorAsState(target.iconCircleBg, animSpec, label = "iconBg").value,
      iconCircleBorder = animateColorAsState(target.iconCircleBorder, animSpec, label = "iconBrd").value,
      selectedHourBg = animateColorAsState(target.selectedHourBg, animSpec, label = "selHrBg").value,
      selectedHourBorder = animateColorAsState(target.selectedHourBorder, animSpec, label = "selHrBrd").value,
      accentColor = animateColorAsState(target.accentColor, animSpec, label = "accent").value,
      rippleColor = animateColorAsState(target.rippleColor, animSpec, label = "ripple").value,
      moteColor = animateColorAsState(target.moteColor, animSpec, label = "mote").value,
    )

  val colorScheme =
    lightColorScheme(
      primary = animatedPalette.accentColor,
      onPrimary = animatedPalette.bannerSurface,
      secondary = animatedPalette.learnHowAccent,
      background = animatedPalette.bgBottom,
      onBackground = animatedPalette.textPrimary,
      surface = animatedPalette.sheetSurface,
      onSurface = animatedPalette.textPrimary,
      surfaceVariant = animatedPalette.cardSurface,
      onSurfaceVariant = animatedPalette.textMuted,
      outline = animatedPalette.cardBorder,
    )

  val isArabic = com.example.domain.AppLocale.isArabic(androidx.compose.ui.platform.LocalContext.current)

  CompositionLocalProvider(LocalBriefPalette provides animatedPalette) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = nowBriefTypography(isArabic),
      shapes = NowBriefShapes,
      content = content,
    )
  }
}
