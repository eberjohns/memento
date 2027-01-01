package com.eberjohns.memento.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.eberjohns.memento.app.MainActivity
import com.eberjohns.memento.app.R
import com.eberjohns.memento.core.repository.NoteRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext

class PinnedNoteWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            val notePair = runCatching {
                val repo = GlobalContext.getOrNull()?.get<NoteRepository>() ?: return@runCatching null
                val notes = repo.observeActiveNotes().first()
                val note = notes.firstOrNull { it.pinned } ?: notes.firstOrNull()
                if (note != null) {
                    val title = note.title?.takeIf { it.isNotBlank() }
                        ?: if (note.pinned) "Pinned Note" else "Latest Note"
                    title to note.body
                } else {
                    null
                }
            }.getOrNull()

            val openIntent = Intent(context, MainActivity::class.java).apply {
                action = QuickCaptureWidgetProvider.ACTION_OPEN_TAB
                putExtra(QuickCaptureWidgetProvider.EXTRA_TAB, "notes")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pi = PendingIntent.getActivity(
                context,
                302,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

            for (id in appWidgetIds) {
                val views = RemoteViews(context.packageName, R.layout.widget_pinned_note)
                views.setTextViewText(R.id.widget_note_title, notePair?.first ?: "Pinned Note")
                views.setTextViewText(
                    R.id.widget_note_body,
                    notePair?.second ?: "Pin a note in Memento to see it here.",
                )
                views.setOnClickPendingIntent(R.id.widget_note_root, pi)
                appWidgetManager.updateAppWidget(id, views)
            }
            pendingResult.finish()
        }
    }
}
