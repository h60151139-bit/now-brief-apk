package com.example.data.model

import androidx.compose.runtime.Immutable
import org.json.JSONArray
import org.json.JSONObject

const val MAX_CUSTOM_CARDS = 4

enum class CustomCardSubject(
  val title: String,
  val subtitle: String,
  val sourceLabel: String,
) {
  WEATHER(
    title = "Weather",
    subtitle = "Temperature, Pollen, UV index",
    sourceLabel = "Weather",
  ),
  HEALTH(
    title = "Health",
    subtitle = "Activity, Sleep, Nutrition",
    sourceLabel = "Samsung Health",
  ),
  VIDEOS(
    title = "Videos",
    subtitle = "Finance, Game, Tech, Travel",
    sourceLabel = "YouTube",
  ),
  NOTES_REMINDERS(
    title = "Notes & Reminders",
    subtitle = "Pinned notes, Tasks, Deadlines",
    sourceLabel = "Samsung Notes / Reminder",
  ),
}

object CustomCardCatalog {
  val weatherOptions: List<String> =
    listOf(
      "Current Weather",
      "Precipitation probability",
      "7-day forecast",
      "Activity forecasts",
      "Pollen",
      "UV index",
      "Humidity",
      "Wind",
      "Dew point",
      "Pressure",
      "Visibility",
      "Sunrise and sunset",
      "Moonrise and moonset",
      "Severe weather alerts",
      "Yesterday's temperature",
    )

  val healthOptions: List<String> =
    listOf(
      "Activity",
      "Sleep",
      "Nutrition",
      "Steps",
      "Energy score",
      "Heart rate",
      "Water intake",
      "Mindfulness",
    )

  val videoOptions: List<String> =
    listOf(
      "Finance",
      "Game",
      "Tech",
      "Travel",
      "Science",
      "Music",
      "Sports",
      "Cooking",
    )

  val notesRemindersOptions: List<String> =
    listOf(
      "Today's reminders",
      "Pinned notes",
      "Morning checklist",
      "Quick memo",
      "Grocery & errands",
      "Work & study tasks",
      "Evening wrap-up",
      "Upcoming deadlines",
    )

  val scheduleOptions: List<String> =
    listOf(
      "Every day at 6:00 a.m.",
      "Every day at 9:00 a.m.",
      "Every day at 12:00 p.m.",
      "Every day at 2:00 p.m.",
      "Every day at 6:00 p.m.",
      "Every day at 9:00 p.m.",
    )

  fun normalizeScheduleLabel(raw: String): String =
    when (raw.trim()) {
      "Every day at 6:00 am" -> "Every day at 6:00 a.m."
      "Every day at 9:00 am" -> "Every day at 9:00 a.m."
      "Every day at 12:00 pm" -> "Every day at 12:00 p.m."
      "Every day at 2:00 pm" -> "Every day at 2:00 p.m."
      "Every day at 6:00 pm" -> "Every day at 6:00 p.m."
      "Every day at 9:00 pm" -> "Every day at 9:00 p.m."
      else -> raw.ifBlank { scheduleOptions[0] }
    }

  fun optionsFor(subject: CustomCardSubject): List<String> =
    when (subject) {
      CustomCardSubject.WEATHER -> weatherOptions
      CustomCardSubject.HEALTH -> healthOptions
      CustomCardSubject.VIDEOS -> videoOptions
      CustomCardSubject.NOTES_REMINDERS -> notesRemindersOptions
    }

  fun defaultSelectionFor(subject: CustomCardSubject): List<String> =
    when (subject) {
      CustomCardSubject.WEATHER ->
        listOf(
          "Current Weather",
          "7-day forecast",
          "Pollen",
          "UV index",
          "Wind",
          "Dew point",
          "Pressure",
          "Visibility",
          "Sunrise and sunset",
          "Moonrise and moonset",
          "Severe weather alerts",
        )
      CustomCardSubject.HEALTH -> listOf("Activity", "Sleep", "Nutrition")
      CustomCardSubject.VIDEOS -> listOf("Tech", "Finance", "Travel")
      CustomCardSubject.NOTES_REMINDERS ->
        listOf("Today's reminders", "Pinned notes", "Morning checklist")
    }
}

