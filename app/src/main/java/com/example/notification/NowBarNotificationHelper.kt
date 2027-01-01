package com.example.notification

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.ComposedBrief
import com.example.data.model.UserPreferences
import com.example.data.model.WeatherForecast
import com.example.domain.WeatherCodeMapper

/**
 * Posts an Android 16 Live Update notification surfaced in Samsung One UI's lock-screen Now bar.
 *
 * Strictly restricted to Samsung devices; on all other devices this helper stays inactive and
 * cancels any existing notification. Respects the "Expand Now brief without unlocking" setting
 * so tapping the Now bar pill opens MainActivity over the lock screen when enabled.
 */
object NowBarNotificationHelper {

  const val CHANNEL_ID = "now_bar_live_brief"
  const val NOTIFICATION_ID = 4201
  const val EXTRA_FROM_NOW_BAR = "com.example.extra.FROM_NOW_BAR"
  const val ACTION_UNPIN_NOW_BAR = "com.example.action.UNPIN_NOW_BAR"
  const val ACTION_DISMISSED_NOW_BAR = "com.example.action.DISMISSED_NOW_BAR"
  private const val EXTRA_REQUEST_PROMOTED_ONGOING = "android.requestPromotedOngoing"

  @Volatile
  private var dismissedByUser: Boolean = false

  /** True only on Samsung hardware running One UI. */
  fun isSamsungDevice(): Boolean =
    Build.MANUFACTURER.equals("samsung", ignoreCase = true) ||
      Build.BRAND.equals("samsung", ignoreCase = true)

  fun hasNotificationPermission(context: Context): Boolean =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    } else {
      true
    }

  fun canPostPromotedNotifications(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < 36) return true
    val nm = context.getSystemService(NotificationManager::class.java) ?: return false
    return runCatching { nm.canPostPromotedNotifications() }.getOrDefault(false)
  }

  fun openPromotionSettings(context: Context) {
    if (Build.VERSION.SDK_INT >= 36) {
      val intent =
        Intent(Settings.ACTION_APP_NOTIFICATION_PROMOTION_SETTINGS).apply {
          putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      try {
        context.startActivity(intent)
        return
      } catch (_: ActivityNotFoundException) {
        // Fallback below
      }
    }
    val fallback =
      Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    runCatching { context.startActivity(fallback) }
  }

  fun markDismissedByUser() {
    dismissedByUser = true
  }

  fun resetDismissed() {
    dismissedByUser = false
  }

  fun ensureChannel(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val nm = context.getSystemService(NotificationManager::class.java) ?: return
    val channel =
      NotificationChannel(
          CHANNEL_ID,
          "Now bar (Samsung lock screen)",
          NotificationManager.IMPORTANCE_DEFAULT,
        )
        .apply {
          description = "Live Now brief pill on the Samsung lock screen Now bar."
          lockscreenVisibility = Notification.VISIBILITY_PUBLIC
          setShowBadge(false)
          setSound(null, null)
          enableVibration(false)
        }
    nm.createNotificationChannel(channel)
  }

  fun updateOrCancel(
    context: Context,
    forecast: WeatherForecast?,
    brief: ComposedBrief?,
    preferences: UserPreferences,
  ) {
    if (!isSamsungDevice()) {
      cancel(context)
      return
    }
    if (dismissedByUser || !hasNotificationPermission(context) || forecast == null || brief == null) {
      if (!hasNotificationPermission(context)) cancel(context)
      return
    }

    ensureChannel(context)
    val nm = context.getSystemService(NotificationManager::class.java) ?: return

    val tempShort = preferences.temperatureUnit.formatShort(forecast.currentTempC, includeUnitLetter = false)
    val condition =
      WeatherCodeMapper.mapToLabel(
        forecast.currentWeatherCode,
        forecast.currentIsDay,
        isArabic = false,
      )
    val body =
      listOfNotNull(
          tempShort.takeIf { it.isNotBlank() },
          condition.takeIf { it.isNotBlank() },
          forecast.location.name.takeIf { it.isNotBlank() },
        )
        .joinToString(" · ")

    val openIntent =
      Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        putExtra(EXTRA_FROM_NOW_BAR, true)
      }
    val contentPendingIntent =
      PendingIntent.getActivity(
        context,
        NOTIFICATION_ID,
        openIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val unpinIntent =
      Intent(context, NowBarActionReceiver::class.java).apply {
        action = ACTION_UNPIN_NOW_BAR
      }
    val unpinPendingIntent =
      PendingIntent.getBroadcast(
        context,
        NOTIFICATION_ID + 1,
        unpinIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val deleteIntent =
      Intent(context, NowBarActionReceiver::class.java).apply {
        action = ACTION_DISMISSED_NOW_BAR
      }
    val deletePendingIntent =
      PendingIntent.getBroadcast(
        context,
        NOTIFICATION_ID + 2,
        deleteIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

    val builder =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Notification.Builder(context, CHANNEL_ID)
      } else {
        @Suppress("DEPRECATION")
        Notification.Builder(context)
      }

    builder
      .setSmallIcon(R.drawable.ic_now_bar_sun)
      .setContentTitle(brief.greeting)
      .setContentText(body)
      .setSubText(context.getString(R.string.app_name))
      .setOngoing(true)
      .setOnlyAlertOnce(true)
      .setShowWhen(false)
      .setCategory(Notification.CATEGORY_STATUS)
      .setVisibility(
        if (preferences.expandWithoutUnlocking) Notification.VISIBILITY_PUBLIC
        else Notification.VISIBILITY_PRIVATE
      )
      .setContentIntent(contentPendingIntent)
      .setDeleteIntent(deletePendingIntent)
      .addAction(
        Notification.Action.Builder(null, "Unpin", unpinPendingIntent).build()
      )

    // Request promotion onto Samsung One UI Now bar / Android 16 Live Updates surface
    if (Build.VERSION.SDK_INT >= 36) {
      builder.setRequestPromotedOngoing(true)
      builder.setShortCriticalText(tempShort.take(6))
    } else {
      builder.addExtras(Bundle().apply { putBoolean(EXTRA_REQUEST_PROMOTED_ONGOING, true) })
    }

    runCatching { nm.notify(NOTIFICATION_ID, builder.build()) }
  }

  fun cancel(context: Context) {
    val nm = context.getSystemService(NotificationManager::class.java) ?: return
    nm.cancel(NOTIFICATION_ID)
  }
}
