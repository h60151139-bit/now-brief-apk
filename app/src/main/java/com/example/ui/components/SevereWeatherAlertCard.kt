package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AlertSeverity
import com.example.data.model.WeatherAlertInfo
import com.example.domain.AppLocale
import com.example.domain.localizedLabel
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalBriefPalette
import com.example.ui.theme.PlusJakartaSansFontFamily

// Strictly light-mode palette colors for Severe Weather Alerts
private val CharcoalInk = Color(0xFF161D29)
private val MutedSlateInk = Color(0xFF475569)
private val SubtleFooterInk = Color(0xFF5D6C82)

private val PastelBlueTop = Color(0xFFEAF3FF)
private val PastelBlueBottom = Color(0xFFDDEBFD)
private val PastelBlueBorder = Color(0xFFB6D0F2)
private val PastelBlueBadgeBg = Color(0xFFD0E3FC)
private val PastelBlueAccent = Color(0xFF1D4ED8)

private val PaleAmberTop = Color(0xFFFFF5E4)
private val PaleAmberBottom = Color(0xFFFFEBD0)
private val PaleAmberBorder = Color(0xFFF2C688)
private val PaleAmberBadgeBg = Color(0xFFFCE0B6)
private val PaleAmberAccent = Color(0xFFB45309)

@Composable
fun SevereWeatherAlertSection(
  alerts: List<WeatherAlertInfo>,
  modifier: Modifier = Modifier,
) {
  if (alerts.isEmpty()) return
  val isArabic = AppLocale.isArabic(LocalContext.current)
  val headingFont = if (isArabic) FontFamily.SansSerif else PlusJakartaSansFontFamily

  val palette = LocalBriefPalette.current
  Column(
    modifier = modifier.fillMaxWidth().testTag("severe_weather_alerts_section"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text = stringResource(R.string.severe_weather_intro),
      fontFamily = headingFont,
      fontWeight = FontWeight.Medium,
      fontSize = 15.5.sp,
      lineHeight = 22.sp,
      color = if (palette.isLight) CharcoalInk.copy(alpha = 0.88f) else palette.textSecondary,
      modifier = Modifier.testTag("severe_weather_intro_text"),
    )

    val primaryAlert = alerts.maxByOrNull { it.severity.ordinal } ?: return
    SevereWeatherAlertCard(
      alert = primaryAlert,
      modifier = Modifier.testTag("severe_weather_alert_card"),
    )
  }
}

