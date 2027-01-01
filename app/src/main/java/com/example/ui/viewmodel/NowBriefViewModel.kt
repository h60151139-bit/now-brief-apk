package com.example.ui.viewmodel

import android.app.AlarmManager
import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.account.SilentAccountNameResolver
import com.example.data.calendar.CalendarEventReader
import com.example.data.local.PreferencesRepository
import com.example.data.local.WeatherDatabase
import com.example.data.location.LocationProvider
import com.example.data.model.BriefEvent
import com.example.data.model.BriefTimeBlock
import com.example.data.model.BriefTimePeriod
import com.example.data.model.ClockFormat
import com.example.data.model.CustomBriefCard
import com.example.data.model.LocationInfo
import com.example.data.model.MorningAlarmInfo
import com.example.data.model.TemperatureUnit
import com.example.data.model.ThemeOverride
import com.example.data.model.UserPreferences
import com.example.data.model.WeatherAlertInfo
import com.example.data.model.WeatherForecast
import com.example.data.model.WeatherUiState
import com.example.data.model.WindUnit
import com.example.R
import com.example.data.repository.WeatherRepository
import com.example.domain.BriefSchedule
import com.example.domain.BriefingGenerator
import com.example.domain.MorningClockHelper
import com.example.domain.WeatherCodeMapper
import com.example.notification.NowBarNotificationHelper
import com.example.widget.NowBriefAppWidgetProvider
import com.example.widget.NowBriefLockScreenWidgetProvider
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class BriefFlowStep {
  INITIALIZING,
  STARTER,
  PREPARING,
  MAIN,
}

class NowBriefViewModel(application: Application) : AndroidViewModel(application) {

  private val database = WeatherDatabase.getInstance(application)
  private val weatherRepository = WeatherRepository(database.weatherDao())
  private val preferencesRepository = PreferencesRepository(application)
  private val locationProvider = LocationProvider(application)

  val preferences: StateFlow<UserPreferences> =
    preferencesRepository.preferences.stateIn(
      scope = viewModelScope,
      started = SharingStarted.Eagerly,
      initialValue = UserPreferences(),
    )

