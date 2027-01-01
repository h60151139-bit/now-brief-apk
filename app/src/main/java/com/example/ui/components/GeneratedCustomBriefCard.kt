package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Umbrella
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AlertSeverity
import com.example.data.model.BriefEvent
import com.example.data.model.ClockFormat
import com.example.data.model.CustomBriefCard
import com.example.data.model.CustomCardSubject
import com.example.data.model.UserPreferences
import com.example.data.model.WeatherAlertInfo
import com.example.data.model.WeatherForecast
import com.example.domain.AppLocale
import com.example.domain.CustomCardStrings
import com.example.domain.WeatherCodeMapper
import com.example.domain.formatLocalized
import com.example.domain.localizedDayLabel
import com.example.domain.localizedName
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.PlusJakartaSansFontFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Frosted pastel AI-generated custom brief card rendered both in the wizard Preview step
 * and persistently on the main Now brief feed. Supports Weather, Health, Videos, and
 * Notes & Reminders.
 */
@Composable
fun GeneratedCustomBriefCard(
  card: CustomBriefCard,
  forecast: WeatherForecast?,
  preferences: UserPreferences,
  events: List<BriefEvent>,
  showEditButton: Boolean,
  weatherAlerts: List<WeatherAlertInfo> = emptyList(),
  scheduleBadgeText: String? = null,
  onEditClick: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val isArabic = AppLocale.isArabic(LocalContext.current)
  val headingFont = if (isArabic) FontFamily.SansSerif else PlusJakartaSansFontFamily
  val bodyFont = if (isArabic) FontFamily.SansSerif else InterFontFamily
  val cardShape = RoundedCornerShape(28.dp)
  val cardBrush =
    Brush.verticalGradient(
      0f to Color(0xFFE5F3FF),
      0.32f to Color(0xFFE2FBF2),
      0.66f to Color(0xFFE6EEFE),
      1f to Color(0xFFF3ECFC),
    )

  Column(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(cardShape)
        .background(cardBrush)
        .border(1.dp, Color.White.copy(alpha = 0.88f), cardShape)
        .padding(horizontal = 20.dp, vertical = 18.dp)
        .testTag("generated_custom_card_${card.id}"),
    verticalArrangement = Arrangement.spacedBy(15.dp),
  ) {
    // Header row: sparkle icon + blue title + optional edit pencil
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.weight(1f),
      ) {
        ThreeStarSparkleLogo(size = 20.dp, animated = false, contentDescription = null)
        Text(
          text = CustomCardStrings.cardTitle(card.subject, isArabic),
          fontFamily = headingFont,
          fontWeight = FontWeight.SemiBold,
          fontSize = 19.sp,
          color = Color(0xFF2878EC),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      if (showEditButton && onEditClick != null) {
        IconButton(
          onClick = onEditClick,
          modifier = Modifier.size(48.dp).testTag("edit_custom_card_${card.id}"),
        ) {
          Box(
            modifier =
              Modifier.size(30.dp)
                .clip(CircleShape)
                .background(Color(0xFF141820).copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Outlined.Edit,
              contentDescription = if (isArabic) "تعديل البطاقة المخصصة" else "Edit custom card",
              tint = Color(0xFF454E5C),
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }
    }

    if (!scheduleBadgeText.isNullOrBlank()) {
      Row(
        modifier =
          Modifier.clip(CircleShape)
            .background(Color.White.copy(alpha = 0.72f))
            .border(1.dp, Color(0xFF2878EC).copy(alpha = 0.22f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 5.dp)
            .testTag("custom_card_schedule_badge_${card.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.Schedule,
          contentDescription = null,
          tint = Color(0xFF2878EC),
          modifier = Modifier.size(13.dp),
        )
        Text(
          text = scheduleBadgeText,
          fontFamily = bodyFont,
          fontWeight = FontWeight.Medium,
          fontSize = 12.sp,
          color = Color(0xFF1F5EC4),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    when (card.subject) {
      CustomCardSubject.WEATHER -> {
        WeatherCustomCardBody(
          card = card,
          forecast = forecast,
          weatherAlerts = weatherAlerts,
          preferences = preferences,
        )
      }
      CustomCardSubject.HEALTH -> {
        HealthCustomCardBody(card = card, preferences = preferences)
      }
      CustomCardSubject.VIDEOS -> {
        VideosCustomCardBody(card = card)
      }
      CustomCardSubject.NOTES_REMINDERS -> {
        NotesRemindersCustomCardBody(card = card, events = events)
      }
    }

    Text(
      text = "Personal intelligence engine",
      fontFamily = bodyFont,
      fontSize = 11.5.sp,
      color = Color(0xFF7D8594),
    )
  }
}

@Composable
private fun WeatherCustomCardBody(
  card: CustomBriefCard,
  forecast: WeatherForecast?,
  weatherAlerts: List<WeatherAlertInfo>,
  preferences: UserPreferences,
) {
  val isArabic = AppLocale.isArabic(LocalContext.current)
  val headingFont = if (isArabic) FontFamily.SansSerif else PlusJakartaSansFontFamily
  val bodyFont = if (isArabic) FontFamily.SansSerif else InterFontFamily

  val selected = card.selectedItems.toSet()

  Text(
    text =
      if (isArabic) "نظرة شاملة على حالة الطقس المحلي والتوقعات ومؤشرات البيئة."
      else "A complete look at your local weather, forecast, and environment metrics.",
    fontFamily = bodyFont,
    fontSize = 14.5.sp,
    lineHeight = 20.5.sp,
    color = Color(0xFF202632),
  )

  val unit = preferences.temperatureUnit
  val todayDaily = forecast?.daily?.firstOrNull()
  val highStr = todayDaily?.let { unit.formatShort(it.maxTempC) } ?: "—"
  val lowStr = todayDaily?.let { unit.formatShort(it.minTempC) } ?: "—"
  val currentTempStr = forecast?.let { unit.formatShort(it.currentTempC) } ?: "—"
  val condLabel =
    forecast?.let {
      WeatherCodeMapper.mapToLabel(it.currentWeatherCode, it.currentIsDay, isArabic)
    } ?: if (isArabic) "صافٍ" else "Clear"

  // Current Weather hero
  if ("Current Weather" in selected || selected.isEmpty()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        if (forecast != null) {
          WeatherGlyphIcon(
            glyph =
              WeatherCodeMapper.mapToGlyph(
                forecast.currentWeatherCode,
                forecast.currentIsDay,
                forecast.currentLocalHour,
              ),
            contentDescription = condLabel,
            size = 46.dp,
          )
        }
        Column {
          Text(
            text = currentTempStr,
            fontFamily = headingFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 31.sp,
            color = Color(0xFF141820),
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Icon(
              imageVector = Icons.Outlined.LocationOn,
              contentDescription = null,
              tint = Color(0xFF454E5C),
              modifier = Modifier.size(13.dp),
            )
            Text(
              text = forecast?.location?.localizedName(isArabic) ?: if (isArabic) "محلي" else "Local",
              fontFamily = bodyFont,
              fontWeight = FontWeight.Medium,
              fontSize = 13.sp,
              color = Color(0xFF202632),
            )
          }
        }
      }
      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = condLabel,
          fontFamily = bodyFont,
          fontWeight = FontWeight.Medium,
          fontSize = 13.5.sp,
          color = Color(0xFF202632),
        )
        Text(
          text = "↑$highStr / ↓$lowStr",
          fontFamily = bodyFont,
          fontSize = 13.sp,
          color = Color(0xFF3E4552),
        )
      }
    }
  }

  // 7-day forecast horizontal strip matching Samsung Daily Weather screenshot
  if ("7-day forecast" in selected && forecast != null && forecast.daily.isNotEmpty()) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      forecast.daily.take(7).forEachIndexed { idx, day ->
        val dayCond = WeatherCodeMapper.mapToLabel(day.weatherCode, isDay = true, isArabic = isArabic)
        val dayText = localizedDayLabel(day.dateIso, idx == 0, day.dayLabel, isArabic)
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(5.dp),
          modifier = Modifier.weight(1f),
        ) {
          Text(
            text = dayText,
            fontFamily = bodyFont,
            fontSize = 11.5.sp,
            fontWeight = if (idx == 0) FontWeight.SemiBold else FontWeight.Normal,
            color = if (idx == 0) Color(0xFF1F66C9) else Color(0xFF5D6472),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          WeatherGlyphIcon(
            glyph = day.glyph,
            contentDescription = dayCond,
            size = 24.dp,
          )
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = unit.formatShort(day.maxTempC),
              fontFamily = bodyFont,
              fontWeight = FontWeight.SemiBold,
              fontSize = 12.5.sp,
              color = Color(0xFF141820),
            )
            Text(
              text = unit.formatShort(day.minTempC),
              fontFamily = bodyFont,
              fontSize = 12.sp,
              color = Color(0xFF4F5765),
            )
          }
        }
      }
    }
  }

  // Pollen 3-column leaf display
  if ("Pollen" in selected && forecast != null) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Text(
        text = if (isArabic) "حبوب اللقاح" else "Pollen",
        fontFamily = headingFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.5.sp,
        color = Color(0xFF141820),
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        PollenColumn(
          label = if (isArabic) "الأشجار" else "Tree",
          value = forecast.pollenTree,
          isArabic = isArabic,
          modifier = Modifier.weight(1f),
        )
        Box(
          modifier = Modifier.width(1.dp).height(44.dp).background(Color(0xFFBAC6D4).copy(alpha = 0.55f))
        )
        PollenColumn(
          label = if (isArabic) "الأعشاب" else "Grass",
          value = forecast.pollenGrass,
          isArabic = isArabic,
          modifier = Modifier.weight(1f),
        )
        Box(
          modifier = Modifier.width(1.dp).height(44.dp).background(Color(0xFFBAC6D4).copy(alpha = 0.55f))
        )
        PollenColumn(
          label = if (isArabic) "الرجويد" else "Ragweed",
          value = forecast.pollenRagweed,
          isArabic = isArabic,
          modifier = Modifier.weight(1f),
        )
      }
    }
  }

  // UV index with rainbow gradient bar & numbered bubble
  if ("UV index" in selected && todayDaily != null) {
    val uv = todayDaily.uvIndexMax.roundToInt().coerceIn(0, 12)
    val (levelLabel, descLabel) =
      when {
        uv <= 2 ->
          (if (isArabic) "منخفض" else "Low") to
            (if (isArabic) "منخفض بقية اليوم" else "Low rest of day")
        uv <= 5 ->
          (if (isArabic) "متوسط" else "Moderate") to
            (if (isArabic) "تعرض متوسط للأشعة" else "Moderate UV exposure")
        uv <= 7 ->
          (if (isArabic) "مرتفع" else "High") to
            (if (isArabic) "استخدم واقي الشمس" else "High UV — wear sunscreen")
        uv <= 10 ->
          (if (isArabic) "شديد" else "Very high") to
            (if (isArabic) "التزم الظل وقت الظهيرة" else "Very high — seek shade")
        else ->
          (if (isArabic) "حرج" else "Extreme") to
            (if (isArabic) "تجنب التعرض المباشر" else "Extreme — avoid direct sun")
      }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
      ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
          Text(
            text = if (isArabic) "مؤشر الأشعة" else "UV index",
            fontFamily = headingFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.5.sp,
            color = Color(0xFF141820),
          )
          Text(
            text = descLabel,
            fontFamily = bodyFont,
            fontSize = 13.sp,
            color = Color(0xFF454E5C),
          )
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = levelLabel,
            fontFamily = headingFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.5.sp,
            color = Color(0xFF141820),
          )
          UvRainbowBar(uvValue = uv)
        }
      }
    }
  }

  // Wind
  if ("Wind" in selected && forecast != null) {
    val windDesc =
      when {
        forecast.currentWindSpeedKmh < 6.0 -> if (isArabic) "أجواء هادئة" else "It's calm"
        forecast.currentWindSpeedKmh < 18.0 -> if (isArabic) "نسيم لطيف" else "Light breeze"
        forecast.currentWindSpeedKmh < 32.0 -> if (isArabic) "رياح نشطة" else "It's breezy"
        else -> if (isArabic) "رياح قوية" else "Strong winds"
      }
    CustomWeatherMetricRow(
      title = if (isArabic) "الرياح" else "Wind",
      subtitle = windDesc,
      value = preferences.windUnit.formatLocalized(forecast.currentWindSpeedKmh, isArabic),
    )
  }

  // Dew point (uses real Open-Meteo dew_point_2m when present)
  if ("Dew point" in selected && forecast != null) {
    val dewC =
      forecast.currentDewPointC
        ?: (forecast.currentTempC - ((100 - forecast.currentHumidityPercent) / 5.0))
    val dewDesc =
      when {
        dewC < 5.0 -> if (isArabic) "الهواء جاف جداً" else "The air is very dry"
        dewC < 13.0 -> if (isArabic) "مريح ومنعش" else "Dry and comfortable"
        dewC < 18.0 -> if (isArabic) "أجواء لطيفة" else "Pleasant humidity"
        dewC < 22.0 -> if (isArabic) "رطوبة محسوسة" else "Noticeably humid"
        else -> if (isArabic) "رطوبة مرتفعة" else "Very humid air"
      }
    CustomWeatherMetricRow(
      title = if (isArabic) "نقطة الندى" else "Dew point",
      subtitle = dewDesc,
      value = unit.formatShort(dewC, false),
    )
  }

  // Pressure (uses real Open-Meteo pressure_msl and 3h trend delta)
  if ("Pressure" in selected && forecast != null) {
    val pressureHpa = forecast.currentPressureMslHpa ?: 1013.2
    val delta = forecast.pressureTrendDeltaHpa ?: 0.0
    val trendText =
      when {
        delta >= 2.0 -> if (isArabic) "يرتفع بسرعة حالياً" else "Currently rising rapidly"
        delta >= 0.5 -> if (isArabic) "يرتفع تدريجياً" else "Currently rising"
        delta <= -2.0 -> if (isArabic) "ينخفض بسرعة حالياً" else "Currently falling rapidly"
        delta <= -0.5 -> if (isArabic) "ينخفض تدريجياً" else "Currently falling"
        else -> if (isArabic) "ضغط جوي مستقر" else "Steady atmospheric pressure"
      }
    val valueText =
      if (isArabic) String.format(Locale.US, "%.1f مليبار", pressureHpa)
      else String.format(Locale.US, "%.1f mb", pressureHpa)
    CustomWeatherMetricRow(
      title = if (isArabic) "الضغط الجوي" else "Pressure",
      subtitle = trendText,
      value = valueText,
    )
  }

  // Visibility (uses real Open-Meteo visibility)
  if ("Visibility" in selected && forecast != null) {
    val visKm = (forecast.currentVisibilityM ?: if (forecast.currentWeatherCode in 45..48) 3000.0 else 16000.0) / 1000.0
    val visDesc =
      when {
        visKm >= 15.0 -> if (isArabic) "رؤية غير محدودة" else "Unlimited visibility"
        visKm >= 8.0 -> if (isArabic) "رؤية واضحة" else "Clear visibility"
        visKm >= 4.0 -> if (isArabic) "رؤية متوسطة" else "Moderate visibility"
        else -> if (isArabic) "رؤية منخفضة" else "Low visibility"
      }
    val visVal =
      if (isArabic) String.format(Locale.US, "%.2f كم", visKm)
      else String.format(Locale.US, "%.2f km", visKm)
    CustomWeatherMetricRow(
      title = if (isArabic) "مدى الرؤية" else "Visibility",
      subtitle = visDesc,
      value = visVal,
    )
  }

  // Activity forecasts
  if ("Activity forecasts" in selected && forecast != null) {
    val precip = forecast.daily.firstOrNull()?.precipitationProbabilityMax ?: 0
    val comfortKey =
      when {
        precip >= 60 || forecast.currentTempC >= 36.0 -> 0
        precip >= 30 || forecast.currentWindSpeedKmh >= 28.0 -> 1
        else -> 2
      }
    val comfort =
      when (comfortKey) {
        0 -> if (isArabic) "ضعيف" else "Poor"
        1 -> if (isArabic) "معتدل" else "Fair"
        else -> if (isArabic) "جيد" else "Good"
      }
    val comfortDesc =
      when (comfortKey) {
        0 -> if (isArabic) "الطقس غير مناسب للجري حاليًا" else "Poor weather for running right now"
        1 -> if (isArabic) "أجواء معتدلة للأنشطة الخارجية" else "Fair conditions for outdoor activity"
        else -> if (isArabic) "ظروف ممتازة للجري في الهواء الطلق" else "Great conditions for running outdoors"
      }
    CustomWeatherMetricRow(
      title = if (isArabic) "الجري" else "Running",
      subtitle = comfortDesc,
      value = comfort,
    )
  }

  // Humidity bar
  if ("Humidity" in selected && forecast != null) {
    val hum = forecast.currentHumidityPercent.coerceIn(0, 100)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = if (isArabic) "الرطوبة" else "Humidity",
          fontFamily = headingFont,
          fontWeight = FontWeight.SemiBold,
          fontSize = 16.sp,
          color = Color(0xFF141820),
        )
        Text(
          text = "$hum%",
          fontFamily = headingFont,
          fontWeight = FontWeight.SemiBold,
          fontSize = 16.sp,
          color = Color(0xFF141820),
        )
      }
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .height(9.dp)
            .clip(CircleShape)
            .background(Color(0xFFD5E1EE))
      ) {
        Box(
          modifier =
            Modifier.fillMaxWidth(hum / 100f)
              .height(9.dp)
              .clip(CircleShape)
              .background(
                Brush.horizontalGradient(listOf(Color(0xFF81DAFF), Color(0xFF39B8F6)))
              )
        )
      }
    }
  }

  // Precipitation probability hourly strip
  if ("Precipitation probability" in selected && forecast != null) {
    val upcoming = forecast.hourly.take(6)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text(
        text = if (isArabic) "احتمالية هطول الأمطار" else "Precipitation probability",
        fontFamily = headingFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        color = Color(0xFF141820),
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        upcoming.forEach { pt ->
          val ptCond = WeatherCodeMapper.mapToLabel(pt.weatherCode, pt.isDay, isArabic)
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.weight(1f),
          ) {
            Text(
              text = formatShortHour(pt.hourOfDay, preferences.clockFormat, isArabic),
              fontFamily = bodyFont,
              fontSize = 11.5.sp,
              color = Color(0xFF5D6472),
              maxLines = 1,
            )
            WeatherGlyphIcon(
              glyph = pt.glyph,
              contentDescription = ptCond,
              size = 20.dp,
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Icon(
                imageVector = Icons.Outlined.Umbrella,
                contentDescription = null,
                tint = Color(0xFF5D6472),
                modifier = Modifier.size(11.dp),
              )
              Text(
                text = "${pt.precipitationProbability}%",
                fontFamily = bodyFont,
                fontSize = 11.5.sp,
                color = Color(0xFF3E4550),
              )
            }
          }
        }
      }
    }
  }

  // Sunrise and sunset matching Screenshot 4
  if ("Sunrise and sunset" in selected && todayDaily != null) {
    val sunrise = formatIsoTimeLabel(todayDaily.sunriseIso, preferences.clockFormat, isArabic)
    val sunset = formatIsoTimeLabel(todayDaily.sunsetIso, preferences.clockFormat, isArabic)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(
        text = if (isArabic) "الشروق والغروب" else "Sunrise and sunset",
        fontFamily = headingFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.5.sp,
        color = Color(0xFF141820),
      )
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        IconTimeInline(
          icon = Icons.Outlined.WbTwilight,
          tint = Color(0xFF515A6A),
          timeText = sunrise,
          isArabic = isArabic,
        )
        IconTimeInline(
          icon = Icons.Outlined.WbTwilight,
          tint = Color(0xFF515A6A),
          timeText = sunset,
          isArabic = isArabic,
        )
      }
    }
  }

  // Moon phase + moonrise/moonset
  if ("Moonrise and moonset" in selected) {
    val moonInfo = computeMoonPhaseInfo(todayDaily?.dateIso, isArabic, preferences.clockFormat)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(
        text = moonInfo.phaseTitle,
        fontFamily = headingFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.5.sp,
        color = Color(0xFF141820),
      )
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        IconTimeInline(
          icon = Icons.Outlined.DarkMode,
          tint = Color(0xFF515A6A),
          timeText = moonInfo.moonriseLabel,
          isArabic = isArabic,
        )
        IconTimeInline(
          icon = Icons.Outlined.DarkMode,
          tint = Color(0xFF515A6A),
          timeText = moonInfo.moonsetLabel,
          isArabic = isArabic,
        )
      }
    }
  }

  // Yesterday's temperature comparison
  if ("Yesterday's temperature" in selected && forecast?.yesterdayHighC != null) {
    val deltaC = forecast.currentTempC - forecast.yesterdayHighC
    val absDelta =
      Math.abs(Math.round(unit.convert(forecast.currentTempC) - unit.convert(forecast.yesterdayHighC)))
        .toInt()
    val trend =
      if (isArabic) {
        when {
          absDelta <= 1 -> "مماثلة لدرجة حرارة الأمس"
          deltaC > 0 -> "أدفأ بـ ${absDelta}° من الأمس"
          else -> "أبرد بـ ${absDelta}° من الأمس"
        }
      } else {
        when {
          absDelta <= 1 -> "About the same as yesterday"
          deltaC > 0 -> "${absDelta}° warmer than yesterday"
          else -> "${absDelta}° cooler than yesterday"
        }
      }
    val signed =
      when {
        absDelta == 0 -> "0°"
        deltaC > 0 -> "+$absDelta°"
        else -> "-$absDelta°"
      }
    CustomWeatherMetricRow(if (isArabic) "الأمس" else "Yesterday", trend, signed)
  }

  // Severe weather alerts (real alerts passed from NowBriefScreen!)
  if ("Severe weather alerts" in selected) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(
        text = if (isArabic) "تنبيهات الطقس القاسي" else "Severe weather alerts",
        fontFamily = headingFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.5.sp,
        color = Color(0xFF141820),
      )
      if (weatherAlerts.isEmpty()) {
        Text(
          text = if (isArabic) "لا توجد تنبيهات حالياً" else "No alerts now",
          fontFamily = bodyFont,
          fontSize = 13.5.sp,
          color = Color(0xFF454E5C),
        )
      } else {
        val alert = weatherAlerts.maxByOrNull { it.severity.ordinal } ?: weatherAlerts.first()
        val alertTint =
          when (alert.severity) {
            AlertSeverity.EXTREME -> Color(0xFFB3261E)
            AlertSeverity.SEVERE -> Color(0xFFC5411D)
            AlertSeverity.MODERATE -> Color(0xFFB76800)
            AlertSeverity.ADVISORY -> Color(0xFF1E5CB8)
          }
        Text(
          text = alert.summaryHeadline,
          fontFamily = bodyFont,
          fontWeight = FontWeight.Medium,
          fontSize = 13.5.sp,
          color = alertTint,
        )
      }
    }
  }
}