@Composable
fun SevereWeatherAlertCard(
  alert: WeatherAlertInfo,
  modifier: Modifier = Modifier,
) {
  var expanded by rememberSaveable(alert.id) { mutableStateOf(false) }
  val isArabic = AppLocale.isArabic(LocalContext.current)
  val headingFont = if (isArabic) FontFamily.SansSerif else PlusJakartaSansFontFamily
  val bodyFont = if (isArabic) FontFamily.SansSerif else InterFontFamily

  val palette = LocalBriefPalette.current
  val isWarmAmber =
    alert.severity == AlertSeverity.SEVERE || alert.severity == AlertSeverity.EXTREME
  val cardBrush =
    if (palette.isLight) {
      Brush.verticalGradient(
        colors =
          if (isWarmAmber) listOf(PaleAmberTop, PaleAmberBottom)
          else listOf(PastelBlueTop, PastelBlueBottom)
      )
    } else {
      Brush.verticalGradient(
        colors =
          if (isWarmAmber) listOf(Color(0xFF3D2A1A).copy(alpha = 0.92f), Color(0xFF2E2014).copy(alpha = 0.92f))
          else listOf(Color(0xFF1E2D47).copy(alpha = 0.92f), Color(0xFF18243A).copy(alpha = 0.92f))
      )
    }
  val borderColor =
    if (palette.isLight) {
      if (isWarmAmber) PaleAmberBorder else PastelBlueBorder
    } else {
      if (isWarmAmber) Color(0xFFD99543).copy(alpha = 0.42f) else Color(0xFF6FA8FF).copy(alpha = 0.35f)
    }
  val badgeBg =
    if (palette.isLight) {
      if (isWarmAmber) PaleAmberBadgeBg else PastelBlueBadgeBg
    } else {
      if (isWarmAmber) Color(0xFF633E18).copy(alpha = 0.85f) else Color(0xFF244370).copy(alpha = 0.85f)
    }
  val accentTint =
    if (palette.isLight) {
      if (isWarmAmber) PaleAmberAccent else PastelBlueAccent
    } else {
      if (isWarmAmber) Color(0xFFFBBF68) else Color(0xFF91BCFF)
    }
  val headlineInk = if (palette.isLight) CharcoalInk else palette.textPrimary
  val labelInk = if (palette.isLight) MutedSlateInk else palette.textMuted
  val footerInk = if (palette.isLight) SubtleFooterInk else palette.textMuted
  val bodyInk = if (palette.isLight) CharcoalInk.copy(alpha = 0.90f) else palette.textSecondary
  val cardShape = RoundedCornerShape(24.dp)

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .heightIn(min = 48.dp)
        .clip(cardShape)
        .background(brush = cardBrush)
        .border(1.dp, borderColor, cardShape)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = ripple(bounded = true, color = accentTint.copy(alpha = 0.14f)),
          onClick = { expanded = !expanded },
        )
        .padding(horizontal = 20.dp, vertical = 18.dp),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // Top row: Warning triangle icon + "Severe weather alerts" + severity badge + expand chevron
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.weight(1f),
        ) {
          Icon(
            imageVector = Icons.Rounded.Warning,
            contentDescription = stringResource(R.string.severe_weather_label),
            tint = accentTint,
            modifier = Modifier.size(18.dp),
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.severe_weather_label),
            fontFamily = bodyFont,
            fontWeight = FontWeight.Medium,
            fontSize = 13.5.sp,
            color = labelInk,
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier =
              Modifier.clip(CircleShape)
                .background(badgeBg)
                .padding(horizontal = 10.dp, vertical = 3.dp),
          ) {
            Text(
              text = alert.severity.localizedLabel(isArabic),
              fontFamily = bodyFont,
              fontWeight = FontWeight.SemiBold,
              fontSize = 11.5.sp,
              color = accentTint,
            )
          }
          Spacer(modifier = Modifier.width(6.dp))
          Icon(
            imageVector =
              if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
            contentDescription =
              if (expanded) {
                if (isArabic) "طي تفاصيل التنبيه" else "Collapse alert details"
              } else {
                if (isArabic) "توسيع تفاصيل التنبيه" else "Expand alert details"
              },
            tint = labelInk,
            modifier = Modifier.size(20.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Primary localized warning window headline in crisp dark charcoal
      Text(
        text = alert.summaryHeadline,
        fontFamily = headingFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 24.sp,
        color = headlineInk,
        modifier = Modifier.testTag("severe_weather_headline"),
      )

      Spacer(modifier = Modifier.height(8.dp))

      // Official source attribution
      Text(
        text = stringResource(R.string.source_prefix, alert.source),
        fontFamily = bodyFont,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        color = footerInk,
        modifier = Modifier.testTag("severe_weather_source"),
      )

      AnimatedVisibility(
        visible = expanded,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .height(1.dp)
                .background(borderColor.copy(alpha = 0.7f))
          )
          Spacer(modifier = Modifier.height(10.dp))
          if (alert.description.isNotBlank()) {
            Text(
              text = alert.description,
              fontFamily = bodyFont,
              fontWeight = FontWeight.Normal,
              fontSize = 13.5.sp,
              lineHeight = 20.sp,
              color = bodyInk,
            )
          }
          if (!alert.instruction.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
              text = alert.instruction,
              fontFamily = bodyFont,
              fontWeight = FontWeight.Medium,
              fontSize = 13.sp,
              lineHeight = 19.sp,
              color = accentTint,
            )
          }
        }
      }
    }
  }
}
