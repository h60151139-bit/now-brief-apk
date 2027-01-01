package com.example.domain

import com.example.data.model.BriefTimeBlock
import com.example.data.model.BriefTimePeriod
import com.example.data.model.BriefTip
import com.example.data.model.ClockFormat
import com.example.data.model.ComposedBrief
import com.example.data.model.HourlyPoint
import com.example.data.model.SpecialBriefMode
import com.example.data.model.TemperatureUnit
import com.example.data.model.ThemeOverride
import com.example.data.model.WeatherForecast
import com.example.data.model.WindUnit
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

object BriefingGenerator {

  /**
   * Resolves the time-of-day briefing period from the shared BriefSchedule.
   */
  fun resolvePeriod(
    localHour: Int,
    override: ThemeOverride,
    sunriseHour: Int? = null,
    sunsetHour: Int? = null,
    localMinute: Int = 0,
  ): BriefTimePeriod {
    return BriefSchedule.resolveBlock(localHour, localMinute, override).period
  }

  fun formatHourLabel(
    hourOfDay: Int,
    format: ClockFormat,
    isArabic: Boolean = AppLocale.isArabic(),
  ): String {
    val normalized = ((hourOfDay % 24) + 24) % 24
    return if (format == ClockFormat.H24) {
      String.format(Locale.US, "%02d:00", normalized)
    } else if (isArabic) {
      when {
        normalized == 0 -> "12 ص"
        normalized < 12 -> "$normalized ص"
        normalized == 12 -> "12 م"
        else -> "${normalized - 12} م"
      }
    } else {
      when {
        normalized == 0 -> "12 AM"
        normalized < 12 -> "$normalized AM"
        normalized == 12 -> "12 PM"
        else -> "${normalized - 12} PM"
      }
    }
  }

  fun formatHourWithMinutes(
    hourOfDay: Int,
    minute: Int,
    format: ClockFormat,
    isArabic: Boolean = AppLocale.isArabic(),
  ): String {
    val normalized = ((hourOfDay % 24) + 24) % 24
    return if (format == ClockFormat.H24) {
      String.format(Locale.US, "%02d:%02d", normalized, minute)
    } else {
      val period =
        if (isArabic) {
          if (normalized < 12) "ص" else "م"
        } else {
          if (normalized < 12) "AM" else "PM"
        }
      val h12 =
        when {
          normalized == 0 -> 12
          normalized > 12 -> normalized - 12
          else -> normalized
        }
      String.format(Locale.US, "%d:%02d %s", h12, minute, period)
    }
  }

  fun compose(
    forecast: WeatherForecast,
    tempUnit: TemperatureUnit,
    windUnit: WindUnit,
    themeOverride: ThemeOverride,
    clockFormat: ClockFormat,
    activeHour: Int = forecast.currentLocalHour,
    activeMinute: Int = forecast.currentLocalMinute,
  ): ComposedBrief {
    val isArabic = AppLocale.isArabic()
    val today = forecast.daily.firstOrNull()
    val sunriseHm = today?.sunriseIso?.let(::parseIsoHourMinute)
    val sunsetHm = today?.sunsetIso?.let(::parseIsoHourMinute)

    val timeBlock = BriefSchedule.resolveBlock(activeHour, activeMinute, themeOverride)
    val period = timeBlock.period

    val currentKey = forecast.currentLocalIsoTime.take(13)
    val currentHourPoint = forecast.hourly.firstOrNull { it.isoTime.take(13) == currentKey }
    val currentHourPrecip = currentHourPoint?.precipitationProbability ?: 0

    // Real-time precipitation detection: weather code OR current-hour rain probability >= 55%
    val isRainingNow =
      WeatherCodeMapper.isRainCode(forecast.currentWeatherCode) ||
        (currentHourPoint != null && WeatherCodeMapper.isRainCode(currentHourPoint.weatherCode)) ||
        currentHourPrecip >= 55

    val isStormingNow =
      forecast.currentWeatherCode in setOf(95, 96, 99) ||
        (currentHourPoint?.weatherCode in setOf(95, 96, 99))

    val isAtSunrise =
      themeOverride == ThemeOverride.AUTO &&
        sunriseHm != null &&
        abs(
          minutesSinceMidnight(forecast.currentLocalHour, forecast.currentLocalMinute) -
            minutesSinceMidnight(sunriseHm.first, sunriseHm.second)
        ) <= 25

    val isAtSunset =
      themeOverride == ThemeOverride.AUTO &&
        sunsetHm != null &&
        abs(
          minutesSinceMidnight(forecast.currentLocalHour, forecast.currentLocalMinute) -
            minutesSinceMidnight(sunsetHm.first, sunsetHm.second)
        ) <= 35

    val isMidnight = themeOverride == ThemeOverride.AUTO && forecast.currentLocalHour == 0
    val isClearNow = WeatherCodeMapper.isClearCode(forecast.currentWeatherCode)

    // Canonical shared 7-block schedule drives the header, gradient, cards, and 2x1 widget 1:1.
    val (greeting, subtitle) =
      if (isArabic) {
        when (period) {
          BriefTimePeriod.MORNING -> "صباح الخير" to "احصل على أبرز أحداث اليوم."
          BriefTimePeriod.AFTERNOON -> "طابت ظهيرتك" to "احصل على أبرز أحداث اليوم."
          BriefTimePeriod.EVENING -> "مساء الخير" to "احصل على أبرز أحداث اليوم."
          BriefTimePeriod.NIGHT -> "ليلة سعيدة" to "احصل على أبرز أحداث اليوم."
        }
      } else {
        timeBlock.label to BriefSchedule.subtitleForBlock(timeBlock)
      }

    val timeline = selectSixHourTimeline(forecast)
    val highStr =
      today?.let { tempUnit.formatShort(it.maxTempC, includeUnitLetter = true) }
        ?: tempUnit.formatShort(forecast.currentTempC, includeUnitLetter = true)
    val lowStr =
      today?.let { tempUnit.formatShort(it.minTempC, includeUnitLetter = true) }
        ?: tempUnit.formatShort(forecast.currentTempC, includeUnitLetter = true)
    val windDesc = describeWind(forecast.currentWindSpeedKmh, isArabic)
    val currentConditionRaw =
      WeatherCodeMapper.mapToLabel(forecast.currentWeatherCode, forecast.currentIsDay, isArabic)
    val currentCondition =
      if (isArabic) currentConditionRaw else currentConditionRaw.lowercase(Locale.US)

    val summary =
      if (isArabic) {
        when {
          isRainingNow && period == BriefTimePeriod.MORNING ->
            "$currentCondition هذا الصباح. العظمى نحو $highStr والصغرى قرابة $lowStr مع رطوبة ${forecast.currentHumidityPercent}%."
          isRainingNow && period == BriefTimePeriod.AFTERNOON ->
            "$currentCondition في منطقتك. العظمى قرابة $highStr مع $windDesc وطرق مبتلة."
          isRainingNow && period == BriefTimePeriod.EVENING ->
            "أجواء ماطرة هذا المساء. تميل الحرارة نحو $lowStr مع $windDesc."
          isRainingNow && period == BriefTimePeriod.NIGHT ->
            "تستمر الأجواء ($currentCondition) خلال الليل. الصغرى قرابة $lowStr مع هواء رطب."
          period == BriefTimePeriod.MORNING ->
            buildArabicMorningSummary(
              forecast.currentTempC,
              currentCondition,
              highStr,
              lowStr,
              windDesc,
              windUnit,
              forecast.currentWindSpeedKmh,
            )
          period == BriefTimePeriod.AFTERNOON ->
            buildArabicAfternoonSummary(
              forecast.currentTempC,
              currentCondition,
              highStr,
              windDesc,
              windUnit,
              forecast.currentWindSpeedKmh,
            )
          period == BriefTimePeriod.EVENING ->
            buildArabicEveningSummary(currentCondition, lowStr, windDesc)
          else ->
            buildArabicNightSummary(forecast.currentTempC, currentCondition, lowStr)
        }
      } else {
        when {
          isRainingNow && period == BriefTimePeriod.MORNING ->
            "Active $currentCondition this morning. Highs near $highStr, lows around $lowStr with ${forecast.currentHumidityPercent}% humidity."
          isRainingNow && period == BriefTimePeriod.AFTERNOON ->
            "Passing $currentCondition in your area. Highs near $highStr with $windDesc and wet pavements."
          isRainingNow && period == BriefTimePeriod.EVENING ->
            "Rainy skies this evening. Temperatures easing toward $lowStr with $windDesc."
          isRainingNow && period == BriefTimePeriod.NIGHT ->
            "Overnight $currentCondition continuing. Lows near $lowStr with humid, cool air."
          period == BriefTimePeriod.MORNING ->
            buildMorningSummary(
              forecast.currentTempC,
              currentCondition,
              highStr,
              lowStr,
              windDesc,
              windUnit,
              forecast.currentWindSpeedKmh,
            )
          period == BriefTimePeriod.AFTERNOON ->
            buildAfternoonSummary(
              forecast.currentTempC,
              currentCondition,
              highStr,
              windDesc,
              windUnit,
              forecast.currentWindSpeedKmh,
            )
          period == BriefTimePeriod.EVENING ->
            buildEveningSummary(currentCondition, lowStr, windDesc)
          else ->
            buildNightSummary(forecast.currentTempC, currentCondition, lowStr)
        }
      }

    val primaryTip =
      buildPrimaryTip(
        period = period,
        isRainingNow = isRainingNow,
        isStormingNow = isStormingNow,
        timeline = timeline,
        forecast = forecast,
        clockFormat = clockFormat,
        isArabic = isArabic,
      )
    val secondaryTip =
      buildSecondaryTip(
        period = period,
        isRainingNow = isRainingNow,
        timeline = timeline,
        forecast = forecast,
        tempUnit = tempUnit,
        highStr = highStr,
        lowStr = lowStr,
        isArabic = isArabic,
      )

    return ComposedBrief(
      period = period,
      timeBlock = timeBlock,
      isRaining = isRainingNow,
      isStorming = isStormingNow,
      greeting = greeting,
      subtitle = subtitle,
      summary = summary,
      timelineHours = timeline,
      primaryTip = primaryTip,
      secondaryTip = secondaryTip,
      localTimeFormatted =
        formatHourWithMinutes(
          activeHour,
          activeMinute,
          clockFormat,
          isArabic,
        ),
    )
  }

