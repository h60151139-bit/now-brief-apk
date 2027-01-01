package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ClockFormat
import com.example.data.model.HourlyPoint
import com.example.data.model.UserPreferences
import com.example.data.model.WeatherForecast
import com.example.domain.BriefingGenerator
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalBriefPalette
import com.example.ui.theme.PlusJakartaSansFontFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val SpotifyGreen = Color(0xFF1DB954)
private val DrivingBlue = Color(0xFF2E86F5)
private val DrivingStyles = listOf("Steady", "Smooth", "Reactive")

enum class SpotifyCardMood {
  MORNING,
  EVENING,
  WEEKEND_DRIVE,
}

/**
 * Light-mode Samsung Now Brief Spotify playlist card with real Spotify deep-link launch.
 */
@Composable
fun SpotifyPlaylistCard(
  playlistName: String,
  mood: SpotifyCardMood,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val palette = LocalBriefPalette.current
  val shape = RoundedCornerShape(24.dp)
  val cardBg = Color.White.copy(alpha = 0.90f)
  val cardBorder = Color.White.copy(alpha = 0.96f)

  val (leadText, accentWord, trailText) =
    when (mood) {
      SpotifyCardMood.MORNING -> Triple("Start your day with this ", "playlist", ".")
      SpotifyCardMood.EVENING -> Triple("Here's a ", "playlist", " you might enjoy.")
      SpotifyCardMood.WEEKEND_DRIVE -> Triple("Start your weekend drive with this ", "playlist", ".")
    }

  val coverBrush =
    when (mood) {
      SpotifyCardMood.MORNING ->
        Brush.linearGradient(listOf(Color(0xFF3E8EF7), Color(0xFF4AD2C8)))
      SpotifyCardMood.EVENING ->
        Brush.linearGradient(listOf(Color(0xFF283593), Color(0xFF6A5ACD)))
      SpotifyCardMood.WEEKEND_DRIVE ->
        Brush.linearGradient(listOf(Color(0xFF2D6CDF), Color(0xFF7B61FF)))
    }

  val openSpotify: () -> Unit = {
    val encoded = Uri.encode(playlistName)
    val spotifyIntent =
      Intent(Intent.ACTION_VIEW, Uri.parse("spotify:search:$encoded")).apply {
        setPackage("com.spotify.music")
      }
    val openedSpotify = runCatching { context.startActivity(spotifyIntent) }.isSuccess
    if (!openedSpotify) {
      val musicAppIntent =
        Intent(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_APP_MUSIC) }
      val openedMusic = runCatching { context.startActivity(musicAppIntent) }.isSuccess
      if (!openedMusic) {
        val webIntent =
          Intent(Intent.ACTION_VIEW, Uri.parse("https://open.spotify.com/search/$encoded"))
        val openedWeb = runCatching { context.startActivity(webIntent) }.isSuccess
        if (!openedWeb) {
          Toast.makeText(context, "Spotify or music app not installed", Toast.LENGTH_SHORT).show()
        }
      }
    }
  }

  Column(
    modifier = modifier.fillMaxWidth().testTag("spotify_playlist_section"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text =
        buildAnnotatedString {
          withStyle(SpanStyle(color = palette.textPrimary, fontWeight = FontWeight.Medium)) {
            append(leadText)
          }
          withStyle(SpanStyle(color = palette.learnHowAccent, fontWeight = FontWeight.SemiBold)) {
            append(accentWord)
          }
          withStyle(SpanStyle(color = palette.textPrimary, fontWeight = FontWeight.Medium)) {
            append(trailText)
          }
        },
      fontFamily = PlusJakartaSansFontFamily,
      fontSize = 18.sp,
      lineHeight = 24.sp,
    )

    Row(
      modifier =
        Modifier.fillMaxWidth()
          .clip(shape)
          .background(cardBg)
          .border(1.dp, cardBorder, shape)
          .clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(bounded = true, color = palette.rippleColor),
            onClick = openSpotify,
          )
          .padding(14.dp)
          .testTag("spotify_playlist_card"),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      // Stylized playlist cover tile
      Box(
        modifier =
          Modifier.size(92.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(coverBrush)
            .padding(10.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.GraphicEq,
          contentDescription = null,
          tint = Color.White.copy(alpha = 0.28f),
          modifier = Modifier.size(46.dp).align(Alignment.TopEnd),
        )
        Text(
          text = playlistName,
          fontFamily = PlusJakartaSansFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 11.5.sp,
          lineHeight = 14.sp,
          color = Color.White,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.align(Alignment.BottomStart),
        )
      }

      Spacer(modifier = Modifier.width(14.dp))

      Column(
        modifier = Modifier.weight(1f).heightIn(min = 92.dp),
        verticalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top,
        ) {
          Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(
              text = playlistName,
              fontFamily = PlusJakartaSansFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 16.sp,
              lineHeight = 20.sp,
              color = palette.textPrimary,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
              text = "Playlist",
              fontFamily = InterFontFamily,
              fontSize = 13.sp,
              color = palette.textMuted,
              maxLines = 1,
            )
          }

          // Clean Spotify-style wave badge
          Box(
            modifier = Modifier.size(26.dp).clip(CircleShape).background(SpotifyGreen),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.MusicNote,
              contentDescription = "Spotify",
              tint = Color.White,
              modifier = Modifier.size(16.dp),
            )
          }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
          Surface(
            onClick = openSpotify,
            shape = CircleShape,
            color = palette.textPrimary,
            modifier = Modifier.heightIn(min = 48.dp).testTag("open_spotify_button"),
          ) {
            Box(
              modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
              contentAlignment = Alignment.Center,
            ) {
              Text(
                text = "Open Spotify",
                fontFamily = PlusJakartaSansFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = Color.White,
                maxLines = 1,
              )
            }
          }
        }
      }
    }
  }
}

