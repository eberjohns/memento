package com.lifeos.spike.s03

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ScheduledAlarm(
    val id: Int,
    val label: String,
    val triggerAtMs: Long,
)

object AlarmStore {
    private const val PREFS = "s03_alarms"
    private const val KEY_ALARMS = "alarms"
    private const val KEY_LOGS = "logs"
    const val CHANNEL_ID = "s03_reminders"

    fun ensureChannel(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            "S03 Test Reminders",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Exact alarm reliability test notifications"
        }
        nm.createNotificationChannel(channel)
    }

    fun scheduleAlarm(context: Context, id: Int, label: String, triggerAtMs: Long) {
        ensureChannel(context)
        saveAlarm(context, ScheduledAlarm(id, label, triggerAtMs))
        scheduleWithAlarmManager(context, id, label, triggerAtMs)
        appendLog(context, "SCHEDULED '$label' for ${formatTime(triggerAtMs)}")
    }

    fun scheduleWithAlarmManager(context: Context, id: Int, label: String, triggerAtMs: Long) {
        val am = context.getSystemService(AlarmManager::class.java)
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("id", id)
            putExtra("label", label)
            putExtra("scheduled_ms", triggerAtMs)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pi)
    }

    fun rescheduleAll(context: Context): Int {
        val now = System.currentTimeMillis()
        val future = getAlarms(context).filter { it.triggerAtMs > now }
        future.forEach { scheduleWithAlarmManager(context, it.id, it.label, it.triggerAtMs) }
        appendLog(context, "BOOT_RESCHEDULED ${future.size} alarm(s) at ${formatTime(now)}")
        return future.size
    }

    fun getAlarms(context: Context): List<ScheduledAlarm> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_ALARMS, "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.lines().mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size == 3) {
                ScheduledAlarm(parts[0].toInt(), parts[1], parts[2].toLong())
            } else null
        }
    }

    private fun saveAlarm(context: Context, alarm: ScheduledAlarm) {
        val updated = getAlarms(context).filterNot { it.id == alarm.id } + alarm
        val serialized = updated.joinToString("\n") { "${it.id}|${it.label}|${it.triggerAtMs}" }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ALARMS, serialized)
            .apply()
    }

    fun appendLog(context: Context, line: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val existing = prefs.getString(KEY_LOGS, "") ?: ""
        val next = (listOf(line) + existing.lines().filter { it.isNotBlank() }).take(40).joinToString("\n")
        prefs.edit().putString(KEY_LOGS, next).apply()
    }

    fun getLogs(context: Context): List<String> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_LOGS, "") ?: ""
        return raw.lines().filter { it.isNotBlank() }
    }

    fun clearLogs(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(KEY_LOGS).apply()
    }

    fun formatTime(ms: Long): String {
        return SimpleDateFormat("MM-dd HH:mm:ss", Locale.US).format(Date(ms))
    }
}
