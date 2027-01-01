package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.BriefTip
import com.example.data.model.ClockFormat
import com.example.data.model.HourlyPoint
import com.example.data.model.SpecialBriefMode
import com.example.data.model.TemperatureUnit
import com.example.data.model.WeatherForecast
import com.example.data.model.WindUnit
import com.example.domain.AppLocale
import com.example.domain.BriefingGenerator
import com.example.domain.WeatherCodeMapper
import com.example.domain.formatLocalized
import com.example.domain.localizedName
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalBriefPalette
import com.example.ui.theme.PlusJakartaSansFontFamily

private val SunsetCoral = Color(0xFFFF8A80)

@Composable
fun HourlyBriefCard(
  forecast: WeatherForecast?,
  timelineHours: List<HourlyPoint>,
  primaryTip: BriefTip,
  secondaryTip: BriefTip,
  tempUnit: TemperatureUnit,
  windUnit: WindUnit,
  clockFormat: ClockFormat,
  showPrimaryTip: Boolean,
  showTempTrendTip: Boolean,
  enableHourDetailTap: Boolean,
  selectedHourIndex: Int?,
  onSelectHour: (Int) -> Unit,
  modifier: Modifier = Modifier,
  specialMode: SpecialBriefMode = SpecialBriefMode.STANDARD,
  showPollenOutlook: Boolean = true,
) {
  val palette = LocalBriefPalette.current
  val isArabic = AppLocale.isArabic(LocalContext.current)
  val headingFont = if (isArabic) FontFamily.SansSerif else PlusJakartaSansFontFamily
  val bodyFont = if (isArabic) FontFamily.SansSerif else InterFontFamily
  val cardShape = RoundedCornerShape(24.dp)
  val selectedPoint = selectedHourIndex?.let { timelineHours.getOrNull(it) }

  val isVibrantFilledCard = true
  val isLightSpecialStrip = false

  val cardBgBrush =
    Brush.verticalGradient(
      colors = listOf(
        Color(0xFF4F92E6).copy(alpha = 0.94f),
        Color(0xFF6FA8EF).copy(alpha = 0.92f),
      )
    )

  val cardContentInk = Color.White
  val tipHeaderColor = Color.White.copy(alpha = 0.80f)
  val mutedLabelColor = Color.White.copy(alpha = 0.88f)
  val dividerColor = Color.White.copy(alpha = 0.24f)
  val cardBorderColor = Color.White.copy(alpha = 0.22f)

  // Extract today's sunset hour/minute for inline timeline sunset marker
  val sunsetIso = forecast?.daily?.firstOrNull()?.sunsetIso.orEmpty()
  val sunsetHourMinute = remember(sunsetIso) { parseIsoHourMinute(sunsetIso) }

  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .testTag("hourly_brief_card")
        .clip(cardShape)
        .background(cardBgBrush)
        .border(
          width = 1.dp,
          color = cardBorderColor,
          shape = cardShape,
        )
        .padding(horizontal = 16.dp, vertical = 18.dp)
  ) {
    // Current-condition hero strip shown on standard briefs
    if (forecast != null && specialMode == SpecialBriefMode.STANDARD) {
      val today = forecast.daily.firstOrNull()
      val currentGlyph =
        WeatherCodeMapper.mapToGlyph(
          forecast.currentWeatherCode,
          forecast.currentIsDay,
          forecast.currentLocalHour,
        )
      val currentLabel =
        WeatherCodeMapper.mapToLabel(forecast.currentWeatherCode, forecast.currentIsDay, isArabic)

      Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        WeatherGlyphIcon(
          glyph = currentGlyph,
          contentDescription = currentLabel,
          size = 38.dp,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = tempUnit.formatShort(forecast.currentTempC, includeUnitLetter = true),
            fontFamily = headingFont,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = cardContentInk,
            maxLines = 1,
          )
          Text(
            text = forecast.location.localizedName(isArabic),
            fontFamily = bodyFont,
            fontWeight = FontWeight.Medium,
            fontSize = 12.5.sp,
            color = mutedLabelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
        Column(horizontalAlignment = Alignment.End) {
          Text(
            text = currentLabel,
            fontFamily = headingFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = cardContentInk,
            maxLines = 1,
          )
          if (today != null) {
            Text(
              text =
                "↑${tempUnit.formatShort(today.maxTempC, false)} / ↓${tempUnit.formatShort(today.minTempC, false)}",
              fontFamily = InterFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 12.sp,
              color = mutedLabelColor,
              maxLines = 1,
            )
          }
        }
      }
      HorizontalDivider(thickness = 0.85.dp, color = dividerColor)
      Spacer(modifier = Modifier.height(12.dp))
    }

    // 6-hour horizontal timeline row (highlights real sunset slot if it falls inside this window)
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      timelineHours.forEachIndexed { index, point ->
        val isSunsetSlot =
          !isVibrantFilledCard &&
            !isLightSpecialStrip &&
            sunsetHourMinute != null &&
            sunsetHourMinute.first == point.hourOfDay &&
            index in 1..4
        val isSelected = enableHourDetailTap && selectedHourIndex == index

        if (isSunsetSlot && sunsetHourMinute != null) {
          SunsetTimelineItem(
            timeLabel =
              BriefingGenerator.formatHourWithMinutes(
                sunsetHourMinute.first,
                sunsetHourMinute.second,
                clockFormat,
              ),
            mutedColor = mutedLabelColor,
            textColor = cardContentInk,
            modifier = Modifier.weight(1f),
          )
        } else {
          HourTimelineItem(
            point = point,
            timeLabel = BriefingGenerator.formatHourLabel(point.hourOfDay, clockFormat),
            tempLabel = tempUnit.formatShort(point.temperatureC, includeUnitLetter = false),
            isSelected = isSelected,
            clickable = enableHourDetailTap,
            mutedColor = mutedLabelColor,
            textColor = cardContentInk,
            onVibrantCard = isVibrantFilledCard,
            onClick = { onSelectHour(index) },
            modifier = Modifier.weight(1f).testTag("hour_item_$index"),
          )
        }
      }
    }

    // Inline expandable detail when user taps an hour
    AnimatedVisibility(
      visible = enableHourDetailTap && selectedPoint != null,
      enter = fadeIn() + expandVertically(),
      exit = fadeOut() + shrinkVertically(),
    ) {
      if (selectedPoint != null) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Spacer(modifier = Modifier.height(10.dp))
          SelectedHourDetailStrip(
            point = selectedPoint,
            timeLabel = BriefingGenerator.formatHourLabel(selectedPoint.hourOfDay, clockFormat),
            tempUnit = tempUnit,
            windUnit = windUnit,
            onVibrantCard = isVibrantFilledCard,
          )
        }
      }
    }

    val showPrimaryFiltered =
      showPrimaryTip && (showPollenOutlook || !primaryTip.title.contains("pollen", ignoreCase = true))
    val showSecondaryFiltered =
      showTempTrendTip && (showPollenOutlook || !secondaryTip.title.contains("pollen", ignoreCase = true))

    if (showPrimaryFiltered || showSecondaryFiltered) {
      Spacer(modifier = Modifier.height(14.dp))
      HorizontalDivider(thickness = 1.dp, color = dividerColor)
      Spacer(modifier = Modifier.height(14.dp))

      if (showPrimaryFiltered) {
        BriefTipBlock(
          tip = primaryTip,
          headerColor = tipHeaderColor,
          bodyColor = cardContentInk,
          testTag = "primary_tip_block",
        )
      }

      if (showPrimaryFiltered && showSecondaryFiltered) {
        Spacer(modifier = Modifier.height(14.dp))
      }

      if (showSecondaryFiltered) {
        BriefTipBlock(
          tip = secondaryTip,
          headerColor = tipHeaderColor,
          bodyColor = cardContentInk,
          testTag = "secondary_tip_block",
        )
      }
    }
  }
}