  private fun isWeekendWakeupWindow(forecast: WeatherForecast): Boolean {
    val inWindow =
      forecast.currentLocalHour == 10 ||
        (forecast.currentLocalHour == 11 && forecast.currentLocalMinute == 0)
    return inWindow && isLocalWeekend(forecast)
  }

  private fun isWeekendNightcapWindow(forecast: WeatherForecast): Boolean {
    val h = forecast.currentLocalHour
    val m = forecast.currentLocalMinute
    val inWindow = h in 0..4 || (h == 5 && m == 0)
    return inWindow && isLocalWeekend(forecast)
  }

  private fun isEndOfDayWindow(forecast: WeatherForecast): Boolean {
    val h = forecast.currentLocalHour
    val m = forecast.currentLocalMinute
    return h in 22..23 || h in 0..2 || (h == 3 && m == 0)
  }

  fun isLocalWeekend(forecast: WeatherForecast): Boolean {
    val datePart = forecast.currentLocalIsoTime.take(10)
    val dayOfWeek =
      runCatching {
          val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
          val date = parser.parse(datePart) ?: return@runCatching Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
          Calendar.getInstance().apply { time = date }.get(Calendar.DAY_OF_WEEK)
        }
        .getOrElse { Calendar.getInstance().get(Calendar.DAY_OF_WEEK) }

    val tz = forecast.timezoneId
    val country = forecast.location.country.lowercase(Locale.US)
    val isFriSatRegion =
      tz in setOf(
        "Asia/Muscat",
        "Asia/Dubai",
        "Asia/Riyadh",
        "Asia/Qatar",
        "Asia/Bahrain",
        "Asia/Kuwait",
      ) ||
        country.contains("oman") ||
        country.contains("united arab emirates") ||
        country.contains("saudi") ||
        country.contains("qatar") ||
        country.contains("bahrain") ||
        country.contains("kuwait")

    return if (isFriSatRegion) {
      dayOfWeek == Calendar.FRIDAY || dayOfWeek == Calendar.SATURDAY
    } else {
      dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY
    }
  }

  private fun isMiddayCloudyCondition(
    forecast: WeatherForecast,
    currentHourPoint: HourlyPoint?,
  ): Boolean {
    val inMiddayHours = forecast.currentLocalHour in 12..16
    if (!inMiddayHours) return false
    val currentCode = forecast.currentWeatherCode
    // Never trigger on clear/sunny skies (WMO 0 = clear, 1 = mainly clear/sunny)
    if (WeatherCodeMapper.isClearCode(currentCode)) return false
    return WeatherCodeMapper.isCloudyCode(currentCode) ||
      (currentHourPoint != null && WeatherCodeMapper.isCloudyCode(currentHourPoint.weatherCode))
  }

