package com.example.domain

import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.provider.AlarmClock
import com.example.data.model.ClockFormat
import com.example.data.model.MorningAlarmInfo
import com.example.data.model.UserPreferences
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max

/**
 * Resolves and formats the Morning Clock / wake-up alarm cleanly without mislabeling
 * afternoon/evening alarms or showing stale/expired triggers.
 */
object MorningClockHelper {

  private fun isMorningHour(hour24: Int): Boolean = hour24 in 3..11

  fun computeNextTriggerEpochMs(hour24: Int, minute: Int, nowMs: Long = System.currentTimeMillis()): Long {
    val cal =
      Calendar.getInstance().apply {
        timeInMillis = nowMs
        set(Calendar.HOUR_OF_DAY, hour24.coerceIn(0, 23))
        set(Calendar.MINUTE, minute.coerceIn(0, 59))
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
    if (cal.timeInMillis <= nowMs) {
      cal.add(Calendar.DAY_OF_YEAR, 1)
    }
    return cal.timeInMillis
  }

  fun isSameLocalDay(epochMsA: Long, epochMsB: Long): Boolean {
    val a = Calendar.getInstance().apply { timeInMillis = epochMsA }
    val b = Calendar.getInstance().apply { timeInMillis = epochMsB }
    return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
      a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
  }

  fun resolveMorningAlarm(
    context: Context,
    preferences: UserPreferences,
    nowMs: Long = System.currentTimeMillis(),
  ): MorningAlarmInfo {
    val nextSystem =
      runCatching { context.getSystemService(AlarmManager::class.java)?.nextAlarmClock }.getOrNull()
    val validSystemTrigger = nextSystem?.triggerTime?.takeIf { it > nowMs }

    val systemCal =
      validSystemTrigger?.let { Calendar.getInstance().apply { timeInMillis = it } }
    val systemHour = systemCal?.get(Calendar.HOUR_OF_DAY)
    val systemMinute = systemCal?.get(Calendar.MINUTE)

    if (
      validSystemTrigger != null &&
        systemHour != null &&
        systemMinute != null &&
        isMorningHour(systemHour)
    ) {
      return MorningAlarmInfo(
        enabled = true,
        hour = systemHour,
        minute = systemMinute,
        triggerEpochMs = validSystemTrigger,
        isToday = isSameLocalDay(validSystemTrigger, nowMs),
        fromSystemClock = true,
        nonMorningSystemAlarmLabel = null,
      )
    }

    return MorningAlarmInfo(
      enabled = false,
      hour = 0,
      minute = 0,
      triggerEpochMs = 0L,
      isToday = false,
      fromSystemClock = false,
      nonMorningSystemAlarmLabel = null,
    )
  }

  fun formatAlarmTime(
    hour24: Int,
    minute: Int,
    clockFormat: ClockFormat,
    isArabic: Boolean = AppLocale.isArabic(),
  ): String = BriefingGenerator.formatHourWithMinutes(hour24, minute, clockFormat, isArabic)

  fun formatDayBadge(
    triggerEpochMs: Long,
    nowMs: Long = System.currentTimeMillis(),
    isArabic: Boolean = AppLocale.isArabic(),
  ): String {
    if (isArabic) {
      if (triggerEpochMs <= 0L) return "الصباح · المنبه"
      if (isSameLocalDay(triggerEpochMs, nowMs)) return "اليوم · المنبه"
      val tomorrowCal =
        Calendar.getInstance().apply {
          timeInMillis = nowMs
          add(Calendar.DAY_OF_YEAR, 1)
        }
      if (isSameLocalDay(triggerEpochMs, tomorrowCal.timeInMillis)) return "غدًا · المنبه"
      val dayStr = SimpleDateFormat("EEE · d MMM", Locale("ar")).format(Date(triggerEpochMs))
      return "$dayStr · المنبه"
    }

    if (triggerEpochMs <= 0L) return "MORNING · ALARM"
    if (isSameLocalDay(triggerEpochMs, nowMs)) return "TODAY · ALARM"
    val tomorrowCal =
      Calendar.getInstance().apply {
        timeInMillis = nowMs
        add(Calendar.DAY_OF_YEAR, 1)
      }
    if (isSameLocalDay(triggerEpochMs, tomorrowCal.timeInMillis)) return "TOMORROW · ALARM"
    val dayStr = SimpleDateFormat("EEE · MMM d", Locale.US).format(Date(triggerEpochMs))
    return "${dayStr.uppercase(Locale.US)} · ALARM"
  }

  fun formatCountdown(
    triggerEpochMs: Long,
    nowMs: Long = System.currentTimeMillis(),
    isArabic: Boolean = AppLocale.isArabic(),
  ): String {
    val diffMinutes = max(0L, (triggerEpochMs - nowMs + 59_999L) / 60_000L)
    if (diffMinutes < 1L) return if (isArabic) "يرن قريبًا" else "Ringing soon"
    val hours = diffMinutes / 60L
    val mins = diffMinutes % 60L
    return if (isArabic) {
      when {
        hours == 0L -> "بعد $mins د"
        mins == 0L -> "بعد $hours س"
        else -> "بعد $hours س و$mins د"
      }
    } else {
      when {
        hours == 0L -> "In $mins min"
        mins == 0L -> "In $hours hr"
        else -> "In $hours hr $mins min"
      }
    }
  }

  fun syncToSystemClockApp(context: Context, hour24: Int, minute: Int): Boolean {
    val isArabic = AppLocale.isArabic(context)
    val silentIntent =
      Intent(AlarmClock.ACTION_SET_ALARM).apply {
        putExtra(AlarmClock.EXTRA_HOUR, hour24.coerceIn(0, 23))
        putExtra(AlarmClock.EXTRA_MINUTES, minute.coerceIn(0, 59))
        putExtra(AlarmClock.EXTRA_MESSAGE, if (isArabic) "منبه الصباح" else "Morning alarm")
        putExtra(AlarmClock.EXTRA_SKIP_UI, true)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    val pm = context.packageManager
    if (silentIntent.resolveActivity(pm) != null) {
      return runCatching {
        context.startActivity(silentIntent)
        true
      }.getOrDefault(false)
    }
    return false
  }

  fun openSystemClockApp(context: Context): Boolean {
    val showIntent =
      Intent(AlarmClock.ACTION_SHOW_ALARMS).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
    val pm = context.packageManager
    if (showIntent.resolveActivity(pm) != null) {
      return runCatching {
        context.startActivity(showIntent)
        true
      }.getOrDefault(false)
    }
    return false
  }
}
