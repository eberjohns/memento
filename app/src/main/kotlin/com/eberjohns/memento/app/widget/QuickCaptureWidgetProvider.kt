package com.eberjohns.memento.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.eberjohns.memento.app.MainActivity
import com.eberjohns.memento.app.R

class QuickCaptureWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        for (appWidgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_quick_capture)
            views.setOnClickPendingIntent(
                R.id.btn_quick_note,
                tabPendingIntent(context, "home", 201),
            )
            views.setOnClickPendingIntent(
                R.id.btn_quick_diary,
                tabPendingIntent(context, "diary", 202),
            )
            views.setOnClickPendingIntent(
                R.id.btn_quick_event,
                tabPendingIntent(context, "calendar", 203),
            )
            views.setOnClickPendingIntent(
                R.id.btn_quick_habits,
                tabPendingIntent(context, "habits", 204),
            )
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }

    private fun tabPendingIntent(context: Context, tab: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            action = ACTION_OPEN_TAB
            putExtra(EXTRA_TAB, tab)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    companion object {
        const val ACTION_OPEN_TAB = "com.eberjohns.memento.widget.OPEN_TAB"
        const val EXTRA_TAB = "navigate_tab"
    }
}