  private fun composeWeekendWakeup(
    forecast: WeatherForecast,
    tempUnit: TemperatureUnit,
    clockFormat: ClockFormat,
    isArabic: Boolean,
    isRainingNow: Boolean,
    isStormingNow: Boolean,
  ): ComposedBrief {
    val today = forecast.daily.firstOrNull()
    val tomorrow = forecast.daily.getOrNull(1)
    val todayDate = forecast.currentLocalIsoTime.take(10)

    // Hourly strip anchored at 11 AM–4 PM for Weekend wake-up
    val timeline = selectDaytimeStripFromHour(forecast, startHour = 11, count = 6)

    val greeting = if (isArabic) "إشراقة نهاية الأسبوع" else "Weekend wake-up"
    val subtitle =
      if (isArabic) "نتمنى لك بداية رائعة لعطلة نهاية الأسبوع."
      else "Hope your weekend is off to a good start."

    val summary =
      buildRangeSummary(
        conditionLabel =
          if (forecast.currentWeatherCode == 2) {
            if (isArabic) "بعض السحب" else "A few clouds"
          } else {
            WeatherCodeMapper.mapToLabel(forecast.currentWeatherCode, forecast.currentIsDay, isArabic)
          },
        highC = today?.maxTempC ?: forecast.currentTempC,
        lowC = today?.minTempC ?: forecast.currentTempC,
        tempUnit = tempUnit,
        isArabic = isArabic,
        useBandPhrasing = (tempUnit == TemperatureUnit.FAHRENHEIT),
      )

    // Callout 1: Rain Coming
    val tomorrowRainLikely =
      tomorrow != null &&
        (tomorrow.precipitationProbabilityMax >= 35 ||
          WeatherCodeMapper.isRainCode(tomorrow.weatherCode))
    val laterTodayRain =
      forecast.hourly.firstOrNull { pt ->
        pt.isoTime.take(10) == todayDate &&
          pt.hourOfDay >= 11 &&
          (pt.precipitationProbability >= 35 || WeatherCodeMapper.isRainCode(pt.weatherCode))
      }

    val primaryTip =
      when {
        laterTodayRain != null -> {
          val rainTime = formatHourLabel(laterTodayRain.hourOfDay, clockFormat, isArabic)
          if (isArabic) BriefTip("أمطار قادمة", "احتمال هطول أمطار اليوم قرابة $rainTime")
          else BriefTip("Rain Coming", "Rain possible around $rainTime today")
        }
        tomorrowRainLikely -> {
          if (isArabic) BriefTip("أمطار قادمة", "احتمال هطول أمطار غدًا")
          else BriefTip("Rain Coming", "Rain possible tomorrow")
        }
        else -> {
          if (isArabic) BriefTip("توقعات الأمطار", "لا يُتوقع هطول أمطار حتى نهاية الغد")
          else BriefTip("Rain Coming", "Dry conditions expected through tomorrow")
        }
      }

    // Callout 2: Temperatures Today
    val todayHigh = today?.maxTempC ?: forecast.currentTempC
    val weekPeakHigh = forecast.daily.maxOfOrNull { it.maxTempC } ?: todayHigh
    val yesterdayHigh = forecast.yesterdayHighC
    val isNearRecord =
      (todayHigh >= weekPeakHigh - 0.5 &&
        ((yesterdayHigh != null && todayHigh - yesterdayHigh >= 2.5) || todayHigh >= 32.0))

    val secondaryTip =
      when {
        isNearRecord -> {
          if (isArabic) BriefTip("درجات الحرارة اليوم", "قريبة من أعلى درجة مسجّلة هذا الأسبوع")
          else BriefTip("Temperatures Today", "Near record high today")
        }
        yesterdayHigh != null && todayHigh - yesterdayHigh >= 2.0 -> {
          if (isArabic) BriefTip("درجات الحرارة اليوم", "ستكون أدفأ من الأمس")
          else BriefTip("Temperatures Today", "Warmer than yesterday today")
        }
        yesterdayHigh != null && todayHigh - yesterdayHigh <= -2.0 -> {
          if (isArabic) BriefTip("درجات الحرارة اليوم", "ستكون أبرد من الأمس")
          else BriefTip("Temperatures Today", "Cooler than yesterday today")
        }
        else -> {
          if (isArabic) BriefTip("درجات الحرارة اليوم", "درجات حرارة مقاربة ليوم أمس")
          else BriefTip("Temperatures Today", "Similar temperatures to yesterday")
        }
      }

    return ComposedBrief(
      period = BriefTimePeriod.MORNING,
      specialMode = SpecialBriefMode.WEEKEND_WAKEUP,
      isRaining = isRainingNow,
      isStorming = isStormingNow,
      greeting = greeting,
      subtitle = subtitle,
      summary = summary,
      timelineHours = timeline,
      primaryTip = primaryTip,
      secondaryTip = secondaryTip,
      localTimeFormatted =
        formatHourWithMinutes(
          forecast.currentLocalHour,
          forecast.currentLocalMinute,
          clockFormat,
          isArabic,
        ),
    )
  }

  private fun composeMiddayBrief(
    forecast: WeatherForecast,
    tempUnit: TemperatureUnit,
    clockFormat: ClockFormat,
    isArabic: Boolean,
  ): ComposedBrief {
    val today = forecast.daily.firstOrNull()
    val sunsetHm = today?.sunsetIso?.let(::parseIsoHourMinute)
    val startHour = if (forecast.currentLocalHour <= 11) 11 else forecast.currentLocalHour.coerceAtMost(16)
    val timeline = selectDaytimeStripFromHour(forecast, startHour = startHour, count = 6)

    val greeting = if (isArabic) "موجز منتصف اليوم" else "Midday Brief"
    val subtitle = if (isArabic) "استمتع ببقية يومك." else "Enjoy the rest of your day."

    val conditionText =
      WeatherCodeMapper.mapToLabel(forecast.currentWeatherCode, forecast.currentIsDay, isArabic)
    val summary =
      buildRangeSummary(
        conditionLabel = conditionText,
        highC = today?.maxTempC ?: forecast.currentTempC,
        lowC = today?.minTempC ?: forecast.currentTempC,
        tempUnit = tempUnit,
        isArabic = isArabic,
        useBandPhrasing = false,
      )

    val todayHigh = today?.maxTempC
    val yesterdayHigh = forecast.yesterdayHighC
    val tempComparison =
      if (todayHigh != null && yesterdayHigh != null) {
        val diff = todayHigh - yesterdayHigh
        when {
          diff >= 2.0 ->
            if (isArabic) "اليوم سيكون أدفأ من الأمس" else "Today will be warmer than yesterday"
          diff <= -2.0 ->
            if (isArabic) "اليوم سيكون أبرد من الأمس" else "Today will be cooler than yesterday"
          else ->
            if (isArabic) "ستكون حرارة اليوم مقاربة للأمس"
            else "Today will be a similar temp to yesterday"
        }
      } else {
        if (isArabic) "درجات حرارة معتدلة ومستقرة اليوم"
        else "Steady temperatures expected today"
      }

    val primaryTip =
      BriefTip(
        title = if (isArabic) "درجة حرارة اليوم" else "Today's Temperature",
        body = tempComparison,
      )

    val secondaryTip =
      if (sunsetHm != null) {
        val sunsetStr = formatHourWithMinutes(sunsetHm.first, sunsetHm.second, clockFormat, isArabic)
        BriefTip(
          title = if (isArabic) "لا تفوّت الغروب" else "Don't miss the sunset",
          body = if (isArabic) "الغروب الساعة $sunsetStr" else "Sunset at $sunsetStr",
        )
      } else {
        val highStr =
          today?.let { tempUnit.formatShort(it.maxTempC, includeUnitLetter = true) }
            ?: tempUnit.formatShort(forecast.currentTempC, includeUnitLetter = true)
        BriefTip(
          title = if (isArabic) "سماء غائمة" else "Cloudy Skies",
          body = if (isArabic) "العظمى اليوم قرابة $highStr" else "High near $highStr today",
        )
      }

    return ComposedBrief(
      period = BriefTimePeriod.AFTERNOON,
      specialMode = SpecialBriefMode.MIDDAY,
      isRaining = false,
      isStorming = false,
      greeting = greeting,
      subtitle = subtitle,
      summary = summary,
      timelineHours = timeline,
      primaryTip = primaryTip,
      secondaryTip = secondaryTip,
      localTimeFormatted =
        formatHourWithMinutes(
          forecast.currentLocalHour,
          forecast.currentLocalMinute,
          clockFormat,
          isArabic,
        ),
    )
  }

