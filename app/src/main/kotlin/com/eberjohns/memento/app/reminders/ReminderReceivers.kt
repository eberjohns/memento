package com.eberjohns.memento.app.reminders

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.eberjohns.memento.app.MainActivity
import com.eberjohns.memento.core.repository.EventRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getStringExtra("reminder_id") ?: return
        val eventTitle = intent.getStringExtra("event_title")?.takeIf { it.isNotBlank() }
            ?: "Memento Event Reminder"
        val eventLocation = intent.getStringExtra("event_location")?.takeIf { it.isNotBlank() }
        val contentText = if (eventLocation != null) {
            "Location: $eventLocation"
        } else {
            "Scheduled event starting soon"
        }

        ReminderScheduler.ensureChannel(context)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(
            context,
            reminderId.hashCode(),
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val nm = context.getSystemService(NotificationManager::class.java)
        val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(eventTitle)
            .setContentText(contentText)
            .setContentIntent(contentPi)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        nm.notify(reminderId.hashCode(), notification)

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                val repo = GlobalContext.getOrNull()?.get<EventRepository>()
                repo?.markReminderFired(reminderId)
            }
            pendingResult.finish()
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                runCatching {
                    val repo = GlobalContext.getOrNull()?.get<EventRepository>()
                    if (repo != null) {
                        ReminderScheduler.scheduleAllPending(context, repo)
                    }
                }
                pendingResult.finish()
            }
        }
    }
}
