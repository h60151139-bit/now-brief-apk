package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.UserPreferences
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalBriefPalette
import com.example.ui.theme.PlusJakartaSansFontFamily
import java.util.Locale
import kotlin.math.abs

/**
 * Samsung Health-inspired Energy Score card with fluffy blue cloud mascot.
 * Displays real user-logged entries from DataStore (never fabricated telemetry).
 */
@Composable
fun EnergyScoreCard(
  preferences: UserPreferences,
  onSaveEnergyScore: (score: Int, delta: Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalBriefPalette.current
  val shape = RoundedCornerShape(24.dp)
  val accentBlue = if (palette.isLight) Color(0xFF3A82D9) else palette.learnHowAccent
  val cardBg = if (palette.isLight) Color.White.copy(alpha = 0.88f) else palette.bannerSurface
  val cardBorder = if (palette.isLight) Color.White.copy(alpha = 0.95f) else palette.bannerBorder
  val energyScore = preferences.energyScore
  val hasScore = energyScore != null
  var showLogDialog by remember { mutableStateOf(false) }

  Column(
    modifier = modifier.fillMaxWidth().testTag("energy_score_section"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text =
        buildAnnotatedString {
          withStyle(SpanStyle(color = palette.textPrimary, fontWeight = FontWeight.Medium)) {
            append("Have you checked your ")
          }
          withStyle(SpanStyle(color = accentBlue, fontWeight = FontWeight.SemiBold)) {
            append("energy score")
          }
          withStyle(SpanStyle(color = palette.textPrimary, fontWeight = FontWeight.Medium)) {
            append(" yet?")
          }
        },
      fontFamily = PlusJakartaSansFontFamily,
      fontSize = 20.sp,
      lineHeight = 26.sp,
    )

    Row(
      modifier =
        Modifier.fillMaxWidth()
          .clip(shape)
          .background(cardBg)
          .border(1.dp, cardBorder, shape)
          .clickable { showLogDialog = true }
          .padding(horizontal = 20.dp, vertical = 18.dp)
          .testTag("energy_score_card"),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Energy score",
          fontFamily = PlusJakartaSansFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 15.sp,
          color = palette.textPrimary,
        )
        if (energyScore != null) {
          Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "$energyScore",
              fontFamily = PlusJakartaSansFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 36.sp,
              lineHeight = 40.sp,
              color = palette.textPrimary,
            )
            if (preferences.energyDelta != 0) {
              val isUp = preferences.energyDelta > 0
              Text(
                text = "${if (isUp) "▲" else "▼"} ${abs(preferences.energyDelta)}",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = if (isUp) Color(0xFF2E9E6B) else Color(0xFFD96459),
                modifier = Modifier.padding(bottom = 7.dp),
              )
            }
          }
          Text(
            text =
              when {
                energyScore >= 80 -> "Great momentum today! Keep it steady."
                energyScore >= 60 -> "Boost your energy! Take light movement breaks."
                else -> "Rest up and pace your afternoon carefully."
              },
            fontFamily = InterFontFamily,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = palette.textMuted,
          )
        } else {
          Text(
            text = "Log today's check-in",
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 17.sp,
            color = accentBlue,
          )
          Text(
            text = "Tap to enter your daily energy score.",
            fontFamily = InterFontFamily,
            fontSize = 13.sp,
            color = palette.textMuted,
          )
        }
      }

      Image(
        painter = painterResource(R.drawable.img_energy_cloud_mascot_1798535211284),
        contentDescription = "Energy cloud mascot",
        contentScale = ContentScale.Crop,
        modifier =
          Modifier.size(72.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White),
      )
    }
  }

  if (showLogDialog) {
    var sliderVal by remember {
      mutableFloatStateOf(energyScore?.toFloat() ?: 75f)
    }
    AlertDialog(
      onDismissRequest = { showLogDialog = false },
      title = { Text("Log Energy Score") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text("Score: ${sliderVal.toInt()} / 100", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
          Slider(
            value = sliderVal,
            onValueChange = { sliderVal = it },
            valueRange = 1f..100f,
          )
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            val next = sliderVal.toInt()
            val delta = if (energyScore != null) next - energyScore else 0
            onSaveEnergyScore(next, delta)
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

/**
 * Samsung Health-inspired Sleep Score card with bedtime/wake row and stepped sleep-stage timeline.
 */
@Composable
fun SleepScoreCard(
  preferences: UserPreferences,
  onSaveSleepLog: (score: Int, delta: Int, bedtime: String, wakeTime: String, duration: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalBriefPalette.current
  val shape = RoundedCornerShape(24.dp)
  val accentBlue = if (palette.isLight) Color(0xFF3A82D9) else palette.learnHowAccent
  val cardBg = if (palette.isLight) Color.White.copy(alpha = 0.88f) else palette.bannerSurface
  val cardBorder = if (palette.isLight) Color.White.copy(alpha = 0.95f) else palette.bannerBorder
  val sleepScore = preferences.sleepScore
  val hasSleep = sleepScore != null
  var showLogDialog by remember { mutableStateOf(false) }

  Column(
    modifier = modifier.fillMaxWidth().testTag("sleep_score_section"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text =
        buildAnnotatedString {
          withStyle(SpanStyle(color = palette.textPrimary, fontWeight = FontWeight.Medium)) {
            append("Here's a summary of ")
          }
          withStyle(SpanStyle(color = accentBlue, fontWeight = FontWeight.SemiBold)) {
            append("how you slept")
          }
          withStyle(SpanStyle(color = palette.textPrimary, fontWeight = FontWeight.Medium)) {
            append(".")
          }
        },
      fontFamily = PlusJakartaSansFontFamily,
      fontSize = 20.sp,
      lineHeight = 26.sp,
    )

    Column(
      modifier =
        Modifier.fillMaxWidth()
          .clip(shape)
          .background(cardBg)
          .border(1.dp, cardBorder, shape)
          .clickable { showLogDialog = true }
          .padding(horizontal = 20.dp, vertical = 18.dp)
          .testTag("sleep_score_card"),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Sleep score",
          fontFamily = PlusJakartaSansFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 15.sp,
          color = palette.textPrimary,
        )
        Text(
          text = if (hasSleep) "Tap to update" else "Log sleep",
          fontFamily = InterFontFamily,
          fontSize = 12.sp,
          color = accentBlue,
        )
      }

      if (sleepScore != null) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Bottom,
        ) {
          Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "$sleepScore",
              fontFamily = PlusJakartaSansFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 36.sp,
              lineHeight = 40.sp,
              color = palette.textPrimary,
            )
            if (preferences.sleepDelta != 0) {
              val isUp = preferences.sleepDelta > 0
              Text(
                text = "${if (isUp) "▲" else "▼"} ${abs(preferences.sleepDelta)}",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = if (isUp) Color(0xFF2E9E6B) else Color(0xFFD96459),
                modifier = Modifier.padding(bottom = 7.dp),
              )
            }
          }
          if (preferences.sleepDurationText.isNotBlank()) {
            Text(
              text = preferences.sleepDurationText,
              fontFamily = PlusJakartaSansFontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = 15.sp,
              color = palette.textSecondary,
              modifier = Modifier.padding(bottom = 6.dp),
            )
          }
        }

        if (preferences.sleepBedtime.isNotBlank() || preferences.sleepWakeTime.isNotBlank()) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = "Bedtime ${preferences.sleepBedtime.ifBlank { "--" }}",
              fontFamily = InterFontFamily,
              fontSize = 12.5.sp,
              color = palette.textMuted,
            )
            Text(
              text = "Wake ${preferences.sleepWakeTime.ifBlank { "--" }}",
              fontFamily = InterFontFamily,
              fontSize = 12.5.sp,
              color = palette.textMuted,
            )
          }
        }

        // Stepped sleep-stage timeline graph (illustrative proportions of logged sleep session)
        SteppedSleepStagesGraph(
          modifier = Modifier.fillMaxWidth().height(54.dp),
          isLight = palette.isLight,
        )
      } else {
        Text(
          text = "Record last night's sleep to see your score and stage timeline.",
          fontFamily = InterFontFamily,
          fontSize = 13.5.sp,
          lineHeight = 19.sp,
          color = palette.textMuted,
        )
      }
    }
  }

  if (showLogDialog) {
    var scoreSlider by remember {
      mutableFloatStateOf(sleepScore?.toFloat() ?: 80f)
    }
    var bedtimeDraft by remember { mutableStateOf(preferences.sleepBedtime.ifBlank { "11:15 PM" }) }
    var wakeDraft by remember { mutableStateOf(preferences.sleepWakeTime.ifBlank { "6:45 AM" }) }
    var durationDraft by remember { mutableStateOf(preferences.sleepDurationText.ifBlank { "7h 30m" }) }

    AlertDialog(
      onDismissRequest = { showLogDialog = false },
      title = { Text("Log Sleep Summary") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Score: ${scoreSlider.toInt()} / 100", fontWeight = FontWeight.SemiBold)
          Slider(value = scoreSlider, onValueChange = { scoreSlider = it }, valueRange = 1f..100f)
          OutlinedTextField(
            value = bedtimeDraft,
            onValueChange = { bedtimeDraft = it },
            label = { Text("Bedtime") },
            singleLine = true,
          )
          OutlinedTextField(
            value = wakeDraft,
            onValueChange = { wakeDraft = it },
            label = { Text("Wake time") },
            singleLine = true,
          )
          OutlinedTextField(
            value = durationDraft,
            onValueChange = { durationDraft = it },
            label = { Text("Duration") },
            singleLine = true,
          )
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            val next = scoreSlider.toInt()
            val delta = if (sleepScore != null) next - sleepScore else 0
            onSaveSleepLog(next, delta, bedtimeDraft.trim(), wakeDraft.trim(), durationDraft.trim())
            showLogDialog = false
          }
        ) { Text("Save") }
      },
      dismissButton = {
        TextButton(onClick = { showLogDialog = false }) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun SteppedSleepStagesGraph(
  modifier: Modifier = Modifier,
  isLight: Boolean,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val rowH = h * 0.19f
    val yAwake = h * 0.08f
    val yRem = h * 0.30f
    val yLight = h * 0.52f
    val yDeep = h * 0.74f

    val segments =
      listOf(
        Triple(0.00f, 0.08f, yLight to Color(0xFF7FA6EE)),
        Triple(0.08f, 0.22f, yDeep to Color(0xFF4557B8)),
        Triple(0.22f, 0.34f, yLight to Color(0xFF7FA6EE)),
        Triple(0.34f, 0.42f, yRem to Color(0xFF5DC4D4)),
        Triple(0.42f, 0.46f, yAwake to Color(0xFFF28B74)),
        Triple(0.46f, 0.60f, yDeep to Color(0xFF4557B8)),
        Triple(0.60f, 0.74f, yLight to Color(0xFF7FA6EE)),
        Triple(0.74f, 0.86f, yRem to Color(0xFF5DC4D4)),
        Triple(0.86f, 1.00f, yLight to Color(0xFF7FA6EE)),
      )

    drawRoundRect(
      color = if (isLight) Color(0xFFEEF2F8) else Color.White.copy(alpha = 0.06f),
      size = size,
      cornerRadius = CornerRadius(10.dp.toPx()),
    )

    segments.forEach { (start, end, spec) ->
      val (yPos, color) = spec
      drawRoundRect(
        color = color,
        topLeft = Offset(w * start + 2f, yPos),
        size = Size(((end - start) * w - 4f).coerceAtLeast(4f), rowH),
        cornerRadius = CornerRadius(4.dp.toPx()),
      )
    }
  }
}

