package com.example.domain

import com.example.R
import com.example.data.model.BriefTimeBlock
import com.example.data.model.ThemeOverride
import java.util.Calendar
import java.util.TimeZone

/**
 * Single source of truth for the Now brief time-block schedule and exact boundary triggers,
 * evaluated in `activeTimezone`:
 *
 * - Time to shine:      03:00 – 04:59  (Warm gold → coral-rose gradient)
 * - Morning brief:      05:00 – 11:29  (Sky-blue → mint-aqua gradient)
 * - Midday brief:       11:30 – 12:59  (Aqua-blue → golden-amber gradient)
 * - Good Afternoon:     13:00 – 14:59  (Golden-amber → sage-teal gradient)
 * - Afternoon energy:   15:00 – 17:59  (Deep orange → soft peach-amber gradient)
 * - Evening brief:      18:00 – 20:59  (Periwinkle-lavender → soft rose-pink gradient)
 * - Late night recap:   21:00 – 02:59  (Royal indigo → violet gradient)
 */
object BriefSchedule {

  /** Minutes since midnight for every block boundary in chronological order. */
  val BOUNDARY_MINUTES: List<Int> = listOf(
    3 * 60,       // 03:00 (180)  -> Time to shine
    5 * 60,       // 05:00 (300)  -> Morning brief
    11 * 60 + 30, // 11:30 (690)  -> Midday brief
    13 * 60,      // 13:00 (780)  -> Good Afternoon
    15 * 60,      // 15:00 (900)  -> Afternoon energy
    18 * 60,      // 18:00 (1080) -> Evening brief
    21 * 60,      // 21:00 (1260) -> Late night recap
  )

  fun resolveTimeZone(activeTimezoneId: String?): TimeZone {
    if (activeTimezoneId.isNullOrBlank()) return TimeZone.getDefault()
    val tz = TimeZone.getTimeZone(activeTimezoneId)
    return if (tz.id == "GMT" && !activeTimezoneId.equals("GMT", ignoreCase = true) &&
      !activeTimezoneId.equals("UTC", ignoreCase = true)
    ) {
      TimeZone.getDefault()
    } else {
      tz
    }
  }

  fun calendarForTimezone(
    activeTimezoneId: String?,
    nowEpochMs: Long = System.currentTimeMillis(),
  ): Calendar {
    return Calendar.getInstance(resolveTimeZone(activeTimezoneId)).apply {
      timeInMillis = nowEpochMs
    }
  }

  fun currentHourMinute(
    activeTimezoneId: String?,
    nowEpochMs: Long = System.currentTimeMillis(),
  ): Pair<Int, Int> {
    val cal = calendarForTimezone(activeTimezoneId, nowEpochMs)
    return cal.get(Calendar.HOUR_OF_DAY) to cal.get(Calendar.MINUTE)
  }

  fun resolveBlock(
    localHour: Int,
    localMinute: Int = 0,
    override: ThemeOverride = ThemeOverride.AUTO,
  ): BriefTimeBlock {
    return when (override) {
      ThemeOverride.MORNING -> BriefTimeBlock.MORNING_BRIEF
      ThemeOverride.AFTERNOON -> BriefTimeBlock.GOOD_AFTERNOON
      ThemeOverride.EVENING -> BriefTimeBlock.EVENING_BRIEF
      ThemeOverride.NIGHT -> BriefTimeBlock.LATE_NIGHT_RECAP
      ThemeOverride.AUTO -> {
        val h = ((localHour % 24) + 24) % 24
        val m = localMinute.coerceIn(0, 59)
        val totalMinutes = h * 60 + m
        when (totalMinutes) {
          in 180..299 -> BriefTimeBlock.TIME_TO_SHINE      // 03:00 – 04:59
          in 300..689 -> BriefTimeBlock.MORNING_BRIEF      // 05:00 – 11:29
          in 690..779 -> BriefTimeBlock.MIDDAY_BRIEF       // 11:30 – 12:59
          in 780..899 -> BriefTimeBlock.GOOD_AFTERNOON     // 13:00 – 14:59
          in 900..1079 -> BriefTimeBlock.AFTERNOON_ENERGY  // 15:00 – 17:59
          in 1080..1259 -> BriefTimeBlock.EVENING_BRIEF    // 18:00 – 20:59
          else -> BriefTimeBlock.LATE_NIGHT_RECAP          // 21:00 – 02:59
        }
      }
    }
  }

