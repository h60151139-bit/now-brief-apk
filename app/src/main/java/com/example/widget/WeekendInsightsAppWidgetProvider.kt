package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R

/**
 * 2x1 pill-shaped home-screen widget dedicated to Weekend insights.
 * Iconless rounded pill with centered bold white text matching the Now brief widget family.
 * Tapping launches directly into the Weekend insights briefing screen.
 */
class WeekendInsightsAppWidgetProvider : AppWidgetProvider() {

  override fun onUpdate(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetIds: IntArray,
  ) {
    appWidgetIds.forEach { appWidgetId ->
      updateSingleWidget(context, appWidgetManager, appWidgetId)
    }
  }

  companion object {
    private const val REQUEST_CODE_OFFSET = 7100

    private fun updateSingleWidget(
      context: Context,
      appWidgetManager: AppWidgetManager,
      appWidgetId: Int,
    ) {
      val views = RemoteViews(context.packageName, R.layout.widget_weekend_insights_2x1)
      views.setInt(
        R.id.weekend_widget_title,
        "setBackgroundResource",
        R.drawable.widget_pill_weekend_insights,
      )
      views.setTextViewText(
        R.id.weekend_widget_title,
        context.getString(R.string.weekend_insights_title),
      )
      views.setTextColor(R.id.weekend_widget_title, Color.WHITE)

      val launchIntent =
        Intent(context, MainActivity::class.java).apply {
          action = MainActivity.ACTION_OPEN_WEEKEND_INSIGHTS
          flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
              Intent.FLAG_ACTIVITY_CLEAR_TOP or
              Intent.FLAG_ACTIVITY_SINGLE_TOP
          putExtra(MainActivity.EXTRA_OPEN_WEEKEND_INSIGHTS, true)
        }
      val pendingIntent =
        PendingIntent.getActivity(
          context,
          REQUEST_CODE_OFFSET + appWidgetId,
          launchIntent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
      views.setOnClickPendingIntent(R.id.weekend_widget_title, pendingIntent)
      appWidgetManager.updateAppWidget(appWidgetId, views)
    }
  }
}
