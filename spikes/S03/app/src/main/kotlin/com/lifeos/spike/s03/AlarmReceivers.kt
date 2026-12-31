package com.lifeos.spike.s03

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra("id", 0)
        val label = intent.getStringExtra("label") ?: "Reminder"
        val scheduledMs = intent.getLongExtra("scheduled_ms", 0L)
        val firedMs = System.currentTimeMillis()
        val deltaSec = if (scheduledMs > 0L) (firedMs - scheduledMs) / 1000.0 else 0.0

        AlarmStore.ensureChannel(context)
        AlarmStore.appendLog(
            context,
            "FIRED '$label' at ${AlarmStore.formatTime(firedMs)} (delta: ${"%.1f".format(deltaSec)}s)",
        )

        val nm = context.getSystemService(NotificationManager::class.java)
        val notification = NotificationCompat.Builder(context, AlarmStore.CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("S03: $label")
            .setContentText("Fired at ${AlarmStore.formatTime(firedMs)} (delta ${"%.1f".format(deltaSec)}s)")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        nm.notify(id + 1000, notification)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            AlarmStore.rescheduleAll(context)
        }
    }
}
