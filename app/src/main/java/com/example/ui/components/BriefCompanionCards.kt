package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.BriefEvent
import com.example.data.model.ClockFormat
import com.example.data.model.MorningAlarmInfo
import com.example.domain.AppLocale
import com.example.domain.MorningClockHelper
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalBriefPalette
import com.example.ui.theme.PlusJakartaSansFontFamily

private val EventAccentOrange = Color(0xFFE58C5E)
private val MorningAlarmPurple = Color(0xFF7560E8)

/**
 * Displays real upcoming events synced directly from the device's CalendarProvider.
 * Manual event creation/deletion is disabled — events come strictly from Calendar.
 */
@Composable
fun TomorrowEventsCard(
  events: List<BriefEvent>,
  hasCalendarPermission: Boolean,
  onConnectCalendar: () -> Unit,
  onOpenCalendar: (BriefEvent?) -> Unit,
  modifier: Modifier = Modifier,
  period: com.example.data.model.BriefTimePeriod = com.example.data.model.BriefTimePeriod.MORNING,
) {
  val palette = LocalBriefPalette.current
  val isArabic = AppLocale.isArabic(LocalContext.current)
  val headingFont = if (isArabic) FontFamily.SansSerif else PlusJakartaSansFontFamily
  val bodyFont = if (isArabic) FontFamily.SansSerif else InterFontFamily
  val shape = RoundedCornerShape(24.dp)
  val isEndOfDayPeriod =
    period == com.example.data.model.BriefTimePeriod.EVENING ||
      period == com.example.data.model.BriefTimePeriod.NIGHT

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      val todayCount = events.count { it.isToday }
      val tomorrowCount = events.count { !it.isToday }
      val header =
        buildAnnotatedString {
          when {
            !hasCalendarPermission -> {
              if (isArabic) {
                withStyle(SpanStyle(color = palette.textPrimary)) { append("اربط ") }
                withStyle(SpanStyle(color = palette.learnHowAccent, fontWeight = FontWeight.Medium)) {
                  append("تقويمك")
                }
                withStyle(SpanStyle(color = palette.textPrimary)) { append(".") }
              } else {
                withStyle(SpanStyle(color = palette.textPrimary)) { append("Connect your ") }
                withStyle(SpanStyle(color = palette.learnHowAccent, fontWeight = FontWeight.Medium)) {
                  append("calendar")
                }
                withStyle(SpanStyle(color = palette.textPrimary)) { append(".") }
              }
            }
            isEndOfDayPeriod && tomorrowCount > 0 -> {
              withStyle(SpanStyle(color = palette.textPrimary)) { append("You have ") }
              withStyle(SpanStyle(color = palette.learnHowAccent, fontWeight = FontWeight.Medium)) {
                append(if (tomorrowCount == 1) "1 event" else "$tomorrowCount events")
              }
              withStyle(SpanStyle(color = palette.textPrimary)) { append(" tomorrow.") }
            }
            isEndOfDayPeriod && tomorrowCount == 0 -> {
              withStyle(SpanStyle(color = palette.textPrimary)) { append("No events tomorrow — ") }
              withStyle(SpanStyle(color = palette.learnHowAccent, fontWeight = FontWeight.Medium)) {
                append("Plan your day")
              }
              withStyle(SpanStyle(color = palette.textPrimary)) { append(".") }
            }
            todayCount > 0 -> {
              if (isArabic) {
                withStyle(SpanStyle(color = palette.textPrimary)) { append("لديك ") }
                withStyle(SpanStyle(color = palette.learnHowAccent, fontWeight = FontWeight.Medium)) {
                  append(if (todayCount == 1) "حدث واحد" else "$todayCount أحداث")
                }
                withStyle(SpanStyle(color = palette.textPrimary)) { append(" اليوم.") }
              } else {
                withStyle(SpanStyle(color = palette.textPrimary)) { append("You have ") }
                withStyle(SpanStyle(color = palette.learnHowAccent, fontWeight = FontWeight.Medium)) {
                  append(if (todayCount == 1) "1 event" else "$todayCount events")
                }
                withStyle(SpanStyle(color = palette.textPrimary)) { append(" today.") }
              }
            }
            events.isNotEmpty() -> {
              withStyle(SpanStyle(color = palette.textPrimary)) { append("You have ") }
              withStyle(SpanStyle(color = palette.learnHowAccent, fontWeight = FontWeight.Medium)) {
                append(if (events.size == 1) "1 event" else "${events.size} events")
              }
              withStyle(SpanStyle(color = palette.textPrimary)) { append(" tomorrow.") }
            }
            else -> {
              if (isArabic) {
                withStyle(SpanStyle(color = palette.learnHowAccent, fontWeight = FontWeight.Medium)) {
                  append("تقويمك")
                }
                withStyle(SpanStyle(color = palette.textPrimary)) { append(" خالٍ من الأحداث.") }
              } else {
                withStyle(SpanStyle(color = palette.textPrimary)) { append("Your ") }
                withStyle(SpanStyle(color = palette.learnHowAccent, fontWeight = FontWeight.Medium)) {
                  append("calendar")
                }
                withStyle(SpanStyle(color = palette.textPrimary)) { append(" is clear.") }
              }
            }
          }
        }
      Text(
        text = header,
        fontFamily = headingFont,
        fontSize = 16.sp,
        modifier = Modifier.weight(1f),
      )

      Row(
        modifier =
          Modifier.heightIn(min = 48.dp)
            .clip(CircleShape)
            .clickable {
              if (hasCalendarPermission) onOpenCalendar(null) else onConnectCalendar()
            }
            .padding(horizontal = 10.dp)
            .testTag("calendar_action_button"),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = Icons.Outlined.CalendarMonth,
          contentDescription =
            if (hasCalendarPermission) {
              if (isArabic) "فتح التقويم" else "Open Calendar"
            } else {
              if (isArabic) "ربط التقويم" else "Connect Calendar"
            },
          tint = palette.learnHowAccent,
          modifier = Modifier.size(17.dp),
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
          text =
            if (hasCalendarPermission) {
              if (isArabic) "التقويم" else "Calendar"
            } else {
              if (isArabic) "ربط" else "Connect"
            },
          style = MaterialTheme.typography.labelLarge,
          color = palette.learnHowAccent,
        )
      }
    }

    if (!hasCalendarPermission) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(palette.bannerSurface)
            .border(1.dp, palette.bannerBorder, shape)
            .clickable { onConnectCalendar() }
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("connect_calendar_card"),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier =
              Modifier.width(3.dp)
                .height(22.dp)
                .clip(CircleShape)
                .background(EventAccentOrange.copy(alpha = 0.85f))
          )
          Spacer(modifier = Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = if (isArabic) "السماح بالوصول إلى التقويم" else "Allow calendar access",
              fontFamily = headingFont,
              fontWeight = FontWeight.Medium,
              fontSize = 14.5.sp,
              color = palette.textPrimary,
            )
            Text(
              text =
                if (isArabic) "تتم مزامنة الأحداث تلقائيًا من تقويم جهازك"
                else "Events sync automatically from your device calendar",
              fontFamily = bodyFont,
              fontSize = 12.5.sp,
              color = palette.textMuted,
            )
          }
        }
      }
    } else if (events.isEmpty()) {
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(palette.bannerSurface)
            .border(1.dp, palette.bannerBorder, shape)
            .clickable { onOpenCalendar(null) }
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("empty_calendar_events_card"),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier =
              Modifier.width(3.dp)
                .height(18.dp)
                .clip(CircleShape)
                .background(palette.learnHowAccent.copy(alpha = 0.65f))
          )
          Spacer(modifier = Modifier.width(12.dp))
          Text(
            text =
              if (isArabic) "لا توجد أحداث قادمة اليوم أو غدًا"
              else "No upcoming events today or tomorrow",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textMuted,
          )
        }
      }
    } else {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        events.forEach { event ->
          val barColor =
            event.accentColorArgb?.let { Color(it) } ?: EventAccentOrange
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(shape)
                .background(palette.bannerSurface)
                .border(1.dp, palette.bannerBorder, shape)
                .clickable(
                  interactionSource = remember { MutableInteractionSource() },
                  indication = ripple(bounded = true, color = palette.rippleColor),
                  onClick = { onOpenCalendar(event) },
                )
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("calendar_event_row"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier =
                Modifier.width(3.dp)
                  .height(22.dp)
                  .clip(CircleShape)
                  .background(barColor)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = event.title,
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              val subLine =
                listOfNotNull(
                    event.timeLabel.takeIf { it.isNotBlank() },
                    event.location.takeIf { it.isNotBlank() },
                  )
                  .joinToString(" · ")
              if (subLine.isNotBlank()) {
                Text(
                  text = subLine,
                  fontFamily = InterFontFamily,
                  fontSize = 12.sp,
                  color = palette.textMuted,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }
    }
  }
}

/**
 * Shown automatically on rainy evenings to invite the user to unwind indoors
 * by opening their installed music app.
 */
@Composable
fun CozyEveningPlaylistCard(
  onOpenMusicApp: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalBriefPalette.current
  val isArabic = AppLocale.isArabic(LocalContext.current)
  val headingFont = if (isArabic) FontFamily.SansSerif else PlusJakartaSansFontFamily
  val bodyFont = if (isArabic) FontFamily.SansSerif else InterFontFamily
  val shape = RoundedCornerShape(22.dp)

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text =
        buildAnnotatedString {
          if (isArabic) {
            withStyle(SpanStyle(color = palette.textPrimary)) { append("قائمة صوتية مريحة لـ ") }
            withStyle(SpanStyle(color = palette.learnHowAccent, fontWeight = FontWeight.Medium)) {
              append("الأمسية الماطرة")
            }
            withStyle(SpanStyle(color = palette.textPrimary)) { append(".") }
          } else {
            withStyle(SpanStyle(color = palette.textPrimary)) { append("Cozy ") }
            withStyle(SpanStyle(color = palette.learnHowAccent, fontWeight = FontWeight.Medium)) {
              append("rainy evening")
            }
            withStyle(SpanStyle(color = palette.textPrimary)) { append(" soundtrack.") }
          }
        },
      fontFamily = headingFont,
      fontSize = 16.sp,
      lineHeight = 22.sp,
    )

    Row(
      modifier =
        Modifier.fillMaxWidth()
          .clip(shape)
          .background(palette.bannerSurface)
          .border(1.dp, palette.cardBorder, shape)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(bounded = true, color = palette.rippleColor),
            onClick = onOpenMusicApp,
          )
          .padding(horizontal = 16.dp, vertical = 14.dp)
          .testTag("cozy_evening_playlist_card"),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier =
          Modifier.size(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF4F5D95)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Outlined.MusicNote,
          contentDescription = null,
          tint = Color.White,
          modifier = Modifier.size(22.dp),
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = if (isArabic) "قائمة تشغيل المساء الهادئ" else "Indoor evening playlist",
          fontFamily = headingFont,
          fontWeight = FontWeight.SemiBold,
          fontSize = 15.sp,
          color = palette.textPrimary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = if (isArabic) "اضغط لفتح تطبيق الموسيقى" else "Tap to open your music app",
          fontFamily = bodyFont,
          fontSize = 12.5.sp,
          color = palette.textMuted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Box(
        modifier =
          Modifier.size(40.dp)
            .clip(CircleShape)
            .background(palette.learnHowAccent.copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.PlayArrow,
          contentDescription = if (isArabic) "فتح تطبيق الموسيقى" else "Open music app",
          tint = palette.learnHowAccent,
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}

/**
 * Automatic Morning alarm card shown only when a morning alarm (3:00 AM–11:59 AM)
 * is detected in the system Clock app via AlarmManager.nextAlarmClock.
 * Tapping opens the system Clock app directly.
 */
@Composable
fun MorningAlarmCard(
  alarmInfo: MorningAlarmInfo,
  clockFormat: ClockFormat,
  modifier: Modifier = Modifier,
) {
  if (!alarmInfo.enabled || !alarmInfo.fromSystemClock) return

  val palette = LocalBriefPalette.current
  val context = LocalContext.current
  val shape = RoundedCornerShape(22.dp)

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    val headerText =
      buildAnnotatedString {
        if (alarmInfo.isToday) {
          withStyle(SpanStyle(color = palette.textPrimary)) { append("You've set ") }
          withStyle(SpanStyle(color = palette.learnHowAccent, fontWeight = FontWeight.Medium)) {
            append("1 alarm")
          }
          withStyle(SpanStyle(color = palette.textPrimary)) { append(" for today.") }
        } else {
          withStyle(SpanStyle(color = palette.textPrimary)) { append("You've set ") }
          withStyle(SpanStyle(color = palette.learnHowAccent, fontWeight = FontWeight.Medium)) {
            append("1 alarm")
          }
          withStyle(SpanStyle(color = palette.textPrimary)) { append(" for tomorrow morning.") }
        }
      }

    Text(
      text = headerText,
      fontFamily = PlusJakartaSansFontFamily,
      fontSize = 16.sp,
      lineHeight = 22.sp,
      modifier = Modifier.testTag("morning_alarm_headline"),
    )

    Column(
      modifier =
        Modifier.fillMaxWidth()
          .clip(shape)
          .background(palette.bannerSurface)
          .border(1.dp, palette.bannerBorder, shape)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(bounded = true, color = palette.rippleColor),
            onClick = {
              val opened = MorningClockHelper.openSystemClockApp(context)
              if (!opened) {
                Toast.makeText(
                    context,
                    context.getString(R.string.no_clock_app_toast),
                    Toast.LENGTH_SHORT,
                  )
                  .show()
              }
            },
          )
          .padding(horizontal = 18.dp, vertical = 14.dp)
          .testTag("morning_alarm_card"),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(
          modifier =
            Modifier.size(34.dp)
              .clip(CircleShape)
              .background(MorningAlarmPurple),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Outlined.Alarm,
            contentDescription = "Morning alarm",
            tint = Color.White,
            modifier = Modifier.size(19.dp),
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Morning alarm",
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "${MorningClockHelper.formatCountdown(alarmInfo.triggerEpochMs)} · Clock",
            fontFamily = InterFontFamily,
            fontSize = 12.sp,
            color = palette.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text(
          text = MorningClockHelper.formatAlarmTime(alarmInfo.hour, alarmInfo.minute, clockFormat),
          fontFamily = PlusJakartaSansFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 27.sp,
          color = palette.textPrimary,
          modifier = Modifier.testTag("morning_alarm_time_text"),
        )
        Text(
          text = MorningClockHelper.formatDayBadge(alarmInfo.triggerEpochMs),
          fontFamily = InterFontFamily,
          fontWeight = FontWeight.Medium,
          fontSize = 12.sp,
          letterSpacing = 0.4.sp,
          color = palette.textMuted,
          modifier = Modifier.padding(bottom = 4.dp),
        )
      }
    }
  }
}

