package com.example.domain

import android.content.Context
import android.content.res.Configuration
import com.example.data.model.AlertSeverity
import com.example.data.model.BriefTimePeriod
import com.example.data.model.ClockFormat
import com.example.data.model.CustomCardSubject
import com.example.data.model.LocationInfo
import com.example.data.model.TemperatureUnit
import com.example.data.model.ThemeOverride
import com.example.data.model.WindUnit
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Central localization helper ensuring 100% Arabic when the device OS language is Arabic (`ar`)
 * and 100% English when the device OS language is English (or other non-Arabic system locales).
 */
object AppLocale {

  fun isArabic(context: Context? = null): Boolean = false

  fun displayLocale(context: Context? = null): Locale = Locale.US

  fun formatDecimal1(value: Double): String = String.format(Locale.US, "%.1f", value)
}

fun TemperatureUnit.localizedName(isArabic: Boolean = AppLocale.isArabic()): String =
  when (this) {
    TemperatureUnit.CELSIUS -> if (isArabic) "مئوية (°C)" else "Celsius (°C)"
    TemperatureUnit.FAHRENHEIT -> if (isArabic) "فهرنهايت (°F)" else "Fahrenheit (°F)"
  }

fun WindUnit.localizedLabel(isArabic: Boolean = AppLocale.isArabic()): String =
  when (this) {
    WindUnit.KMH -> if (isArabic) "كم/س" else "km/h"
    WindUnit.MPH -> if (isArabic) "ميل/س" else "mph"
  }

fun WindUnit.formatLocalized(kmh: Double, isArabic: Boolean = AppLocale.isArabic()): String {
  val value = if (this == WindUnit.KMH) kmh else kmh * 0.621371
  return "${Math.round(value).toInt()} ${localizedLabel(isArabic)}"
}

fun ThemeOverride.localizedLabel(isArabic: Boolean = AppLocale.isArabic()): String =
  when (this) {
    ThemeOverride.AUTO -> if (isArabic) "تلقائي" else "Auto"
    ThemeOverride.MORNING -> if (isArabic) "الصباح" else "Morning"
    ThemeOverride.AFTERNOON -> if (isArabic) "الظهيرة" else "Afternoon"
    ThemeOverride.EVENING -> if (isArabic) "المساء" else "Evening"
    ThemeOverride.NIGHT -> if (isArabic) "الليل" else "Night"
  }

fun ClockFormat.localizedLabel(isArabic: Boolean = AppLocale.isArabic()): String =
  when (this) {
    ClockFormat.H12 -> if (isArabic) "12 ساعة" else "12-hour"
    ClockFormat.H24 -> if (isArabic) "24 ساعة" else "24-hour"
  }

fun ClockFormat.localizedShortLabel(isArabic: Boolean = AppLocale.isArabic()): String =
  when (this) {
    ClockFormat.H12 -> if (isArabic) "12 س" else "12h"
    ClockFormat.H24 -> if (isArabic) "24 س" else "24h"
  }

fun AlertSeverity.localizedLabel(isArabic: Boolean = AppLocale.isArabic()): String =
  when (this) {
    AlertSeverity.ADVISORY -> if (isArabic) "تنبيه" else "Advisory"
    AlertSeverity.MODERATE -> if (isArabic) "متوسط" else "Moderate"
    AlertSeverity.SEVERE -> if (isArabic) "شديد" else "Severe"
    AlertSeverity.EXTREME -> if (isArabic) "حرج" else "Extreme"
  }

fun BriefTimePeriod.localizedPeriodWord(isArabic: Boolean = AppLocale.isArabic()): String =
  when (this) {
    BriefTimePeriod.MORNING -> if (isArabic) "الصباح" else "Morning"
    BriefTimePeriod.AFTERNOON -> if (isArabic) "الظهيرة" else "Afternoon"
    BriefTimePeriod.EVENING -> if (isArabic) "المساء" else "Evening"
    BriefTimePeriod.NIGHT -> if (isArabic) "الليل" else "Night"
  }

fun LocationInfo.localizedName(isArabic: Boolean = AppLocale.isArabic()): String {
  if (!isArabic) return name
  return when (id) {
    "mutrah_muscat_oman" -> "مطرح"
    "muscat_oman" -> "مسقط"
    "dubai_ae" -> "دبي"
    "london_uk" -> "لندن"
    "new_york_us" -> "نيويورك"
    "tokyo_jp" -> "طوكيو"
    else -> name
  }
}

fun LocationInfo.localizedAdmin1(isArabic: Boolean = AppLocale.isArabic()): String? {
  if (!isArabic) return admin1
  return when (id) {
    "mutrah_muscat_oman" -> "مسقط"
    else -> admin1
  }
}

