package com.example.domain

import com.example.data.model.AlertSeverity
import com.example.data.model.HourlyPoint
import com.example.data.model.LocationInfo
import com.example.data.model.WeatherAlertInfo
import com.example.data.model.WeatherForecast
import com.example.data.remote.MetNoAlertProperties
import com.example.data.remote.NwsAlertProperties
import com.example.data.remote.WmoAlertItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.SimpleTimeZone
import java.util.TimeZone
import kotlin.math.roundToInt

/**
 * Normalizes real-time severe weather alerts from official CAP feeds (NWS, MET Norway, WMO)
 * and evaluates verified meteorological thresholds on live Open-Meteo forecasts using the
 * location's detected local timezone.
 */
object WeatherAlertsResolver {

  private data class ZoneInfo(
    val timeZone: TimeZone,
    val abbreviation: String,
  )

  fun fromNws(
    props: NwsAlertProperties,
    id: String,
    forecast: WeatherForecast,
  ): WeatherAlertInfo? {
    val isArabic = AppLocale.isArabic()
    val event = props.event?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val nowMs = System.currentTimeMillis()
    val endMs = parseEpochMs(props.ends ?: props.expires)
    if (endMs != null && endMs <= nowMs) return null

    val startMs = parseEpochMs(props.onset ?: props.effective)
    val zone = resolveZoneInfo(forecast.timezoneId, forecast.utcOffsetSeconds)
    val window = formatWindow(startMs, endMs, zone, isArabic)
    val cityLabel =
      forecast.location.localizedName(isArabic).ifBlank {
        forecast.location.localizedDisplayLabel(isArabic)
      }

    val localizedEvent = localizeCapEvent(event, isArabic)
    val summaryHeadline =
      if (window.isNotBlank()) {
        if (isArabic) "$localizedEvent في $cityLabel $window"
        else "$localizedEvent for $cityLabel $window"
      } else {
        if (isArabic) "$localizedEvent نشط في $cityLabel"
        else props.headline?.trim()?.takeIf { it.isNotEmpty() } ?: "$localizedEvent active for $cityLabel"
      }

    val severity = mapSeverity(props.severity)
    val rawDesc = props.description?.trim().orEmpty()
    val area = props.areaDesc?.trim().orEmpty()
    val description =
      when {
        rawDesc.isNotBlank() && !isArabic -> rawDesc.lineSequence().take(4).joinToString(" ").trim()
        area.isNotBlank() ->
          if (isArabic) "المنطقة المشمولة: $area" else "Affected area: $area"
        else -> props.headline?.trim().orEmpty()
      }

    return WeatherAlertInfo(
      id = "nws_$id",
      title = localizedEvent,
      severity = severity,
      summaryHeadline = summaryHeadline,
      description = description,
      instruction = if (isArabic) null else props.instruction?.trim()?.takeIf { it.isNotEmpty() },
      source =
        if (isArabic) "هيئة الأرصاد الوطنية (NOAA)"
        else props.senderName?.trim()?.takeIf { it.isNotEmpty() } ?: "National Weather Service (NOAA)",
    )
  }