@Immutable
data class CustomBriefCard(
  val id: String,
  val subject: CustomCardSubject,
  val selectedItems: List<String>,
  val scheduleLabel: String,
  val customNoteText: String = "",
  val createdAtEpochMs: Long = System.currentTimeMillis(),
) {
  val cardTitle: String
    get() =
      when (subject) {
        CustomCardSubject.WEATHER -> "Daily Weather"
        CustomCardSubject.HEALTH -> "Daily Health"
        CustomCardSubject.VIDEOS -> "Daily Video Picks"
        CustomCardSubject.NOTES_REMINDERS -> "Daily Notes & Reminders"
      }

  /** Hour in 0..23 parsed from scheduleLabel, defaulting to 9. */
  fun scheduledHourOfDay(): Int {
    val norm = scheduleLabel.lowercase()
    val match = Regex("(\\d{1,2}):(\\d{2})").find(norm) ?: return 9
    val rawHour = match.groupValues[1].toIntOrNull() ?: return 9
    val isPm = norm.contains("p.m.") || norm.contains(" pm")
    val isAm = norm.contains("a.m.") || norm.contains(" am")
    return when {
      isPm && rawHour in 1..11 -> rawHour + 12
      isAm && rawHour == 12 -> 0
      else -> rawHour.coerceIn(0, 23)
    }
  }

  /** Short localized time label like "6:00 a.m." or "6:00 ص". */
  fun scheduledShortTime(isArabic: Boolean): String {
    val h = scheduledHourOfDay()
    val am = if (isArabic) "ص" else "a.m."
    val pm = if (isArabic) "م" else "p.m."
    return when {
      h == 0 -> "12:00 $am"
      h < 12 -> "$h:00 $am"
      h == 12 -> "12:00 $pm"
      else -> "${h - 12}:00 $pm"
    }
  }

  /** True when the current local time is inside the once-per-day card window (±60 minutes). */
  fun isWithinScheduledWindow(localHour: Int, localMinute: Int): Boolean {
    val targetMin = scheduledHourOfDay() * 60
    val nowMin = localHour.coerceIn(0, 23) * 60 + localMinute.coerceIn(0, 59)
    val diff = kotlin.math.abs(nowMin - targetMin)
    val wrapDiff = minOf(diff, 1440 - diff)
    return wrapDiff <= 60
  }

  val promptPreviewSentence: String
    get() {
      val itemSummary = selectedItems.take(2).joinToString(", ")
      val suffix = if (selectedItems.size > 2) ", ..." else ""
      return "$scheduleLabel, show me $itemSummary$suffix"
    }
}

object CustomCardCodec {
  fun encode(cards: List<CustomBriefCard>): String {
    val array = JSONArray()
    cards.forEach { card ->
      val obj =
        JSONObject().apply {
          put("id", card.id)
          put("subject", card.subject.name)
          put("scheduleLabel", card.scheduleLabel)
          put("customNoteText", card.customNoteText)
          put("createdAtEpochMs", card.createdAtEpochMs)
          put("selectedItems", JSONArray(card.selectedItems))
        }
      array.put(obj)
    }
    return array.toString()
  }

  fun decode(rawJson: String): List<CustomBriefCard> {
    if (rawJson.isBlank()) return emptyList()
    return runCatching {
      val array = JSONArray(rawJson)
      buildList {
        for (i in 0 until array.length()) {
          val obj = array.optJSONObject(i) ?: continue
          val subjectName = obj.optString("subject", "")
          val subject =
            CustomCardSubject.entries.firstOrNull { it.name == subjectName } ?: continue
          val itemsArray = obj.optJSONArray("selectedItems")
          val items =
            buildList {
              if (itemsArray != null) {
                for (j in 0 until itemsArray.length()) {
                  val s = itemsArray.optString(j)
                  if (s.isNotBlank()) add(s)
                }
              }
            }
          if (items.isEmpty()) continue
          val rawSchedule = obj.optString("scheduleLabel")
          add(
            CustomBriefCard(
              id = obj.optString("id").ifBlank { "card_${i}_${System.currentTimeMillis()}" },
              subject = subject,
              selectedItems = items,
              scheduleLabel =
                CustomCardCatalog.normalizeScheduleLabel(
                  rawSchedule.ifBlank { CustomCardCatalog.scheduleOptions[0] }
                ),
              customNoteText = obj.optString("customNoteText", ""),
              createdAtEpochMs = obj.optLong("createdAtEpochMs", System.currentTimeMillis()),
            )
          )
        }
      }.take(MAX_CUSTOM_CARDS)
    }.getOrDefault(emptyList())
  }
}