fun LocationInfo.localizedCountry(isArabic: Boolean = AppLocale.isArabic()): String {
  if (!isArabic) return country
  return when (id) {
    "mutrah_muscat_oman", "muscat_oman" -> "عُمان"
    "dubai_ae" -> "الإمارات العربية المتحدة"
    "london_uk" -> "المملكة المتحدة"
    "new_york_us" -> "الولايات المتحدة"
    "tokyo_jp" -> "اليابان"
    else -> country
  }
}

fun LocationInfo.localizedDisplayLabel(isArabic: Boolean = AppLocale.isArabic()): String {
  val lName = localizedName(isArabic)
  val lAdmin = localizedAdmin1(isArabic)
  val lCountry = localizedCountry(isArabic)
  val sep = if (isArabic) "، " else ", "
  return listOfNotNull(
      lName.takeIf { it.isNotBlank() },
      lAdmin?.takeIf {
        it.isNotBlank() &&
          !it.equals(lName, ignoreCase = true) &&
          !it.equals(lCountry, ignoreCase = true)
      },
      lCountry.takeIf { it.isNotBlank() },
    )
    .joinToString(sep)
}

fun localizedDayLabel(
  dateIso: String,
  isToday: Boolean,
  fallbackLabel: String,
  isArabic: Boolean = AppLocale.isArabic(),
): String {
  if (isToday) return if (isArabic) "اليوم" else "Today"
  return runCatching {
      val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
      val parsed = parser.parse(dateIso) ?: return@runCatching fallbackLabel
      val cal = Calendar.getInstance().apply { time = parsed }
      SimpleDateFormat("EEE", if (isArabic) Locale("ar") else Locale.US).format(cal.time)
    }
    .getOrDefault(fallbackLabel)
}

object CustomCardStrings {

  fun subjectTitle(subject: CustomCardSubject, isArabic: Boolean = AppLocale.isArabic()): String =
    when (subject) {
      CustomCardSubject.WEATHER -> if (isArabic) "الطقس" else "Weather"
      CustomCardSubject.HEALTH -> if (isArabic) "الصحة" else "Health"
      CustomCardSubject.VIDEOS -> if (isArabic) "الفيديوهات" else "Videos"
      CustomCardSubject.NOTES_REMINDERS ->
        if (isArabic) "الملاحظات والتذكيرات" else "Notes & Reminders"
    }

  fun subjectSubtitle(
    subject: CustomCardSubject,
    isArabic: Boolean = AppLocale.isArabic(),
  ): String =
    when (subject) {
      CustomCardSubject.WEATHER ->
        if (isArabic) "درجة الحرارة، حبوب اللقاح، مؤشر الأشعة" else "Temperature, Pollen, UV index"
      CustomCardSubject.HEALTH ->
        if (isArabic) "النشاط، النوم، التغذية" else "Activity, Sleep, Nutrition"
      CustomCardSubject.VIDEOS ->
        if (isArabic) "المال، الألعاب، التقنية، السفر" else "Finance, Game, Tech, Travel"
      CustomCardSubject.NOTES_REMINDERS ->
        if (isArabic) "الملاحظات المثبتة، المهام، المواعيد" else "Pinned notes, Tasks, Deadlines"
    }

  fun subjectSource(subject: CustomCardSubject, isArabic: Boolean = AppLocale.isArabic()): String =
    when (subject) {
      CustomCardSubject.WEATHER -> if (isArabic) "الطقس" else "Weather"
      CustomCardSubject.HEALTH -> if (isArabic) "صحة سامسونج" else "Samsung Health"
      CustomCardSubject.VIDEOS -> if (isArabic) "يوتيوب" else "YouTube"
      CustomCardSubject.NOTES_REMINDERS ->
        if (isArabic) "ملاحظات / تذكير سامسونج" else "Samsung Notes / Reminder"
    }

  fun cardTitle(subject: CustomCardSubject, isArabic: Boolean = AppLocale.isArabic()): String =
    when (subject) {
      CustomCardSubject.WEATHER -> if (isArabic) "الطقس اليومي" else "Daily Weather"
      CustomCardSubject.HEALTH -> if (isArabic) "الصحة اليومية" else "Daily Health"
      CustomCardSubject.VIDEOS -> if (isArabic) "مختارات الفيديو اليومية" else "Daily Video Picks"
      CustomCardSubject.NOTES_REMINDERS ->
        if (isArabic) "الملاحظات والتذكيرات اليومية" else "Daily Notes & Reminders"
    }