  fun fromMetNo(
    props: MetNoAlertProperties,
    forecast: WeatherForecast,
  ): WeatherAlertInfo? {
    val isArabic = AppLocale.isArabic()
    val event = props.event?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val nowMs = System.currentTimeMillis()
    val endMs = parseEpochMs(props.expires)
    if (endMs != null && endMs <= nowMs) return null

    val startMs = parseEpochMs(props.onset ?: props.effective)
    val zone = resolveZoneInfo(forecast.timezoneId, forecast.utcOffsetSeconds)
    val window = formatWindow(startMs, endMs, zone, isArabic)
    val cityLabel =
      forecast.location.localizedName(isArabic).ifBlank {
        forecast.location.localizedDisplayLabel(isArabic)
      }
    val severity = mapSeverity(props.severity ?: props.riskMatrixColor)
    val cleanEvent = event.replace('_', ' ').replaceFirstChar { it.uppercase() }
    val localizedEvent = localizeCapEvent(cleanEvent, isArabic)

    val summaryHeadline =
      if (window.isNotBlank()) {
        if (isArabic) "تحذير $localizedEvent في $cityLabel $window"
        else "$cleanEvent warning for $cityLabel $window"
      } else {
        if (isArabic) "تحذير $localizedEvent في $cityLabel"
        else props.headline?.trim()?.takeIf { it.isNotEmpty() } ?: "$cleanEvent warning for $cityLabel"
      }

    return WeatherAlertInfo(
      id = "metno_${props.id ?: cleanEvent.hashCode()}",
      title = localizedEvent,
      severity = severity,
      summaryHeadline = summaryHeadline,
      description =
        if (isArabic) {
          props.areaDesc?.let { "المنطقة المشمولة: $it" } ?: summaryHeadline
        } else {
          props.description?.trim().orEmpty().ifBlank {
            props.areaDesc?.let { "Affected area: $it" } ?: summaryHeadline
          }
        },
      instruction = if (isArabic) null else props.instruction?.trim()?.takeIf { it.isNotEmpty() },
      source = if (isArabic) "مركز الأرصاد النرويجي Metalerts" else "MET Norway Metalerts",
    )
  }

  fun matchingWmoAlerts(
    items: List<WmoAlertItem>,
    location: LocationInfo,
    forecast: WeatherForecast,
  ): List<WeatherAlertInfo> {
    if (items.isEmpty()) return emptyList()
    val isArabic = AppLocale.isArabic()
    val nowMs = System.currentTimeMillis()
    val zone = resolveZoneInfo(forecast.timezoneId, forecast.utcOffsetSeconds)
    val cityTokens =
      listOfNotNull(
          location.name.trim().takeIf { it.length >= 3 },
          location.admin1?.trim()?.takeIf { it.length >= 3 },
        )
        .distinct()
    val countryName = location.country.trim().takeIf { it.length >= 3 }

    val matches = mutableListOf<WeatherAlertInfo>()
    for (item in items) {
      val expiresMs = parseEpochMs(item.expires)
      if (expiresMs != null && expiresMs <= nowMs) continue

      val area = item.areaDesc.trim()
      val headline = item.headline.trim()
      val matchesCity =
        cityTokens.any { token ->
          containsWholeWord(area, token) || containsWholeWord(headline, token)
        }
      val matchesCountryWholeArea =
        countryName != null && area.equals(countryName, ignoreCase = true)

      if (!matchesCity && !matchesCountryWholeArea) continue

      val startMs = parseEpochMs(item.effective.ifBlank { item.sent })
      val window = formatWindow(startMs, expiresMs, zone, isArabic)
      val rawTitle = item.event.trim().ifBlank { headline.ifBlank { "Severe weather warning" } }
      val title = localizeCapEvent(rawTitle, isArabic)
      val severity =
        when {
          item.s >= 4 -> AlertSeverity.EXTREME
          item.s == 3 -> AlertSeverity.SEVERE
          item.s == 2 -> AlertSeverity.MODERATE
          else -> AlertSeverity.ADVISORY
        }
      val cityLabel =
        location.localizedName(isArabic).ifBlank { location.localizedDisplayLabel(isArabic) }
      val summaryHeadline =
        if (window.isNotBlank()) {
          if (isArabic) "$title في $cityLabel $window" else "$title for $cityLabel $window"
        } else {
          if (isArabic) "$title في $cityLabel" else headline.ifBlank { "$title for $cityLabel" }
        }

      matches.add(
        WeatherAlertInfo(
          id = "wmo_${item.id}",
          title = title,
          severity = severity,
          summaryHeadline = summaryHeadline,
          description =
            if (isArabic) {
              if (area.isNotBlank()) "المنطقة: $area" else summaryHeadline
            } else {
              buildString {
                if (headline.isNotBlank() && !headline.equals(summaryHeadline, ignoreCase = true)) {
                  append(headline)
                }
                if (area.isNotBlank()) {
                  if (isNotEmpty()) append(" • ")
                  append("Area: $area")
                }
              }.ifBlank { summaryHeadline }
            },
          instruction = null,
          source =
            if (isArabic) "مركز معلومات الطقس القاسي التابع للمنظمة العالمية للأرصاد"
            else "WMO Severe Weather Information Centre",
        )
      )
    }
    return matches
  }

