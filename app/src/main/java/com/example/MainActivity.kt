package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.BriefTimePeriod
import com.example.data.model.SpecialBriefMode
import com.example.data.model.WeatherGlyph
import com.example.data.model.WeatherUiState
import com.example.domain.AppLocale
import com.example.domain.BriefingGenerator
import com.example.domain.WeatherCodeMapper
import com.example.domain.localizedDisplayLabel
import com.example.notification.NowBarNotificationHelper
import com.example.ui.components.AmbientBriefBackground
import com.example.ui.components.OpeningRevealScreen
import com.example.ui.screen.NowBriefScreen
import com.example.ui.screen.StarterOnboardingScreen
import com.example.ui.theme.NowBriefTheme
import com.example.ui.viewmodel.BriefFlowStep
import com.example.ui.viewmodel.NowBriefViewModel
import java.util.Calendar

class MainActivity : ComponentActivity() {

  companion object {
    const val EXTRA_LAUNCH_FROM_WIDGET = "com.example.EXTRA_LAUNCH_FROM_WIDGET"
    const val ACTION_OPEN_FROM_WIDGET = "com.example.ACTION_OPEN_FROM_WIDGET"
    const val EXTRA_OPEN_WEEKEND_INSIGHTS = "com.example.EXTRA_OPEN_WEEKEND_INSIGHTS"
    const val ACTION_OPEN_WEEKEND_INSIGHTS = "com.example.ACTION_OPEN_WEEKEND_INSIGHTS"
  }

  private val viewModel: NowBriefViewModel by viewModels()
  private var isInitialActivityStart: Boolean = true
  private var skipNextOnStartForeground: Boolean = false
  private val openWeekendInsightsRequest = mutableStateOf(false)

  override fun onStart() {
    super.onStart()
    if (isInitialActivityStart) {
      isInitialActivityStart = false
    } else if (skipNextOnStartForeground) {
      skipNextOnStartForeground = false
    } else {
      viewModel.onAppForegrounded()
    }
  }

  override fun onConfigurationChanged(newConfig: android.content.res.Configuration) {
    super.onConfigurationChanged(newConfig)
  }

