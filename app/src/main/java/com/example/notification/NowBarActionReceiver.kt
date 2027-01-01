package com.example.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Handles user dismissal or unpinning of the Samsung Now bar live notification so it is not
 * automatically reposted during the same session.
 */
class NowBarActionReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    when (intent.action) {
      NowBarNotificationHelper.ACTION_UNPIN_NOW_BAR -> {
        NowBarNotificationHelper.markDismissedByUser()
        NowBarNotificationHelper.cancel(context)
      }
      NowBarNotificationHelper.ACTION_DISMISSED_NOW_BAR -> {
        NowBarNotificationHelper.markDismissedByUser()
      }
    }
  }
}