  /**
   * Evaluates genuine severe meteorological thresholds from the live Open-Meteo feed
   * across current observations and the next 18 local hours. Returns empty when weather
   * is normal/calm so the alerts card stays hidden.
   */
  fun evaluateOpenMeteoSevereConditions(forecast: WeatherForecast): List<WeatherAlertInfo> {
    val isArabic = AppLocale.isArabic()
    val zone = resolveZoneInfo(forecast.timezoneId, forecast.utcOffsetSeconds)
    val cityLabel =
      forecast.location.localizedName(isArabic).ifBlank {
        forecast.location.localizedDisplayLabel(isArabic)
      }
    val currentIso = forecast.currentLocalIsoTime
    val upcoming =
      forecast.hourly
        .filter { currentIso.isBlank() || it.isoTime >= currentIso.take(13) }
        .take(18)

    val results = mutableListOf<WeatherAlertInfo>()
    val agencyAttribution =
      if (isArabic) {
        if (forecast.location.country.equals("Oman", ignoreCase = true)) {
          "بيانات Open-Meteo الجوية (عُمان / مسقط)"
        } else {
          "تغذية Open-Meteo للأرصاد الجوية المباشرة"
        }
      } else {
        if (forecast.location.country.equals("Oman", ignoreCase = true)) {
          "Open-Meteo Meteorological Data (Oman / Muscat)"
        } else {
          "Open-Meteo Live Meteorological Feed"
        }
      }

    // 1. Thunderstorm warning (WMO codes 95, 96, 99)
    val stormHours = upcoming.filter { it.weatherCode in listOf(95, 96, 99) }
    if (forecast.currentWeatherCode in listOf(95, 96, 99) || stormHours.isNotEmpty()) {
      val hasHail =
        forecast.currentWeatherCode in listOf(96, 99) ||
          stormHours.any { it.weatherCode in listOf(96, 99) }
      val title =
        if (isArabic) {
          if (hasHail) "تحذير من عاصفة رعدية وبَرَد شديدة" else "تحذير من عاصفة رعدية"
        } else {
          if (hasHail) "Severe thunderstorm & hail warning" else "Thunderstorm warning"
        }
      val window = formatHourlyWindow(stormHours, forecast.currentLocalIsoTime, zone, isArabic)
      val headline =
        if (isArabic) "$title في $cityLabel $window".trim()
        else "$title for $cityLabel $window".trim()
      results.add(
        WeatherAlertInfo(
          id = "om_storm_${forecast.location.id}",
          title = title,
          severity = if (hasHail) AlertSeverity.SEVERE else AlertSeverity.MODERATE,
          summaryHeadline = headline,
          description =
            if (isArabic) "تم رصد نشاط عواصف رعدية في التوقعات المباشرة لمنطقة $cityLabel."
            else "Convective thunderstorm activity detected in the live forecast for $cityLabel.",
          instruction =
            if (isArabic) "احتمِ داخل المباني أثناء البرق وثبّت الأغراض الخارجية غير المثبتة."
            else "Seek indoor shelter during lightning and secure loose outdoor items.",
          source = agencyAttribution,
        )
      )
    }

    // 2. Heavy or sustained rain warning (WMO 63, 65, 67, 81, 82 or >= 4.0 mm/h)
    val heavyRainHours =
      upcoming.filter {
        it.weatherCode in listOf(63, 65, 67, 81, 82) || it.precipitationMm >= 4.0
      }
    if (
      forecast.currentWeatherCode in listOf(63, 65, 67, 81, 82) ||
        forecast.currentPrecipitationMm >= 4.0 ||
        heavyRainHours.isNotEmpty()
    ) {
      val peakMm =
        maxOf(
          forecast.currentPrecipitationMm,
          heavyRainHours.maxOfOrNull { it.precipitationMm } ?: 0.0,
        )
      val isExtremeRain =
        peakMm >= 10.0 ||
          forecast.currentWeatherCode in listOf(65, 82) ||
          heavyRainHours.any { it.weatherCode in listOf(65, 82) }
      val title =
        if (isArabic) {
          if (isExtremeRain) "تحذير من أمطار غزيرة" else "تحذير من أمطار متوسطة"
        } else {
          if (isExtremeRain) "Heavy rain warning" else "Moderate rain warning"
        }
      val window = formatHourlyWindow(heavyRainHours, forecast.currentLocalIsoTime, zone, isArabic)
      val headline =
        if (isArabic) "$title في $cityLabel $window".trim()
        else "$title for $cityLabel $window".trim()
      results.add(
        WeatherAlertInfo(
          id = "om_rain_${forecast.location.id}",
          title = title,
          severity = if (isExtremeRain) AlertSeverity.SEVERE else AlertSeverity.MODERATE,
          summaryHeadline = headline,
          description =
            if (isArabic) {
              if (peakMm >= 0.5) {
                "معدلات هطول تصل ذروتها إلى ${AppLocale.formatDecimal1(peakMm)} مم/ساعة."
              } else {
                "استمرار هطول أمطار متوسطة إلى غزيرة قد يسبب تجمعات مائية محلية."
              }
            } else {
              if (peakMm >= 0.5) {
                "Peak rainfall rates up to ${String.format(Locale.US, "%.1f", peakMm)} mm/h expected."
              } else {
                "Persistent moderate-to-heavy rainfall may cause localized surface water pooling."
              }
            },
          instruction =
            if (isArabic) "اترك وقتًا إضافيًا للتنقل وتجنب الطرق المنخفضة ومجاري الأودية."
            else "Allow extra travel time and avoid flooded low-lying roads or wadis.",
          source = agencyAttribution,
        )
      )
    }

    // 3. Extreme heat advisory / warning (common in Gulf / Oman summers)
    val hotHours = upcoming.filter { it.temperatureC >= 43.0 || it.apparentTempC >= 45.0 }
    if (forecast.currentTempC >= 43.0 || forecast.currentApparentTempC >= 45.0 || hotHours.isNotEmpty()) {
      val peakTemp =
        maxOf(forecast.currentTempC, hotHours.maxOfOrNull { it.temperatureC } ?: forecast.currentTempC)
      val peakFeels =
        maxOf(
          forecast.currentApparentTempC,
          hotHours.maxOfOrNull { it.apparentTempC } ?: forecast.currentApparentTempC,
        )
      val isExtremeHeat = peakTemp >= 46.0 || peakFeels >= 48.0
      val title =
        if (isArabic) {
          if (isExtremeHeat) "تحذير من حرارة شديدة" else "تنبيه ارتفاع الحرارة"
        } else {
          if (isExtremeHeat) "Extreme heat warning" else "Heat advisory"
        }
      val window = formatHourlyWindow(hotHours, forecast.currentLocalIsoTime, zone, isArabic)
      val headline =
        if (isArabic) "$title في $cityLabel $window".trim()
        else "$title for $cityLabel $window".trim()
      results.add(
        WeatherAlertInfo(
          id = "om_heat_${forecast.location.id}",
          title = title,
          severity = if (isExtremeHeat) AlertSeverity.EXTREME else AlertSeverity.SEVERE,
          summaryHeadline = headline,
          description =
            if (isArabic) {
              "درجات حرارة مرتفعة تصل ذروتها إلى ${peakTemp.roundToInt()}°C (المحسوسة ${peakFeels.roundToInt()}°C)."
            } else {
              "High temperatures peaking near ${peakTemp.roundToInt()}°C (feels like ${peakFeels.roundToInt()}°C)."
            },
          instruction =
            if (isArabic) "أكثر من شرب الماء وتجنب التعرض المباشر للشمس في ساعات الذروة."
            else "Stay hydrated, avoid direct sun during peak afternoon hours, and check on vulnerable people.",
          source = agencyAttribution,
        )
      )
    }

    // 4. Strong wind / gale warning (gusts >= 60 km/h or sustained >= 45 km/h)
    val windyHours = upcoming.filter { it.windGustsKmh >= 60.0 || it.windSpeedKmh >= 45.0 }
    if (
      forecast.currentWindGustsKmh >= 60.0 ||
        forecast.currentWindSpeedKmh >= 45.0 ||
        windyHours.isNotEmpty()
    ) {
      val peakGust =
        maxOf(
          forecast.currentWindGustsKmh,
          windyHours.maxOfOrNull { it.windGustsKmh } ?: forecast.currentWindSpeedKmh,
        )
      val isSevereWind = peakGust >= 80.0
      val title =
        if (isArabic) {
          if (isSevereWind) "تحذير من رياح شديدة" else "تنبيه رياح قوية"
        } else {
          if (isSevereWind) "Severe wind warning" else "Strong wind advisory"
        }
      val window = formatHourlyWindow(windyHours, forecast.currentLocalIsoTime, zone, isArabic)
      val headline =
        if (isArabic) "$title في $cityLabel $window".trim()
        else "$title for $cityLabel $window".trim()
      results.add(
        WeatherAlertInfo(
          id = "om_wind_${forecast.location.id}",
          title = title,
          severity = if (isSevereWind) AlertSeverity.SEVERE else AlertSeverity.MODERATE,
          summaryHeadline = headline,
          description =
            if (isArabic) {
              "هبات رياح قوية تصل إلى ${peakGust.roundToInt()} كم/س قد تثير الغبار وتؤثر على المناطق الساحلية."
            } else {
              "Strong gusts reaching ${peakGust.roundToInt()} km/h may raise dust and affect coastal waters."
            },
          instruction =
            if (isArabic) "ثبّت الأغراض الخارجية وتوخَّ الحذر أثناء القيادة في الطرق المكشوفة."
            else "Secure loose outdoor items and exercise caution when driving high-profile vehicles.",
          source = agencyAttribution,
        )
      )
    }

    // 5. Dense fog / low visibility advisory (<= 500m)
    val fogHours =
      upcoming.filter { (it.visibilityM != null && it.visibilityM <= 500.0) || it.weatherCode in listOf(45, 48) }
    val currentLowVis =
      (forecast.currentVisibilityM != null && forecast.currentVisibilityM <= 500.0) ||
        forecast.currentWeatherCode in listOf(45, 48)
    if (currentLowVis || fogHours.isNotEmpty()) {
      val title = if (isArabic) "تنبيه ضباب كثيف" else "Dense fog advisory"
      val window = formatHourlyWindow(fogHours, forecast.currentLocalIsoTime, zone, isArabic)
      val headline =
        if (isArabic) "$title في $cityLabel $window".trim()
        else "$title for $cityLabel $window".trim()
      results.add(
        WeatherAlertInfo(
          id = "om_fog_${forecast.location.id}",
          title = title,
          severity = AlertSeverity.ADVISORY,
          summaryHeadline = headline,
          description =
            if (isArabic) "انخفاض مدى الرؤية الأفقية لأقل من 500 متر على الطرق والسواحل."
            else "Low visibility conditions below 500 meters expected along roads and coastal areas.",
          instruction =
            if (isArabic) "استخدم مصابيح الضباب المنخفضة واترك مسافة أمان كافية أثناء القيادة."
            else "Use low-beam headlights and increase following distance while driving.",
          source = agencyAttribution,
        )
      )
    }

    return results
  }