/**
 * Light-mode Weekly Driving Report card shown on weekends, backed by user-logged driving data.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WeeklyDrivingReportCard(
  preferences: UserPreferences,
  currentLocalIsoDate: String,
  onSaveDrivingReport: (trips: Int, distanceKm: Double, durationMinutes: Int, style: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalBriefPalette.current
  val shape = RoundedCornerShape(24.dp)
  val cardBg = Color.White.copy(alpha = 0.90f)
  val cardBorder = Color.White.copy(alpha = 0.96f)
  val hasReport = preferences.drivingTrips > 0 && preferences.drivingDistanceKm > 0.0
  var showLogDialog by remember { mutableStateOf(false) }

  val dateRange = remember(currentLocalIsoDate) { previousWeekRangeLabel(currentLocalIsoDate) }
  val activeStyle = preferences.drivingStyle.ifBlank { "Steady" }

  val (observation, habitTip) =
    when (activeStyle) {
      "Reactive" ->
        "Still, the familiar rhythm is there — steady as ever." to
          "Building a habit of following distance reduces abrupt stops and supports a more fluid driving rhythm."
      "Smooth" ->
        "Calm, consistent pacing across your drives last week." to
          "Keep looking ahead to maintain gentle braking and steady acceleration."
      else ->
        "Balanced pacing with dependable habits across your trips." to
          "Maintaining steady speeds on longer stretches keeps every drive relaxed and efficient."
    }

  val hours = preferences.drivingDurationMinutes / 60
  val mins = preferences.drivingDurationMinutes % 60
  val durationText =
    when {
      hours > 0 && mins > 0 -> "$hours hrs $mins min"
      hours > 0 -> "$hours hrs"
      else -> "$mins min"
    }

  Column(
    modifier = modifier.fillMaxWidth().testTag("weekly_driving_section"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text = "Check your driving report for last week.",
      fontFamily = PlusJakartaSansFontFamily,
      fontWeight = FontWeight.Medium,
      fontSize = 18.sp,
      lineHeight = 24.sp,
      color = palette.textPrimary,
    )

    Column(
      modifier =
        Modifier.fillMaxWidth()
          .clip(shape)
          .background(cardBg)
          .border(1.dp, cardBorder, shape)
          .clickable { showLogDialog = true }
          .padding(horizontal = 20.dp, vertical = 18.dp)
          .testTag("weekly_driving_card"),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Weekly driving report",
          fontFamily = PlusJakartaSansFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 18.sp,
          color = palette.textPrimary,
        )
        Box(
          modifier = Modifier.size(34.dp).clip(CircleShape).background(DrivingBlue),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.Outlined.DirectionsCar,
            contentDescription = "Weekly driving report",
            tint = Color.White,
            modifier = Modifier.size(19.dp),
          )
        }
      }

      if (hasReport) {
        Text(
          text = "$observation\n$habitTip",
          fontFamily = InterFontFamily,
          fontSize = 14.sp,
          lineHeight = 20.sp,
          color = palette.textSecondary,
        )

        Column(
          modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = activeStyle,
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            color = DrivingBlue,
          )
          Text(
            text = dateRange,
            fontFamily = InterFontFamily,
            fontSize = 13.sp,
            color = palette.textMuted,
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          DrivingMetricCell(
            label = "Trips",
            value = preferences.drivingTrips.toString(),
            modifier = Modifier.weight(1f),
          )
          VerticalDivider(
            modifier = Modifier.height(34.dp),
            thickness = 1.dp,
            color = palette.cardBorder,
          )
          DrivingMetricCell(
            label = "Distance",
            value = String.format(Locale.US, "%.1f km", preferences.drivingDistanceKm),
            modifier = Modifier.weight(1.25f),
          )
          VerticalDivider(
            modifier = Modifier.height(34.dp),
            thickness = 1.dp,
            color = palette.cardBorder,
          )
          DrivingMetricCell(
            label = "Time",
            value = durationText,
            modifier = Modifier.weight(1.25f),
          )
        }
      } else {
        Text(
          text = "Tap to log last week's trips, distance, driving time, and driving style.",
          fontFamily = InterFontFamily,
          fontSize = 14.sp,
          lineHeight = 20.sp,
          color = palette.textSecondary,
        )
        Text(
          text = "Log driving report",
          fontFamily = PlusJakartaSansFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 14.sp,
          color = DrivingBlue,
        )
      }
    }
  }

  if (showLogDialog) {
    var tripsDraft by remember {
      mutableStateOf(if (preferences.drivingTrips > 0) preferences.drivingTrips.toString() else "")
    }
    var distDraft by remember {
      mutableStateOf(
        if (preferences.drivingDistanceKm > 0.0) {
          String.format(Locale.US, "%.1f", preferences.drivingDistanceKm)
        } else {
          ""
        }
      )
    }
    var hrsDraft by remember {
      mutableStateOf(if (hours > 0) hours.toString() else "")
    }
    var minsDraft by remember {
      mutableStateOf(if (mins > 0) mins.toString() else "")
    }
    var styleDraft by remember { mutableStateOf(activeStyle) }

    AlertDialog(
      onDismissRequest = { showLogDialog = false },
      title = { Text("Weekly driving report", fontFamily = PlusJakartaSansFontFamily) },
      text = {
        Column(
          modifier = Modifier.verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedTextField(
            value = tripsDraft,
            onValueChange = { tripsDraft = it.filter(Char::isDigit).take(4) },
            label = { Text("Trips") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          )
          OutlinedTextField(
            value = distDraft,
            onValueChange = { s -> distDraft = s.filter { it.isDigit() || it == '.' }.take(7) },
            label = { Text("Distance (km)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
          )
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
              value = hrsDraft,
              onValueChange = { hrsDraft = it.filter(Char::isDigit).take(3) },
              label = { Text("Hours") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
              value = minsDraft,
              onValueChange = { minsDraft = it.filter(Char::isDigit).take(2) },
              label = { Text("Min") },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              modifier = Modifier.weight(1f),
            )
          }
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DrivingStyles.forEach { option ->
              FilterChip(
                selected = styleDraft == option,
                onClick = { styleDraft = option },
                label = { Text(option) },
                colors =
                  FilterChipDefaults.filterChipColors(
                    selectedContainerColor = DrivingBlue.copy(alpha = 0.16f),
                    selectedLabelColor = DrivingBlue,
                  ),
                modifier = Modifier.heightIn(min = 48.dp),
              )
            }
          }
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            val t = tripsDraft.toIntOrNull() ?: 0
            val d = distDraft.toDoubleOrNull() ?: 0.0
            val totalM = (hrsDraft.toIntOrNull() ?: 0) * 60 + (minsDraft.toIntOrNull() ?: 0)
            onSaveDrivingReport(t, d, totalM, styleDraft)
            showLogDialog = false
          }
        ) {
          Text("Save")
        }
      },
      dismissButton = {
        TextButton(onClick = { showLogDialog = false }) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun DrivingMetricCell(
  label: String,
  value: String,
  modifier: Modifier = Modifier,
) {
  val palette = LocalBriefPalette.current
  Column(
    modifier = modifier.padding(horizontal = 4.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(3.dp),
  ) {
    Text(
      text = label,
      fontFamily = InterFontFamily,
      fontSize = 12.sp,
      color = palette.textMuted,
      maxLines = 1,
    )
    Text(
      text = value,
      fontFamily = PlusJakartaSansFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 15.5.sp,
      color = palette.textPrimary,
      textAlign = TextAlign.Center,
      maxLines = 2,
    )
  }
}

/**
 * Weekend hourly precipitation bar strip (10 AM–3 PM) rendered from live forecast data.
 */