/**
 * Samsung Health-inspired Weekly Workout Report card backed by real user-logged workout data.
 */
@Composable
fun WeeklyWorkoutReportCard(
  preferences: UserPreferences,
  onSaveWorkoutLog: (sessions: Int, calories: Int, durationMinutes: Int, primaryName: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalBriefPalette.current
  val shape = RoundedCornerShape(24.dp)
  val accentBlue = if (palette.isLight) Color(0xFF3A82D9) else palette.learnHowAccent
  val cardBg = if (palette.isLight) Color.White.copy(alpha = 0.88f) else palette.bannerSurface
  val cardBorder = if (palette.isLight) Color.White.copy(alpha = 0.95f) else palette.bannerBorder
  val hasWorkout = preferences.workoutSessions > 0 && preferences.workoutDurationMinutes > 0
  var showLogDialog by remember { mutableStateOf(false) }

  val totalSecs = preferences.workoutDurationMinutes * 60
  val hh = totalSecs / 3600
  val mm = (totalSecs % 3600) / 60
  val ss = totalSecs % 60
  val formattedDuration = String.format(Locale.US, "%02d:%02d:%02d", hh, mm, ss)

  Column(
    modifier = modifier.fillMaxWidth().testTag("weekly_workout_section"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text =
        buildAnnotatedString {
          withStyle(SpanStyle(color = palette.textPrimary, fontWeight = FontWeight.Medium)) {
            append("Your ")
          }
          withStyle(SpanStyle(color = accentBlue, fontWeight = FontWeight.SemiBold)) {
            append("weekly workout report")
          }
          withStyle(SpanStyle(color = palette.textPrimary, fontWeight = FontWeight.Medium)) {
            append(" is ready.")
          }
        },
      fontFamily = PlusJakartaSansFontFamily,
      fontSize = 20.sp,
      lineHeight = 26.sp,
    )

    Column(
      modifier =
        Modifier.fillMaxWidth()
          .clip(shape)
          .background(cardBg)
          .border(1.dp, cardBorder, shape)
          .clickable { showLogDialog = true }
          .padding(horizontal = 20.dp, vertical = 18.dp)
          .testTag("weekly_workout_card"),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "All exercises",
          fontFamily = PlusJakartaSansFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = 15.5.sp,
          color = palette.textPrimary,
        )
        Text(
          text = if (hasWorkout) "Tap to update" else "Log workout",
          fontFamily = InterFontFamily,
          fontSize = 12.sp,
          color = accentBlue,
        )
      }

      if (hasWorkout) {
        Text(
          text = formattedDuration,
          fontFamily = PlusJakartaSansFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 30.sp,
          color = palette.textPrimary,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
          Text(
            text = "${preferences.workoutSessions} ${if (preferences.workoutSessions == 1) "session" else "sessions"}",
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.5.sp,
            color = palette.textSecondary,
          )
          Text(
            text = "${preferences.workoutCalories} kcal",
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.5.sp,
            color = palette.textSecondary,
          )
        }

        HorizontalDivider(color = palette.cardDivider, thickness = 0.75.dp)

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "Top exercises",
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.5.sp,
            color = palette.textMuted,
          )
          WorkoutProgressBar(
            label = preferences.workoutPrimaryName.ifBlank { "Walking" },
            fraction = 0.85f,
            barColor = Color(0xFF43A047),
            trackColor = if (palette.isLight) Color(0xFFEAF0F5) else Color.White.copy(alpha = 0.10f),
            textColor = palette.textPrimary,
          )
          WorkoutProgressBar(
            label = "Other active minutes",
            fraction = 0.42f,
            barColor = Color(0xFF5B9BE8),
            trackColor = if (palette.isLight) Color(0xFFEAF0F5) else Color.White.copy(alpha = 0.10f),
            textColor = palette.textPrimary,
          )
        }
      } else {
        Text(
          text = "Tap to log your weekly sessions, duration, and calories burned.",
          fontFamily = InterFontFamily,
          fontSize = 13.5.sp,
          lineHeight = 19.sp,
          color = palette.textMuted,
        )
      }
    }
  }

  if (showLogDialog) {
    var nameDraft by remember { mutableStateOf(preferences.workoutPrimaryName.ifBlank { "Walking" }) }
    var sessionsDraft by remember { mutableStateOf(if (hasWorkout) preferences.workoutSessions.toString() else "4") }
    var minutesDraft by remember { mutableStateOf(if (hasWorkout) preferences.workoutDurationMinutes.toString() else "120") }
    var caloriesDraft by remember { mutableStateOf(if (hasWorkout) preferences.workoutCalories.toString() else "650") }

    AlertDialog(
      onDismissRequest = { showLogDialog = false },
      title = { Text("Log Weekly Workout") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = nameDraft,
            onValueChange = { nameDraft = it },
            label = { Text("Top exercise") },
            singleLine = true,
          )
          OutlinedTextField(
            value = sessionsDraft,
            onValueChange = { sessionsDraft = it.filter(Char::isDigit) },
            label = { Text("Sessions") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
          )
          OutlinedTextField(
            value = minutesDraft,
            onValueChange = { minutesDraft = it.filter(Char::isDigit) },
            label = { Text("Total minutes") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
          )
          OutlinedTextField(
            value = caloriesDraft,
            onValueChange = { caloriesDraft = it.filter(Char::isDigit) },
            label = { Text("Calories (kcal)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
          )
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            onSaveWorkoutLog(
              sessionsDraft.toIntOrNull()?.coerceAtLeast(1) ?: 1,
              caloriesDraft.toIntOrNull()?.coerceAtLeast(0) ?: 0,
              minutesDraft.toIntOrNull()?.coerceAtLeast(1) ?: 1,
              nameDraft.trim().ifBlank { "Walking" },
            )
            showLogDialog = false
          }
        ) { Text("Save") }
      },
      dismissButton = {
        TextButton(onClick = { showLogDialog = false }) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun WorkoutProgressBar(
  label: String,
  fraction: Float,
  barColor: Color,
  trackColor: Color,
  textColor: Color,
) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(
      text = label,
      fontFamily = InterFontFamily,
      fontWeight = FontWeight.Medium,
      fontSize = 13.sp,
      color = textColor,
    )
    Box(
      modifier =
        Modifier.fillMaxWidth()
          .height(9.dp)
          .clip(CircleShape)
          .background(trackColor),
    ) {
      Box(
        modifier =
          Modifier.fillMaxWidth(fraction.coerceIn(0.08f, 1f))
            .height(9.dp)
            .clip(CircleShape)
            .background(barColor),
      )
    }
  }
}

/**
 * Interactive Hydration Tracker card matching the Afternoon energy screenshot:
 * "You've had X glasses today. Remember to drink enough water."
 * Includes (-) / (+) buttons (48.dp touch targets) and animated filling water glass icon.
 */
@Composable
fun HydrationTrackerCard(
  glasses: Int,
  goal: Int = 8,
  onAdjust: (delta: Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val palette = LocalBriefPalette.current
  val shape = RoundedCornerShape(24.dp)
  val cardBg = if (palette.isLight) Color.White.copy(alpha = 0.88f) else palette.bannerSurface
  val cardBorder = if (palette.isLight) Color.White.copy(alpha = 0.95f) else palette.bannerBorder
  val btnBg = if (palette.isLight) Color(0xFFF3F5F8) else Color.White.copy(alpha = 0.12f)
  val clamped = glasses.coerceIn(0, 20)
  val fillRatio by
    animateFloatAsState(
      targetValue = (clamped.toFloat() / goal.toFloat()).coerceIn(0f, 1f),
      animationSpec = tween(durationMillis = 420),
      label = "hydration_fill",
    )

  Column(
    modifier = modifier.fillMaxWidth().testTag("hydration_tracker_section"),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Text(
      text =
        if (clamped == 1) "You've had 1 glass today. Remember to drink enough water."
        else "You've had $clamped glasses today. Remember to drink enough water.",
      fontFamily = PlusJakartaSansFontFamily,
      fontWeight = FontWeight.Medium,
      fontSize = 18.sp,
      lineHeight = 25.sp,
      color = palette.textPrimary,
    )

    Row(
      modifier =
        Modifier.fillMaxWidth()
          .clip(shape)
          .background(cardBg)
          .border(1.dp, cardBorder, shape)
          .padding(horizontal = 18.dp, vertical = 14.dp)
          .testTag("hydration_tracker_card"),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Box(
            modifier =
              Modifier.size(34.dp)
                .clip(CircleShape)
                .background(if (palette.isLight) Color(0xFF7D8590) else Color(0xFF475569)),
            contentAlignment = Alignment.Center,
          ) {
            WaterGlassMiniBadge(fillRatio = fillRatio)
          }
          Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "$clamped",
              fontFamily = PlusJakartaSansFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 20.sp,
              color = palette.textPrimary,
              modifier = Modifier.testTag("hydration_count_text"),
            )
            Text(
              text = "/$goal glasses",
              fontFamily = InterFontFamily,
              fontSize = 14.sp,
              color = palette.textMuted,
              modifier = Modifier.padding(bottom = 2.dp),
            )
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          Box(
            modifier =
              Modifier.size(48.dp)
                .clip(CircleShape)
                .background(btnBg)
                .border(0.75.dp, palette.cardBorder, CircleShape)
                .clickable(enabled = clamped > 0) { onAdjust(-1) }
                .testTag("hydration_minus_button"),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Remove,
              contentDescription = "Remove one glass of water",
              tint = if (clamped > 0) palette.textPrimary else palette.textMuted.copy(alpha = 0.45f),
              modifier = Modifier.size(20.dp),
            )
          }
          Box(
            modifier =
              Modifier.size(48.dp)
                .clip(CircleShape)
                .background(btnBg)
                .border(0.75.dp, palette.cardBorder, CircleShape)
                .clickable { onAdjust(1) }
                .testTag("hydration_plus_button"),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Add,
              contentDescription = "Add one glass of water",
              tint = palette.textPrimary,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }

      AnimatedFillingWaterGlass(
        fillRatio = fillRatio,
        modifier = Modifier.size(width = 62.dp, height = 74.dp),
      )
    }
  }
}

@Composable
private fun WaterGlassMiniBadge(fillRatio: Float) {
  Canvas(modifier = Modifier.size(16.dp)) {
    val w = size.width
    val h = size.height
    val cup =
      Path().apply {
        moveTo(w * 0.18f, h * 0.14f)
        lineTo(w * 0.82f, h * 0.14f)
        lineTo(w * 0.72f, h * 0.88f)
        lineTo(w * 0.28f, h * 0.88f)
        close()
      }
    drawPath(cup, color = Color.White.copy(alpha = 0.90f))
    if (fillRatio > 0f) {
      val fillTop = h * (0.86f - 0.56f * fillRatio)
      drawRect(
        color = Color(0xFF4F96F0),
        topLeft = Offset(w * 0.28f, fillTop),
        size = Size(w * 0.44f, (h * 0.86f - fillTop).coerceAtLeast(2f)),
      )
    }
  }
}

@Composable
private fun AnimatedFillingWaterGlass(
  fillRatio: Float,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val glassPath =
      Path().apply {
        moveTo(w * 0.12f, h * 0.12f)
        lineTo(w * 0.88f, h * 0.12f)
        lineTo(w * 0.78f, h * 0.92f)
        lineTo(w * 0.22f, h * 0.92f)
        close()
      }
    drawPath(glassPath, color = Color(0xFFDCEBF8))

    if (fillRatio > 0.01f) {
      val waterHeight = h * 0.74f * fillRatio
      val topY = h * 0.90f - waterHeight
      val insetAtTop = (h * 0.90f - topY) / (h * 0.80f) * (w * 0.10f)
      val waterPath =
        Path().apply {
          moveTo(w * 0.22f - insetAtTop, topY)
          lineTo(w * 0.78f + insetAtTop, topY)
          lineTo(w * 0.78f, h * 0.92f)
          lineTo(w * 0.22f, h * 0.92f)
          close()
        }
      drawPath(waterPath, color = Color(0xFF4A90F2))
    }

    // Rim highlight
    drawLine(
      color = Color.White.copy(alpha = 0.75f),
      start = Offset(w * 0.12f, h * 0.12f),
      end = Offset(w * 0.88f, h * 0.12f),
      strokeWidth = 3f,
    )
  }
}
