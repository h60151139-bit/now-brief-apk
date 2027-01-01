package com.example.domain

import com.example.data.model.WeatherGlyph

object WeatherCodeMapper {

  fun mapToGlyph(code: Int, isDay: Boolean, hourOfDay: Int = 12): WeatherGlyph {
    val deepNight = !isDay && (hourOfDay >= 23 || hourOfDay < 5)
    return when (code) {
      0 ->
        when {
          isDay -> WeatherGlyph.SUNNY
          deepNight -> WeatherGlyph.CLEAR_NIGHT_STARS
          else -> WeatherGlyph.CLEAR_NIGHT
        }
      1, 2 -> if (isDay) WeatherGlyph.PARTLY_CLOUDY_DAY else WeatherGlyph.PARTLY_CLOUDY_NIGHT
      3 -> WeatherGlyph.CLOUDY
      45, 48 -> if (isDay) WeatherGlyph.FOG_DAY else WeatherGlyph.FOG_NIGHT
      51, 53, 55, 56, 57, 61, 63, 80, 81 ->
        if (isDay) WeatherGlyph.RAIN_DAY else WeatherGlyph.RAIN_NIGHT
      65, 66, 67, 82 -> WeatherGlyph.HEAVY_RAIN
      71, 73, 75, 77, 85, 86 -> WeatherGlyph.SNOW
      95, 96, 99 -> WeatherGlyph.STORM
      else -> if (isDay) WeatherGlyph.PARTLY_CLOUDY_DAY else WeatherGlyph.CLEAR_NIGHT
    }
  }

  fun mapToLabel(
    code: Int,
    isDay: Boolean = true,
    isArabic: Boolean = AppLocale.isArabic(),
  ): String =
    if (isArabic) {
      when (code) {
        0 -> if (isDay) "صافٍ ومشمس" else "سماء صافية"
        1 -> if (isDay) "مشمس غالبًا" else "صافٍ غالبًا"
        2 -> "غائم جزئيًا"
        3 -> "غائم كليًا"
        45, 48 -> "ضبابي"
        51, 53, 55 -> "رذاذ خفيف"
        56, 57 -> "رذاذ متجمد"
        61 -> "أمطار خفيفة"
        63 -> "أمطار متوسطة"
        65 -> "أمطار غزيرة"
        66, 67 -> "أمطار متجمدة"
        71, 73, 75, 77 -> "تساقط ثلوج"
        80, 81 -> "زخات مطر متفرقة"
        82 -> "زخات مطر غزيرة"
        85, 86 -> "زخات ثلجية"
        95, 96, 99 -> "عاصفة رعدية"
        else -> if (isDay) "معتدل" else "ليلة صافية"
      }
    } else {
      when (code) {
        0 -> if (isDay) "Clear & sunny" else "Clear skies"
        1 -> if (isDay) "Mainly sunny" else "Mostly clear"
        2 -> "Partly cloudy"
        3 -> "Overcast"
        45, 48 -> "Misty & foggy"
        51, 53, 55 -> "Light drizzle"
        56, 57 -> "Freezing drizzle"
        61 -> "Light rain"
        63 -> "Moderate rain"
        65 -> "Heavy rain"
        66, 67 -> "Freezing rain"
        71, 73, 75, 77 -> "Snowfall"
        80, 81 -> "Passing showers"
        82 -> "Heavy showers"
        85, 86 -> "Snow showers"
        95, 96, 99 -> "Thunderstorm"
        else -> if (isDay) "Fair" else "Clear night"
      }
    }

  fun isRainCode(code: Int): Boolean =
    code in setOf(51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82, 95, 96, 99)

  fun isClearCode(code: Int): Boolean = code in setOf(0, 1)

  fun isCloudyCode(code: Int): Boolean = code in setOf(2, 3)

  fun isFogCode(code: Int): Boolean = code in setOf(45, 48)
}