  private fun selectDaytimeStripFromHour(
    forecast: WeatherForecast,
    startHour: Int,
    count: Int,
  ): List<HourlyPoint> {
    if (forecast.hourly.isEmpty()) return emptyList()
    val todayDate = forecast.currentLocalIsoTime.take(10)
    val startIndex =
      forecast.hourly
        .indexOfFirst { it.isoTime.take(10) == todayDate && it.hourOfDay >= startHour }
        .takeIf { it >= 0 }
        ?: forecast.hourly
          .indexOfFirst { it.isoTime.take(13) >= forecast.currentLocalIsoTime.take(13) }
          .takeIf { it >= 0 }
        ?: 0
    return forecast.hourly.drop(startIndex).take(count)
  }

  private fun composeWeekendNightcap(
    forecast: WeatherForecast,
    tempUnit: TemperatureUnit,
    clockFormat: ClockFormat,
    isRainingNow: Boolean,
    isStormingNow: Boolean,
  ): ComposedBrief {
    val today = forecast.daily.firstOrNull()
    val upcomingDay = today ?: forecast.daily.getOrNull(1)
    val timeline = selectDaytimeStripFromHour(forecast, startHour = 0, count = 6)

    val condRaw =
      if (WeatherCodeMapper.isClearCode(forecast.currentWeatherCode)) {
        "Generally clear"
      } else {
        WeatherCodeMapper.mapToLabel(forecast.currentWeatherCode, forecast.currentIsDay, false)
      }
    val lowC = upcomingDay?.minTempC ?: forecast.currentTempC
    val lowStr = tempUnit.formatShort(lowC, includeUnitLetter = true)
    val summary = "$condRaw. Low $lowStr."

    val upcomingStormLikely =
      isStormingNow ||
        (upcomingDay?.weatherCode in setOf(95, 96, 99)) ||
        timeline.any { it.weatherCode in setOf(95, 96, 99) }
    val upcomingRainLikely =
      isRainingNow ||
        (upcomingDay != null &&
          (upcomingDay.precipitationProbabilityMax >= 35 ||
            WeatherCodeMapper.isRainCode(upcomingDay.weatherCode))) ||
        timeline.any { it.precipitationProbability >= 35 || WeatherCodeMapper.isRainCode(it.weatherCode) }

    val primaryTip =
      when {
        upcomingStormLikely -> BriefTip("Storms Coming", "Storms likely tomorrow")
        upcomingRainLikely -> BriefTip("Rain Coming", "Rain possible tomorrow")
        else -> BriefTip("Tonight's Forecast", "Dry and calm conditions through tomorrow")
      }

    val secondaryTip = buildTomorrowsOutlookTip(upcomingDay, forecast, tempUnit)

    return ComposedBrief(
      period = BriefTimePeriod.NIGHT,
      specialMode = SpecialBriefMode.WEEKEND_NIGHTCAP,
      isRaining = isRainingNow,
      isStorming = isStormingNow,
      greeting = "Weekend nightcap",
      subtitle = "Make the most of this weekend evening.",
      summary = summary,
      timelineHours = timeline,
      primaryTip = primaryTip,
      secondaryTip = secondaryTip,
      localTimeFormatted =
        formatHourWithMinutes(
          forecast.currentLocalHour,
          forecast.currentLocalMinute,
          clockFormat,
          false,
        ),
    )
  }

  private fun composeEndOfDay(
    forecast: WeatherForecast,
    tempUnit: TemperatureUnit,
    clockFormat: ClockFormat,
    isRainingNow: Boolean,
    isStormingNow: Boolean,
  ): ComposedBrief {
    val today = forecast.daily.firstOrNull()
    val tomorrow =
      if (forecast.currentLocalHour in 0..5) {
        today ?: forecast.daily.getOrNull(1)
      } else {
        forecast.daily.getOrNull(1) ?: today
      }
    val timeline = selectOvernightStrip(forecast, startHour = 22, count = 6)

    val condRaw =
      WeatherCodeMapper.mapToLabel(forecast.currentWeatherCode, forecast.currentIsDay, false)
        .replaceFirstChar { it.uppercaseChar() }
    val lowC =
      timeline.minOfOrNull { it.temperatureC }
        ?: today?.minTempC
        ?: forecast.currentTempC
    val lowStr = tempUnit.formatShort(lowC, includeUnitLetter = true)
    val summary = "$condRaw. Low $lowStr."

    val stormLikely =
      isStormingNow ||
        (tomorrow?.weatherCode in setOf(95, 96, 99)) ||
        timeline.any { it.weatherCode in setOf(95, 96, 99) }
    val rainLikely =
      isRainingNow ||
        (tomorrow != null &&
          (tomorrow.precipitationProbabilityMax >= 35 ||
            WeatherCodeMapper.isRainCode(tomorrow.weatherCode))) ||
        timeline.any { it.precipitationProbability >= 35 || WeatherCodeMapper.isRainCode(it.weatherCode) }

    val primaryTip =
      when {
        stormLikely -> BriefTip("Storms Coming", "Storms likely tomorrow")
        rainLikely -> BriefTip("Rain Coming", "Rain possible tomorrow")
        else -> {
          val todayHigh = today?.maxTempC
          val tomorrowHigh = tomorrow?.maxTempC
          val trendBody =
            if (todayHigh != null && tomorrowHigh != null) {
              when {
                tomorrowHigh - todayHigh >= 2.0 -> "Tomorrow's temperatures will be warmer than today's"
                tomorrowHigh - todayHigh <= -2.0 -> "Tomorrow's temperatures will be lower than today's"
                else -> "Similar temperatures expected tomorrow"
              }
            } else {
              "Calm and comfortable night ahead"
            }
          BriefTip("Tomorrow's Temperature", trendBody)
        }
      }

    val secondaryTip = buildTomorrowsOutlookTip(tomorrow, forecast, tempUnit)

    return ComposedBrief(
      period = BriefTimePeriod.NIGHT,
      specialMode = SpecialBriefMode.END_OF_DAY,
      isRaining = isRainingNow,
      isStorming = isStormingNow,
      greeting = "End of the day",
      subtitle = "Enjoy a peaceful and restful night.",
      summary = summary,
      timelineHours = timeline,
      primaryTip = primaryTip,
      secondaryTip = secondaryTip,
      localTimeFormatted =
        formatHourWithMinutes(
          forecast.currentLocalHour,
          forecast.currentLocalMinute,
          clockFormat,
          false,
        ),
    )
  }

  private fun buildTomorrowsOutlookTip(
    targetDay: com.example.data.model.DailyOutlook?,
    forecast: WeatherForecast,
    tempUnit: TemperatureUnit,
  ): BriefTip {
    val highStr =
      targetDay?.let { tempUnit.formatShort(it.maxTempC, includeUnitLetter = false) }
        ?: tempUnit.formatShort(forecast.currentTempC, includeUnitLetter = false)
    val body =
      when {
        targetDay == null -> "Check back in the morning for tomorrow's outlook. High of $highStr"
        targetDay.weatherCode in setOf(95, 96, 99) ->
          "Scattered storms possible tomorrow. High of $highStr"
        WeatherCodeMapper.isRainCode(targetDay.weatherCode) ||
          targetDay.precipitationProbabilityMax >= 40 ->
          "Scattered showers possible tomorrow. High of $highStr"
        WeatherCodeMapper.isClearCode(targetDay.weatherCode) ->
          "Mostly clear skies expected tomorrow. High of $highStr"
        WeatherCodeMapper.isFogCode(targetDay.weatherCode) ->
          "Patchy mist or fog possible tomorrow. High of $highStr"
        else ->
          "${targetDay.conditionLabel.replaceFirstChar { it.uppercaseChar() }} skies tomorrow. High of $highStr"
      }
    return BriefTip("Tomorrow's Outlook", body)
  }