  fun mergeAndDeduplicate(
    officialCapAlerts: List<WeatherAlertInfo>,
    liveConditionAlerts: List<WeatherAlertInfo>,
  ): List<WeatherAlertInfo> {
    val combined = officialCapAlerts + liveConditionAlerts
    if (combined.isEmpty()) return emptyList()
    val seenCategories = mutableSetOf<String>()
    val result = mutableListOf<WeatherAlertInfo>()
    for (alert in combined.sortedByDescending { it.severity.ordinal }) {
      val category = hazardCategory(alert.title)
      if (seenCategories.add(category)) {
        result.add(alert)
      }
    }
    return result.take(1)
  }

  private fun localizeCapEvent(rawEvent: String, isArabic: Boolean): String {
    if (!isArabic) return rawEvent
    val lower = rawEvent.lowercase(Locale.US)
    return when {
      "thunder" in lower || "storm" in lower -> "تحذير من عاصفة رعدية"
      "flood" in lower -> "تحذير من فيضانات"
      "heavy rain" in lower || "rain" in lower -> "تحذير من أمطار غزيرة"
      "heat" in lower -> "تنبيه حرارة شديدة"
      "wind" in lower || "gale" in lower -> "تحذير من رياح قوية"
      "dust" in lower || "sand" in lower -> "تنبيه عاصفة غبارية"
      "fog" in lower -> "تنبيه ضباب كثيف"
      "snow" in lower || "winter" in lower -> "تحذير من ثلوج"
      "coastal" in lower || "marine" in lower -> "تحذير بحري وساحلي"
      else -> rawEvent
    }
  }

