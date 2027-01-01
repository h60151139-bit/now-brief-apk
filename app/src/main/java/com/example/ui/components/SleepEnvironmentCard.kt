package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TemperatureUnit
import com.example.data.model.WeatherForecast
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalBriefPalette
import com.example.ui.theme.PlusJakartaSansFontFamily

/**
 * Samsung One UI / SmartThings-inspired Sleep environment card shown on every Now brief screen.
 * Uses the live local forecast temperature & humidity in the user's selected unit and opens
 * SmartThings (when installed) on tap. Adapts automatically to light and dark brief themes.
 */
@Composable
fun SleepEnvironmentCard(
  forecast: WeatherForecast,
  tempUnit: TemperatureUnit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val palette = LocalBriefPalette.current

  val tempC = forecast.currentTempC
  val humidity = forecast.currentHumidityPercent.coerceIn(0, 100)

  val (statusWord, statusColor) =
    when {
      tempC in 16.0..24.0 && humidity in 35..60 ->
        "good" to if (palette.isLight) Color(0xFF2878E6) else palette.learnHowAccent
      tempC in 13.0..27.0 && humidity in 25..70 ->
        "fair" to if (palette.isLight) Color(0xFF2E8B57) else Color(0xFF6CD69A)
      tempC > 27.0 ->
        "warm" to if (palette.isLight) Color(0xFFD97706) else Color(0xFFFBBF24)
      else ->
        "cool" to if (palette.isLight) Color(0xFF2563EB) else Color(0xFF7CB8FF)
    }

  val headlineText =
    buildAnnotatedString {
      withStyle(SpanStyle(color = palette.textPrimary, fontWeight = FontWeight.Medium)) {
        append("Your sleep environment is ")
      }
      withStyle(SpanStyle(color = statusColor, fontWeight = FontWeight.SemiBold)) {
        append(statusWord)
      }
      withStyle(SpanStyle(color = palette.textPrimary, fontWeight = FontWeight.Medium)) {
        append(".")
      }
    }

  val cardShape = RoundedCornerShape(26.dp)
  val formattedTemp = tempUnit.formatShort(tempC, includeUnitLetter = true)

  val cardBgColor =
    if (palette.isLight) Color.White.copy(alpha = 0.88f) else palette.bannerSurface
  val cardBorderColor =
    if (palette.isLight) Color.White.copy(alpha = 0.95f) else palette.bannerBorder
  val cardTitleColor =
    if (palette.isLight) Color(0xFF141820) else palette.textPrimary
  val cardSubtitleColor =
    if (palette.isLight) Color(0xFF6A7280) else palette.textMuted
  val rowLabelColor =
    if (palette.isLight) Color(0xFF1C212B) else palette.textPrimary
  val rowValueColor =
    if (palette.isLight) Color(0xFF5D6472) else palette.textSecondary
  val dividerColor =
    if (palette.isLight) Color(0xFFECEFF4) else palette.cardDivider
  val brandAccentColor =
    if (palette.isLight) Color(0xFF2878E6) else palette.learnHowAccent
  val houseColor =
    if (palette.isLight) Color(0xFF5A626E) else Color(0xFF8C97AB)
  val footerColor =
    if (palette.isLight) Color(0xFF8A92A0) else palette.textMuted

  Column(
    modifier = modifier.fillMaxWidth().testTag("sleep_environment_section"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Text(
      text = headlineText,
      fontFamily = PlusJakartaSansFontFamily,
      fontSize = 21.sp,
      lineHeight = 27.sp,
    )

    Column(
      modifier =
        Modifier.fillMaxWidth()
          .clip(cardShape)
          .background(cardBgColor)
          .border(1.dp, cardBorderColor, cardShape)
          .clickable { openSmartThingsOrNotify(context) }
          .padding(horizontal = 20.dp, vertical = 18.dp)
          .testTag("sleep_environment_card"),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(
            text = "Sleep environment",
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = cardTitleColor,
          )
          Text(
            text = "My home",
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.5.sp,
            color = cardSubtitleColor,
          )
        }
        Text(
          text = "SmartThings",
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Medium,
          fontSize = 12.sp,
          color = brandAccentColor,
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      // Temperature row
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          SmartThingsHouseThermometerIcon(houseColor = houseColor)
          Text(
            text = "Temperature",
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 15.5.sp,
            color = rowLabelColor,
          )
        }
        Text(
          text = formattedTemp,
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Medium,
          fontSize = 15.5.sp,
          color = rowValueColor,
          modifier = Modifier.testTag("sleep_env_temp_value"),
        )
      }

      HorizontalDivider(
        color = dividerColor,
        thickness = 0.75.dp,
        modifier = Modifier.padding(start = 46.dp),
      )

      // Humidity row
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          SmartThingsHouseHumidityIcon(houseColor = houseColor)
          Text(
            text = "Humidity",
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 15.5.sp,
            color = rowLabelColor,
          )
        }
        Text(
          text = "$humidity%",
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Medium,
          fontSize = 15.5.sp,
          color = rowValueColor,
          modifier = Modifier.testTag("sleep_env_humidity_value"),
        )
      }

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = "Based on local reading · Tap to open SmartThings",
        fontFamily = InterFontFamily,
        fontSize = 11.5.sp,
        color = footerColor,
      )
    }
  }
}

