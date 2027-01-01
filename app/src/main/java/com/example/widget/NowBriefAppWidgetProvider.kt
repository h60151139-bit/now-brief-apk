package com.example.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.model.BriefTimeBlock
import com.example.data.model.ThemeOverride
import com.example.domain.BriefSchedule
import java.util.TimeZone

/**
 * 2x1 pill-shaped home-screen widget with no icons or logos and centered white sans-serif text.
 *
 * Uses the exact same shared BriefSchedule (evaluated in `activeTimezone`) as the main app:
 * - Time to shine:      03:00 – 04:59  (Warm gold → coral-rose gradient)
 * - Morning brief:      05:00 – 11:29  (Sky-blue → mint-aqua gradient)
 * - Midday brief:       11:30 – 12:59  (Aqua-blue → golden-amber gradient)
 * - Good Afternoon:     13:00 – 14:59  (Golden-amber → sage-teal gradient)
 * - Afternoon energy:   15:00 – 17:59  (Deep orange → soft peach-amber gradient)
 * - Evening brief:      18:00 – 20:59  (Periwinkle-lavender → soft rose-pink gradient)
 * - Late night recap:   21:00 – 02:59  (Royal indigo → violet gradient)
 */
class NowBriefAppWidgetProvider : AppWidgetProvider() {

  override fun onUpdate(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetIds: IntArray,
  ) {
    val state = resolveWidgetState(context)
    appWidgetIds.forEach { appWidgetId ->
      updateSingleWidget(context, appWidgetManager, appWidgetId, state)
    }
    scheduleNextRefresh(context)
  }

  override fun onEnabled(context: Context) {
    super.onEnabled(context)
    scheduleNextRefresh(context)
  }

  override fun onDisabled(context: Context) {
    super.onDisabled(context)
    cancelScheduledRefresh(context)
  }

  override fun onReceive(context: Context, intent: Intent) {
    super.onReceive(context, intent)
    when (intent.action) {
      ACTION_REFRESH_THEME,
      Intent.ACTION_TIME_CHANGED,
      Intent.ACTION_TIMEZONE_CHANGED,
      Intent.ACTION_DATE_CHANGED,
      Intent.ACTION_BOOT_COMPLETED,
      -> {
        updateAllWidgets(context)
        scheduleNextRefresh(context)
      }
    }
  }

  companion object {
    const val ACTION_REFRESH_THEME = "com.example.widget.ACTION_REFRESH_NOW_BRIEF_THEME"
    private const val TRANSITION_REQUEST_CODE = 6040
    private const val PREFS_NAME = "now_brief_home_widget_prefs"
    private const val KEY_ACTIVE_TIMEZONE = "active_timezone_id"
    private const val KEY_IS_CLOUDY = "is_cloudy_current_location"
    private const val KEY_HAS_ACTIVITY = "has_activity_state"

    data class HomeWidgetVisualState(
      val block: BriefTimeBlock,
      val backgroundRes: Int,
      val title: String,
    )

    /** Persists active timezone and context, then immediately updates widgets and reschedules boundary alarm. */
    fun saveContextAndRefresh(
      context: Context,
      activeTimezoneId: String,
      isCloudy: Boolean = isCloudySaved(context),
      hasActivityToday: Boolean = hasActivitySaved(context),
      timeBlockOverride: BriefTimeBlock? = null,
    ) {
      context
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_ACTIVE_TIMEZONE, activeTimezoneId)
        .putBoolean(KEY_IS_CLOUDY, isCloudy)
        .putBoolean(KEY_HAS_ACTIVITY, hasActivityToday)
        .apply()
      updateAllWidgets(context, timeBlockOverride = timeBlockOverride)
      scheduleNextRefresh(context)
    }

    /** Backwards-compatible wrapper that keeps existing timezone saved. */
    fun saveWeatherContextAndRefresh(
      context: Context,
      isCloudy: Boolean,
      hasActivityToday: Boolean,
    ) {
      saveContextAndRefresh(
        context = context,
        activeTimezoneId = activeTimezoneSaved(context),
        isCloudy = isCloudy,
        hasActivityToday = hasActivityToday,
      )
    }

    fun activeTimezoneSaved(context: Context): String =
      context
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .getString(KEY_ACTIVE_TIMEZONE, null)
        ?.takeIf { it.isNotBlank() }
        ?: TimeZone.getDefault().id

