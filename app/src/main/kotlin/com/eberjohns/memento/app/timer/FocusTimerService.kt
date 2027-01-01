package com.eberjohns.memento.app.timer

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.eberjohns.memento.app.MainActivity
import com.eberjohns.memento.core.repository.PlanRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class FocusTimerState(
    val isRunning: Boolean = false,
    val isAlarmRinging: Boolean = false,
    val subjectType: String = "",
    val subjectId: String = "",
    val title: String = "",
    val targetMinutes: Int = 0,
    val remainingSeconds: Int = 0,
    val elapsedSeconds: Int = 0,
)

object FocusTimerManager {
    private val _state = MutableStateFlow(FocusTimerState())
    val state: StateFlow<FocusTimerState> = _state.asStateFlow()

    internal fun update(newState: FocusTimerState) {
        _state.value = newState
    }

    fun start(
        context: Context,
        subjectType: String,
        subjectId: String,
        title: String,
        minutes: Int,
        initialRemainingSec: Int? = null,
    ) {
        val intent = Intent(context, FocusTimerService::class.java).apply {
            action = FocusTimerService.ACTION_START
            putExtra(FocusTimerService.EXTRA_SUBJECT_TYPE, subjectType)
            putExtra(FocusTimerService.EXTRA_SUBJECT_ID, subjectId)
            putExtra(FocusTimerService.EXTRA_TITLE, title)
            putExtra(FocusTimerService.EXTRA_MINUTES, minutes.coerceAtLeast(1))
            if (initialRemainingSec != null && initialRemainingSec > 0) {
                putExtra(FocusTimerService.EXTRA_INITIAL_SECONDS, initialRemainingSec)
            }
        }
        context.startForegroundService(intent)
    }

    fun stopAndLog(context: Context) {
        val intent = Intent(context, FocusTimerService::class.java).apply {
            action = FocusTimerService.ACTION_STOP
        }
        context.startService(intent)
    }
}