@Composable
private fun PollenColumn(
  label: String,
  value: Double?,
  isArabic: Boolean,
  modifier: Modifier = Modifier,
) {
  val bodyFont = if (isArabic) FontFamily.SansSerif else InterFontFamily
  val (levelText, tint) =
    when {
      value == null || value < 1.0 -> (if (isArabic) "لا يوجد" else "None") to Color(0xFF9AA9B6)
      value < 15.0 -> (if (isArabic) "منخفض" else "Low") to Color(0xFF56BD6C)
      value < 50.0 -> (if (isArabic) "متوسط" else "Moderate") to Color(0xFFE5A92A)
      else -> (if (isArabic) "مرتفع" else "High") to Color(0xFFE05246)
    }
  Column(
    modifier = modifier.padding(horizontal = 6.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Icon(
      imageVector = Icons.Rounded.Eco,
      contentDescription = label,
      tint = tint,
      modifier = Modifier.size(28.dp),
    )
    Text(
      text = label,
      fontFamily = bodyFont,
      fontSize = 12.sp,
      color = Color(0xFF454E5C),
      textAlign = TextAlign.Center,
      maxLines = 1,
    )
    Text(
      text = levelText,
      fontFamily = bodyFont,
      fontWeight = FontWeight.SemiBold,
      fontSize = 13.sp,
      color = Color(0xFF141820),
      maxLines = 1,
    )
  }
}

@Composable
private fun UvRainbowBar(uvValue: Int) {
  val fraction = (uvValue.coerceIn(0, 11) / 11f).coerceIn(0.05f, 0.95f)
  val dotColor =
    when {
      uvValue <= 2 -> Color(0xFF7CD12E)
      uvValue <= 5 -> Color(0xFFEAC222)
      uvValue <= 7 -> Color(0xFFF68A24)
      uvValue <= 10 -> Color(0xFFEB413C)
      else -> Color(0xFF9B4CEB)
    }
  BoxWithConstraints(
    modifier = Modifier.width(104.dp).height(18.dp),
    contentAlignment = Alignment.CenterStart,
  ) {
    Canvas(modifier = Modifier.fillMaxWidth().height(7.dp)) {
      drawRoundRect(
        brush =
          Brush.horizontalGradient(
            0f to Color(0xFF83D92A),
            0.28f to Color(0xFFF4D12A),
            0.55f to Color(0xFFFF9626),
            0.80f to Color(0xFFF2463E),
            1f to Color(0xFFAC4DF0),
          ),
        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
        size = Size(size.width, size.height),
      )
    }
    val xOffset = (maxWidth - 18.dp) * fraction
    Box(
      modifier =
        Modifier.offset(x = xOffset)
          .size(18.dp)
          .clip(CircleShape)
          .background(dotColor)
          .border(1.5.dp, Color.White, CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = "$uvValue",
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun IconTimeInline(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  tint: Color,
  timeText: String,
  isArabic: Boolean,
) {
  val bodyFont = if (isArabic) FontFamily.SansSerif else InterFontFamily
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = tint,
      modifier = Modifier.size(16.dp),
    )
    Text(
      text = timeText,
      fontFamily = bodyFont,
      fontSize = 13.5.sp,
      fontWeight = FontWeight.Medium,
      color = Color(0xFF202632),
    )
  }
}

@Composable
private fun HealthCustomCardBody(
  card: CustomBriefCard,
  preferences: UserPreferences,
) {
  val isArabic = AppLocale.isArabic(LocalContext.current)
  val headingFont = if (isArabic) FontFamily.SansSerif else PlusJakartaSansFontFamily
  val bodyFont = if (isArabic) FontFamily.SansSerif else InterFontFamily
  val items = card.selectedItems.ifEmpty { listOf("Activity", "Sleep", "Nutrition") }
  val localizedItems = items.map { CustomCardStrings.optionLabel(it, isArabic) }

  Text(
    text =
      if (isArabic) "ملخص يومي لمؤشرات ${localizedItems.joinToString("، ")} من صحة سامسونج."
      else "Daily overview for ${localizedItems.joinToString(", ").lowercase()} from Samsung Health.",
    fontFamily = bodyFont,
    fontSize = 14.5.sp,
    color = Color(0xFF202632),
  )

  if (!preferences.allowHealthData) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(Color.White.copy(alpha = 0.78f))
          .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = if (isArabic) "بيانات الصحة غير مفعّلة" else "Health data access is off",
        fontFamily = headingFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        color = Color(0xFF141820),
      )
      Text(
        text =
          if (isArabic) "فعّل خيار الوصول إلى بيانات الصحة من إعدادات الموجز اليومي لعرض القراءات الحقيقية."
          else "Enable health data access in Now brief settings to view synced Samsung Health metrics.",
        fontFamily = bodyFont,
        fontSize = 12.5.sp,
        color = Color(0xFF5D6472),
      )
    }
  } else {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      items.take(4).forEach { metric ->
        val (icon, tint) =
          when (metric) {
            "Activity", "Steps" -> Icons.Outlined.DirectionsRun to Color(0xFF1BBF8F)
            "Sleep" -> Icons.Outlined.Bedtime to Color(0xFF6F63F5)
            "Nutrition" -> Icons.Outlined.Restaurant to Color(0xFFFF8648)
            "Energy score", "Heart rate" -> Icons.Outlined.FavoriteBorder to Color(0xFFF5586C)
            "Water intake" -> Icons.Outlined.WaterDrop to Color(0xFF32B7F7)
            else -> Icons.Outlined.SelfImprovement to Color(0xFF49C89A)
          }
        val subtitle =
          if (isArabic) "بانتظار مزامنة بيانات صحة سامسونج" else "Waiting for Samsung Health sync"
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(Color.White.copy(alpha = 0.76f))
              .padding(horizontal = 14.dp, vertical = 11.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Box(
            modifier = Modifier.size(30.dp).clip(CircleShape).background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = CustomCardStrings.optionLabel(metric, isArabic),
              fontFamily = headingFont,
              fontWeight = FontWeight.SemiBold,
              fontSize = 14.sp,
              color = Color(0xFF141820),
            )
            Text(
              text = subtitle,
              fontFamily = bodyFont,
              fontSize = 12.sp,
              color = Color(0xFF5D6472),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun VideosCustomCardBody(card: CustomBriefCard) {
  val context = LocalContext.current
  val isArabic = AppLocale.isArabic(context)
  val headingFont = if (isArabic) FontFamily.SansSerif else PlusJakartaSansFontFamily
  val bodyFont = if (isArabic) FontFamily.SansSerif else InterFontFamily
  val topics = card.selectedItems.ifEmpty { listOf("Tech", "Finance", "Travel") }
  val localizedTopics = topics.map { CustomCardStrings.optionLabel(it, isArabic) }

  Text(
    text =
      if (isArabic) "أبرز فيديوهات اليوم في ${localizedTopics.joinToString("، ")}."
      else "Today's video highlights across ${localizedTopics.joinToString(", ")}.",
    fontFamily = bodyFont,
    fontSize = 14.5.sp,
    color = Color(0xFF202632),
  )

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    topics.take(4).forEach { topic ->
      val localizedTopic = CustomCardStrings.optionLabel(topic, isArabic)
      val headline =
        if (isArabic) {
          when (topic) {
            "Finance" -> "ملخص الأسواق المالية والاقتصاد اليومي"
            "Game" -> "أبرز إصدارات الألعاب ومراجعات العتاد"
            "Tech" -> "أحدث ابتكارات التقنية والذكاء الاصطناعي"
            "Travel" -> "وجهات ساحلية مميزة وعروض السفر"
            "Science" -> "اكتشافات الفضاء والعلوم الحديثة"
            "Music" -> "جلسات موسيقية هادئة ومختارات جديدة"
            "Sports" -> "ملخصات المباريات والتحليلات الرياضية"
            else -> "وصفات موسمية سريعة ونصائح الطهي"
          }
        } else {
          when (topic) {
            "Finance" -> "Markets & personal wealth daily recap"
            "Game" -> "Top indie releases & hardware benchmarks"
            "Tech" -> "Mobile AI & chipset breakthroughs today"
            "Travel" -> "Hidden coastal towns & flight deals"
            "Science" -> "Deep-space & climate discoveries"
            "Music" -> "New acoustic & ambient studio sessions"
            "Sports" -> "Match highlights & tactical breakdowns"
            else -> "Quick seasonal recipes & chef tips"
          }
        }
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.72f))
            .clickable {
              val url = "https://www.youtube.com/results?search_query=${Uri.encode("$topic news today")}"
              runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
            }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.PlayCircleOutline,
          contentDescription = null,
          tint = Color(0xFFE53935),
          modifier = Modifier.size(22.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = localizedTopic,
            fontFamily = headingFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = Color(0xFF141820),
          )
          Text(
            text = headline,
            fontFamily = bodyFont,
            fontSize = 12.5.sp,
            color = Color(0xFF5D6472),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }
    }
  }
}

@Composable
private fun NotesRemindersCustomCardBody(
  card: CustomBriefCard,
  events: List<BriefEvent>,
) {
  val isArabic = AppLocale.isArabic(LocalContext.current)
  val headingFont = if (isArabic) FontFamily.SansSerif else PlusJakartaSansFontFamily
  val bodyFont = if (isArabic) FontFamily.SansSerif else InterFontFamily
  val topics = card.selectedItems.ifEmpty { listOf("Today's reminders", "Pinned notes") }
  val localizedTopics = topics.map { CustomCardStrings.optionLabel(it, isArabic) }

  Text(
    text =
      if (isArabic) "ملخص مركّز لـ ${localizedTopics.joinToString("، ")}."
      else "Focused summary for ${localizedTopics.joinToString(", ").lowercase()}.",
    fontFamily = bodyFont,
    fontSize = 14.5.sp,
    color = Color(0xFF202632),
  )

  if (card.customNoteText.isNotBlank()) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(Color(0xFFFFF8EC))
          .border(1.dp, Color(0xFFF3DFBA), RoundedCornerShape(14.dp))
          .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = if (isArabic) "ملاحظة مثبتة" else "Pinned note",
        fontFamily = headingFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        color = Color(0xFFB56A1E),
      )
      Text(
        text = card.customNoteText,
        fontFamily = bodyFont,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = Color(0xFF202632),
      )
    }
  }

  Column(
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(Color.White.copy(alpha = 0.74f))
        .padding(horizontal = 14.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    val reminderLines =
      buildList {
        events.take(3).forEach { ev ->
          add(if (ev.timeLabel.isBlank()) ev.title else "${ev.title} · ${ev.timeLabel}")
        }
        if (isEmpty()) {
          topics.take(3).forEach { topic ->
            add(
              if (isArabic) {
                when (topic) {
                  "Morning checklist" -> "مراجعة أهم 3 أولويات لليوم"
                  "Grocery & errands" -> "تجهيز المشتريات والاحتياجات الأساسية"
                  "Work & study tasks" -> "ترتيب البريد والتحضير للمهام القادمة"
                  "Evening wrap-up" -> "مراجعة جدول الغد قبل النوم"
                  "Upcoming deadlines" -> "التأكد من مواعيد التسليم لهذا الأسبوع"
                  "Quick memo" -> "تدوين الأفكار السريعة أولاً بأول"
                  "Pinned notes" -> "الاحتفاظ بالتفاصيل المهمة في الموجز"
                  else -> "لا توجد أحداث تقويم قادمة اليوم أو غدًا"
                }
              } else {
                when (topic) {
                  "Morning checklist" -> "Review top 3 priorities for today"
                  "Grocery & errands" -> "Restock essentials & pick up orders"
                  "Work & study tasks" -> "Clear inbox & prep upcoming session"
                  "Evening wrap-up" -> "Check tomorrow's schedule before bed"
                  "Upcoming deadlines" -> "Confirm due dates for this week"
                  "Quick memo" -> "Capture quick ideas as they come up"
                  "Pinned notes" -> "Keep key details handy in your brief"
                  else -> "No upcoming calendar events today or tomorrow"
                }
              }
            )
          }
        }
      }

    reminderLines.forEachIndexed { idx, line ->
      if (idx > 0) {
        HorizontalDivider(color = Color(0xFFECEEF3), thickness = 0.75.dp)
      }
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.CheckCircle,
          contentDescription = null,
          tint = Color(0xFF3474F4),
          modifier = Modifier.size(18.dp),
        )
        Text(
          text = line,
          fontFamily = bodyFont,
          fontSize = 13.5.sp,
          color = Color(0xFF1E2430),
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun CustomWeatherMetricRow(
  title: String,
  subtitle: String,
  value: String,
) {
  val isArabic = AppLocale.isArabic(LocalContext.current)
  val headingFont = if (isArabic) FontFamily.SansSerif else PlusJakartaSansFontFamily
  val bodyFont = if (isArabic) FontFamily.SansSerif else InterFontFamily
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
      Text(
        text = title,
        fontFamily = headingFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.5.sp,
        color = Color(0xFF141820),
      )
      Text(
        text = subtitle,
        fontFamily = bodyFont,
        fontSize = 13.sp,
        color = Color(0xFF454E5C),
      )
    }
    Text(
      text = value,
      fontFamily = headingFont,
      fontWeight = FontWeight.SemiBold,
      fontSize = 16.sp,
      color = Color(0xFF141820),
    )
  }
}

private fun formatShortHour(
  hour24: Int,
  clockFormat: ClockFormat,
  isArabic: Boolean,
): String {
  if (clockFormat == ClockFormat.H24) return "${hour24.toString().padStart(2, '0')}:00"
  val am = if (isArabic) "ص" else "am"
  val pm = if (isArabic) "م" else "pm"
  return when {
    hour24 == 0 -> "12 $am"
    hour24 < 12 -> "$hour24 $am"
    hour24 == 12 -> "12 $pm"
    else -> "${hour24 - 12} $pm"
  }
}

private fun formatIsoTimeLabel(
  iso: String,
  clockFormat: ClockFormat,
  isArabic: Boolean,
): String {
  val hm = iso.substringAfter("T", "").take(5)
  val parts = hm.split(":")
  if (parts.size != 2) return hm.ifBlank { "—" }
  val h = parts[0].toIntOrNull() ?: return hm
  val m = parts[1].toIntOrNull() ?: 0
  if (clockFormat == ClockFormat.H24) {
    return String.format(Locale.US, "%02d:%02d", h, m)
  }
  val am = if (isArabic) "ص" else "a.m."
  val pm = if (isArabic) "م" else "p.m."
  val period = if (h < 12) am else pm
  val h12 =
    when {
      h == 0 -> 12
      h > 12 -> h - 12
      else -> h
    }
  return String.format(Locale.US, "%d:%02d %s", h12, m, period)
}

private data class MoonPhaseDisplay(
  val phaseTitle: String,
  val moonriseLabel: String,
  val moonsetLabel: String,
)

/** Computes the astronomical lunar age/phase and approximate moonrise/moonset from dateIso. */
private fun computeMoonPhaseInfo(
  dateIso: String?,
  isArabic: Boolean,
  clockFormat: ClockFormat,
): MoonPhaseDisplay {
  val cal =
    Calendar.getInstance().apply {
      if (!dateIso.isNullOrBlank() && dateIso.length >= 10) {
        runCatching {
          SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateIso.take(10))?.let { time = it }
        }
      }
    }
  // Synodic month calculation referenced from known New Moon (2000-01-06 18:14 UTC)
  val knownNewMoonMs = 947182440000L
  val synodicPeriodDays = 29.53058867
  val daysSince = (cal.timeInMillis - knownNewMoonMs) / 86_400_000.0
  val age = ((daysSince % synodicPeriodDays) + synodicPeriodDays) % synodicPeriodDays

  val phaseTitle =
    when {
      age < 1.85 || age >= 27.68 -> if (isArabic) "محاق" else "New moon"
      age < 5.54 -> if (isArabic) "هلال متزايد" else "Waxing crescent"
      age < 9.23 -> if (isArabic) "تربيع أول" else "First quarter"
      age < 12.91 -> if (isArabic) "أحدب متزايد" else "Waxing gibbous"
      age < 16.61 -> if (isArabic) "بدر" else "Full moon"
      age < 20.30 -> if (isArabic) "أحدب متناقص" else "Waning gibbous"
      age < 23.99 -> if (isArabic) "تربيع أخير" else "Last quarter"
      else -> if (isArabic) "هلال متناقص" else "Waning crescent"
    }

  // Approximate rise/set shifts ~50 min/day relative to 06:00 / 18:00 local solar time
  val phaseShiftHours = (age / synodicPeriodDays) * 24.0
  val riseHourDouble = (6.0 + phaseShiftHours) % 24.0
  val setHourDouble = (18.0 + phaseShiftHours) % 24.0
  return MoonPhaseDisplay(
    phaseTitle = phaseTitle,
    moonriseLabel = formatHourDouble(riseHourDouble, clockFormat, isArabic),
    moonsetLabel = formatHourDouble(setHourDouble, clockFormat, isArabic),
  )
}

private fun formatHourDouble(
  hourDouble: Double,
  clockFormat: ClockFormat,
  isArabic: Boolean,
): String {
  val totalMinutes = ((hourDouble * 60.0).roundToInt() % 1440 + 1440) % 1440
  val h = totalMinutes / 60
  val m = totalMinutes % 60
  if (clockFormat == ClockFormat.H24) {
    return String.format(Locale.US, "%02d:%02d", h, m)
  }
  val period = if (h < 12) (if (isArabic) "ص" else "a.m.") else (if (isArabic) "م" else "p.m.")
  val h12 =
    when {
      h == 0 -> 12
      h > 12 -> h - 12
      else -> h
    }
  return String.format(Locale.US, "%d:%02d %s", h12, m, period)
}