  override fun onStop() {
    super.onStop()
    if (!isChangingConfigurations) {
      viewModel.onAppBackgrounded()
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    val launchedWeekendInsights =
      intent.action == ACTION_OPEN_WEEKEND_INSIGHTS ||
        intent.getBooleanExtra(EXTRA_OPEN_WEEKEND_INSIGHTS, false)
    val launchedFromWidget =
      intent.action == ACTION_OPEN_FROM_WIDGET ||
        intent.getBooleanExtra(EXTRA_LAUNCH_FROM_WIDGET, false)
    if (launchedWeekendInsights) {
      intent.removeExtra(EXTRA_OPEN_WEEKEND_INSIGHTS)
      intent.action = null
      skipNextOnStartForeground = true
      openWeekendInsightsRequest.value = true
      viewModel.openWelcomeFromWidget()
    } else if (launchedFromWidget) {
      intent.removeExtra(EXTRA_LAUNCH_FROM_WIDGET)
      intent.action = null
      skipNextOnStartForeground = true
      viewModel.openWelcomeFromWidget()
    } else {
      val launchedFromNowBar =
        intent.getBooleanExtra(NowBarNotificationHelper.EXTRA_FROM_NOW_BAR, false)
      if (launchedFromNowBar && viewModel.preferences.value.expandWithoutUnlocking) {
        applyLockScreenMode(true)
      }
      viewModel.onAppForegrounded(forceReopenGenerate = true)
    }
  }

  private fun applyLockScreenMode(showWhenLocked: Boolean) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
      setShowWhenLocked(showWhenLocked)
      setTurnScreenOn(showWhenLocked)
    } else {
      @Suppress("DEPRECATION")
      if (showWhenLocked) {
        window.addFlags(
          WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        )
      } else {
        window.clearFlags(
          WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
            WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
        )
      }
    }
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    val launchedWeekendInsights =
      intent?.action == ACTION_OPEN_WEEKEND_INSIGHTS ||
        intent?.getBooleanExtra(EXTRA_OPEN_WEEKEND_INSIGHTS, false) == true
    val launchedFromWidget =
      intent?.action == ACTION_OPEN_FROM_WIDGET ||
        intent?.getBooleanExtra(EXTRA_LAUNCH_FROM_WIDGET, false) == true
    if (launchedWeekendInsights) {
      intent?.removeExtra(EXTRA_OPEN_WEEKEND_INSIGHTS)
      intent?.action = null
      openWeekendInsightsRequest.value = true
      viewModel.openWelcomeFromWidget()
    } else if (launchedFromWidget) {
      intent?.removeExtra(EXTRA_LAUNCH_FROM_WIDGET)
      intent?.action = null
      viewModel.openWelcomeFromWidget()
    }
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
    )

    setContent {
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()
      val preferences by viewModel.preferences.collectAsStateWithLifecycle()
      val activeLocation by viewModel.activeLocation.collectAsStateWithLifecycle()
      val flowStep by viewModel.flowStep.collectAsStateWithLifecycle()
      val context = LocalContext.current

      val currentBriefState by viewModel.currentBriefState.collectAsStateWithLifecycle()
      val activeTimeBlock =
        when (val state = uiState) {
          is WeatherUiState.Ready -> state.brief.timeBlock
          else -> currentBriefState
        }
      val activePeriod = activeTimeBlock.period
      val activeIsRaining = (uiState as? WeatherUiState.Ready)?.brief?.isRaining ?: false
      val activeSpecialMode =
        (uiState as? WeatherUiState.Ready)?.brief?.specialMode ?: SpecialBriefMode.STANDARD



      val starterGlyph =
        when (val state = uiState) {
          is WeatherUiState.Ready ->
            WeatherCodeMapper.mapToGlyph(
              state.forecast.currentWeatherCode,
              state.forecast.currentIsDay,
              state.forecast.currentLocalHour,
            )
          else ->
            if (activePeriod == BriefTimePeriod.NIGHT) WeatherGlyph.PARTLY_CLOUDY_NIGHT
            else WeatherGlyph.CLOUDY
        }

      val permissionLauncher =
        rememberLauncherForActivityResult(
          contract = ActivityResultContracts.RequestMultiplePermissions()
        ) { results ->
          val granted =
            results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
              results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
          if (granted) {
            viewModel.useCurrentGpsLocation()
          } else {
            viewModel.notifyLocationPermissionDenied()
          }
        }

      NowBriefTheme(
        period = activePeriod,
        timeBlock = activeTimeBlock,
        isRaining = activeIsRaining,
        specialMode = activeSpecialMode,
      ) {
        AnimatedContent(
          targetState = flowStep,
          transitionSpec = {
            (fadeIn(tween(420)) + scaleIn(initialScale = 0.98f, animationSpec = tween(420))) togetherWith
              fadeOut(tween(300))
          },
          label = "now_brief_flow_step",
        ) { step ->
          when (step) {
            BriefFlowStep.INITIALIZING,
            BriefFlowStep.PREPARING,
            BriefFlowStep.MAIN -> {
              NowBriefScreen(
                viewModel = viewModel,
                openWeekendInsights = openWeekendInsightsRequest.value,
                onWeekendInsightsHandled = { openWeekendInsightsRequest.value = false },
                onRequestLocationPermission = {
                  val hasFine =
                    ContextCompat.checkSelfPermission(
                      context,
                      Manifest.permission.ACCESS_FINE_LOCATION,
                    ) == PackageManager.PERMISSION_GRANTED
                  val hasCoarse =
                    ContextCompat.checkSelfPermission(
                      context,
                      Manifest.permission.ACCESS_COARSE_LOCATION,
                    ) == PackageManager.PERMISSION_GRANTED
                  if (hasFine || hasCoarse) {
                    viewModel.useCurrentGpsLocation()
                  } else {
                    viewModel.suppressNextReopenGeneration()
                    permissionLauncher.launch(
                      arrayOf(
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                        Manifest.permission.ACCESS_FINE_LOCATION,
                      )
                    )
                  }
                },
              )
            }
            BriefFlowStep.STARTER -> {
              StarterOnboardingScreen(
                period = activePeriod,
                userName = preferences.userName,
                weatherGlyph = starterGlyph,
                onStartNowBrief = { viewModel.startNowBrief() },
              )
            }
          }
        }
      }
    }
  }
}