@Composable
private fun SmartThingsHouseThermometerIcon(houseColor: Color) {
  Box(modifier = Modifier.size(32.dp), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.size(30.dp)) {
      val w = size.width
      val h = size.height
      val house =
        Path().apply {
          moveTo(w * 0.50f, h * 0.08f)
          lineTo(w * 0.90f, h * 0.42f)
          lineTo(w * 0.90f, h * 0.84f)
          quadraticTo(w * 0.90f, h * 0.92f, w * 0.80f, h * 0.92f)
          lineTo(w * 0.20f, h * 0.92f)
          quadraticTo(w * 0.10f, h * 0.92f, w * 0.10f, h * 0.84f)
          lineTo(w * 0.10f, h * 0.42f)
          close()
        }
      drawPath(house, color = houseColor)

      // Warm amber thermometer stem & bulb
      drawRoundRect(
        color = Color(0xFFFFC133),
        topLeft = Offset(w * 0.44f, h * 0.34f),
        size = Size(w * 0.12f, h * 0.34f),
        cornerRadius = CornerRadius(w * 0.06f),
      )
      drawCircle(
        color = Color(0xFFFFB020),
        radius = w * 0.12f,
        center = Offset(w * 0.50f, h * 0.72f),
      )
      drawLine(
        color = Color(0xFFFF8F00),
        start = Offset(w * 0.50f, h * 0.50f),
        end = Offset(w * 0.50f, h * 0.72f),
        strokeWidth = w * 0.055f,
        cap = StrokeCap.Round,
      )
    }
  }
}

@Composable
private fun SmartThingsHouseHumidityIcon(houseColor: Color) {
  Box(modifier = Modifier.size(32.dp), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.size(30.dp)) {
      val w = size.width
      val h = size.height
      val house =
        Path().apply {
          moveTo(w * 0.50f, h * 0.08f)
          lineTo(w * 0.90f, h * 0.42f)
          lineTo(w * 0.90f, h * 0.84f)
          quadraticTo(w * 0.90f, h * 0.92f, w * 0.80f, h * 0.92f)
          lineTo(w * 0.20f, h * 0.92f)
          quadraticTo(w * 0.10f, h * 0.92f, w * 0.10f, h * 0.84f)
          lineTo(w * 0.10f, h * 0.42f)
          close()
        }
      drawPath(house, color = houseColor)

      // Three crisp sky-blue droplets matching SmartThings humidity icon
      drawDroplet(cx = w * 0.50f, cy = h * 0.45f, r = w * 0.085f, color = Color(0xFF58C7FF))
      drawDroplet(cx = w * 0.36f, cy = h * 0.67f, r = w * 0.095f, color = Color(0xFF39B2F8))
      drawDroplet(cx = w * 0.64f, cy = h * 0.67f, r = w * 0.095f, color = Color(0xFF39B2F8))
    }
  }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawDroplet(
  cx: Float,
  cy: Float,
  r: Float,
  color: Color,
) {
  val drop =
    Path().apply {
      moveTo(cx, cy - r * 1.45f)
      quadraticTo(cx + r * 1.15f, cy, cx, cy + r * 0.95f)
      quadraticTo(cx - r * 1.15f, cy, cx, cy - r * 1.45f)
      close()
    }
  drawPath(drop, color = color)
}

private fun openSmartThingsOrNotify(context: Context) {
  val launchIntent =
    context.packageManager.getLaunchIntentForPackage("com.samsung.android.oneconnect")
  if (launchIntent != null) {
    runCatching {
      launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      context.startActivity(launchIntent)
    }
  } else {
    Toast.makeText(
        context,
        "Install SmartThings to manage connected home devices.",
        Toast.LENGTH_SHORT,
      )
      .show()
  }
}

/**
 * Samsung One UI / SmartThings-style Home security card matching the reference screenshot.
 * Uses honest connection state copy (never fabricates camera alerts) and opens SmartThings.
 */