  private fun hazardCategory(title: String): String {
    val lower = title.lowercase(Locale.US)
    return when {
      "thunder" in lower || "storm" in lower || "رعدية" in title || "عاصفة" in title -> "storm"
      "rain" in lower || "flood" in lower || "أمطار" in title || "فيضان" in title -> "rain"
      "heat" in lower || "hot" in lower || "حرارة" in title -> "heat"
      "wind" in lower || "gale" in lower || "dust" in lower || "رياح" in title -> "wind"
      "fog" in lower || "visibility" in lower || "ضباب" in title -> "fog"
      "snow" in lower || "ice" in lower || "freeze" in lower || "ثلوج" in title -> "winter"
      else -> lower
    }
  }

  private fun mapSeverity(raw: String?): AlertSeverity =
    when (raw?.trim()?.lowercase(Locale.US)) {
      "extreme", "red" -> AlertSeverity.EXTREME
      "severe", "orange" -> AlertSeverity.SEVERE
      "moderate", "yellow" -> AlertSeverity.MODERATE
      else -> AlertSeverity.ADVISORY
    }

  private fun containsWholeWord(text: String, term: String): Boolean {
    if (text.isBlank() || term.isBlank()) return false
    val pattern = Regex("(?i)\\b${Regex.escape(term)}\\b")
    return pattern.containsMatchIn(text)
  }