@Composable
fun WeekendPrecipitationCard(
  forecast: WeatherForecast,
  clockFormat: ClockFormat,
  modifier: Modifier = Modifier,
) {
  val palette = LocalBriefPalette.current
  val shape = RoundedCornerShape(24.dp)
  val todayDate = forecast.currentLocalIsoTime.take(10)
  val points: List<HourlyPoint> =
    remember(forecast.hourly, todayDate) {
      val strip =
        forecast.hourly.filter { pt ->
          pt.isoTime.take(10) == todayDate && pt.hourOfDay in 10..15
        }
      if (strip.size >= 6) strip.take(6) else forecast.hourly.take(6)
    }

  if (points.isEmpty()) return

  val maxMm = remember(points) { maxOf(0.05, points.maxOfOrNull { it.precipitationMm } ?: 0.0) }

  Column(
    modifier = modifier.fillMaxWidth().testTag("weekend_precip_section"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text = "Weekend rain outlook (10 AM – 3 PM).",
      fontFamily = PlusJakartaSansFontFamily,
      fontWeight = FontWeight.Medium,
      fontSize = 17.sp,
      color = palette.textPrimary,
    )

    Column(
      modifier =
        Modifier.fillMaxWidth()
          .clip(shape)
          .background(
            Brush.verticalGradient(
              listOf(Color(0xFF7B87C9).copy(alpha = 0.88f), Color(0xFF939ED8).copy(alpha = 0.86f))
            )
          )
          .border(1.dp, Color.White.copy(alpha = 0.30f), shape)
          .padding(horizontal = 16.dp, vertical = 16.dp)
          .testTag("weekend_precip_card"),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Hour labels
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        points.forEach { pt ->
          Text(
            text = BriefingGenerator.formatHourLabel(pt.hourOfDay, clockFormat, isArabic = false),
            fontFamily = InterFontFamily,
            fontSize = 12.sp,
            color = Color.White.copy(alpha = 0.90f),
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.weight(1f),
          )
        }
      }

      // Grid lines + proportional rounded precipitation bars
      Canvas(modifier = Modifier.fillMaxWidth().height(92.dp)) {
        val gridRows = 4
        for (i in 0..gridRows) {
          val y = size.height * (i.toFloat() / gridRows)
          drawLine(
            color = Color.White.copy(alpha = 0.25f),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1.dp.toPx(),
            cap = StrokeCap.Round,
          )
        }
        val slotW = size.width / points.size
        val barW = (slotW * 0.68f).coerceAtLeast(10.dp.toPx())
        points.forEachIndexed { idx, pt ->
          val mm = pt.precipitationMm.coerceAtLeast(0.0)
          val ratio = if (mm > 0.0) (mm / maxMm).toFloat().coerceIn(0.14f, 0.90f) else 0.0f
          if (ratio > 0f) {
            val barH = size.height * ratio
            val x = idx * slotW + (slotW - barW) / 2f
            drawRoundRect(
              brush =
                Brush.verticalGradient(
                  listOf(Color(0xFFD6F4FF), Color(0xFF9ADFFF)),
                  startY = size.height - barH,
                  endY = size.height,
                ),
              topLeft = Offset(x, size.height - barH),
              size = Size(barW, barH),
              cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            )
          }
        }
      }

      // mm values row
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        points.forEach { pt ->
          Text(
            text = String.format(Locale.US, "%.2f", pt.precipitationMm.coerceAtLeast(0.0)),
            fontFamily = InterFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }
  }
}

private fun previousWeekRangeLabel(currentLocalIsoDate: String): String {
  val datePart = currentLocalIsoDate.take(10)
  val cal =
    runCatching {
      val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(datePart)
      Calendar.getInstance().apply { if (parsed != null) time = parsed }
    }.getOrElse { Calendar.getInstance() }

  cal.add(Calendar.DAY_OF_YEAR, -7)
  val start = cal.time
  cal.add(Calendar.DAY_OF_YEAR, 6)
  val end = cal.time

  val monthDayFmt = SimpleDateFormat("MMM d", Locale.US)
  val dayOnlyFmt = SimpleDateFormat("d", Locale.US)
  val sameMonth =
    SimpleDateFormat("MM", Locale.US).format(start) ==
      SimpleDateFormat("MM", Locale.US).format(end)
  return if (sameMonth) {
    "${monthDayFmt.format(start)} - ${dayOnlyFmt.format(end)}"
  } else {
    "${monthDayFmt.format(start)} - ${monthDayFmt.format(end)}"
  }
}