class FocusTimerService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var timerJob: Job? = null
    private var activeRingtone: Ringtone? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val subjectType = intent.getStringExtra(EXTRA_SUBJECT_TYPE) ?: "habit"
                val subjectId = intent.getStringExtra(EXTRA_SUBJECT_ID) ?: ""
                val title = intent.getStringExtra(EXTRA_TITLE) ?: "Focus Timer"
                val minutes = intent.getIntExtra(EXTRA_MINUTES, 30).coerceAtLeast(1)
                val initialSec = intent.getIntExtra(EXTRA_INITIAL_SECONDS, minutes * 60).coerceAtLeast(1)
                startCountdown(subjectType, subjectId, title, minutes, initialSec)
            }
            ACTION_STOP -> {
                stopAndRecord()
            }
        }
        return START_NOT_STICKY
    }

    private fun startCountdown(
        subjectType: String,
        subjectId: String,
        title: String,
        minutes: Int,
        initialSec: Int = minutes * 60,
    ) {
        timerJob?.cancel()
        stopAlarmSound()
        ensureChannels()

        val totalSec = initialSec.coerceAtLeast(1)
        FocusTimerManager.update(
            FocusTimerState(
                isRunning = true,
                isAlarmRinging = false,
                subjectType = subjectType,
                subjectId = subjectId,
                title = title,
                targetMinutes = minutes,
                remainingSeconds = totalSec,
                elapsedSeconds = 0,
            )
        )

        startForeground(NOTIFICATION_ID, buildProgressNotification(title, totalSec))

        timerJob = scope.launch {
            var remaining = totalSec
            var elapsed = 0
            while (remaining > 0) {
                delay(1_000L)
                remaining -= 1
                elapsed += 1
                FocusTimerManager.update(
                    FocusTimerManager.state.value.copy(
                        remainingSeconds = remaining,
                        elapsedSeconds = elapsed,
                    )
                )
                val nm = getSystemService(NotificationManager::class.java)
                nm.notify(NOTIFICATION_ID, buildProgressNotification(title, remaining))
            }
            onTimerFinished(subjectType, subjectId, title, minutes)
        }
    }

    private fun onTimerFinished(
        subjectType: String,
        subjectId: String,
        title: String,
        minutes: Int,
    ) {
        FocusTimerManager.update(
            FocusTimerManager.state.value.copy(
                isRunning = false,
                isAlarmRinging = true,
                remainingSeconds = 0,
            )
        )
        logMinutesToRepository(subjectType, subjectId, title, minutes)
        saveRemainingToRepository(subjectType, subjectId, null)
        playAlarmSound()
        val nm = getSystemService(NotificationManager::class.java)
        nm.notify(NOTIFICATION_ID, buildAlarmNotification(title, minutes))
    }

    private fun stopAndRecord() {
        timerJob?.cancel()
        val current = FocusTimerManager.state.value
        val wasRinging = current.isAlarmRinging
        stopAlarmSound()

        if (current.isRunning && current.elapsedSeconds > 0 && !wasRinging) {
            val mins = ((current.elapsedSeconds + 30) / 60).coerceAtLeast(1)
            logMinutesToRepository(current.subjectType, current.subjectId, current.title, mins)
            saveRemainingToRepository(
                current.subjectType,
                current.subjectId,
                current.remainingSeconds.takeIf { it > 0 },
            )
        }
        FocusTimerManager.update(FocusTimerState())
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun saveRemainingToRepository(subjectType: String, subjectId: String, remainingSec: Int?) {
        if (subjectId.isBlank()) return
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                val repo = GlobalContext.getOrNull()?.get<PlanRepository>() ?: return@runCatching
                if (subjectType == "habit") {
                    repo.saveHabitTimerRemaining(subjectId, remainingSec, today)
                } else if (subjectType == "checklist_item") {
                    repo.saveChecklistTimerRemaining(subjectId, remainingSec, today)
                }
            }
        }
    }

    private fun logMinutesToRepository(
        subjectType: String,
        subjectId: String,
        title: String,
        minutes: Int,
    ) {
        if (subjectId.isBlank()) return
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        CoroutineScope(Dispatchers.IO).launch {
            runCatching {
                val repo = GlobalContext.getOrNull()?.get<PlanRepository>()
                repo?.recordTimedCompletion(
                    subjectType = subjectType,
                    subjectId = subjectId,
                    localDate = today,
                    minutes = minutes,
                    note = "$title (${minutes}m)",
                )
            }
        }
    }

    private fun playAlarmSound() {
        runCatching {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            activeRingtone = RingtoneManager.getRingtone(applicationContext, uri)?.also {
                it.play()
            }
        }
    }

    private fun stopAlarmSound() {
        runCatching { activeRingtone?.stop() }
        activeRingtone = null
    }

    private fun ensureChannels() {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(
                CHANNEL_PROGRESS,
                "Focus Timer",
                NotificationManager.IMPORTANCE_LOW,
            )
        )
        nm.createNotificationChannel(
            NotificationChannel(
                CHANNEL_ALARM,
                "Focus Timer Alarm",
                NotificationManager.IMPORTANCE_HIGH,
            )
        )
    }

    private fun buildProgressNotification(title: String, remainingSeconds: Int) =
        NotificationCompat.Builder(this, CHANNEL_PROGRESS)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(title)
            .setContentText("Remaining: %02d:%02d".format(remainingSeconds / 60, remainingSeconds % 60))
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openAppPendingIntent())
            .addAction(0, "Stop & Log", stopPendingIntent())
            .build()

    private fun buildAlarmNotification(title: String, minutes: Int) =
        NotificationCompat.Builder(this, CHANNEL_ALARM)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Timer Done: $title")
            .setContentText("Logged $minutes min. Tap Stop to dismiss alarm.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent())
            .addAction(0, "Stop Alarm", stopPendingIntent())
            .build()

    private fun openAppPendingIntent(): PendingIntent {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            this,
            101,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun stopPendingIntent(): PendingIntent {
        val intent = Intent(this, FocusTimerService::class.java).apply {
            action = ACTION_STOP
        }
        return PendingIntent.getService(
            this,
            102,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    override fun onDestroy() {
        timerJob?.cancel()
        stopAlarmSound()
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.eberjohns.memento.timer.START"
        const val ACTION_STOP = "com.eberjohns.memento.timer.STOP"
        const val EXTRA_SUBJECT_TYPE = "subject_type"
        const val EXTRA_SUBJECT_ID = "subject_id"
        const val EXTRA_TITLE = "title"
        const val EXTRA_MINUTES = "minutes"
        const val EXTRA_INITIAL_SECONDS = "initial_seconds"
        private const val CHANNEL_PROGRESS = "memento_timer_progress"
        private const val CHANNEL_ALARM = "memento_timer_alarm"
        private const val NOTIFICATION_ID = 4201
    }
}
