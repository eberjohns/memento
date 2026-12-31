package com.eberjohns.memento.app.reminders

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.eberjohns.memento.core.repository.EventRepository

object ReminderScheduler {
    const val CHANNEL_ID = "memento_reminders"

    fun ensureChannel(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Event Reminders",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Scheduled event reminders in Memento"
        }
        nm.createNotificationChannel(channel)
    }

    suspend fun scheduleAllPending(context: Context, eventRepository: EventRepository) {
        ensureChannel(context)
        val am = context.getSystemService(AlarmManager::class.java)
        if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) return

        val now = System.currentTimeMillis()
        eventRepository.getPendingReminders()
            .filter { it.fireAt > now }
            .forEach { reminder ->
                val event = eventRepository.getEventById(reminder.subjectId)
                val intent = Intent(context, ReminderReceiver::class.java).apply {
                    putExtra("reminder_id", reminder.id)
                    putExtra("subject_id", reminder.subjectId)
                    putExtra("event_title", event?.title ?: "Memento Event Reminder")
                    putExtra("event_location", event?.location)
                }
                val pi = PendingIntent.getBroadcast(
                    context,
                    reminder.id.hashCode(),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminder.fireAt, pi)
            }
    }
}