  private fun resolveZoneInfo(timezoneId: String, utcOffsetSeconds: Int): ZoneInfo {
    val tz =
      if (timezoneId.isNotBlank() && !timezoneId.equals("GMT", ignoreCase = true)) {
        TimeZone.getTimeZone(timezoneId)
      } else {
        SimpleTimeZone(utcOffsetSeconds * 1000, formatUtcOffsetLabel(utcOffsetSeconds))
      }

    val mappedAbbr =
      when (timezoneId) {
        "Asia/Muscat", "Asia/Dubai" -> "GST"
        "Asia/Riyadh", "Asia/Kuwait", "Asia/Qatar", "Asia/Bahrain" -> "AST"
        "Europe/London" -> if (tz.inDaylightTime(Date())) "BST" else "GMT"
        "Europe/Oslo", "Europe/Paris", "Europe/Berlin" ->
          if (tz.inDaylightTime(Date())) "CEST" else "CET"
        "America/New_York" -> if (tz.inDaylightTime(Date())) "EDT" else "EST"
        "America/Chicago" -> if (tz.inDaylightTime(Date())) "CDT" else "CST"
        "America/Los_Angeles" -> if (tz.inDaylightTime(Date())) "PDT" else "PST"
        "Asia/Tokyo" -> "JST"
        else -> {
          val shortName = tz.getDisplayName(tz.inDaylightTime(Date()), TimeZone.SHORT, Locale.US)
          if (shortName.startsWith("GMT") && utcOffsetSeconds != 0) {
            formatUtcOffsetLabel(utcOffsetSeconds)
          } else {
            shortName
          }
        }
      }

    return ZoneInfo(timeZone = tz, abbreviation = mappedAbbr)
  }

