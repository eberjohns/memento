package com.eberjohns.memento.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.eberjohns.memento.app.MainActivity
import com.eberjohns.memento.app.R
import com.eberjohns.memento.core.repository.PlanRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HabitsChecklistWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            val summary = runCatching {
                val repo = GlobalContext.getOrNull()?.get<PlanRepository>() ?: return@runCatching null
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                val habits = repo.observeActiveHabits().first()
                val completions = repo.observeTodayCompletions(today).first()
                    .filter { it.subjectType == "habit" }
                    .map { it.subjectId }
                    .toSet()
                val checklists = repo.observeChecklists().first()
                val items = if (checklists.isNotEmpty()) {
                    repo.observeChecklistItems(checklists.first().id).first()
                } else {
                    emptyList()
                }

                buildString {
                    habits.take(3).forEach { h ->
                        val mark = if (h.id in completions) "✓" else "○"
                        appendLine("$mark ${h.title}")
                    }
                    items.filter { it.parentId == null }.take(3).forEach { itItem ->
                        val mark = if (itItem.checkedAt != null) "✓" else "□"
                        appendLine("$mark ${itItem.text}")
                    }
                }.trim().ifBlank { "No habits or checklist items yet." }
            }.getOrNull() ?: "Tap to open Habits & Checklist"

            val openIntent = Intent(context, MainActivity::class.java).apply {
                action = QuickCaptureWidgetProvider.ACTION_OPEN_TAB
                putExtra(QuickCaptureWidgetProvider.EXTRA_TAB, "habits")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pi = PendingIntent.getActivity(
                context,
                301,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

            for (id in appWidgetIds) {
                val views = RemoteViews(context.packageName, R.layout.widget_habits_list)
                views.setTextViewText(R.id.widget_habits_body, summary)
                views.setOnClickPendingIntent(R.id.widget_habits_root, pi)
                appWidgetManager.updateAppWidget(id, views)
            }
            pendingResult.finish()
        }
    }
}