/**
 * One UI-style "Catch the latest YouTube Shorts." pill card.
 * Opens YouTube Shorts directly via ACTION_VIEW with a safe toast fallback.
 */
@Composable
fun YouTubeShortsBriefCard(
  modifier: Modifier = Modifier,
) {
  val palette = LocalBriefPalette.current
  val context = LocalContext.current
  val shape = RoundedCornerShape(22.dp)

  Column(
    modifier = modifier.fillMaxWidth().testTag("youtube_shorts_section"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    val headerText =
      buildAnnotatedString {
        withStyle(SpanStyle(color = palette.textPrimary)) { append("Catch the latest ") }
        withStyle(SpanStyle(color = palette.learnHowAccent, fontWeight = FontWeight.Medium)) {
          append("YouTube Shorts")
        }
        withStyle(SpanStyle(color = palette.textPrimary)) { append(".") }
      }

    Text(
      text = headerText,
      fontFamily = PlusJakartaSansFontFamily,
      fontSize = 18.sp,
      lineHeight = 24.sp,
      modifier = Modifier.testTag("youtube_shorts_headline"),
    )

    Row(
      modifier =
        Modifier.fillMaxWidth()
          .heightIn(min = 56.dp)
          .clip(shape)
          .background(palette.bannerSurface)
          .border(1.dp, palette.bannerBorder, shape)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(bounded = true, color = palette.rippleColor),
            onClick = {
              val intent =
                Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/shorts")).apply {
                  addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
              val launched = runCatching { context.startActivity(intent) }.isSuccess
              if (!launched) {
                Toast.makeText(
                    context,
                    "Unable to open YouTube Shorts.",
                    Toast.LENGTH_SHORT,
                  )
                  .show()
              }
            },
          )
          .padding(horizontal = 18.dp, vertical = 14.dp)
          .testTag("youtube_shorts_card"),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Red YouTube play badge
      Box(
        modifier =
          Modifier.size(width = 30.dp, height = 22.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFFFF0000)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = Icons.Rounded.PlayArrow,
          contentDescription = "YouTube Shorts",
          tint = Color.White,
          modifier = Modifier.size(16.dp),
        )
      }

      Text(
        text = "YouTube",
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.5.sp,
        letterSpacing = (-0.4).sp,
        color = palette.textPrimary,
      )

      Text(
        text = "Go to YouTube Shorts",
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.5.sp,
        color = palette.textSecondary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
      )
    }
  }
}
