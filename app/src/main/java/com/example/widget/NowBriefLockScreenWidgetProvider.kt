package com.example.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.model.BriefTimeBlock
import com.example.data.model.BriefTimePeriod
import com.example.data.model.ThemeOverride
import com.example.domain.BriefSchedule
import com.example.notification.NowBarNotificationHelper
import java.util.TimeZone

/**
 * 2x1 lock-screen Now brief pill widget synchronized with the shared BriefSchedule
 * evaluated in `activeTimezone`.
 */
class NowBriefLockScreenWidgetProvider : AppWidgetProvider() {

  override fun onUpdate(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetIds: IntArray,
  ) {
    val state = resolveWidgetState(context)
    appWidgetIds.forEach { appWidgetId ->
      updateSingleWidget(context, appWidgetManager, appWidgetId, state)
    }
    scheduleNextTransition(context)
  }

  override fun onEnabled(context: Context) {
    super.onEnabled(context)
    scheduleNextTransition(context)
  }

  override fun onDisabled(context: Context) {
    super.onDisabled(context)
    cancelScheduledTransition(context)
  }

  override fun onReceive(context: Context, intent: Intent) {
    super.onReceive(context, intent)
    when (intent.action) {
      ACTION_REFRESH_LOCK_WIDGET,
      Intent.ACTION_TIME_CHANGED,
      Intent.ACTION_TIMEZONE_CHANGED,
      Intent.ACTION_DATE_CHANGED,
      Intent.ACTION_BOOT_COMPLETED,
      -> {
        updateAllWidgets(context)
        scheduleNextTransition(context)
      }
    }
  }

  data class LockWidgetState(
    val title: String,
    val backgroundRes: Int,
    val badgeRes: Int,
  )

  companion object {
    const val ACTION_REFRESH_LOCK_WIDGET = "com.example.widget.ACTION_REFRESH_NOW_BRIEF_LOCK_WIDGET"
    private const val TRANSITION_REQUEST_CODE = 6090
    private const val PREFS_NAME = "now_brief_lock_widget_prefs"
    private const val KEY_ACTIVE_TIMEZONE = "active_timezone_id"
    private const val KEY_IS_CLOUDY = "is_cloudy_location"

    fun saveContextAndRefresh(
      context: Context,
      activeTimezoneId: String,
      isMiddayCloudy: Boolean = isCloudySaved(context),
      timeBlockOverride: BriefTimeBlock? = null,
    ) {
      context
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        .edit()
        .putString(KEY_ACTIVE_TIMEZONE, activeTimezoneId)
        .putBoolean(KEY_IS_CLOUDY, isMiddayCloudy)
        .apply()
      updateAllWidgets(context, timeBlockOverride = timeBlockOverride)
      scheduleNextTransition(context)
    }

    fun saveWeatherContextAndRefresh(context: Context, isMiddayCloudy: Boolean) {
      saveContextAndRefresh(
        context = context,
        activeTimezoneId = activeTimezoneSaved(context),
        isMiddayCloudy = isMiddayCloudy,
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

    fun resolveWidgetState(
      context: Context,
      activeTimezoneId: String = activeTimezoneSaved(context),
      nowEpochMs: Long = System.currentTimeMillis(),
      timeBlockOverride: BriefTimeBlock? = null,
    ): LockWidgetState {
      val block =
        timeBlockOverride
          ?: BriefSchedule.resolveBlockForTimezone(
            activeTimezoneId = activeTimezoneId,
            override = ThemeOverride.AUTO,
            nowEpochMs = nowEpochMs,
          )
      val badgeRes =
        when (block.period) {
          BriefTimePeriod.MORNING -> R.drawable.ic_widget_now_brief_badge
          BriefTimePeriod.AFTERNOON -> R.drawable.ic_lock_widget_badge_afternoon
          BriefTimePeriod.EVENING,
          BriefTimePeriod.NIGHT -> R.drawable.ic_widget_now_brief_badge_night
        }
      return LockWidgetState(
        title = block.label,
        backgroundRes = BriefSchedule.widgetBackgroundRes(block),
        badgeRes = badgeRes,
      )
    }

    fun nextTransitionTimeMillis(
      activeTimezoneId: String? = null,
      nowEpochMs: Long = System.currentTimeMillis(),
    ): Long = BriefSchedule.nextBoundaryTimeMillis(activeTimezoneId, nowEpochMs)

    fun updateAllWidgets(
      context: Context,
      timeBlockOverride: BriefTimeBlock? = null,
    ) {
      val manager = AppWidgetManager.getInstance(context)
      val ids =
        manager.getAppWidgetIds(ComponentName(context, NowBriefLockScreenWidgetProvider::class.java))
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
      state: LockWidgetState,
    ) {
      val views = RemoteViews(context.packageName, R.layout.widget_now_brief_lock_2x1)
      views.setInt(R.id.lock_widget_root, "setBackgroundResource", state.backgroundRes)
      views.setImageViewResource(R.id.lock_widget_badge, state.badgeRes)
      views.setTextViewText(R.id.lock_widget_title, state.title)

      val launchIntent =
        Intent(context, MainActivity::class.java).apply {
          action = MainActivity.ACTION_OPEN_FROM_WIDGET
          flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
              Intent.FLAG_ACTIVITY_CLEAR_TOP or
              Intent.FLAG_ACTIVITY_SINGLE_TOP
          putExtra(NowBarNotificationHelper.EXTRA_FROM_NOW_BAR, true)
          putExtra(MainActivity.EXTRA_LAUNCH_FROM_WIDGET, true)
        }
      val pendingIntent =
        PendingIntent.getActivity(
          context,
          TRANSITION_REQUEST_CODE + appWidgetId,
          launchIntent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
      views.setOnClickPendingIntent(R.id.lock_widget_root, pendingIntent)
      appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    private fun transitionPendingIntent(context: Context): PendingIntent {
      val intent =
        Intent(context, NowBriefLockScreenWidgetProvider::class.java).apply {
          action = ACTION_REFRESH_LOCK_WIDGET
        }
      return PendingIntent.getBroadcast(
        context,
        TRANSITION_REQUEST_CODE,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    }

    private fun scheduleNextTransition(context: Context) {
      val manager = AppWidgetManager.getInstance(context)
      val ids =
        manager.getAppWidgetIds(ComponentName(context, NowBriefLockScreenWidgetProvider::class.java))
      if (ids.isEmpty()) return

      val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
      val triggerAtMillis = nextTransitionTimeMillis(activeTimezoneSaved(context)) + 300L
      val pendingIntent = transitionPendingIntent(context)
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

    private fun cancelScheduledTransition(context: Context) {
      val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
      alarmManager.cancel(transitionPendingIntent(context))
    }
  }
}