@Composable
private fun SunsetTimelineItem(
  timeLabel: String,
  mutedColor: Color,
  textColor: Color,
  modifier: Modifier = Modifier,
) {
  val palette = LocalBriefPalette.current
  Column(
    modifier = modifier.heightIn(min = 84.dp).padding(vertical = 8.dp, horizontal = 2.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
      text =
        timeLabel
          .replace(" AM", "")
          .replace(" PM", "")
          .replace(" ص", "")
          .replace(" م", ""),
      color = mutedColor,
      fontFamily = InterFontFamily,
      fontWeight = FontWeight.Medium,
      fontSize = 11.sp,
      maxLines = 1,
      textAlign = TextAlign.Center,
    )
    // Coral-pink half sun over horizon glyph
    Canvas(modifier = Modifier.size(28.dp)) {
      val cx = size.width / 2f
      val hy = size.height * 0.64f
      val r = size.minDimension * 0.28f
      drawArc(
        color = SunsetCoral,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(cx - r, hy - r),
        size = androidx.compose.ui.geometry.Size(r * 2f, r * 2f),
      )
      drawLine(
        color = textColor.copy(alpha = 0.85f),
        start = Offset(size.width * 0.16f, hy + 2f),
        end = Offset(size.width * 0.84f, hy + 2f),
        strokeWidth = 2.2f,
        cap = StrokeCap.Round,
      )
      val wave =
        Path().apply {
          moveTo(cx - r * 0.35f, hy + size.height * 0.14f)
          lineTo(cx, hy + size.height * 0.22f)
          lineTo(cx + r * 0.35f, hy + size.height * 0.14f)
        }
      drawPath(
        wave,
        color = SunsetCoral.copy(alpha = 0.85f),
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f, cap = StrokeCap.Round),
      )
    }
    Text(
      text = stringResource(R.string.sunset_label),
      color = textColor,
      fontFamily = if (AppLocale.isArabic(LocalContext.current)) FontFamily.SansSerif else PlusJakartaSansFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 12.sp,
      maxLines = 1,
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
private fun HourTimelineItem(
  point: HourlyPoint,
  timeLabel: String,
  tempLabel: String,
  isSelected: Boolean,
  clickable: Boolean,
  mutedColor: Color,
  textColor: Color,
  onVibrantCard: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalBriefPalette.current
  val itemShape = RoundedCornerShape(14.dp)

  Column(
    modifier =
      modifier
        .heightIn(min = 84.dp)
        .clip(itemShape)
        .background(
          when {
            isSelected && onVibrantCard -> Color.White.copy(alpha = 0.20f)
            isSelected -> palette.selectedHourBg
            else -> Color.Transparent
          }
        )
        .border(
          width = if (isSelected) 1.dp else 0.dp,
          color =
            when {
              isSelected && onVibrantCard -> Color.White.copy(alpha = 0.55f)
              isSelected -> palette.selectedHourBorder
              else -> Color.Transparent
            },
          shape = itemShape,
        )
        .then(
          if (clickable) {
            Modifier.clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = ripple(
                bounded = true,
                color = if (onVibrantCard) Color.White.copy(alpha = 0.25f) else palette.rippleColor,
              ),
              onClick = onClick,
            )
          } else {
            Modifier
          }
        )
        .padding(vertical = 8.dp, horizontal = 2.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Text(
      text = timeLabel,
      color = if (isSelected) textColor else mutedColor,
      fontFamily = InterFontFamily,
      fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
      fontSize = 11.5.sp,
      maxLines = 1,
      textAlign = TextAlign.Center,
    )

    WeatherGlyphIcon(
      glyph = point.glyph,
      contentDescription = stringResource(R.string.cd_weather_icon, point.conditionLabel),
      size = 28.dp,
    )

    Text(
      text = tempLabel,
      color = textColor,
      fontFamily = PlusJakartaSansFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = if (onVibrantCard) 15.sp else 13.sp,
      maxLines = 1,
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
private fun SelectedHourDetailStrip(
  point: HourlyPoint,
  timeLabel: String,
  tempUnit: TemperatureUnit,
  windUnit: WindUnit,
  onVibrantCard: Boolean,
) {
  val palette = LocalBriefPalette.current
  val isArabic = AppLocale.isArabic(LocalContext.current)
  val localizedCondition =
    WeatherCodeMapper.mapToLabel(point.weatherCode, point.isDay, isArabic)
  val primaryInk = if (onVibrantCard) Color.White else palette.textPrimary
  val secondaryInk = if (onVibrantCard) Color.White.copy(alpha = 0.90f) else palette.textSecondary
  val mutedInk = if (onVibrantCard) Color.White.copy(alpha = 0.78f) else palette.textMuted
  val accentInk = if (onVibrantCard) Color.White else palette.learnHowAccent

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(
          when {
            onVibrantCard -> Color.White.copy(alpha = 0.14f)
            palette.isLight -> Color(0xFF1A2230).copy(alpha = 0.045f)
            else -> Color.White.copy(alpha = 0.08f)
          }
        )
        .border(
          0.75.dp,
          if (onVibrantCard) Color.White.copy(alpha = 0.24f) else palette.cardBorder,
          RoundedCornerShape(14.dp),
        )
        .padding(horizontal = 12.dp, vertical = 10.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "$timeLabel · $localizedCondition",
        color = primaryInk,
        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
      Text(
        text =
          if (isArabic) "أمطار ${point.precipitationProbability}%"
          else "Rain ${point.precipitationProbability}%",
        color = accentInk,
        style = MaterialTheme.typography.labelMedium,
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      MetricPill(
        icon = Icons.Outlined.Thermostat,
        label =
          if (isArabic) "المحسوسة ${tempUnit.formatShort(point.apparentTempC, includeUnitLetter = true)}"
          else "Feels ${tempUnit.formatShort(point.apparentTempC, includeUnitLetter = true)}",
        textColor = secondaryInk,
        iconTint = mutedInk,
      )
      MetricPill(
        icon = Icons.Outlined.Air,
        label = windUnit.formatLocalized(point.windSpeedKmh, isArabic),
        textColor = secondaryInk,
        iconTint = mutedInk,
      )
      MetricPill(
        icon = Icons.Outlined.WaterDrop,
        label = if (isArabic) "${point.humidityPercent}% رطوبة" else "${point.humidityPercent}% hum",
        textColor = secondaryInk,
        iconTint = mutedInk,
      )
    }
  }
}

@Composable
private fun MetricPill(
  icon: ImageVector,
  label: String,
  textColor: Color = LocalBriefPalette.current.textSecondary,
  iconTint: Color = LocalBriefPalette.current.textMuted,
) {
  Row(verticalAlignment = Alignment.CenterVertically) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = iconTint,
      modifier = Modifier.size(14.dp),
    )
    Spacer(modifier = Modifier.width(4.dp))
    Text(
      text = label,
      color = textColor,
      fontFamily = InterFontFamily,
      fontWeight = FontWeight.Medium,
      fontSize = 12.sp,
      maxLines = 1,
    )
  }
}

@Composable
private fun BriefTipBlock(
  tip: BriefTip,
  headerColor: Color,
  bodyColor: Color,
  testTag: String,
) {
  val fontFamily =
    if (AppLocale.isArabic(LocalContext.current)) FontFamily.SansSerif else PlusJakartaSansFontFamily
  Column(
    modifier = Modifier.fillMaxWidth().testTag(testTag),
    verticalArrangement = Arrangement.spacedBy(3.dp),
  ) {
    Text(
      text = tip.title,
      color = headerColor,
      fontFamily = fontFamily,
      fontWeight = FontWeight.Normal,
      fontSize = 13.5.sp,
      lineHeight = 19.sp,
    )
    Text(
      text = tip.body,
      color = bodyColor,
      fontFamily = fontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 15.sp,
      lineHeight = 22.sp,
    )
  }
}

private fun parseIsoHourMinute(iso: String): Pair<Int, Int>? {
  val tIdx = iso.indexOf('T')
  if (tIdx < 0 || iso.length < tIdx + 6) return null
  val hour = iso.substring(tIdx + 1, tIdx + 3).toIntOrNull() ?: return null
  val minute = iso.substring(tIdx + 4, tIdx + 6).toIntOrNull() ?: 0
  return hour to minute
}