@Composable
fun HomeSecurityCard(
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val palette = LocalBriefPalette.current
  val cardShape = RoundedCornerShape(24.dp)

  val hasSmartThings =
    context.packageManager.getLaunchIntentForPackage("com.samsung.android.oneconnect") != null

  val cardBgColor =
    if (palette.isLight) Color.White.copy(alpha = 0.88f) else palette.bannerSurface
  val cardBorderColor =
    if (palette.isLight) Color.White.copy(alpha = 0.95f) else palette.bannerBorder
  val cardTitleColor =
    if (palette.isLight) Color(0xFF141820) else palette.textPrimary
  val cardSubtitleColor =
    if (palette.isLight) Color(0xFF6A7280) else palette.textMuted
  val rowLabelColor =
    if (palette.isLight) Color(0xFF1C212B) else palette.textPrimary
  val statusColor =
    if (hasSmartThings) {
      if (palette.isLight) Color(0xFF3A82D9) else palette.learnHowAccent
    } else {
      if (palette.isLight) Color(0xFF6A7280) else palette.textMuted
    }
  val buttonBg =
    if (palette.isLight) Color(0xFFEDF0F5) else Color.White.copy(alpha = 0.12f)
  val buttonInk =
    if (palette.isLight) Color(0xFF1C212B) else palette.textPrimary
  val houseColor =
    if (palette.isLight) Color(0xFF5A626E) else Color(0xFF8C97AB)
  val brandAccentColor =
    if (palette.isLight) Color(0xFF3A82D9) else palette.learnHowAccent

  Column(
    modifier = modifier.fillMaxWidth().testTag("home_security_section"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Text(
      text =
        buildAnnotatedString {
          withStyle(SpanStyle(color = brandAccentColor, fontWeight = FontWeight.Medium)) {
            append("Check home security")
          }
          withStyle(SpanStyle(color = palette.textPrimary, fontWeight = FontWeight.Medium)) {
            append(" to keep your place safe.")
          }
        },
      fontFamily = PlusJakartaSansFontFamily,
      fontSize = 21.sp,
      lineHeight = 27.sp,
    )

    Column(
      modifier =
        Modifier.fillMaxWidth()
          .clip(cardShape)
          .background(cardBgColor)
          .border(1.dp, cardBorderColor, cardShape)
          .clickable { openSmartThingsOrNotify(context) }
          .padding(horizontal = 20.dp, vertical = 18.dp)
          .testTag("home_security_card"),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = "Home security",
          fontFamily = PlusJakartaSansFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 18.sp,
          color = cardTitleColor,
        )
        Text(
          text = "My home",
          fontFamily = InterFontFamily,
          fontSize = 13.5.sp,
          color = cardSubtitleColor,
        )
      }

      Spacer(modifier = Modifier.height(16.dp))

      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          SmartThingsHouseCameraIcon(houseColor = houseColor)
          Text(
            text = "Camera",
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 15.5.sp,
            color = rowLabelColor,
          )
        }
        Text(
          text = if (hasSmartThings) "Open app" else "Not linked",
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Medium,
          fontSize = 14.5.sp,
          color = statusColor,
        )
      }

      Spacer(modifier = Modifier.height(14.dp))

      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(buttonBg)
            .clickable { openSmartThingsOrNotify(context) }
            .testTag("enhance_security_button"),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "Enhance security",
          fontFamily = PlusJakartaSansFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 15.sp,
          color = buttonInk,
        )
      }
    }
  }
}

@Composable
private fun SmartThingsHouseCameraIcon(houseColor: Color) {
  Box(modifier = Modifier.size(32.dp), contentAlignment = Alignment.Center) {
    Canvas(modifier = Modifier.size(30.dp)) {
      val w = size.width
      val h = size.height
      val house =
        Path().apply {
          moveTo(w * 0.50f, h * 0.08f)
          lineTo(w * 0.90f, h * 0.42f)
          lineTo(w * 0.90f, h * 0.84f)
          quadraticTo(w * 0.90f, h * 0.92f, w * 0.80f, h * 0.92f)
          lineTo(w * 0.20f, h * 0.92f)
          quadraticTo(w * 0.10f, h * 0.92f, w * 0.10f, h * 0.84f)
          lineTo(w * 0.10f, h * 0.42f)
          close()
        }
      drawPath(house, color = houseColor)

      drawCircle(
        color = Color(0xFFE7ECF2),
        radius = w * 0.18f,
        center = Offset(w * 0.50f, h * 0.59f),
      )
      drawCircle(
        color = Color(0xFF4F5663),
        radius = w * 0.09f,
        center = Offset(w * 0.50f, h * 0.59f),
      )
    }
  }
}