  private fun selectOvernightStrip(
    forecast: WeatherForecast,
    startHour: Int,
    count: Int,
  ): List<HourlyPoint> {
    if (forecast.hourly.isEmpty()) return emptyList()
    val todayDate = forecast.currentLocalIsoTime.take(10)
    if (forecast.currentLocalHour >= startHour) {
      val idx =
        forecast.hourly.indexOfFirst {
          it.isoTime.take(10) == todayDate && it.hourOfDay == startHour
        }
      if (idx >= 0) return forecast.hourly.drop(idx).take(count)
    }
    // After midnight (12 AM–3 AM), anchor at the current hour or midnight of todayDate
    val midnightIdx =
      forecast.hourly.indexOfFirst {
        it.isoTime.take(10) == todayDate && it.hourOfDay == 0
      }
    if (midnightIdx >= 0) {
      val twoBefore = (midnightIdx - 2).coerceAtLeast(0)
      if (forecast.hourly.getOrNull(twoBefore)?.hourOfDay == startHour) {
        return forecast.hourly.drop(twoBefore).take(count)
      }
      return forecast.hourly.drop(midnightIdx).take(count)
    }
    return selectSixHourTimeline(forecast)
  }

  private fun buildRangeSummary(
    conditionLabel: String,
    highC: Double,
    lowC: Double,
    tempUnit: TemperatureUnit,
    isArabic: Boolean,
    useBandPhrasing: Boolean,
  ): String {
    val highVal = tempUnit.convert(highC).roundToInt()
    val lowVal = tempUnit.convert(lowC).roundToInt()
    val condClean =
      if (isArabic) conditionLabel
      else conditionLabel.replaceFirstChar { it.uppercaseChar() }

    return if (isArabic) {
      val highLow = highVal - 1
      val highTop = highVal + 1
      val lowBot = lowVal - 1
      val lowTop = lowVal + 1
      "$condClean. العظمى بين $highLow و$highTop${tempUnit.symbol} والصغرى بين $lowBot و$lowTop${tempUnit.symbol}."
    } else if (useBandPhrasing && tempUnit == TemperatureUnit.FAHRENHEIT) {
      "$condClean. Highs in the ${describeDecadeBand(highVal)} and lows in the ${describeDecadeBand(lowVal)}."
    } else {
      "$condClean. Highs ${highVal - 1} to ${highVal + 1}${tempUnit.symbol} and lows ${lowVal - 1} to ${lowVal + 1}${tempUnit.symbol}."
    }
  }

  private fun describeDecadeBand(tempValue: Int): String {
    val decade = (tempValue / 10) * 10
    val rem = abs(tempValue % 10)
    val tier =
      when {
        rem <= 3 -> "low"
        rem <= 6 -> "mid"
        else -> "upper"
      }
    return "$tier ${decade}s"
  }

  private fun selectSixHourTimeline(forecast: WeatherForecast): List<HourlyPoint> {
    if (forecast.hourly.isEmpty()) return emptyList()
    val currentKey = forecast.currentLocalIsoTime.take(13) // "YYYY-MM-DDTHH"
    val startIndex =
      forecast.hourly.indexOfFirst { it.isoTime.take(13) >= currentKey }.takeIf { it >= 0 } ?: 0
    return forecast.hourly.drop(startIndex).take(6)
  }

  private fun minutesSinceMidnight(hour: Int, minute: Int): Int = hour * 60 + minute

  private fun parseIsoHourMinute(iso: String): Pair<Int, Int>? {
    val tIdx = iso.indexOf('T')
    if (tIdx < 0 || iso.length < tIdx + 6) return null
    val hour = iso.substring(tIdx + 1, tIdx + 3).toIntOrNull() ?: return null
    val minute = iso.substring(tIdx + 4, tIdx + 6).toIntOrNull() ?: 0
    return hour to minute
  }

  private fun describeWind(windKmh: Double, isArabic: Boolean): String =
    if (isArabic) {
      when {
        windKmh < 6 -> "رياح هادئة"
        windKmh < 16 -> "نسيم خفيف"
        windKmh < 28 -> "هبات هوائية لطيفة"
        windKmh < 42 -> "رياح نشطة"
        else -> "رياح قوية"
      }
    } else {
      when {
        windKmh < 6 -> "calm winds"
        windKmh < 16 -> "light breezes"
        windKmh < 28 -> "gentle gusts"
        windKmh < 42 -> "breezy winds"
        else -> "strong winds"
      }
    }

  private fun buildMorningSummary(
    currentTempC: Double,
    condition: String,
    highStr: String,
    lowStr: String,
    windDesc: String,
    windUnit: WindUnit,
    windKmh: Double,
  ): String {
    val feelWord =
      when {
        currentTempC >= 31 -> "Hot"
        currentTempC >= 20 -> "Warm"
        currentTempC >= 12 -> "Mild"
        currentTempC >= 4 -> "Crisp"
        else -> "Chilly"
      }
    val windNote = if (windKmh >= 22) "${windUnit.format(windKmh)} winds" else windDesc
    return "$feelWord and $condition. Highs reaching $highStr, lows near $lowStr with $windNote."
  }

  private fun buildArabicMorningSummary(
    currentTempC: Double,
    condition: String,
    highStr: String,
    lowStr: String,
    windDesc: String,
    windUnit: WindUnit,
    windKmh: Double,
  ): String {
    val feelWord =
      when {
        currentTempC >= 31 -> "طقس حار"
        currentTempC >= 20 -> "طقس دافئ"
        currentTempC >= 12 -> "طقس معتدل"
        currentTempC >= 4 -> "طقس منعش"
        else -> "طقس بارد"
      }
    val windNote =
      if (windKmh >= 22) "رياح بسرعة ${windUnit.formatLocalized(windKmh, true)}" else windDesc
    return "$feelWord و$condition. العظمى تصل إلى $highStr والصغرى قرابة $lowStr مع $windNote."
  }

  private fun buildAfternoonSummary(
    currentTempC: Double,
    condition: String,
    highStr: String,
    windDesc: String,
    windUnit: WindUnit,
    windKmh: Double,
  ): String {
    val feelWord =
      when {
        currentTempC >= 32 -> "Warm and bright"
        currentTempC >= 22 -> "Sunny and warm"
        currentTempC >= 14 -> "Pleasant"
        else -> "Crisp"
      }
    val windNote = if (windKmh >= 22) "${windUnit.format(windKmh)} winds" else windDesc
    return "$feelWord afternoon with $condition skies. Peak near $highStr and $windNote."
  }

  private fun buildArabicAfternoonSummary(
    currentTempC: Double,
    condition: String,
    highStr: String,
    windDesc: String,
    windUnit: WindUnit,
    windKmh: Double,
  ): String {
    val feelWord =
      when {
        currentTempC >= 32 -> "ظهيرة حارة ومشرقة"
        currentTempC >= 22 -> "ظهيرة دافئة"
        currentTempC >= 14 -> "أجواء لطيفة"
        else -> "أجواء منعشة"
      }
    val windNote =
      if (windKmh >= 22) "رياح بسرعة ${windUnit.formatLocalized(windKmh, true)}" else windDesc
    return "$feelWord وسماء $condition. ذروة الحرارة قرابة $highStr مع $windNote."
  }