  fun resolveBlockForTimezone(
    activeTimezoneId: String?,
    override: ThemeOverride = ThemeOverride.AUTO,
    nowEpochMs: Long = System.currentTimeMillis(),
  ): BriefTimeBlock {
    val (hour, minute) = currentHourMinute(activeTimezoneId, nowEpochMs)
    return resolveBlock(hour, minute, override)
  }

  /**
   * Computes the exact epoch millisecond of the next block boundary in `activeTimezone`:
   * 03:00, 05:00, 11:30, 13:00, 15:00, 18:00, or 21:00.
   */
  fun nextBoundaryTimeMillis(
    activeTimezoneId: String?,
    nowEpochMs: Long = System.currentTimeMillis(),
  ): Long {
    val tz = resolveTimeZone(activeTimezoneId)
    val now = Calendar.getInstance(tz).apply { timeInMillis = nowEpochMs }
    val currentMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
    val nextMinuteOfDay = BOUNDARY_MINUTES.firstOrNull { it > currentMinutes }

    val target = Calendar.getInstance(tz).apply {
      timeInMillis = nowEpochMs
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
      if (nextMinuteOfDay != null) {
        set(Calendar.HOUR_OF_DAY, nextMinuteOfDay / 60)
        set(Calendar.MINUTE, nextMinuteOfDay % 60)
      } else {
        add(Calendar.DAY_OF_YEAR, 1)
        val first = BOUNDARY_MINUTES.first()
        set(Calendar.HOUR_OF_DAY, first / 60)
        set(Calendar.MINUTE, first % 60)
      }
    }
    // Guard against landing in the past or at exact current second
    if (target.timeInMillis <= nowEpochMs) {
      target.add(Calendar.DAY_OF_YEAR, 1)
    }
    return target.timeInMillis
  }

  fun widgetBackgroundRes(block: BriefTimeBlock): Int =
    when (block) {
      BriefTimeBlock.TIME_TO_SHINE -> R.drawable.widget_pill_time_to_shine
      BriefTimeBlock.MORNING_BRIEF -> R.drawable.widget_pill_morning_brief
      BriefTimeBlock.MIDDAY_BRIEF -> R.drawable.widget_pill_midday_brief
      BriefTimeBlock.GOOD_AFTERNOON -> R.drawable.widget_pill_good_afternoon
      BriefTimeBlock.AFTERNOON_ENERGY -> R.drawable.widget_pill_afternoon_energy
      BriefTimeBlock.EVENING_BRIEF -> R.drawable.widget_pill_evening_brief
      BriefTimeBlock.LATE_NIGHT_RECAP -> R.drawable.widget_pill_late_night_recap
    }

  fun subtitleForBlock(block: BriefTimeBlock): String =
    when (block) {
      BriefTimeBlock.TIME_TO_SHINE -> "Get ready for a bright day ahead."
      BriefTimeBlock.MORNING_BRIEF -> "Start your day with this briefing."
      BriefTimeBlock.MIDDAY_BRIEF -> "Here's your midday snapshot."
      BriefTimeBlock.GOOD_AFTERNOON -> "Enjoy the rest of your day."
      BriefTimeBlock.AFTERNOON_ENERGY -> "Keep your momentum going."
      BriefTimeBlock.EVENING_BRIEF -> "Here's what happened today."
      BriefTimeBlock.LATE_NIGHT_RECAP -> "Wind down and prepare for tomorrow."
    }
}