    fun isCloudySaved(context: Context): Boolean =
      context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean(KEY_IS_CLOUDY, false)

    fun hasActivitySaved(context: Context): Boolean =
      context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getBoolean(KEY_HAS_ACTIVITY, false)

    /** Evaluates the shared 7-block BriefSchedule in `activeTimezone`. */
    fun resolveWidgetState(
      context: Context,
      activeTimezoneId: String = activeTimezoneSaved(context),
      nowEpochMs: Long = System.currentTimeMillis(),
      timeBlockOverride: BriefTimeBlock? = null,
    ): HomeWidgetVisualState {
      val block =
        timeBlockOverride
          ?: BriefSchedule.resolveBlockForTimezone(
            activeTimezoneId = activeTimezoneId,
            override = ThemeOverride.AUTO,
            nowEpochMs = nowEpochMs,
          )
      return HomeWidgetVisualState(
        block = block,
        backgroundRes = BriefSchedule.widgetBackgroundRes(block),
        title = block.label,
      )
    }

    /** Exact epoch millis of the next block boundary (03:00, 05:00, 11:30, 13:00, 15:00, 18:00, 21:00). */
    fun nextTransitionTimeMillis(
      activeTimezoneId: String? = null,
      nowEpochMs: Long = System.currentTimeMillis(),
    ): Long = BriefSchedule.nextBoundaryTimeMillis(activeTimezoneId, nowEpochMs)

    fun updateAllWidgets(
      context: Context,
      timeBlockOverride: BriefTimeBlock? = null,
    ) {
      val manager = AppWidgetManager.getInstance(context)
      val ids = manager.getAppWidgetIds(ComponentName(context, NowBriefAppWidgetProvider::class.java))
      if (ids.isEmpty()) return
      val state = resolveWidgetState(context, timeBlockOverride = timeBlockOverride)
      ids.forEach { appWidgetId ->
        updateSingleWidget(context, manager, appWidgetId, state)
      }
    }

    private fun updateSingleWidget(
      context: Context,
      appWidgetManager: AppWidgetManager,
      appWidgetId: Int,
      state: HomeWidgetVisualState,
    ) {
      val views = RemoteViews(context.packageName, R.layout.widget_now_brief_2x1)

      views.setInt(R.id.widget_title, "setBackgroundResource", state.backgroundRes)
      views.setTextViewText(R.id.widget_title, state.title)
      views.setTextColor(R.id.widget_title, Color.WHITE)

      val launchIntent =
        Intent(context, MainActivity::class.java).apply {
          action = MainActivity.ACTION_OPEN_FROM_WIDGET
          flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
              Intent.FLAG_ACTIVITY_CLEAR_TOP or
              Intent.FLAG_ACTIVITY_SINGLE_TOP
          putExtra(MainActivity.EXTRA_LAUNCH_FROM_WIDGET, true)
        }
      val pendingIntent =
        PendingIntent.getActivity(
          context,
          appWidgetId,
          launchIntent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
      views.setOnClickPendingIntent(R.id.widget_title, pendingIntent)
      appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    private fun refreshPendingIntent(context: Context): PendingIntent {
      val intent =
        Intent(context, NowBriefAppWidgetProvider::class.java).apply {
          action = ACTION_REFRESH_THEME
        }
      return PendingIntent.getBroadcast(
        context,
        TRANSITION_REQUEST_CODE,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    }

    private fun scheduleNextRefresh(context: Context) {
      val manager = AppWidgetManager.getInstance(context)
      val ids = manager.getAppWidgetIds(ComponentName(context, NowBriefAppWidgetProvider::class.java))
      if (ids.isEmpty()) return

      val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
      val tzId = activeTimezoneSaved(context)
      val triggerAtMillis = nextTransitionTimeMillis(tzId) + 300L
      val pendingIntent = refreshPendingIntent(context)
      alarmManager.cancel(pendingIntent)

      val canExact =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
          runCatching { alarmManager.canScheduleExactAlarms() }.getOrDefault(false)

      if (canExact && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC, triggerAtMillis, pendingIntent)
      } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC, triggerAtMillis, pendingIntent)
      } else {
        alarmManager.set(AlarmManager.RTC, triggerAtMillis, pendingIntent)
      }
    }

    private fun cancelScheduledRefresh(context: Context) {
      val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
      alarmManager.cancel(refreshPendingIntent(context))
    }
  }
}