  private fun buildEveningSummary(condition: String, lowStr: String, windDesc: String): String {
    val capitalized = condition.replaceFirstChar { it.uppercaseChar() }
    return "$capitalized tonight. Temperatures easing toward $lowStr with $windDesc."
  }

  private fun buildArabicEveningSummary(condition: String, lowStr: String, windDesc: String): String {
    return "أجواء ($condition) هذا المساء. تنخفض الحرارة تدريجيًا نحو $lowStr مع $windDesc."
  }

  private fun buildNightSummary(currentTempC: Double, condition: String, lowStr: String): String {
    val feelWord =
      when {
        currentTempC >= 25 -> "Warm and calm"
        currentTempC >= 15 -> "Mild and quiet"
        currentTempC >= 6 -> "Cool and calm"
        else -> "Chilly and calm"
      }
    return "$feelWord overnight. Lows reaching $lowStr with $condition."
  }

  private fun buildArabicNightSummary(currentTempC: Double, condition: String, lowStr: String): String {
    val feelWord =
      when {
        currentTempC >= 25 -> "ليلة دافئة وهادئة"
        currentTempC >= 15 -> "ليلة معتدلة وهادئة"
        currentTempC >= 6 -> "ليلة لطيفة وهادئة"
        else -> "ليلة باردة وهادئة"
      }
    return "$feelWord. الصغرى تصل إلى $lowStr مع أجواء $condition."
  }

  private fun estimateRainClearing(
    timeline: List<HourlyPoint>,
    forecast: WeatherForecast,
    clockFormat: ClockFormat,
    isArabic: Boolean,
  ): Pair<Int, String?> {
    val currentKey = forecast.currentLocalIsoTime.take(13)
    val startIndex =
      forecast.hourly.indexOfFirst { it.isoTime.take(13) >= currentKey }.takeIf { it >= 0 } ?: 0
    val upcoming = forecast.hourly.drop(startIndex).take(12)
    var rainyHours = 0
    var clearHour: HourlyPoint? = null
    for (pt in upcoming) {
      val wet = WeatherCodeMapper.isRainCode(pt.weatherCode) || pt.precipitationProbability >= 45
      if (wet) {
        rainyHours++
      } else if (rainyHours > 0) {
        clearHour = pt
        break
      }
    }
    if (rainyHours == 0 && timeline.isNotEmpty()) rainyHours = 1
    val clearingLabel = clearHour?.let { formatHourWithMinutes(it.hourOfDay, 0, clockFormat, isArabic) }
    return rainyHours to clearingLabel
  }