  val savedLocations: StateFlow<List<LocationInfo>> =
    weatherRepository.savedLocations.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = listOf(LocationInfo.DefaultMutrah),
    )

  private val _hasCalendarPermission =
    MutableStateFlow(CalendarEventReader.hasCalendarPermission(application))
  val hasCalendarPermission: StateFlow<Boolean> = _hasCalendarPermission.asStateFlow()

  private val _events = MutableStateFlow<List<BriefEvent>>(emptyList())
  val events: StateFlow<List<BriefEvent>> = _events.asStateFlow()

  val customCards: StateFlow<List<CustomBriefCard>> =
    preferencesRepository.customCards.stateIn(
      scope = viewModelScope,
      started = SharingStarted.Eagerly,
      initialValue = emptyList(),
    )

  private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
  val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

  private val _activeLocation = MutableStateFlow(LocationInfo.DefaultMuscat)
  val activeLocation: StateFlow<LocationInfo> = _activeLocation.asStateFlow()

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _searchResults = MutableStateFlow<List<LocationInfo>>(emptyList())
  val searchResults: StateFlow<List<LocationInfo>> = _searchResults.asStateFlow()

  private val _isSearching = MutableStateFlow(false)
  val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

  private val _isLocatingGps = MutableStateFlow(false)
  val isLocatingGps: StateFlow<Boolean> = _isLocatingGps.asStateFlow()

  private val _selectedHourIndex = MutableStateFlow<Int?>(null)
  val selectedHourIndex: StateFlow<Int?> = _selectedHourIndex.asStateFlow()

  private val fastPrefs =
    application.getSharedPreferences("now_brief_fast_prefs", Context.MODE_PRIVATE)

  private val _flowStep = MutableStateFlow(BriefFlowStep.MAIN)
  val flowStep: StateFlow<BriefFlowStep> = _flowStep.asStateFlow()

  private val _snackbarMessage = MutableStateFlow<String?>(null)
  val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

  private val _morningAlarm =
    MutableStateFlow(MorningClockHelper.resolveMorningAlarm(application, UserPreferences()))
  val morningAlarm: StateFlow<MorningAlarmInfo> = _morningAlarm.asStateFlow()

  private val _weatherAlerts = MutableStateFlow<List<WeatherAlertInfo>>(emptyList())
  val weatherAlerts: StateFlow<List<WeatherAlertInfo>> = _weatherAlerts.asStateFlow()

  private val _activeTimezone = MutableStateFlow(TimeZone.getDefault().id)
  val activeTimezone: StateFlow<String> = _activeTimezone.asStateFlow()

  private val _currentBriefState =
    MutableStateFlow(
      BriefSchedule.resolveBlockForTimezone(
        activeTimezoneId = TimeZone.getDefault().id,
        override = ThemeOverride.AUTO,
      )
    )
  val currentBriefState: StateFlow<BriefTimeBlock> = _currentBriefState.asStateFlow()

  private val alarmChangedReceiver =
    object : BroadcastReceiver() {
      override fun onReceive(context: Context?, intent: Intent?) {
        refreshMorningAlarm()
      }
    }

  private val timeChangedReceiver =
    object : BroadcastReceiver() {
      override fun onReceive(context: Context?, intent: Intent?) {
        handleClockOrTimezoneChanged()
      }
    }

  private var latestForecast: WeatherForecast? = null
  private var searchJob: Job? = null
  private var loadJob: Job? = null
  private var alertsJob: Job? = null
  private var transitionJob: Job? = null
  private var boundaryTimerJob: Job? = null
  private var wasBackgrounded: Boolean = false
  private var suppressNextReopenGenerate: Boolean = false
  private var launchedFromWidgetPending: Boolean = false

  init {
    runCatching {
      ContextCompat.registerReceiver(
        getApplication(),
        alarmChangedReceiver,
        IntentFilter(AlarmManager.ACTION_NEXT_ALARM_CLOCK_CHANGED),
        ContextCompat.RECEIVER_EXPORTED,
      )
    }
    runCatching {
      val timeFilter =
        IntentFilter().apply {
          addAction(Intent.ACTION_TIME_CHANGED)
          addAction(Intent.ACTION_TIMEZONE_CHANGED)
          addAction(Intent.ACTION_DATE_CHANGED)
        }
      ContextCompat.registerReceiver(
        getApplication(),
        timeChangedReceiver,
        timeFilter,
        ContextCompat.RECEIVER_EXPORTED,
      )
    }
    scheduleNextBoundaryRefresh()
    viewModelScope.launch {
      weatherRepository.ensureDefaultLocationSeeded()
      val prefs = preferencesRepository.preferences.first()
      checkAndResetHydrationForNewDay(prefs)
      // Silently connect display name from device Samsung/Google/profile account (no popup)
      if (prefs.userName.isBlank()) {
        val detectedName = SilentAccountNameResolver.detectDisplayName(getApplication())
        if (!detectedName.isNullOrBlank()) {
          preferencesRepository.setUserName(detectedName)
        }
      }
      val initialLocation =
        weatherRepository.getLocationById(prefs.activeLocationId) ?: LocationInfo.DefaultMuscat
      _activeLocation.value = initialLocation
      // Sync fast prefs mirror with DataStore so widget launches never wait on async I/O
      fastPrefs.edit().putBoolean("has_seen_starter", prefs.hasSeenStarter).apply()
      // Always open straight to MAIN on normal launch/reopen; welcome screen is only shown on first widget tap
      if (!launchedFromWidgetPending && _flowStep.value == BriefFlowStep.INITIALIZING) {
        _flowStep.value = BriefFlowStep.MAIN
      }
      loadWeather(initialLocation, forceNetwork = true)
      refreshCalendarEvents(prefs.clockFormat)
      NowBriefAppWidgetProvider.saveContextAndRefresh(
        context = getApplication(),
        activeTimezoneId = _activeTimezone.value,
        timeBlockOverride = _currentBriefState.value,
      )
    }

    // Recompose briefing, morning alarm, calendar events, and widgets only when relevant preferences change
    viewModelScope.launch {
      var lastCalendarClock: ClockFormat? = null
      var lastBriefPrefsKey: String? = null
      preferencesRepository.preferences.collect { prefs ->
        _morningAlarm.value = MorningClockHelper.resolveMorningAlarm(getApplication(), prefs)
        if (lastCalendarClock != prefs.clockFormat) {
          lastCalendarClock = prefs.clockFormat
          refreshCalendarEvents(prefs.clockFormat)
        }
        val briefPrefsKey =
          "${prefs.temperatureUnit}|${prefs.windUnit}|${prefs.themeOverride}|${prefs.clockFormat}|${prefs.workoutSessions > 0}"
        val prefsChanged = lastBriefPrefsKey != null && lastBriefPrefsKey != briefPrefsKey
        lastBriefPrefsKey = briefPrefsKey

        val current = latestForecast
        if (current != null && prefsChanged) {
          val currentUi = _uiState.value
          val refreshing = (currentUi as? WeatherUiState.Ready)?.isRefreshing ?: false
          val notice = (currentUi as? WeatherUiState.Ready)?.noticeMessage
          pushCurrentBriefState(
            forecast = current,
            prefs = prefs,
            isRefreshing = refreshing,
            noticeMessage = notice,
          )
        } else if (current == null && prefsChanged) {
          val block = BriefSchedule.resolveBlockForTimezone(_activeTimezone.value, prefs.themeOverride)
          _currentBriefState.value = block
          NowBriefAppWidgetProvider.saveContextAndRefresh(
            context = getApplication(),
            activeTimezoneId = _activeTimezone.value,
            hasActivityToday = prefs.workoutSessions > 0,
            timeBlockOverride = block,
          )
          NowBriefLockScreenWidgetProvider.saveContextAndRefresh(
            context = getApplication(),
            activeTimezoneId = _activeTimezone.value,
            timeBlockOverride = block,
          )
        }
      }
    }
  }

  override fun onCleared() {
    super.onCleared()
    boundaryTimerJob?.cancel()
    runCatching { getApplication<Application>().unregisterReceiver(alarmChangedReceiver) }
    runCatching { getApplication<Application>().unregisterReceiver(timeChangedReceiver) }
  }

  private fun currentHydrationDayKey(
    activeTimezoneId: String = _activeTimezone.value,
  ): String {
    val cal = BriefSchedule.calendarForTimezone(activeTimezoneId)
    val shifted = (cal.clone() as Calendar).apply { add(Calendar.HOUR_OF_DAY, -5) }
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
      timeZone = BriefSchedule.resolveTimeZone(activeTimezoneId)
    }.format(shifted.time)
  }

  private suspend fun checkAndResetHydrationForNewDay(prefs: UserPreferences) {
    val todayKey = currentHydrationDayKey(_activeTimezone.value)
    if (prefs.waterResetDayKey != todayKey) {
      preferencesRepository.setWaterGlasses(0, todayKey)
    }
  }

  private fun scheduleNextBoundaryRefresh() {
    boundaryTimerJob?.cancel()
    boundaryTimerJob =
      viewModelScope.launch {
        while (true) {
          val tzId = _activeTimezone.value
          val nextAt = BriefSchedule.nextBoundaryTimeMillis(tzId) + 250L
          val waitMs = (nextAt - System.currentTimeMillis()).coerceAtLeast(1_000L)
          delay(waitMs)
          handleClockOrTimezoneChanged()
        }
      }
  }

  private fun handleClockOrTimezoneChanged() {
    viewModelScope.launch {
      val current = latestForecast
      val tzId = resolveEffectiveTimezone(current)
      val tzChanged = tzId != _activeTimezone.value
      _activeTimezone.value = tzId

      val prefs = preferences.value
      checkAndResetHydrationForNewDay(prefs)
      refreshMorningAlarm(prefs)
      refreshCalendarEvents(prefs.clockFormat)

      if (current != null) {
        pushCurrentBriefState(
          forecast = current,
          prefs = prefs,
          isRefreshing = false,
          noticeMessage = (_uiState.value as? WeatherUiState.Ready)?.noticeMessage,
        )
      } else {
        val block = BriefSchedule.resolveBlockForTimezone(tzId, prefs.themeOverride)
        _currentBriefState.value = block
        NowBriefAppWidgetProvider.saveContextAndRefresh(
          context = getApplication(),
          activeTimezoneId = tzId,
          hasActivityToday = prefs.workoutSessions > 0,
          timeBlockOverride = block,
        )
        NowBriefLockScreenWidgetProvider.saveContextAndRefresh(
          context = getApplication(),
          activeTimezoneId = tzId,
          timeBlockOverride = block,
        )
      }

      if (tzChanged) {
        scheduleNextBoundaryRefresh()
      }
    }
  }

  private fun resolveEffectiveTimezone(forecast: WeatherForecast?): String {
    if (forecast == null) return TimeZone.getDefault().id
    // Default un-chosen city uses the device's own clock timezone so users outside Oman
    // don't open directly to Muscat's evening/night brief.
    if (forecast.location.id == LocationInfo.DefaultMutrah.id) {
      return TimeZone.getDefault().id
    }
    return forecast.timezoneId.takeIf { it.isNotBlank() } ?: TimeZone.getDefault().id
  }

  /**
   * Single synchronized push evaluated in `activeTimezone`:
   * updates header, pastel background gradient, dynamic cards, Now bar, and 2x1 pill widgets together.
   */
  private fun pushCurrentBriefState(
    forecast: WeatherForecast,
    prefs: UserPreferences,
    isRefreshing: Boolean = false,
    noticeMessage: String? = null,
  ) {
    val tzId = resolveEffectiveTimezone(forecast)
    val tzChanged = tzId != _activeTimezone.value
    _activeTimezone.value = tzId

    val (activeHour, activeMinute) = BriefSchedule.currentHourMinute(tzId)
    val composedBrief =
      BriefingGenerator.compose(
        forecast = forecast,
        tempUnit = prefs.temperatureUnit,
        windUnit = prefs.windUnit,
        themeOverride = prefs.themeOverride,
        clockFormat = prefs.clockFormat,
        activeHour = activeHour,
        activeMinute = activeMinute,
      )
    _currentBriefState.value = composedBrief.timeBlock
    _uiState.value =
      WeatherUiState.Ready(
        forecast = forecast,
        brief = composedBrief,
        isRefreshing = isRefreshing,
        noticeMessage = noticeMessage,
      )
    NowBarNotificationHelper.updateOrCancel(getApplication(), forecast, composedBrief, prefs)
    NowBriefAppWidgetProvider.saveContextAndRefresh(
      context = getApplication(),
      activeTimezoneId = tzId,
      isCloudy = WeatherCodeMapper.isCloudyCode(forecast.currentWeatherCode),
      hasActivityToday = prefs.workoutSessions > 0,
      timeBlockOverride = composedBrief.timeBlock,
    )
    NowBriefLockScreenWidgetProvider.saveContextAndRefresh(
      context = getApplication(),
      activeTimezoneId = tzId,
      isMiddayCloudy = composedBrief.timeBlock == BriefTimeBlock.MIDDAY_BRIEF,
      timeBlockOverride = composedBrief.timeBlock,
    )
    if (tzChanged) {
      scheduleNextBoundaryRefresh()
    }
  }

  fun refreshMorningAlarm(prefs: UserPreferences = preferences.value) {
    _morningAlarm.value = MorningClockHelper.resolveMorningAlarm(getApplication(), prefs)
  }

  fun refreshCalendarEvents(clockFormat: ClockFormat = preferences.value.clockFormat) {
    val appContext = getApplication<Application>()
    val granted = CalendarEventReader.hasCalendarPermission(appContext)
    _hasCalendarPermission.value = granted
    if (!granted) {
      _events.value = emptyList()
      return
    }
    viewModelScope.launch {
      val calendarEvents =
        withContext(Dispatchers.IO) {
          CalendarEventReader.loadUpcomingEvents(appContext, clockFormat)
        }
      _events.value = calendarEvents
    }
  }

  fun onCalendarPermissionResult(granted: Boolean) {
    _hasCalendarPermission.value = granted
    if (granted) {
      refreshCalendarEvents()
    } else {
      _events.value = emptyList()
      _snackbarMessage.value =
        getApplication<Application>().getString(R.string.calendar_permission_needed)
    }
  }

  fun activeThemePeriod(): BriefTimePeriod = _currentBriefState.value.period

  fun activeTimeBlock(): BriefTimeBlock = _currentBriefState.value

  fun refreshLocalization() {
    val prefs = preferences.value
    _morningAlarm.value = MorningClockHelper.resolveMorningAlarm(getApplication(), prefs)
    refreshCalendarEvents(prefs.clockFormat)
    val current = latestForecast ?: return
    val currentUi = _uiState.value
    val refreshing = (currentUi as? WeatherUiState.Ready)?.isRefreshing ?: false
    val notice = (currentUi as? WeatherUiState.Ready)?.noticeMessage
    pushCurrentBriefState(
      forecast = current,
      prefs = prefs,
      isRefreshing = refreshing,
      noticeMessage = notice,
    )
    refreshWeatherAlerts(_activeLocation.value, current)
  }

  fun refreshCurrentLocation() {
    NowBarNotificationHelper.resetDismissed()
    loadWeather(_activeLocation.value, forceNetwork = true, isUserRefresh = true)
    refreshCalendarEvents()
    refreshMorningAlarm()
  }

  fun syncNowBarNotification() {
    val state = _uiState.value as? WeatherUiState.Ready ?: return
    NowBarNotificationHelper.resetDismissed()
    NowBarNotificationHelper.updateOrCancel(
      getApplication(),
      state.forecast,
      state.brief,
      preferences.value,
    )
  }

  fun selectLocation(location: LocationInfo) {
    _selectedHourIndex.value = null
    if (_activeLocation.value.id != location.id) {
      _weatherAlerts.value = emptyList()
    }
    _activeLocation.value = location
    viewModelScope.launch {
      weatherRepository.saveLocation(location)
      preferencesRepository.setActiveLocationId(location.id)
    }
    loadWeather(location, forceNetwork = true)
  }

  fun removeSavedLocation(location: LocationInfo) {
    viewModelScope.launch {
      weatherRepository.removeLocation(location.id)
      val remaining = savedLocations.value.filterNot { it.id == location.id }
      if (_activeLocation.value.id == location.id) {
        val fallback = remaining.firstOrNull() ?: LocationInfo.DefaultMuscat
        weatherRepository.saveLocation(fallback)
        selectLocation(fallback)
      }
    }
  }

  fun useCurrentGpsLocation() {
    viewModelScope.launch {
      _isLocatingGps.value = true
      val gpsLocation = locationProvider.getCurrentLocation()
      _isLocatingGps.value = false
      if (gpsLocation != null) {
        selectLocation(gpsLocation)
      } else {
        _snackbarMessage.value = getApplication<Application>().getString(R.string.gps_unavailable)
      }
    }
  }

  fun notifyLocationPermissionDenied() {
    _snackbarMessage.value = getApplication<Application>().getString(R.string.gps_permission_needed)
  }

  fun onSearchQueryChanged(query: String) {
    _searchQuery.value = query
    searchJob?.cancel()
    if (query.trim().length < 2) {
      _searchResults.value = emptyList()
      _isSearching.value = false
      return
    }
    searchJob =
      viewModelScope.launch {
        _isSearching.value = true
        delay(320)
        val result = weatherRepository.searchCities(query)
        _isSearching.value = false
        _searchResults.value = result.getOrDefault(emptyList())
      }
  }

  fun clearSearch() {
    _searchQuery.value = ""
    _searchResults.value = emptyList()
    _isSearching.value = false
  }

  fun toggleHourSelection(index: Int) {
    _selectedHourIndex.value = if (_selectedHourIndex.value == index) null else index
  }

  fun startNowBrief() {
    startGeneratingBriefing(forceRefresh = _uiState.value !is WeatherUiState.Ready)
  }

  fun suppressNextReopenGeneration() {
    suppressNextReopenGenerate = true
  }

  fun onAppBackgrounded() {
    wasBackgrounded = true
  }

  fun onAppForegrounded(forceReopenGenerate: Boolean = false) {
    // Reopening the app normally always goes straight to the Main screen
    if (_flowStep.value == BriefFlowStep.STARTER) {
      _flowStep.value = BriefFlowStep.MAIN
    }
    val shouldRefresh =
      (wasBackgrounded || forceReopenGenerate) &&
        !suppressNextReopenGenerate &&
        preferences.value.hasSeenStarter
    wasBackgrounded = false
    suppressNextReopenGenerate = false
    if (shouldRefresh) {
      handleClockOrTimezoneChanged()
      refreshCurrentLocation()
    }
  }

  private fun startGeneratingBriefing(forceRefresh: Boolean) {
    transitionJob?.cancel()
    fastPrefs.edit().putBoolean("has_seen_starter", true).apply()
    _flowStep.value = BriefFlowStep.MAIN
    transitionJob =
      viewModelScope.launch {
        preferencesRepository.setHasSeenStarter(true)
        if (forceRefresh || _uiState.value !is WeatherUiState.Ready) {
          refreshCurrentLocation()
        }
      }
  }

  fun openWelcomeFromWidget() {
    transitionJob?.cancel()
    if (fastPrefs.contains("has_seen_starter")) {
      val hasSeen = fastPrefs.getBoolean("has_seen_starter", false)
      if (!hasSeen) {
        launchedFromWidgetPending = true
        fastPrefs.edit().putBoolean("has_seen_starter", true).apply()
        _flowStep.value = BriefFlowStep.STARTER
        viewModelScope.launch {
          preferencesRepository.setHasSeenStarter(true)
          launchedFromWidgetPending = false
        }
      } else {
        _flowStep.value = BriefFlowStep.MAIN
      }
      return
    }
    launchedFromWidgetPending = true
    viewModelScope.launch {
      val prefs = preferencesRepository.preferences.first()
      fastPrefs.edit().putBoolean("has_seen_starter", true).apply()
      if (!prefs.hasSeenStarter) {
        _flowStep.value = BriefFlowStep.STARTER
        preferencesRepository.setHasSeenStarter(true)
      } else {
        _flowStep.value = BriefFlowStep.MAIN
      }
      launchedFromWidgetPending = false
    }
  }

  fun returnToStarter() {
    transitionJob?.cancel()
    _flowStep.value = BriefFlowStep.STARTER
  }

  fun setUserName(name: String) {
    viewModelScope.launch { preferencesRepository.setUserName(name) }
  }

  fun saveCustomCard(card: CustomBriefCard) {
    viewModelScope.launch { preferencesRepository.saveCustomCard(card) }
  }

  fun deleteCustomCard(cardId: String) {
    viewModelScope.launch { preferencesRepository.deleteCustomCard(cardId) }
  }

  fun setTemperatureUnit(unit: TemperatureUnit) {
    viewModelScope.launch { preferencesRepository.setTemperatureUnit(unit) }
  }

  fun setWindUnit(unit: WindUnit) {
    viewModelScope.launch { preferencesRepository.setWindUnit(unit) }
  }

  fun setThemeOverride(mode: ThemeOverride) {
    viewModelScope.launch { preferencesRepository.setThemeOverride(mode) }
  }

  fun setClockFormat(format: ClockFormat) {
    viewModelScope.launch { preferencesRepository.setClockFormat(format) }
  }

  fun setShowPrimaryTip(enabled: Boolean) {
    viewModelScope.launch { preferencesRepository.setShowPrimaryTip(enabled) }
  }

  fun setShowTempTrendTip(enabled: Boolean) {
    viewModelScope.launch { preferencesRepository.setShowTempTrendTip(enabled) }
  }

  fun setShowHourlyDetailOnTap(enabled: Boolean) {
    if (!enabled) _selectedHourIndex.value = null
    viewModelScope.launch { preferencesRepository.setShowHourlyDetailOnTap(enabled) }
  }

  fun setShowLocationPin(enabled: Boolean) {
    viewModelScope.launch { preferencesRepository.setShowLocationPin(enabled) }
  }

  fun setShowMorningAlarmCard(enabled: Boolean) {
    viewModelScope.launch { preferencesRepository.setShowMorningAlarmCard(enabled) }
  }

  fun setMemoryPhotoUri(uri: String) {
    viewModelScope.launch { preferencesRepository.setMemoryPhotoUri(uri) }
  }

  fun setShowAudioBriefButton(enabled: Boolean) {
    viewModelScope.launch { preferencesRepository.setShowAudioBriefButton(enabled) }
  }

  fun setExpandWithoutUnlocking(enabled: Boolean) {
    if (enabled) NowBarNotificationHelper.resetDismissed()
    viewModelScope.launch { preferencesRepository.setExpandWithoutUnlocking(enabled) }
  }

  fun setAllowHealthData(enabled: Boolean) {
    viewModelScope.launch { preferencesRepository.setAllowHealthData(enabled) }
  }

  fun setContentToggle(keyName: String, enabled: Boolean) {
    viewModelScope.launch { preferencesRepository.setContentToggle(keyName, enabled) }
  }

  fun adjustWaterGlasses(delta: Int) {
    viewModelScope.launch {
      val dayKey = currentHydrationDayKey()
      val base = if (preferences.value.waterResetDayKey == dayKey) preferences.value.waterGlasses else 0
      val next = (base + delta).coerceIn(0, 20)
      preferencesRepository.setWaterGlasses(next, dayKey)
    }
  }

  fun saveEnergyScore(score: Int, delta: Int) {
    viewModelScope.launch { preferencesRepository.saveEnergyScore(score, delta) }
  }

  fun saveSleepLog(score: Int, delta: Int, bedtime: String, wakeTime: String, duration: String) {
    viewModelScope.launch {
      preferencesRepository.saveSleepLog(score, delta, bedtime, wakeTime, duration)
    }
  }

  fun saveWorkoutLog(sessions: Int, calories: Int, durationMinutes: Int, primaryName: String) {
    viewModelScope.launch {
      preferencesRepository.saveWorkoutLog(sessions, calories, durationMinutes, primaryName)
    }
  }

  fun saveDrivingReport(trips: Int, distanceKm: Double, durationMinutes: Int, style: String) {
    viewModelScope.launch {
      preferencesRepository.saveDrivingReport(trips, distanceKm, durationMinutes, style)
    }
  }

  fun saveCurrentParkingSpot() {
    val loc = _activeLocation.value
    val label =
      if (loc.country.isNotBlank()) "${loc.name}, ${loc.country}" else loc.name
    viewModelScope.launch {
      preferencesRepository.saveParkingSpot(
        label = label,
        lat = loc.latitude,
        lng = loc.longitude,
        savedAtMs = System.currentTimeMillis(),
      )
      _snackbarMessage.value = "Parking spot saved for $label"
    }
  }

  fun clearParkingSpot() {
    viewModelScope.launch { preferencesRepository.clearParkingSpot() }
  }

  fun clearOfflineCache() {
    viewModelScope.launch {
      weatherRepository.clearWeatherCache()
      _snackbarMessage.value = getApplication<Application>().getString(R.string.cache_cleared_toast)
      refreshCurrentLocation()
    }
  }

  fun consumeSnackbar() {
    _snackbarMessage.value = null
  }

  private fun loadWeather(
    location: LocationInfo,
    forceNetwork: Boolean,
    isUserRefresh: Boolean = false,
  ) {
    loadJob?.cancel()
    loadJob =
      viewModelScope.launch {
        val prefs = preferences.value
        val cached = weatherRepository.getCachedForecast(location)

        if (cached != null) {
          latestForecast = cached
          pushCurrentBriefState(
            forecast = cached,
            prefs = prefs,
            isRefreshing = forceNetwork,
          )
          refreshWeatherAlerts(location, cached)
        } else if (!isUserRefresh) {
          _uiState.value = WeatherUiState.Loading
        }

        if (!forceNetwork && cached != null) return@launch

        val networkResult = weatherRepository.fetchAndCacheForecast(location)
        networkResult
          .onSuccess { liveForecast ->
            latestForecast = liveForecast
            pushCurrentBriefState(
              forecast = liveForecast,
              prefs = preferences.value,
              isRefreshing = false,
              noticeMessage = null,
            )
            refreshWeatherAlerts(location, liveForecast)
          }
          .onFailure {
            if (cached != null) {
              latestForecast = cached
              pushCurrentBriefState(
                forecast = cached,
                prefs = preferences.value,
                isRefreshing = false,
                noticeMessage = getApplication<Application>().getString(R.string.status_cached),
              )
              refreshWeatherAlerts(location, cached)
            } else {
              _weatherAlerts.value = emptyList()
              _uiState.value =
                WeatherUiState.Error(
                  message = getApplication<Application>().getString(R.string.error_no_cache_body),
                  location = location,
                )
            }
          }
      }
  }

  private fun refreshWeatherAlerts(location: LocationInfo, forecast: WeatherForecast) {
    alertsJob?.cancel()
    alertsJob =
      viewModelScope.launch {
        val alerts =
          runCatching { weatherRepository.fetchActiveAlerts(location, forecast) }
            .getOrDefault(emptyList())
        if (_activeLocation.value.id == location.id) {
          _weatherAlerts.value = alerts
        }
      }
  }

  private fun composeBrief(forecast: WeatherForecast, prefs: UserPreferences): com.example.data.model.ComposedBrief {
    val tzId = resolveEffectiveTimezone(forecast)
    val (activeHour, activeMinute) = BriefSchedule.currentHourMinute(tzId)
    return BriefingGenerator.compose(
      forecast = forecast,
      tempUnit = prefs.temperatureUnit,
      windUnit = prefs.windUnit,
      themeOverride = prefs.themeOverride,
      clockFormat = prefs.clockFormat,
      activeHour = activeHour,
      activeMinute = activeMinute,
    )
  }
}