  private fun formatUtcOffsetLabel(utcOffsetSeconds: Int): String {
    if (utcOffsetSeconds == 0) return "UTC"
    val totalMinutes = utcOffsetSeconds / 60
    val sign = if (totalMinutes >= 0) "+" else "-"
    val absMinutes = kotlin.math.abs(totalMinutes)
    val hours = absMinutes / 60
    val mins = absMinutes % 60
    return if (mins == 0) {
      String.format(Locale.US, "UTC%s%02d", sign, hours)
    } else {
      String.format(Locale.US, "UTC%s%02d:%02d", sign, hours, mins)
    }
  }

  private fun formatWindow(
    startMs: Long?,
    endMs: Long?,
    zone: ZoneInfo,
    isArabic: Boolean,
  ): String {
    val startStr = startMs?.let { formatLocalStamp(it, zone, isArabic) }
    val endStr = endMs?.let { formatLocalStamp(it, zone, isArabic) }
    return if (isArabic) {
      when {
        startStr != null && endStr != null -> "من $startStr حتى $endStr"
        endStr != null -> "حتى $endStr"
        startStr != null -> "من $startStr"
        else -> ""
      }
    } else {
      when {
        startStr != null && endStr != null -> "from $startStr until $endStr"
        endStr != null -> "until $endStr"
        startStr != null -> "from $startStr"
        else -> ""
      }
    }
  }

  private fun formatHourlyWindow(
    hours: List<HourlyPoint>,
    currentLocalIso: String,
    zone: ZoneInfo,
    isArabic: Boolean,
  ): String {
    val startIso = hours.firstOrNull()?.isoTime ?: currentLocalIso
    val endIso = hours.lastOrNull()?.isoTime ?: startIso
    val startFmt = formatOpenMeteoIsoStamp(startIso, zone, isArabic)
    val endFmt = formatOpenMeteoIsoStamp(endIso, zone, isArabic)
    return if (isArabic) {
      when {
        startFmt != null && endFmt != null && startFmt != endFmt -> "من $startFmt حتى $endFmt"
        endFmt != null -> "حتى $endFmt"
        startFmt != null -> "من $startFmt"
        else -> ""
      }
    } else {
      when {
        startFmt != null && endFmt != null && startFmt != endFmt -> "from $startFmt until $endFmt"
        endFmt != null -> "until $endFmt"
        startFmt != null -> "from $startFmt"
        else -> ""
      }
    }
  }

  private fun formatLocalStamp(epochMs: Long, zone: ZoneInfo, isArabic: Boolean): String {
    val dateLocale = if (isArabic) Locale("ar") else Locale.US
    val dayStr =
      SimpleDateFormat("EEE", dateLocale).apply { timeZone = zone.timeZone }.format(Date(epochMs))
    val timeStr =
      SimpleDateFormat("HH:mm", Locale.US).apply { timeZone = zone.timeZone }.format(Date(epochMs))
    return if (isArabic) {
      "$dayStr $timeStr (${zone.abbreviation})"
    } else {
      "${dayStr.uppercase(Locale.US)} $timeStr ${zone.abbreviation}"
    }
  }

  private fun formatOpenMeteoIsoStamp(
    isoLocal: String,
    zone: ZoneInfo,
    isArabic: Boolean,
  ): String? {
    if (isoLocal.length < 16) return null
    return runCatching {
        val parser =
          SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US).apply {
            timeZone = zone.timeZone
          }
        val parsed = parser.parse(isoLocal.take(16)) ?: return@runCatching null
        formatLocalStamp(parsed.time, zone, isArabic)
      }
      .getOrNull()
  }

  private fun parseEpochMs(raw: String?): Long? {
    val text = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val patterns =
      listOf(
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss",
        "yyyy-MM-dd HH:mm:ss",
      )
    for (pattern in patterns) {
      val parsed =
        runCatching {
            val fmt =
              SimpleDateFormat(pattern, Locale.US).apply {
                if (pattern.endsWith("'Z'") || pattern == "yyyy-MM-dd HH:mm:ss") {
                  timeZone = TimeZone.getTimeZone("UTC")
                }
              }
            fmt.parse(text)?.time
          }
          .getOrNull()
      if (parsed != null) return parsed
    }
    return null
  }
}