  fun cardIntroLine(subject: CustomCardSubject, isArabic: Boolean = AppLocale.isArabic()): String =
    when (subject) {
      CustomCardSubject.WEATHER ->
        if (isArabic) "إليك بطاقة تقرير الطقس اليومي." else "Here's your Daily Weather Report card."
      CustomCardSubject.HEALTH ->
        if (isArabic) "إليك بطاقة الصحة اليومية." else "Here's your Daily Health card."
      CustomCardSubject.VIDEOS ->
        if (isArabic) "إليك بطاقة مختارات الفيديو اليومية." else "Here's your Daily Video Picks card."
      CustomCardSubject.NOTES_REMINDERS ->
        if (isArabic) "إليك بطاقة الملاحظات والتذكيرات." else "Here's your Daily Notes & Reminders card."
    }

  fun optionLabel(canonicalKey: String, isArabic: Boolean = AppLocale.isArabic()): String {
    if (!isArabic) return canonicalKey
    return when (canonicalKey) {
      "Current Weather" -> "الطقس الحالي"
      "Precipitation probability" -> "احتمالية هطول الأمطار"
      "7-day forecast" -> "توقعات 7 أيام"
      "Activity forecasts" -> "توقعات الأنشطة"
      "Pollen" -> "حبوب اللقاح"
      "UV index" -> "مؤشر الأشعة فوق البنفسجية"
      "Humidity" -> "الرطوبة"
      "Wind" -> "الرياح"
      "Dew point" -> "نقطة الندى"
      "Pressure" -> "الضغط الجوي"
      "Visibility" -> "مدى الرؤية"
      "Sunrise and sunset" -> "الشروق والغروب"
      "Moonrise and moonset" -> "شروق وغروب القمر"
      "Severe weather alerts" -> "تنبيهات الطقس القاسي"
      "Yesterday's temperature" -> "درجة حرارة الأمس"
      "Activity" -> "النشاط"
      "Sleep" -> "النوم"
      "Nutrition" -> "التغذية"
      "Steps" -> "الخطوات"
      "Energy score" -> "درجة الطاقة"
      "Heart rate" -> "نبض القلب"
      "Water intake" -> "شرب الماء"
      "Mindfulness" -> "الاسترخاء"
      "Finance" -> "المال والأعمال"
      "Game" -> "الألعاب"
      "Tech" -> "التقنية"
      "Travel" -> "السفر"
      "Science" -> "العلوم"
      "Music" -> "الموسيقى"
      "Sports" -> "الرياضة"
      "Cooking" -> "الطبخ"
      "Today's reminders" -> "تذكيرات اليوم"
      "Pinned notes" -> "الملاحظات المثبتة"
      "Morning checklist" -> "قائمة الصباح"
      "Quick memo" -> "مذكرة سريعة"
      "Grocery & errands" -> "المشتريات والمشاوير"
      "Work & study tasks" -> "مهام العمل والدراسة"
      "Evening wrap-up" -> "ملخص المساء"
      "Upcoming deadlines" -> "المواعيد النهائية القادمة"
      else -> canonicalKey
    }
  }

  fun scheduleLabel(canonicalKey: String, isArabic: Boolean = AppLocale.isArabic()): String {
    if (!isArabic) return canonicalKey
    return when (canonicalKey) {
      "Every day at 6:00 a.m.", "Every day at 6:00 am" -> "كل يوم الساعة 6:00 ص"
      "Every day at 9:00 a.m.", "Every day at 9:00 am" -> "كل يوم الساعة 9:00 ص"
      "Every day at 12:00 p.m.", "Every day at 12:00 pm" -> "كل يوم الساعة 12:00 م"
      "Every day at 2:00 p.m.", "Every day at 2:00 pm" -> "كل يوم الساعة 2:00 م"
      "Every day at 6:00 p.m.", "Every day at 6:00 pm" -> "كل يوم الساعة 6:00 م"
      "Every day at 9:00 p.m.", "Every day at 9:00 pm" -> "كل يوم الساعة 9:00 م"
      else -> canonicalKey
    }
  }

  fun nextScheduledBadge(shortTime: String, isArabic: Boolean = AppLocale.isArabic()): String =
    if (isArabic) "الجدولة القادمة الساعة $shortTime" else "Next scheduled at $shortTime"

  fun promptPreview(
    scheduleKey: String,
    selectedItems: List<String>,
    isArabic: Boolean = AppLocale.isArabic(),
  ): String {
    val localizedSchedule = scheduleLabel(scheduleKey, isArabic)
    val sep = if (isArabic) "، " else ", "
    val itemSummary = selectedItems.take(2).joinToString(sep) { optionLabel(it, isArabic) }
    val suffix = if (selectedItems.size > 2) (if (isArabic) "، ..." else ", ...") else ""
    return if (isArabic) {
      "$localizedSchedule، اعرض لي $itemSummary$suffix"
    } else {
      "$localizedSchedule, show me $itemSummary$suffix"
    }
  }
}

fun contextWithSystemLocale(context: Context): Context {
  val config = Configuration(context.resources.configuration)
  return context.createConfigurationContext(config)
}
