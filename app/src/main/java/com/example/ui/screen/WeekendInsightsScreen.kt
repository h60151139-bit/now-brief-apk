package com.example.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ComposedBrief
import com.example.data.model.UserPreferences
import com.example.data.model.WeatherForecast
import com.example.ui.components.AmbientBriefBackground
import com.example.ui.components.GlowingSweepTitle
import com.example.ui.components.MemoriesBriefCard
import com.example.ui.components.SpotifyCardMood
import com.example.ui.components.SpotifyPlaylistCard
import com.example.ui.components.VoiceBriefReadoutButton
import com.example.ui.components.WeekendPrecipitationCard
import com.example.ui.components.WeeklyDrivingReportCard
import com.example.ui.components.WeeklyWorkoutReportCard
import com.example.ui.theme.LocalBriefPalette
import com.example.ui.theme.PlusJakartaSansFontFamily

/**
 * Dedicated Weekend insights briefing screen matching Samsung Now brief's calm minimal layout.
 * Accessible anytime from the main Now brief screen (and automatically featured on weekends).
 */
@Composable
fun WeekendInsightsPage(
  forecast: WeatherForecast,
  brief: ComposedBrief,
  preferences: UserPreferences,
  autoMemoryPhotoUri: String,
  lastMonthDateRange: String,
  onSaveDrivingReport: (trips: Int, distanceKm: Double, durationMinutes: Int, style: String) -> Unit,
  onSaveWorkoutLog: (sessions: Int, calories: Int, durationMinutes: Int, primaryName: String) -> Unit,
  onOpenMemoryStory: () -> Unit,
  onOpenSettings: () -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)

  val palette = LocalBriefPalette.current
  val shimmerClock = remember { Animatable(0f) }

  LaunchedEffect(Unit) {
    shimmerClock.snapTo(0f)
    shimmerClock.animateTo(
      targetValue = 1750f,
      animationSpec = tween(durationMillis = 1500, easing = LinearEasing),
    )
  }

  val shimmerMs = shimmerClock.value
  val title = stringResource(R.string.weekend_insights_title)
  val subtitle = stringResource(R.string.weekend_insights_subtitle)
  val playlistName = if (brief.isRaining) "Rainy Weekend Drive" else "Weekend Road Trip Mix"
  val readoutScript =
    remember(title, subtitle, brief.summary, playlistName) {
      "$title. $subtitle ${brief.summary} Suggested drive playlist: $playlistName."
    }

  AmbientBriefBackground(modifier = Modifier.fillMaxSize()) {
    Column(
      modifier =
        Modifier.fillMaxSize()
          .statusBarsPadding()
          .navigationBarsPadding()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
        verticalArrangement = Arrangement.Top,
      ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Top navigation row with back arrow and optional audio readout button
        Row(
          modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = onBack,
            modifier =
              Modifier.size(48.dp)
                .clip(CircleShape)
                .background(palette.cardSurface)
                .border(1.dp, palette.cardBorder, CircleShape)
                .testTag("weekend_insights_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
              contentDescription = stringResource(R.string.cd_back),
              tint = palette.textPrimary,
            )
          }

          if (preferences.showAudioBriefButton) {
            VoiceBriefReadoutButton(briefingText = readoutScript)
          }
        }

        Spacer(modifier = Modifier.height(18.dp))

        GlowingSweepTitle(
          text = title,
          revealMs = shimmerMs,
          style = MaterialTheme.typography.displayLarge,
          startOffsetMs = 0f,
          settleStartMs = 820f,
          settleEndMs = 1360f,
          settledColor = palette.textPrimary,
          modifier = Modifier.testTag("weekend_insights_title"),
        )

        Spacer(modifier = Modifier.height(6.dp))

        GlowingSweepTitle(
          text = subtitle,
          revealMs = shimmerMs,
          style = MaterialTheme.typography.headlineSmall,
          startOffsetMs = 140f,
          settleStartMs = 960f,
          settleEndMs = 1480f,
          settledColor = palette.textSecondary,
          modifier = Modifier.testTag("weekend_insights_subtitle"),
        )

        Spacer(modifier = Modifier.height(22.dp))

        WeeklyDrivingReportCard(
          preferences = preferences,
          currentLocalIsoDate = forecast.currentLocalIsoTime,
          onSaveDrivingReport = onSaveDrivingReport,
        )

        Spacer(modifier = Modifier.height(22.dp))

        GlowingSweepTitle(
          text = brief.summary,
          revealMs = shimmerMs,
          style = MaterialTheme.typography.bodyLarge,
          startOffsetMs = 240f,
          settleStartMs = 1080f,
          settleEndMs = 1620f,
          settledColor = palette.textSecondary.copy(alpha = 0.90f),
          modifier = Modifier.testTag("weekend_weather_summary"),
        )

        Spacer(modifier = Modifier.height(12.dp))

        WeekendPrecipitationCard(
          forecast = forecast,
          clockFormat = preferences.clockFormat,
        )

        if (preferences.showWeeklyWorkout) {
          Spacer(modifier = Modifier.height(24.dp))
          WeeklyWorkoutReportCard(
            preferences = preferences,
            onSaveWorkoutLog = onSaveWorkoutLog,
          )
        }

        if (preferences.showMemories) {
          Spacer(modifier = Modifier.height(24.dp))
          MemoriesBriefCard(
            photoUri = autoMemoryPhotoUri,
            dateRangeLabel = lastMonthDateRange,
            headlineText = stringResource(R.string.memories_section_headline),
            onOpenStory = onOpenMemoryStory,
          )
        }

        Spacer(modifier = Modifier.height(24.dp))

        SpotifyPlaylistCard(
          playlistName = playlistName,
          mood = SpotifyCardMood.WEEKEND_DRIVE,
        )

        Spacer(modifier = Modifier.height(28.dp))

        Row(
          modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier =
              Modifier.heightIn(min = 48.dp)
                .clip(CircleShape)
                .background(palette.cardSurface)
                .border(1.dp, palette.cardBorder, CircleShape)
                .clickable(
                  interactionSource = remember { MutableInteractionSource() },
                  indication = ripple(bounded = true, color = palette.rippleColor),
                  onClick = onBack,
                )
                .padding(horizontal = 18.dp, vertical = 12.dp)
                .testTag("weekend_return_main_pill"),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = stringResource(R.string.weekend_insights_back),
              fontFamily = PlusJakartaSansFontFamily,
              fontWeight = FontWeight.Medium,
              fontSize = 13.5.sp,
              color = palette.textPrimary,
            )
          }

          IconButton(
            onClick = onOpenSettings,
            modifier =
              Modifier.size(48.dp)
                .clip(CircleShape)
                .background(palette.cardSurface)
                .border(1.dp, palette.cardBorder, CircleShape)
                .testTag("weekend_settings_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Settings,
              contentDescription = stringResource(R.string.cd_brief_settings),
              tint = palette.textPrimary,
            )
          }
        }
      }
    }
  }
}