  private fun buildPrimaryTip(
    period: BriefTimePeriod,
    isRainingNow: Boolean,
    isStormingNow: Boolean,
    timeline: List<HourlyPoint>,
    forecast: WeatherForecast,
    clockFormat: ClockFormat,
    isArabic: Boolean,
  ): BriefTip {
    if (isRainingNow) {
      val (rainHours, clearingTime) = estimateRainClearing(timeline, forecast, clockFormat, isArabic)
      if (isArabic) {
        return when (period) {
          BriefTimePeriod.MORNING -> {
            val detail =
              if (clearingTime != null) {
                if (isStormingNow) "تستمر العواصف والأمطار حتى قرابة $clearingTime"
                else "تستمر الأجواء الماطرة حتى قرابة $clearingTime"
              } else {
                "يتوقع هطول أمطار متقطعة خلال الساعات القادمة"
              }
            BriefTip("احمل مظلة!", detail)
          }
          BriefTimePeriod.AFTERNOON -> {
            val detail =
              if (clearingTime != null) {
                if (isStormingNow) "تستمر العواصف حتى $clearingTime"
                else "تخف الأمطار قرابة $clearingTime — خطط لأنشطة داخلية"
              } else {
                "تستمر الأمطار خلال الظهيرة — تجنب البلل"
              }
            BriefTip("احمل مظلة!", detail)
          }
          BriefTimePeriod.EVENING -> {
            val durationText =
              when {
                clearingTime != null && rainHours <= 1 -> "زخات خفيفة تتوقف قرابة $clearingTime"
                clearingTime != null -> "أمطار متوقعة لمدة $rainHours ساعات (تنحسر ~$clearingTime)"
                else -> "تستمر الأجواء الماطرة حتى ساعات الليل المتأخرة"
              }
            BriefTip("مدة الهطول", durationText)
          }
          BriefTimePeriod.NIGHT -> {
            val tomorrowMorningWet =
              forecast.hourly.any { pt ->
                val isTomorrow = pt.isoTime.take(10) > forecast.currentLocalIsoTime.take(10)
                isTomorrow && pt.hourOfDay in 5..10 &&
                  (WeatherCodeMapper.isRainCode(pt.weatherCode) || pt.precipitationProbability >= 45)
              }
            val detail =
              if (tomorrowMorningWet) {
                "احتمال ابتلال الطرق صباح الغد — تحقق من طريقك مبكرًا"
              } else if (clearingTime != null) {
                "تتلاشى أمطار الليل قرابة $clearingTime قبل الشروق"
              } else {
                "تستمر الأمطار ليلاً مع أجواء رطبة في الصباح الباكر"
              }
            BriefTip(
              if (isStormingNow) "استمرار العواصف" else "استمرار الأمطار",
              detail,
            )
          }
        }
      }

      return when (period) {
        BriefTimePeriod.MORNING -> {
          val detail =
            if (clearingTime != null) {
              if (isStormingNow) "Storms & rain expected until around $clearingTime"
              else "Wet conditions continuing until around $clearingTime"
            } else {
              "Intermittent rain expected across the next several hours"
            }
          BriefTip("Grab an Umbrella!", detail)
        }
        BriefTimePeriod.AFTERNOON -> {
          val detail =
            if (clearingTime != null) {
              if (isStormingNow) "Storms continuing until $clearingTime"
              else "Showers easing around $clearingTime — plan indoor breaks"
            } else {
              "Rain continuing through the afternoon — stay dry"
            }
          BriefTip("Grab an Umbrella!", detail)
        }
        BriefTimePeriod.EVENING -> {
          val durationText =
            when {
              clearingTime != null && rainHours <= 1 -> "Light showers clearing around $clearingTime"
              clearingTime != null -> "Rain expected for about $rainHours more hours (clearing ~$clearingTime)"
              else -> "Wet conditions lingering into the late evening"
            }
          BriefTip("Rain Duration", durationText)
        }
        BriefTimePeriod.NIGHT -> {
          val tomorrowMorningWet =
            forecast.hourly.any { pt ->
              val isTomorrow = pt.isoTime.take(10) > forecast.currentLocalIsoTime.take(10)
              isTomorrow && pt.hourOfDay in 5..10 &&
                (WeatherCodeMapper.isRainCode(pt.weatherCode) || pt.precipitationProbability >= 45)
            }
          val detail =
            if (tomorrowMorningWet) {
              "Wet roads likely tomorrow morning — check your commute early"
            } else if (clearingTime != null) {
              "Overnight rain easing near $clearingTime before sunrise"
            } else {
              "Rain lingering overnight with damp conditions early tomorrow"
            }
          BriefTip(
            if (isStormingNow) "Storms Continuing" else "Rain Continuing",
            detail,
          )
        }
      }
    }

    val rainHour = timeline.firstOrNull { it.precipitationProbability >= 35 || WeatherCodeMapper.isRainCode(it.weatherCode) }
    if (rainHour != null) {
      val timeStr = formatHourWithMinutes(rainHour.hourOfDay, 0, clockFormat, isArabic)
      val chance = rainHour.precipitationProbability.coerceAtLeast(35)
      return if (isArabic) {
        BriefTip("احمل مظلة!", "احتمال هطول أمطار قرابة $timeStr (بنسبة $chance%)")
      } else {
        BriefTip("Grab an Umbrella!", "Rain possible around $timeStr ($chance% chance)")
      }
    }

    val stormHour = timeline.firstOrNull { it.weatherCode in setOf(95, 96, 99) }
    if (stormHour != null) {
      val timeStr = formatHourWithMinutes(stormHour.hourOfDay, 0, clockFormat, isArabic)
      return if (isArabic) {
        BriefTip("مراقبة العواصف", "احتمال عواصف رعدية قرابة $timeStr — خطط ليومك بحذر")
      } else {
        BriefTip("Storm Watch", "Thunderstorms possible near $timeStr — plan accordingly")
      }
    }

    val fogHour = timeline.firstOrNull { WeatherCodeMapper.isFogCode(it.weatherCode) }
    if (fogHour != null) {
      val timeStr = formatHourWithMinutes(fogHour.hourOfDay, 0, clockFormat, isArabic)
      return if (isArabic) {
        BriefTip("انخفاض مدى الرؤية", "توقع ضباب خفيف أو كثيف قرابة $timeStr")
      } else {
        BriefTip("Low Visibility Ahead", "Misty or foggy conditions expected around $timeStr")
      }
    }

    val breezyHour = timeline.firstOrNull { it.windSpeedKmh >= 32 }
    if (breezyHour != null) {
      val timeStr = formatHourWithMinutes(breezyHour.hourOfDay, 0, clockFormat, isArabic)
      return if (isArabic) {
        BriefTip("نشاط في الرياح", "تشتد الرياح قرابة $timeStr")
      } else {
        BriefTip("Breezy Stretch Ahead", "Stronger winds picking up around $timeStr")
      }
    }

    val sunsetHm = forecast.daily.firstOrNull()?.sunsetIso?.let(::parseIsoHourMinute)
    if (period == BriefTimePeriod.EVENING && sunsetHm != null) {
      val sunsetFormatted = formatHourWithMinutes(sunsetHm.first, sunsetHm.second, clockFormat, isArabic)
      return if (isArabic) {
        BriefTip("لا تفوّت الغروب", "موعد الغروب الساعة $sunsetFormatted")
      } else {
        BriefTip("Don't miss the sunset", "Sunset at $sunsetFormatted")
      }
    }
    if (period != BriefTimePeriod.NIGHT && sunsetHm != null) {
      val hoursAway = sunsetHm.first - forecast.currentLocalHour
      if (hoursAway in 0..3 && period == BriefTimePeriod.AFTERNOON) {
        val sunsetFormatted = formatHourWithMinutes(sunsetHm.first, sunsetHm.second, clockFormat, isArabic)
        return if (isArabic) {
          BriefTip("لا تفوّت الغروب", "موعد الغروب الساعة $sunsetFormatted")
        } else {
          BriefTip("Don't miss the sunset", "Sunset at $sunsetFormatted")
        }
      }
    }

    val uvMax = forecast.daily.firstOrNull()?.uvIndexMax ?: 0.0
    if ((period == BriefTimePeriod.MORNING || period == BriefTimePeriod.AFTERNOON) && uvMax >= 6.0) {
      return if (isArabic) {
        BriefTip("احمِ بشرتك", "أشعة فوق بنفسجية مرتفعة اليوم (الذروة ${AppLocale.formatDecimal1(uvMax)})")
      } else {
        BriefTip(
          "Protect your Skin",
          "High UV today (peak ${String.format(Locale.US, "%.1f", uvMax)})",
        )
      }
    }

    if (isArabic) {
      return when (period) {
        BriefTimePeriod.MORNING -> {
          if (forecast.currentTempC >= 32) {
            BriefTip("حافظ على ترطيبك", "أجواء حارة بالخارج — ارتدِ ملابس خفيفة واشرب الماء")
          } else if (WeatherCodeMapper.isClearCode(forecast.currentWeatherCode)) {
            BriefTip("صباح مشمس ولطيف", "سماء صافية ومناسبة للأنشطة الخارجية")
          } else {
            BriefTip("بداية مريحة", "أجواء هادئة ومستقرة خلال الصباح")
          }
        }
        BriefTimePeriod.AFTERNOON -> {
          if (forecast.currentTempC >= 32) {
            BriefTip("ذروة حرارة الظهيرة", "اشرب الماء بانتظام وتجنب الشمس المباشرة وقت الذروة")
          } else if (WeatherCodeMapper.isClearCode(forecast.currentWeatherCode)) {
            BriefTip("ظهيرة مشمسة", "سماء صافية ورؤية واضحة للخروج")
          } else {
            BriefTip("أجواء مستقرة", "طقس معتدل يستمر حتى وقت الغروب")
          }
        }
        BriefTimePeriod.EVENING -> {
          val sampleHour = timeline.getOrNull(2) ?: timeline.firstOrNull()
          val timeStr =
            sampleHour?.let { formatHourWithMinutes(it.hourOfDay, 0, clockFormat, true) }
              ?: formatHourWithMinutes(20, 0, clockFormat, true)
          if (WeatherCodeMapper.isClearCode(forecast.currentWeatherCode)) {
            BriefTip("ليلة صافية قادمة", "توقع أجواء هادئة ولطيفة قرابة $timeStr")
          } else {
            BriefTip("مساء هادئ", "سحب متفرقة وأجواء مريحة قرابة $timeStr")
          }
        }
        BriefTimePeriod.NIGHT -> {
          if (forecast.currentTempC <= 5.0) {
            BriefTip("ليلة باردة", "ارتدِ ملابس دافئة عند الخروج حتى الشروق")
          } else if (forecast.currentTempC <= 13.0) {
            BriefTip("نسيم ليلي بارد", "يُفضل ارتداء سترة خفيفة في ساعات الليل")
          } else {
            BriefTip("سماء ليلية هادئة", "أجواء مريحة ونسيم لطيف طوال الليل")
          }
        }
      }
    }

    return when (period) {
      BriefTimePeriod.MORNING -> {
        if (forecast.currentTempC >= 32) {
          BriefTip("Stay Hydrated", "Warm sun outside — light layers and water recommended")
        } else if (WeatherCodeMapper.isClearCode(forecast.currentWeatherCode)) {
          BriefTip("Sunny & Pleasant", "Clear outdoor weather across the next few hours")
        } else {
          BriefTip("Comfortable Start", "Calm skies with steady morning conditions")
        }
      }
      BriefTimePeriod.AFTERNOON -> {
        if (forecast.currentTempC >= 32) {
          BriefTip("Peak Afternoon Heat", "Stay hydrated and seek shade during midday hours")
        } else if (WeatherCodeMapper.isClearCode(forecast.currentWeatherCode)) {
          BriefTip("Sunny Afternoon", "Bright, clear skies with comfortable outdoor visibility")
        } else {
          BriefTip("Steady Conditions", "Mild afternoon weather continuing toward sunset")
        }
      }
      BriefTimePeriod.EVENING -> {
        val sampleHour = timeline.getOrNull(2) ?: timeline.firstOrNull()
        val timeStr = sampleHour?.let { formatHourWithMinutes(it.hourOfDay, 0, clockFormat, false) } ?: "8:00 PM"
        if (WeatherCodeMapper.isClearCode(forecast.currentWeatherCode)) {
          BriefTip("Clear Night Ahead", "Expect cool, calm evening conditions around $timeStr")
        } else {
          BriefTip("Quiet Evening", "Partly cloudy skies settling in around $timeStr")
        }
      }
      BriefTimePeriod.NIGHT -> {
        if (forecast.currentTempC <= 5.0) {
          BriefTip("Cold Overnight", "Bundle up if heading out; chilly air through sunrise")
        } else if (forecast.currentTempC <= 13.0) {
          BriefTip("Crisp Overnight Air", "Light jacket advised if stepping out late tonight")
        } else {
          BriefTip("Calm Night Skies", "Comfortable overnight breeze and quiet weather")
        }
      }
    }
  }

