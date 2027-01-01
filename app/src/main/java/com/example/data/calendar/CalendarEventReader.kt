package com.example.data.calendar

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import com.example.data.model.BriefEvent
import com.example.data.model.ClockFormat
import com.example.domain.AppLocale
import com.example.domain.BriefingGenerator
import java.util.Calendar
import java.util.TimeZone

/**
 * Reads real upcoming calendar events (today & tomorrow) from Android's CalendarProvider.
 */
object CalendarEventReader {

  fun hasCalendarPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) ==
      PackageManager.PERMISSION_GRANTED

  fun loadUpcomingEvents(
    context: Context,
    clockFormat: ClockFormat,
    maxCount: Int = 8,
  ): List<BriefEvent> {
    if (!hasCalendarPermission(context)) return emptyList()
    val isArabic = AppLocale.isArabic(context)

    val nowCal = Calendar.getInstance()
    val nowMs = nowCal.timeInMillis

    val todayStartCal =
      (nowCal.clone() as Calendar).apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
    val todayStartMs = todayStartCal.timeInMillis
    val tomorrowStartMs =
      (todayStartCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }.timeInMillis
    val tomorrowEndMs =
      (todayStartCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 2) }.timeInMillis

    val uriBuilder = CalendarContract.Instances.CONTENT_URI.buildUpon()
    ContentUris.appendId(uriBuilder, todayStartMs)
    ContentUris.appendId(uriBuilder, tomorrowEndMs)

    val projection =
      arrayOf(
        CalendarContract.Instances.EVENT_ID,
        CalendarContract.Instances.TITLE,
        CalendarContract.Instances.BEGIN,
        CalendarContract.Instances.END,
        CalendarContract.Instances.ALL_DAY,
        CalendarContract.Instances.EVENT_LOCATION,
        CalendarContract.Instances.CALENDAR_DISPLAY_NAME,
        CalendarContract.Instances.DISPLAY_COLOR,
        CalendarContract.Instances.STATUS,
        CalendarContract.Instances.SELF_ATTENDEE_STATUS,
        CalendarContract.Instances.VISIBLE,
      )

    val selection = "${CalendarContract.Instances.VISIBLE} = 1"
    val sortOrder = "${CalendarContract.Instances.BEGIN} ASC"

    val results = mutableListOf<BriefEvent>()
    val seenKeys = mutableSetOf<String>()

    runCatching {
      context.contentResolver
        .query(uriBuilder.build(), projection, selection, null, sortOrder)
        ?.use { cursor ->
          val idIdx = cursor.getColumnIndex(CalendarContract.Instances.EVENT_ID)
          val titleIdx = cursor.getColumnIndex(CalendarContract.Instances.TITLE)
          val beginIdx = cursor.getColumnIndex(CalendarContract.Instances.BEGIN)
          val endIdx = cursor.getColumnIndex(CalendarContract.Instances.END)
          val allDayIdx = cursor.getColumnIndex(CalendarContract.Instances.ALL_DAY)
          val locationIdx = cursor.getColumnIndex(CalendarContract.Instances.EVENT_LOCATION)
          val calNameIdx = cursor.getColumnIndex(CalendarContract.Instances.CALENDAR_DISPLAY_NAME)
          val colorIdx = cursor.getColumnIndex(CalendarContract.Instances.DISPLAY_COLOR)
          val statusIdx = cursor.getColumnIndex(CalendarContract.Instances.STATUS)
          val attendeeIdx = cursor.getColumnIndex(CalendarContract.Instances.SELF_ATTENDEE_STATUS)

          while (cursor.moveToNext() && results.size < maxCount) {
            val status = if (statusIdx >= 0) cursor.getInt(statusIdx) else 0
            val attendeeStatus = if (attendeeIdx >= 0) cursor.getInt(attendeeIdx) else 0
            if (status == CalendarContract.Events.STATUS_CANCELED) continue
            if (attendeeStatus == CalendarContract.Attendees.ATTENDEE_STATUS_DECLINED) continue

            val eventId = if (idIdx >= 0) cursor.getLong(idIdx) else 0L
            val title = if (titleIdx >= 0) cursor.getString(titleIdx)?.trim().orEmpty() else ""
            if (title.isBlank()) continue

            val rawBegin = if (beginIdx >= 0) cursor.getLong(beginIdx) else 0L
            val rawEnd = if (endIdx >= 0) cursor.getLong(endIdx) else rawBegin
            val isAllDay = (if (allDayIdx >= 0) cursor.getInt(allDayIdx) else 0) == 1

            val (localBegin, localEnd) =
              if (isAllDay) normalizeAllDayToLocal(rawBegin, rawEnd) else (rawBegin to rawEnd)

            if (!isAllDay && localEnd < nowMs - 60_000L) continue
            if (isAllDay && localEnd <= todayStartMs) continue

            val dedupeKey = "${eventId}_${localBegin}"
            if (!seenKeys.add(dedupeKey)) continue

            val isToday = localBegin < tomorrowStartMs
            val dayWord =
              if (isArabic) {
                if (isToday) "اليوم" else "غدًا"
              } else {
                if (isToday) "Today" else "Tomorrow"
              }
            val timeLabel =
              if (isAllDay) {
                val allDayStr = if (isArabic) "طوال اليوم" else "All day"
                "$dayWord · $allDayStr"
              } else {
                val timeStr = formatTime(localBegin, clockFormat, isArabic)
                "$dayWord · $timeStr"
              }

            val location =
              if (locationIdx >= 0) cursor.getString(locationIdx)?.trim().orEmpty() else ""
            val calName =
              if (calNameIdx >= 0) cursor.getString(calNameIdx)?.trim().orEmpty() else ""
            val color = if (colorIdx >= 0 && !cursor.isNull(colorIdx)) cursor.getInt(colorIdx) else null

            results.add(
              BriefEvent(
                id = eventId,
                title = title,
                timeLabel = timeLabel,
                beginEpochMs = localBegin,
                endEpochMs = localEnd,
                isAllDay = isAllDay,
                isToday = isToday,
                location = location,
                calendarName = calName,
                accentColorArgb = color,
              )
            )
          }
        }
    }

    return results
  }

  fun openCalendarApp(context: Context, event: BriefEvent? = null): Boolean {
    val intent =
      if (event != null && event.id > 0L) {
        Intent(Intent.ACTION_VIEW).apply {
          data = ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, event.id)
          if (event.beginEpochMs > 0L) {
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, event.beginEpochMs)
          }
          if (event.endEpochMs > 0L) {
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, event.endEpochMs)
          }
        }
      } else {
        val builder = CalendarContract.CONTENT_URI.buildUpon().appendPath("time")
        ContentUris.appendId(builder, System.currentTimeMillis())
        Intent(Intent.ACTION_VIEW).setData(builder.build())
      }

    return runCatching {
      context.startActivity(intent)
      true
    }.getOrDefault(false)
  }

  private fun normalizeAllDayToLocal(utcBegin: Long, utcEnd: Long): Pair<Long, Long> {
    val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcBegin }
    val localBeginCal =
      Calendar.getInstance().apply {
        set(
          utcCal.get(Calendar.YEAR),
          utcCal.get(Calendar.MONTH),
          utcCal.get(Calendar.DAY_OF_MONTH),
          0,
          0,
          0,
        )
        set(Calendar.MILLISECOND, 0)
      }
    val span = (utcEnd - utcBegin).coerceAtLeast(24 * 60 * 60 * 1000L)
    return localBeginCal.timeInMillis to (localBeginCal.timeInMillis + span)
  }

  private fun formatTime(epochMs: Long, clockFormat: ClockFormat, isArabic: Boolean): String {
    val cal = Calendar.getInstance().apply { timeInMillis = epochMs }
    return BriefingGenerator.formatHourWithMinutes(
      cal.get(Calendar.HOUR_OF_DAY),
      cal.get(Calendar.MINUTE),
      clockFormat,
      isArabic,
    )
  }
}
