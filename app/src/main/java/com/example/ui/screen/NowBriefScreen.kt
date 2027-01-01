package com.example.ui.screen

import android.Manifest
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PriorityHigh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.calendar.CalendarEventReader
import com.example.data.model.BriefTimeBlock
import com.example.data.model.BriefTimePeriod
import com.example.data.model.CustomBriefCard
import com.example.data.model.CustomCardSubject
import com.example.data.model.LocationInfo
import com.example.data.model.SpecialBriefMode
import com.example.data.model.WeatherUiState
import com.example.domain.AppLocale
import com.example.domain.BriefingGenerator
import com.example.domain.CustomCardStrings
import com.example.domain.MorningClockHelper
import com.example.domain.localizedDisplayLabel
import com.example.domain.localizedName
import com.example.ui.components.AmbientBriefBackground
import com.example.ui.components.BriefInfoSheet
import com.example.ui.components.BriefingGenerateGifAnimation
import com.example.ui.components.DailyNewsBriefCard
import com.example.ui.components.EnergyScoreCard
import com.example.ui.components.GeneratedCustomBriefCard
import com.example.ui.components.GlowingSweepTitle
import com.example.ui.components.HomeSecurityCard
import com.example.ui.components.HourlyBriefCard
import com.example.ui.components.HydrationTrackerCard
import com.example.ui.components.LocationSelectorSheet
import com.example.ui.components.MemoriesBriefCard
import com.example.ui.components.MemoryStoryDialog
import com.example.ui.components.MorningAlarmCard
import com.example.ui.components.OpeningRevealBackdrop
import com.example.ui.components.ParkingSpotCard
import com.example.ui.components.SevereWeatherAlertSection
import com.example.ui.components.SleepEnvironmentCard
import com.example.ui.components.SleepScoreCard
import com.example.ui.components.SpotifyCardMood
import com.example.ui.components.SpotifyPlaylistCard
import com.example.ui.components.ThreeStarSparkleLogo
import com.example.ui.components.TomorrowEventsCard
import com.example.ui.components.VoiceBriefReadoutButton
import com.example.ui.components.WeekendPrecipitationCard
import com.example.ui.components.WeeklyDrivingReportCard
import com.example.ui.components.WeeklyWorkoutReportCard
import com.example.ui.components.YouTubeShortsBriefCard
import com.example.ui.components.cascadeReveal
import com.example.ui.components.computeLastMonthDateRange
import com.example.ui.components.resolveAutoMemoryStory
import com.example.ui.components.revealHeadlineForPeriod
import com.example.ui.components.revealSegment
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.LocalBriefPalette
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.viewmodel.NowBriefViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class BriefRoute {
  MAIN,
  WEEKEND_INSIGHTS,
  SETTINGS,
  CONTENT_TO_INCLUDE,
  CUSTOM_CARDS_LIST,
  CUSTOM_CARD_LIMITS,
  CREATE_CUSTOM_CARD,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowBriefScreen(
  viewModel: NowBriefViewModel,
  onRequestLocationPermission: () -> Unit,
  openWeekendInsights: Boolean = false,
  onWeekendInsightsHandled: () -> Unit = {},
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val preferences by viewModel.preferences.collectAsStateWithLifecycle()
  val activeLocation by viewModel.activeLocation.collectAsStateWithLifecycle()
  val savedLocations by viewModel.savedLocations.collectAsStateWithLifecycle()
  val events by viewModel.events.collectAsStateWithLifecycle()
  val hasCalendarPermission by viewModel.hasCalendarPermission.collectAsStateWithLifecycle()
  val customCards by viewModel.customCards.collectAsStateWithLifecycle()
  val morningAlarm by viewModel.morningAlarm.collectAsStateWithLifecycle()
  val weatherAlerts by viewModel.weatherAlerts.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
  val isSearching by viewModel.isSearching.collectAsStateWithLifecycle()
  val isLocatingGps by viewModel.isLocatingGps.collectAsStateWithLifecycle()
  val selectedHourIndex by viewModel.selectedHourIndex.collectAsStateWithLifecycle()
  val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
  val currentBriefState by viewModel.currentBriefState.collectAsStateWithLifecycle()

  var activeRoute by remember { mutableStateOf(if (openWeekendInsights) BriefRoute.WEEKEND_INSIGHTS else BriefRoute.MAIN) }
  var editingCustomCard by remember { mutableStateOf<CustomBriefCard?>(null) }
  var limitsReturnRoute by remember { mutableStateOf(BriefRoute.CUSTOM_CARDS_LIST) }
  var wizardCancelRoute by remember { mutableStateOf(BriefRoute.CUSTOM_CARDS_LIST) }

  LaunchedEffect(openWeekendInsights) {
    if (openWeekendInsights) {
      activeRoute = BriefRoute.WEEKEND_INSIGHTS
      onWeekendInsightsHandled()
    }
  }

  var showLocationsSheet by rememberSaveable { mutableStateOf(false) }
  var showInfoSheet by rememberSaveable { mutableStateOf(false) }
  var showMemoryStory by rememberSaveable { mutableStateOf(false) }

  val snackbarHostState = remember { SnackbarHostState() }
  val palette = LocalBriefPalette.current
  val context = LocalContext.current
  val isArabic = AppLocale.isArabic(context)
  val headingFont = if (isArabic) FontFamily.SansSerif else PlusJakartaSansFontFamily
  val bodyFont = if (isArabic) FontFamily.SansSerif else InterFontFamily
  val lifecycleOwner = LocalLifecycleOwner.current
  val lastMonthDateRange = remember(isArabic) { computeLastMonthDateRange() }

  DisposableEffect(lifecycleOwner) {
    val observer =
      LifecycleEventObserver { _, event ->
        if (event == Lifecycle.Event.ON_RESUME) {
          viewModel.refreshMorningAlarm()
          viewModel.refreshCalendarEvents()
        }
      }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  val calendarPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      viewModel.onCalendarPermissionResult(granted)
    }

  val autoMemorySlides by
    produceState(
      initialValue = emptyList<com.example.ui.components.MemoryStorySlide>(),
      preferences.memoryPhotoUri,
      context,
    ) {
      value =
        withContext(Dispatchers.IO) {
          resolveAutoMemoryStory(context = context, savedUri = preferences.memoryPhotoUri)
        }
    }
  val autoMemoryPhotoUri = autoMemorySlides.firstOrNull()?.uri.orEmpty()

  LaunchedEffect(snackbarMessage) {
    val msg = snackbarMessage
    if (msg != null) {
      snackbarHostState.showSnackbar(msg)
      viewModel.consumeSnackbar()
    }
  }

  val readyTimeBlock =
    (uiState as? WeatherUiState.Ready)?.brief?.timeBlock ?: currentBriefState
  val isReady = uiState is WeatherUiState.Ready
  // Card reveal runs once on initial load; stays at full visibility on reopen so cards never vanish to blank
  val revealClock = remember { Animatable(1750f) }
  // Glossy yellow shimmer sweep plays across the header words on open/reopen
  val shimmerClock = remember { Animatable(0f) }
  var openGenerationTrigger by remember { mutableStateOf(0) }
  var hasPlayedInitialEntrance by remember { mutableStateOf(false) }
  var showMainHeaderLogo by remember { mutableStateOf(true) }

  DisposableEffect(lifecycleOwner) {
    var wasStopped = false
    val observer =
      LifecycleEventObserver { _, event ->
        when (event) {
          Lifecycle.Event.ON_STOP -> wasStopped = true
          Lifecycle.Event.ON_START -> {
            if (wasStopped) {
              wasStopped = false
              openGenerationTrigger++
            }
          }
          else -> Unit
        }
      }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  LaunchedEffect(isReady, openGenerationTrigger) {
    if (isReady) {
      if (!hasPlayedInitialEntrance) {
        hasPlayedInitialEntrance = true
        revealClock.snapTo(1750f)
      }
      showMainHeaderLogo = true
      shimmerClock.snapTo(0f)
      shimmerClock.animateTo(
        targetValue = 1750f,
        animationSpec = tween(durationMillis = 1500, easing = LinearEasing),
      )
    }
  }

  LaunchedEffect(isReady, openGenerationTrigger) {
    if (isReady) {
      showMainHeaderLogo = true
      delay(4_000)
      showMainHeaderLogo = false
    }
  }
  val revealMs = revealClock.value
  val shimmerMs = shimmerClock.value

  AnimatedContent(
    targetState = activeRoute,
    transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
    label = "now_brief_route_transition",
  ) { route ->
    when (route) {
      BriefRoute.SETTINGS -> {
        NowBriefSettingsPage(
          preferences = preferences,
          customCardsCount = customCards.size,
          onOpenContentToInclude = { activeRoute = BriefRoute.CONTENT_TO_INCLUDE },
          onOpenCustomCards = { activeRoute = BriefRoute.CUSTOM_CARDS_LIST },
          onToggleAudioBriefButton = viewModel::setShowAudioBriefButton,
          onToggleAllowHealthData = viewModel::setAllowHealthData,
          onBack = { activeRoute = BriefRoute.MAIN },
        )
      }
      BriefRoute.CONTENT_TO_INCLUDE -> {
        ContentToIncludePage(
          preferences = preferences,
          onSetUserName = viewModel::setUserName,
          onSetTemperatureUnit = viewModel::setTemperatureUnit,
          onSetWindUnit = viewModel::setWindUnit,
          onSetThemeOverride = viewModel::setThemeOverride,
          onSetClockFormat = viewModel::setClockFormat,
          onTogglePrimaryTip = viewModel::setShowPrimaryTip,
          onToggleTempTrendTip = viewModel::setShowTempTrendTip,
          onToggleHourTapDetail = viewModel::setShowHourlyDetailOnTap,
          onToggleShowLocationPin = viewModel::setShowLocationPin,
          onToggleMorningAlarmCard = viewModel::setShowMorningAlarmCard,
          onToggleContentKey = viewModel::setContentToggle,
          onSaveParkingSpot = viewModel::saveCurrentParkingSpot,
          onClearParkingSpot = viewModel::clearParkingSpot,
          onRefreshNow = viewModel::refreshCurrentLocation,
          onClearCache = viewModel::clearOfflineCache,
          onPreviewStarter = {
            activeRoute = BriefRoute.MAIN
            viewModel.returnToStarter()
          },
          onBack = { activeRoute = BriefRoute.SETTINGS },
        )
      }
      BriefRoute.CUSTOM_CARDS_LIST -> {
        CustomCardsListScreen(
          customCards = customCards,
          onAddCard = {
            editingCustomCard = null
            wizardCancelRoute = BriefRoute.CUSTOM_CARDS_LIST
            activeRoute = BriefRoute.CREATE_CUSTOM_CARD
          },
          onEditCard = { card ->
            editingCustomCard = card
            wizardCancelRoute = BriefRoute.CUSTOM_CARDS_LIST
            activeRoute = BriefRoute.CREATE_CUSTOM_CARD
          },
          onDeleteCard = viewModel::deleteCustomCard,
          onOpenLimits = {
            limitsReturnRoute = BriefRoute.CUSTOM_CARDS_LIST
            activeRoute = BriefRoute.CUSTOM_CARD_LIMITS
          },
          onBack = { activeRoute = BriefRoute.SETTINGS },
        )
      }
      BriefRoute.CUSTOM_CARD_LIMITS -> {
        CustomCardLimitsScreen(
          onBack = { activeRoute = limitsReturnRoute },
        )
      }
      BriefRoute.CREATE_CUSTOM_CARD -> {
        val readyForecast = (uiState as? WeatherUiState.Ready)?.forecast
        CreateCustomCardWizardScreen(
          editingCard = editingCustomCard,
          forecast = readyForecast,
          weatherAlerts = weatherAlerts,
          preferences = preferences,
          events = events,
          onOpenLimits = {
            limitsReturnRoute = BriefRoute.CREATE_CUSTOM_CARD
            activeRoute = BriefRoute.CUSTOM_CARD_LIMITS
          },
          onSaveCard = { savedCard ->
            viewModel.saveCustomCard(savedCard)
            editingCustomCard = null
            activeRoute = BriefRoute.MAIN
          },
          onCancel = {
            editingCustomCard = null
            activeRoute = wizardCancelRoute
          },
        )
      }
      BriefRoute.WEEKEND_INSIGHTS -> {
        val readyState = uiState as? WeatherUiState.Ready
        if (readyState != null) {
          WeekendInsightsPage(
            forecast = readyState.forecast,
            brief = readyState.brief,
            preferences = preferences,
            autoMemoryPhotoUri = autoMemoryPhotoUri,
            lastMonthDateRange = lastMonthDateRange,
            onSaveDrivingReport = viewModel::saveDrivingReport,
            onSaveWorkoutLog = viewModel::saveWorkoutLog,
            onOpenMemoryStory = { showMemoryStory = true },
            onOpenSettings = { activeRoute = BriefRoute.SETTINGS },
            onBack = { activeRoute = BriefRoute.MAIN },
          )
        } else {
          AmbientBriefBackground(modifier = Modifier.fillMaxSize()) {
            Column(
              modifier =
                Modifier.fillMaxSize()
                  .statusBarsPadding()
                  .navigationBarsPadding()
                  .padding(horizontal = 24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Column(modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp)) {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                  text = stringResource(R.string.weekend_insights_title),
                  style = MaterialTheme.typography.displayLarge,
                  color = palette.textPrimary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = stringResource(R.string.weekend_insights_subtitle),
                  style = MaterialTheme.typography.headlineSmall,
                  color = palette.textSecondary,
                )
              }
            }
          }
        }
      }
      BriefRoute.MAIN -> {
  AmbientBriefBackground(modifier = Modifier.fillMaxSize()) {
    Box(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
      when (val state = uiState) {
        is WeatherUiState.Loading -> {
          // Match Ready header vertical geometry identically so text never jumps on open
          Column(
            modifier =
              Modifier.fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Column(modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp)) {
              Spacer(modifier = Modifier.height(24.dp))
              Box(modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                BriefingGenerateGifAnimation(
                  size = 48.dp,
                  contentDescription = stringResource(R.string.app_name),
                  modifier = Modifier.align(Alignment.CenterStart),
                )
              }
              Spacer(modifier = Modifier.height(14.dp))
              Text(
                text =
                  revealHeadlineForPeriod(
                    period = readyTimeBlock.period,
                    isArabic = isArabic,
                    timeBlock = readyTimeBlock,
                  ),
                style = MaterialTheme.typography.displayLarge,
                color = palette.textPrimary,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = activeLocation.localizedDisplayLabel(isArabic),
                style = MaterialTheme.typography.headlineSmall,
                color = palette.textSecondary,
              )
            }
          }
        }
        is WeatherUiState.Error -> {
          ErrorContent(
            message = state.message,
            location = state.location,
            onRetry = { viewModel.refreshCurrentLocation() },
            onSwitchCity = { showLocationsSheet = true },
          )
        }
        is WeatherUiState.Ready -> {
          val readoutScript =
            remember(
              state.brief,
              state.forecast,
              weatherAlerts,
              events,
              morningAlarm,
              preferences.temperatureUnit,
              preferences.clockFormat,
              isArabic,
            ) {
              buildString {
                append("${state.brief.greeting}. ${state.brief.subtitle} ")
                if (weatherAlerts.isNotEmpty()) {
                  append(if (isArabic) "تحديث جوي مهم: " else "Important weather update: ")
                  append(weatherAlerts.joinToString(". ") { it.summaryHeadline })
                  append(". ")
                }
                val cityDisplay = state.forecast.location.localizedName(isArabic)
                val tempDisplay =
                  preferences.temperatureUnit.formatShort(state.forecast.currentTempC, true)
                if (isArabic) {
                  append("في $cityDisplay، درجة الحرارة الآن $tempDisplay. ")
                } else {
                  append("In $cityDisplay, it is currently $tempDisplay. ")
                }
                append("${state.brief.summary} ")
                if (preferences.showPrimaryTip) {
                  append("${state.brief.primaryTip.title}. ${state.brief.primaryTip.body}. ")
                }
                if (state.brief.period == BriefTimePeriod.NIGHT && preferences.showMorningAlarmCard && morningAlarm.enabled) {
                  val alarmTime =
                    MorningClockHelper.formatAlarmTime(
                      morningAlarm.hour,
                      morningAlarm.minute,
                      preferences.clockFormat,
                    )
                  if (isArabic) {
                    val dayWord = if (morningAlarm.isToday) "اليوم" else "غدًا"
                    append("منبه الصباح مضبوط على الساعة $alarmTime $dayWord. ")
                  } else {
                    val dayWord = if (morningAlarm.isToday) "today" else "tomorrow"
                    append("Your morning alarm is set for $alarmTime $dayWord. ")
                  }
                }
                if (state.brief.period != BriefTimePeriod.AFTERNOON && preferences.showCalendarEvents && events.isNotEmpty()) {
                  if (isArabic) {
                    val countWord =
                      if (events.size == 1) "حدث واحد قادم" else "${events.size} أحداث قادمة"
                    append("لديك $countWord: ")
                    append(events.joinToString("، ") { it.title })
                    append(". ")
                  } else {
                    append(
                      "You have ${events.size} upcoming ${if (events.size == 1) "event" else "events"}: "
                    )
                    append(events.joinToString(", ") { it.title })
                    append(". ")
                  }
                }
              }
            }

          PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = { viewModel.refreshCurrentLocation() },
            modifier = Modifier.fillMaxSize(),
          ) {
            Column(
              modifier =
                Modifier.fillMaxSize()
                  .verticalScroll(rememberScrollState())
                  .padding(horizontal = 24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              val controlsAlpha = revealSegment(revealMs, 0f, 380f)

              Column(
                modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
                verticalArrangement = Arrangement.Top,
              ) {
                  Spacer(modifier = Modifier.height(24.dp))

                  // Stable top bar: Animated 3-star GIF on left (fades out after 4s) and Audio brief on right
                  val logoT = revealSegment(revealMs, 0f, 320f)
                  Box(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                  ) {
                    androidx.compose.animation.AnimatedVisibility(
                      visible = showMainHeaderLogo,
                      enter = fadeIn(tween(220)),
                      exit =
                        fadeOut(tween(420)) +
                          scaleOut(targetScale = 0.8f, animationSpec = tween(420)),
                      modifier = Modifier.align(Alignment.CenterStart),
                    ) {
                      BriefingGenerateGifAnimation(
                        size = 48.dp,
                        contentDescription = stringResource(R.string.app_name),
                        modifier =
                          Modifier.graphicsLayer {
                              alpha = logoT
                              val s = 0.90f + 0.10f * logoT
                              scaleX = s
                              scaleY = s
                            }
                            .testTag("header_sparkle_logo"),
                      )
                    }
                    if (preferences.showAudioBriefButton) {
                      Box(
                        modifier =
                          Modifier.align(Alignment.CenterEnd)
                            .graphicsLayer {
                              alpha = controlsAlpha
                            },
                      ) {
                        VoiceBriefReadoutButton(briefingText = readoutScript)
                      }
                    }
                  }
                  Spacer(modifier = Modifier.height(14.dp))

                  val isWeekendInsightsTime = state.forecast.currentLocalHour == 14
                  val mainGreeting =
                    if (isWeekendInsightsTime) {
                      stringResource(R.string.weekend_insights_title)
                    } else {
                      state.brief.greeting
                    }
                  val mainSubtitle =
                    if (isWeekendInsightsTime) {
                      stringResource(R.string.weekend_insights_subtitle)
                    } else {
                      state.brief.subtitle
                    }

                  // Glossy yellow opening generation sweep across greeting, subtitle, and summary
                  GlowingSweepTitle(
                    text = mainGreeting,
                    revealMs = shimmerMs,
                    style = MaterialTheme.typography.displayLarge,
                    startOffsetMs = 0f,
                    settleStartMs = 820f,
                    settleEndMs = 1360f,
                    settledColor = palette.textPrimary,
                    modifier = Modifier.testTag("greeting_text"),
                  )

                  Spacer(modifier = Modifier.height(6.dp))

                  // Subtitle (e.g., "Here's what happened today.") with glossy yellow reveal sweep
                  GlowingSweepTitle(
                    text = mainSubtitle,
                    revealMs = shimmerMs,
                    style = MaterialTheme.typography.headlineSmall,
                    startOffsetMs = 140f,
                    settleStartMs = 960f,
                    settleEndMs = 1480f,
                    settledColor = palette.textSecondary,
                    modifier = Modifier.testTag("subtitle_text"),
                  )

                  // Location pin row (staggered cascade)
                  if (preferences.showLocationPin) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                      modifier =
                        Modifier.cascadeReveal(revealMs = revealMs, startMs = 160f, durationMs = 320f, distanceDp = 6.dp)
                    ) {
                      LocationPinButton(
                        location = state.forecast.location,
                        onClick = { showLocationsSheet = true },
                      )
                    }
                  }

                  // Dynamic Severe Weather Alerts card (hidden automatically if no active alerts or toggled off)
                  AnimatedVisibility(
                    visible = preferences.showSevereAlerts && weatherAlerts.isNotEmpty(),
                    enter = fadeIn(tween(260)) + slideInVertically { it / 6 },
                    exit = fadeOut(tween(200)) + shrinkVertically(),
                  ) {
                    Column {
                      Spacer(modifier = Modifier.height(16.dp))
                      Box(
                        modifier =
                          Modifier.cascadeReveal(
                            revealMs = revealMs,
                            startMs = 200f,
                            durationMs = 320f,
                            distanceDp = 10.dp,
                          )
                      ) {
                        SevereWeatherAlertSection(alerts = weatherAlerts)
                      }
                    }
                  }

                  Spacer(modifier = Modifier.height(12.dp))

                  // One-line weather summary with matching glossy yellow reveal sweep
                  GlowingSweepTitle(
                    text = state.brief.summary,
                    revealMs = shimmerMs,
                    style = MaterialTheme.typography.bodyLarge,
                    startOffsetMs = 240f,
                    settleStartMs = 1080f,
                    settleEndMs = 1620f,
                    settledColor = palette.textSecondary.copy(alpha = 0.90f),
                    modifier = Modifier.testTag("weather_summary_text"),
                  )

                  if (state.forecast.isFromCache && state.noticeMessage != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OfflineCacheChip(fetchedAtEpochMs = state.forecast.fetchedAtEpochMs)
                  }

                  Spacer(modifier = Modifier.height(20.dp))

                  // Centerpiece live weather card (replaced by custom Weather card(s) when created)
                  val customWeatherCards =
                    remember(customCards) {
                      customCards.filter { it.subject == CustomCardSubject.WEATHER }
                    }
                  val otherCustomCards =
                    remember(customCards) {
                      customCards.filterNot { it.subject == CustomCardSubject.WEATHER }
                    }
                  if (customWeatherCards.isNotEmpty()) {
                    customWeatherCards.forEach { card ->
                      val isInWindow =
                        card.isWithinScheduledWindow(
                          localHour = state.forecast.currentLocalHour,
                          localMinute = state.forecast.currentLocalMinute,
                        )
                      val scheduleBadge =
                        if (!isInWindow) {
                          CustomCardStrings.nextScheduledBadge(
                            shortTime = card.scheduledShortTime(isArabic),
                            isArabic = isArabic,
                          )
                        } else {
                          null
                        }
                      Box(
                        modifier =
                          Modifier.cascadeReveal(
                            revealMs = revealMs,
                            startMs = 240f,
                            durationMs = 380f,
                            distanceDp = 12.dp,
                          )
                      ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                          Text(
                            text = CustomCardStrings.cardIntroLine(card.subject, isArabic),
                            fontFamily = headingFont,
                            fontSize = 15.5.sp,
                            color = palette.textPrimary,
                          )
                          GeneratedCustomBriefCard(
                            card = card,
                            forecast = state.forecast,
                            weatherAlerts = weatherAlerts,
                            scheduleBadgeText = scheduleBadge,
                            preferences = preferences,
                            events = events,
                            showEditButton = true,
                            onEditClick = {
                              editingCustomCard = card
                              wizardCancelRoute = BriefRoute.MAIN
                              activeRoute = BriefRoute.CREATE_CUSTOM_CARD
                            },
                          )
                        }
                      }
                      Spacer(modifier = Modifier.height(24.dp))
                    }
                  } else if (preferences.showWeatherCard) {
                    val cardT = revealSegment(revealMs, 240f, 620f)
                    HourlyBriefCard(
                      forecast = state.forecast,
                      timelineHours = state.brief.timelineHours,
                      primaryTip = state.brief.primaryTip,
                      secondaryTip = state.brief.secondaryTip,
                      tempUnit = preferences.temperatureUnit,
                      windUnit = preferences.windUnit,
                      clockFormat = preferences.clockFormat,
                      showPrimaryTip = preferences.showPrimaryTip,
                      showTempTrendTip = preferences.showTempTrendTip,
                      enableHourDetailTap = preferences.showHourlyDetailOnTap,
                      selectedHourIndex = selectedHourIndex,
                      onSelectHour = { viewModel.toggleHourSelection(it) },
                      specialMode = state.brief.specialMode,
                      showPollenOutlook = preferences.showPollenOutlook,
                      modifier =
                        Modifier.cascadeReveal(
                            revealMs = revealMs,
                            startMs = 240f,
                            durationMs = 380f,
                            distanceDp = 12.dp,
                          )
                          .graphicsLayer {
                            val s = 0.98f + 0.02f * cardT
                            scaleX = s
                            scaleY = s
                          },
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                  }

                  val period = state.brief.period
                  val isEveningSixPmBlock = state.brief.timeBlock == BriefTimeBlock.EVENING_BRIEF

                  // Automatic alarm card (shown only at night/midnight, directly under the weather card)
                  if (period == BriefTimePeriod.NIGHT && preferences.showMorningAlarmCard && morningAlarm.enabled && morningAlarm.fromSystemClock) {
                    Box(
                      modifier =
                        Modifier.cascadeReveal(
                          revealMs = revealMs,
                          startMs = 280f,
                          durationMs = 360f,
                          distanceDp = 12.dp,
                        )
                    ) {
                      MorningAlarmCard(
                        alarmInfo = morningAlarm,
                        clockFormat = preferences.clockFormat,
                      )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                  }

                  // [D] Energy Score & Sleep Score Cards (Morning only)
                  if (period == BriefTimePeriod.MORNING && preferences.showEnergyScore) {
                    EnergyScoreCard(
                      preferences = preferences,
                      onSaveEnergyScore = viewModel::saveEnergyScore,
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                  }

                  if (period == BriefTimePeriod.MORNING && preferences.showSleepScore) {
                    SleepScoreCard(
                      preferences = preferences,
                      onSaveSleepLog = viewModel::saveSleepLog,
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                  }

                  // [E] Weekly Workout Report Card (Morning or daily 2 PM Weekend insights window)
                  if ((period == BriefTimePeriod.MORNING || isWeekendInsightsTime) &&
                    preferences.showWeeklyWorkout
                  ) {
                    WeeklyWorkoutReportCard(
                      preferences = preferences,
                      onSaveWorkoutLog = viewModel::saveWorkoutLog,
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                  }

                  // [F] Hydration Tracker Card (Afternoon; Evening if < 8 glasses; hides overnight)
                  val showHydration =
                    preferences.showHydrationTracker &&
                      (period == BriefTimePeriod.AFTERNOON ||
                        (period == BriefTimePeriod.EVENING && preferences.waterGlasses < 8))
                  if (showHydration) {
                    HydrationTrackerCard(
                      glasses = preferences.waterGlasses,
                      onAdjust = viewModel::adjustWaterGlasses,
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                  }

                  // Weekend insights: shown automatically every day at 2:00 PM (14:00–14:59)
                  if (isWeekendInsightsTime) {
                    Box(
                      modifier =
                        Modifier.cascadeReveal(
                          revealMs = revealMs,
                          startMs = 640f,
                          durationMs = 400f,
                          distanceDp = 16.dp,
                        )
                    ) {
                      WeeklyDrivingReportCard(
                        preferences = preferences,
                        currentLocalIsoDate = state.forecast.currentLocalIsoTime,
                        onSaveDrivingReport = viewModel::saveDrivingReport,
                      )
                    }
                    Spacer(modifier = Modifier.height(24.dp))

                    Box(
                      modifier =
                        Modifier.cascadeReveal(
                          revealMs = revealMs,
                          startMs = 670f,
                          durationMs = 400f,
                          distanceDp = 16.dp,
                        )
                    ) {
                      WeekendPrecipitationCard(
                        forecast = state.forecast,
                        clockFormat = preferences.clockFormat,
                      )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                  }

                  if (isWeekendInsightsTime && preferences.showMemories) {
                    val memoriesHeadline = stringResource(R.string.memories_section_headline)
                    Box(
                      modifier =
                        Modifier.cascadeReveal(
                          revealMs = revealMs,
                          startMs = 690f,
                          durationMs = 420f,
                          distanceDp = 16.dp,
                        )
                    ) {
                      MemoriesBriefCard(
                        photoUri = autoMemoryPhotoUri,
                        dateRangeLabel = lastMonthDateRange,
                        headlineText = memoriesHeadline,
                        onOpenStory = { showMemoryStory = true },
                      )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                  }

                  // Spotify playlist card:
                  // - Evening brief ("Feel Good Evening Mix") ONLY during the 6:00 PM block (18:00–20:59)
                  // - Weekend drive playlist every day at 2:00 PM (14:00–14:59)
                  // - Morning playlist during morning briefs
                  val spotifySpec: Pair<String, SpotifyCardMood>? =
                    when {
                      isEveningSixPmBlock ->
                        "Feel Good Evening Mix" to SpotifyCardMood.EVENING
                      isWeekendInsightsTime ->
                        (if (state.brief.isRaining) "Rainy Weekend Drive" else "Weekend Road Trip Mix") to
                          SpotifyCardMood.WEEKEND_DRIVE
                      period == BriefTimePeriod.MORNING ->
                        (if (state.forecast.currentLocalHour >= 10) "Late morning 11.00-13.00" else "Fresh Morning Mix") to
                          SpotifyCardMood.MORNING
                      else -> null
                    }
                  if (spotifySpec != null) {
                    Box(
                      modifier =
                        Modifier.cascadeReveal(
                          revealMs = revealMs,
                          startMs = 725f,
                          durationMs = 420f,
                          distanceDp = 16.dp,
                        )
                    ) {
                      SpotifyPlaylistCard(
                        playlistName = spotifySpec.first,
                        mood = spotifySpec.second,
                      )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                  }

                  // Calendar-connected events card (hidden during afternoon; synced directly from Android CalendarProvider)
                  if (period != BriefTimePeriod.AFTERNOON && preferences.showCalendarEvents) {
                    Box(
                      modifier =
                        Modifier.cascadeReveal(
                          revealMs = revealMs,
                          startMs = 805f,
                          durationMs = 415f,
                          distanceDp = 16.dp,
                        )
                    ) {
                      TomorrowEventsCard(
                        events = events,
                        hasCalendarPermission = hasCalendarPermission,
                        period = state.brief.period,
                        onConnectCalendar = {
                          viewModel.suppressNextReopenGeneration()
                          calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
                        },
                        onOpenCalendar = { event ->
                          val opened = CalendarEventReader.openCalendarApp(context, event)
                          if (!opened) {
                            android.widget.Toast.makeText(
                                context,
                                context.getString(R.string.no_calendar_app_toast),
                                android.widget.Toast.LENGTH_SHORT,
                              )
                              .show()
                          }
                        },
                      )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                  }

                  // Remaining saved Custom cards (non-weather; weather custom cards replace the top card above)
                  if (otherCustomCards.isNotEmpty()) {
                    otherCustomCards.forEach { card ->
                      val isInWindow =
                        card.isWithinScheduledWindow(
                          localHour = state.forecast.currentLocalHour,
                          localMinute = state.forecast.currentLocalMinute,
                        )
                      val scheduleBadge =
                        if (!isInWindow) {
                          CustomCardStrings.nextScheduledBadge(
                            shortTime = card.scheduledShortTime(isArabic),
                            isArabic = isArabic,
                          )
                        } else {
                          null
                        }
                      Box(
                        modifier =
                          Modifier.cascadeReveal(
                            revealMs = revealMs,
                            startMs = 835f,
                            durationMs = 380f,
                            distanceDp = 16.dp,
                          )
                      ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                          Text(
                            text = CustomCardStrings.cardIntroLine(card.subject, isArabic),
                            fontFamily = headingFont,
                            fontSize = 15.5.sp,
                            color = palette.textPrimary,
                          )
                          GeneratedCustomBriefCard(
                            card = card,
                            forecast = state.forecast,
                            weatherAlerts = weatherAlerts,
                            scheduleBadgeText = scheduleBadge,
                            preferences = preferences,
                            events = events,
                            showEditButton = true,
                            onEditClick = {
                              editingCustomCard = card
                              wizardCancelRoute = BriefRoute.MAIN
                              activeRoute = BriefRoute.CREATE_CUSTOM_CARD
                            },
                          )
                        }
                      }
                      Spacer(modifier = Modifier.height(24.dp))
                    }
                  }

                  // [G] SmartThings Sleep environment & Home security cards (Evening / Late Night)
                  val isEveningOrNight =
                    state.brief.period == BriefTimePeriod.EVENING ||
                      state.brief.period == BriefTimePeriod.NIGHT
                  if (isEveningOrNight && preferences.showSleepEnvironment) {
                    Box(
                      modifier =
                        Modifier.cascadeReveal(
                          revealMs = revealMs,
                          startMs = 855f,
                          durationMs = 380f,
                          distanceDp = 16.dp,
                        )
                    ) {
                      SleepEnvironmentCard(
                        forecast = state.forecast,
                        tempUnit = preferences.temperatureUnit,
                      )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                  }

                  if (isEveningOrNight && preferences.showHomeSecurity) {
                    HomeSecurityCard()
                    Spacer(modifier = Modifier.height(24.dp))
                  }

                  // [H] News card (Morning / Evening)
                  val isMorningOrEvening =
                    state.brief.period == BriefTimePeriod.MORNING ||
                      state.brief.period == BriefTimePeriod.EVENING
                  if (isMorningOrEvening && preferences.showNewsCard) {
                    DailyNewsBriefCard()
                    Spacer(modifier = Modifier.height(24.dp))
                  }

                  // [H] Parking spot card (conditional all times when saved)
                  if (preferences.showParkingSpot && preferences.parkingLabel.isNotBlank()) {
                    ParkingSpotCard(
                      label = preferences.parkingLabel,
                      lat = preferences.parkingLat,
                      lng = preferences.parkingLng,
                      onClear = viewModel::clearParkingSpot,
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                  }

                  // YouTube Shorts quick-launch card (hidden during afternoon)
                  if (period != BriefTimePeriod.AFTERNOON) {
                    Box(
                      modifier =
                        Modifier.cascadeReveal(
                          revealMs = revealMs,
                          startMs = 880f,
                          durationMs = 380f,
                          distanceDp = 16.dp,
                        )
                    ) {
                      YouTubeShortsBriefCard()
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                  }

                  Spacer(modifier = Modifier.height(12.dp))

                  // Bottom row: Weekend insights shortcut on left + circular (!) and Settings gear on right
                  Row(
                    modifier =
                      Modifier.fillMaxWidth()
                        .padding(bottom = 20.dp)
                        .cascadeReveal(
                          revealMs = revealMs,
                          startMs = 980f,
                          durationMs = 240f,
                          distanceDp = 12.dp,
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Row(
                      modifier =
                        Modifier.heightIn(min = 48.dp)
                          .clip(CircleShape)
                          .background(palette.cardSurface)
                          .border(1.dp, palette.cardBorder, CircleShape)
                          .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = true, color = palette.rippleColor),
                            onClick = { activeRoute = BriefRoute.WEEKEND_INSIGHTS },
                          )
                          .padding(horizontal = 16.dp, vertical = 12.dp)
                          .testTag("weekend_insights_button"),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Outlined.DateRange,
                        contentDescription = null,
                        tint = palette.textPrimary,
                        modifier = Modifier.size(18.dp),
                      )
                      Text(
                        text = stringResource(R.string.weekend_insights_title),
                        fontFamily = headingFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.5.sp,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                    }

                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                      FooterCircleButton(
                        icon = Icons.Outlined.PriorityHigh,
                        contentDescription = stringResource(R.string.cd_brief_info),
                        outlinedRing = true,
                        onClick = { showInfoSheet = true },
                        testTag = "info_button",
                      )
                      FooterCircleButton(
                        icon = Icons.Outlined.Settings,
                        contentDescription = stringResource(R.string.cd_brief_settings),
                        outlinedRing = false,
                        onClick = { activeRoute = BriefRoute.SETTINGS },
                        testTag = "settings_button",
                      )
                    }
                  }
              }
            }
          }
        }
      }

      SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp),
      )
    }
  }
      }
    }
  }

  // Modal Bottom Sheets (Locations, Learn How, Info, Outlook)
  if (showLocationsSheet) {
    LocationSelectorSheet(
      activeLocation = activeLocation,
      savedLocations = savedLocations,
      searchQuery = searchQuery,
      searchResults = searchResults,
      isSearching = isSearching,
      isLocatingGps = isLocatingGps,
      onSearchQueryChange = viewModel::onSearchQueryChanged,
      onClearSearch = viewModel::clearSearch,
      onSelectLocation = viewModel::selectLocation,
      onRemoveLocation = viewModel::removeSavedLocation,
      onRequestGps = {
        showLocationsSheet = false
        onRequestLocationPermission()
      },
      onDismiss = { showLocationsSheet = false },
    )
  }

  if (showInfoSheet) {
    val readyState = uiState as? WeatherUiState.Ready
    BriefInfoSheet(
      forecast = readyState?.forecast,
      localTimeFormatted = readyState?.brief?.localTimeFormatted,
      onDismiss = { showInfoSheet = false },
    )
  }

  if (showMemoryStory) {
    MemoryStoryDialog(
      photoUri = autoMemoryPhotoUri,
      dateRangeLabel = lastMonthDateRange,
      slides = autoMemorySlides,
      onDismiss = { showMemoryStory = false },
    )
  }
}

@Composable
private fun LocationPinButton(location: LocationInfo, onClick: () -> Unit) {
  val palette = LocalBriefPalette.current
  val isArabic = AppLocale.isArabic(LocalContext.current)
  val bodyFont = if (isArabic) FontFamily.SansSerif else InterFontFamily
  Row(
    modifier =
      Modifier.minimumInteractiveComponentSize()
        .clip(RoundedCornerShape(10.dp))
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = ripple(bounded = true, color = palette.rippleColor),
          onClick = onClick,
        )
        .padding(vertical = 4.dp, horizontal = 2.dp)
        .testTag("location_pin_button"),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = Icons.Outlined.LocationOn,
      contentDescription = stringResource(R.string.cd_location_selector),
      tint = palette.textMuted,
      modifier = Modifier.size(16.dp),
    )
    Spacer(modifier = Modifier.width(5.dp))
    Text(
      text = location.localizedDisplayLabel(isArabic),
      fontFamily = bodyFont,
      fontWeight = FontWeight.Medium,
      fontSize = 14.5.sp,
      color = palette.textMuted,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun OfflineCacheChip(fetchedAtEpochMs: Long) {
  val palette = LocalBriefPalette.current
  val displayLocale = AppLocale.displayLocale(LocalContext.current)
  val formatted =
    remember(fetchedAtEpochMs, displayLocale) {
      SimpleDateFormat("h:mm a", displayLocale).format(Date(fetchedAtEpochMs))
    }
  Row(
    modifier =
      Modifier.clip(CircleShape)
        .background(palette.cardSurface.copy(alpha = 0.72f))
        .border(0.75.dp, palette.cardBorder, CircleShape)
        .padding(horizontal = 10.dp, vertical = 5.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector = Icons.Outlined.CloudOff,
      contentDescription = null,
      tint = palette.learnHowAccent,
      modifier = Modifier.size(13.dp),
    )
    Spacer(modifier = Modifier.width(6.dp))
    Text(
      text = stringResource(R.string.offline_cached_label, formatted),
      style = MaterialTheme.typography.labelSmall,
      color = palette.textMuted,
    )
  }
}

@Composable
private fun FooterCircleButton(
  icon: ImageVector,
  contentDescription: String,
  outlinedRing: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  val palette = LocalBriefPalette.current
  Box(
    modifier =
      Modifier.size(48.dp)
        .clip(CircleShape)
        .background(palette.iconCircleBg)
        .border(1.dp, palette.iconCircleBorder, CircleShape)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = ripple(bounded = true, color = palette.rippleColor),
          onClick = onClick,
        )
        .testTag(testTag),
    contentAlignment = Alignment.Center,
  ) {
    if (outlinedRing) {
      Box(
        modifier =
          Modifier.size(21.dp)
            .border(1.6.dp, palette.textPrimary.copy(alpha = 0.88f), CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = contentDescription,
          tint = palette.textPrimary.copy(alpha = 0.90f),
          modifier = Modifier.size(14.dp),
        )
      }
    } else {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = palette.textPrimary.copy(alpha = 0.90f),
        modifier = Modifier.size(22.dp),
      )
    }
  }
}

@Composable
private fun LoadingContent(locationName: String) {
  val palette = LocalBriefPalette.current
  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(16.dp),
      modifier = Modifier.padding(24.dp),
    ) {
      BriefingGenerateGifAnimation(
        size = 112.dp,
        contentDescription = stringResource(R.string.loading_weather),
        modifier = Modifier.testTag("loading_sparkle_logo"),
      )
      Text(
        text = stringResource(R.string.loading_weather),
        style = MaterialTheme.typography.titleMedium,
        color = palette.textPrimary,
      )
      Text(
        text = locationName,
        style = MaterialTheme.typography.bodyMedium,
        color = palette.textMuted,
      )
    }
  }
}

@Composable
private fun ErrorContent(
  message: String,
  location: LocationInfo,
  onRetry: () -> Unit,
  onSwitchCity: () -> Unit,
) {
  val palette = LocalBriefPalette.current
  val isArabic = AppLocale.isArabic(LocalContext.current)
  Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
    Column(
      modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp).padding(28.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Icon(
        imageVector = Icons.Outlined.CloudOff,
        contentDescription = null,
        tint = palette.learnHowAccent,
        modifier = Modifier.size(44.dp),
      )
      Text(
        text = stringResource(R.string.error_no_cache_title),
        style = MaterialTheme.typography.titleLarge,
        color = palette.textPrimary,
        textAlign = TextAlign.Center,
      )
      Text(
        text = "${location.localizedDisplayLabel(isArabic)}\n$message",
        style = MaterialTheme.typography.bodyMedium,
        color = palette.textMuted,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(6.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(
          onClick = onRetry,
          colors = ButtonDefaults.buttonColors(containerColor = palette.learnHowAccent),
          modifier = Modifier.heightIn(min = 48.dp).testTag("retry_button"),
        ) {
          Text(
            stringResource(R.string.retry),
            color = if (palette.isLight) Color.White else palette.bgBottom,
            fontWeight = FontWeight.SemiBold,
          )
        }
        Button(
          onClick = onSwitchCity,
          colors = ButtonDefaults.buttonColors(containerColor = palette.cardSurface),
          modifier = Modifier.heightIn(min = 48.dp).testTag("switch_city_button"),
        ) {
          Text(stringResource(R.string.choose_city), color = palette.textPrimary)
        }
      }
    }
  }
}