  private fun buildSecondaryTip(
    period: BriefTimePeriod,
    isRainingNow: Boolean,
    timeline: List<HourlyPoint>,
    forecast: WeatherForecast,
    tempUnit: TemperatureUnit,
    highStr: String,
    lowStr: String,
    isArabic: Boolean,
  ): BriefTip {
    val feelsStr = tempUnit.formatShort(forecast.currentApparentTempC, includeUnitLetter = true)
    if (isRainingNow) {
      return if (isArabic) {
        BriefTip(
          "درجة الحرارة المحسوسة اليوم",
          "الرطوبة (${forecast.currentHumidityPercent}%) تجعل الإحساس قرابة $feelsStr",
        )
      } else {
        BriefTip(
          "Today's Feels Like Temperature",
          "Humidity (${forecast.currentHumidityPercent}%) makes it feel like $feelsStr",
        )
      }
    }

    val feelsDiff = abs(forecast.currentApparentTempC - forecast.currentTempC)
    if ((period == BriefTimePeriod.MORNING || period == BriefTimePeriod.AFTERNOON) && feelsDiff >= 2.5) {
      return if (isArabic) {
        BriefTip(
          "درجة الحرارة المحسوسة اليوم",
          "الرطوبة والرياح تجعل الحرارة تبدو كـ $feelsStr الآن",
        )
      } else {
        BriefTip(
          "Today's Feels Like Temperature",
          "Humidity & breeze make it feel like $feelsStr right now",
        )
      }
    }

    val sunriseHm = forecast.daily.firstOrNull()?.sunriseIso?.let(::parseIsoHourMinute)
    if (period == BriefTimePeriod.MORNING && sunriseHm != null) {
      val sunriseStr =
        formatHourWithMinutes(sunriseHm.first, sunriseHm.second, ClockFormat.H12, isArabic)
      return if (isArabic) {
        BriefTip("بداية مشرقة", "شروق الشمس الساعة $sunriseStr")
      } else {
        BriefTip("Rise and shine", "Sunrise at ${sunriseStr.lowercase(Locale.US)}")
      }
    }

    val todayHigh = forecast.daily.firstOrNull()?.maxTempC
    val yesterdayHigh = forecast.yesterdayHighC

    if (isArabic) {
      return when (period) {
        BriefTimePeriod.MORNING,
        BriefTimePeriod.AFTERNOON -> {
          val comparison =
            if (todayHigh != null && yesterdayHigh != null) {
              val diff = todayHigh - yesterdayHigh
              when {
                diff <= -2.0 -> "درجات الحرارة اليوم ستكون أقل من الأمس"
                diff >= 2.0 -> "درجات الحرارة اليوم ستكون أدفأ من الأمس"
                else -> "العظمى $highStr، مقاربة لذروة الأمس المريحة"
              }
            } else {
              "العظمى $highStr والصغرى قرابة $lowStr مع ${describeWind(forecast.currentWindSpeedKmh, true)}"
            }
          BriefTip("درجة حرارة اليوم", comparison)
        }
        BriefTimePeriod.EVENING -> {
          val firstTemp = timeline.firstOrNull()?.temperatureC ?: forecast.currentTempC
          val lastTemp = timeline.lastOrNull()?.temperatureC ?: forecast.currentTempC
          val drop = firstTemp - lastTemp
          val text =
            when {
              drop >= 4.0 -> "تنخفض درجات الحرارة تدريجيًا بعد الغروب"
              drop >= 1.5 -> "برودة تدريجية نحو صغرى ليلية تبلغ $lowStr"
              else -> "مساء معتدل يستقر قرابة ${tempUnit.formatShort(lastTemp, includeUnitLetter = true)}"
            }
          BriefTip("درجة حرارة الليلة", text)
        }
        BriefTimePeriod.NIGHT -> {
          val condition =
            if (WeatherCodeMapper.isClearCode(forecast.currentWeatherCode)) {
              "رياح هادئة وسماء صافية حتى شروق الشمس"
            } else {
              "أجواء مستقرة (${WeatherCodeMapper.mapToLabel(forecast.currentWeatherCode, false, true)}) ورياح خفيفة حتى الفجر"
            }
          BriefTip("الأحوال خلال الليل", condition)
        }
      }
    }

    return when (period) {
      BriefTimePeriod.MORNING,
      BriefTimePeriod.AFTERNOON -> {
        val comparison =
          if (todayHigh != null && yesterdayHigh != null) {
            val diff = todayHigh - yesterdayHigh
            when {
              diff <= -2.0 -> "Today's temperatures will be lower than yesterday"
              diff >= 2.0 -> "Today's temperatures will be warmer than yesterday"
              else -> "High of $highStr, close to yesterday's comfortable peak"
            }
          } else {
            "High of $highStr, low near $lowStr with ${describeWind(forecast.currentWindSpeedKmh, false)}"
          }
        BriefTip("Today's Temperature", comparison)
      }
      BriefTimePeriod.EVENING -> {
        val firstTemp = timeline.firstOrNull()?.temperatureC ?: forecast.currentTempC
        val lastTemp = timeline.lastOrNull()?.temperatureC ?: forecast.currentTempC
        val drop = firstTemp - lastTemp
        val text =
          when {
            drop >= 4.0 -> "Temperatures will drop steadily after sunset"
            drop >= 1.5 -> "Gradual cooling toward an overnight low of $lowStr"
            else -> "Mild evening holding near ${tempUnit.formatShort(lastTemp, includeUnitLetter = true)}"
          }
        BriefTip("Tonight's Temperature", text)
      }
      BriefTimePeriod.NIGHT -> {
        val condition =
          if (WeatherCodeMapper.isClearCode(forecast.currentWeatherCode)) {
            "Calm winds and clear skies through sunrise"
          } else {
            "Steady ${WeatherCodeMapper.mapToLabel(forecast.currentWeatherCode, false, false).lowercase(Locale.US)} and light winds through sunrise"
          }
        BriefTip("Overnight Conditions", condition)
      }
    }
  }
}
