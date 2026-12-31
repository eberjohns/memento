package com.lifeos.spike.s03

import android.Manifest
import android.app.AlarmManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import java.util.Calendar

class MainActivity : ComponentActivity() {

    private var logs by mutableStateOf<List<String>>(emptyList())
    private var notificationsEnabled by mutableStateOf(false)
    private var exactAlarmGranted by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        refreshStatus()

        setContent {
            MaterialTheme {
                val notifLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) {
                    refreshStatus()
                }

                S03Screen(
                    notificationsEnabled = notificationsEnabled,
                    exactAlarmGranted = exactAlarmGranted,
                    logs = logs,
                    onRequestNotifications = {
                        if (Build.VERSION.SDK_INT >= 33) {
                            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                            })
                        }
                    },
                    onOpenExactAlarmSettings = {
                        startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                            data = Uri.parse("package:$packageName")
                        })
                    },
                    onOpenAppSettings = {
                        startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.parse("package:$packageName")
                        })
                    },
                    onSchedule = { id, label, triggerMs ->
                        AlarmStore.scheduleAlarm(this, id, label, triggerMs)
                        refreshStatus()
                    },
                    onRefresh = { refreshStatus() },
                    onClearLogs = {
                        AlarmStore.clearLogs(this)
                        refreshStatus()
                    },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }

    private fun refreshStatus() {
        notificationsEnabled = NotificationManagerCompat.from(this).areNotificationsEnabled()
        exactAlarmGranted = getSystemService(AlarmManager::class.java).canScheduleExactAlarms()
        logs = AlarmStore.getLogs(this)
    }
}

@Composable
private fun S03Screen(
    notificationsEnabled: Boolean,
    exactAlarmGranted: Boolean,
    logs: List<String>,
    onRequestNotifications: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onSchedule: (Int, String, Long) -> Unit,
    onRefresh: () -> Unit,
    onClearLogs: () -> Unit,
) {
    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("S03: MIUI Reminder Reliability", style = MaterialTheme.typography.titleLarge)

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Permissions", style = MaterialTheme.typography.titleMedium)
                    Text("Notifications enabled: $notificationsEnabled")
                    Text("Exact alarms granted: $exactAlarmGranted")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onRequestNotifications) { Text("Notif Perms") }
                        OutlinedButton(onClick = onOpenExactAlarmSettings) { Text("Exact Alarm") }
                        OutlinedButton(onClick = onOpenAppSettings) { Text("MIUI Info") }
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Schedule Test Alarms", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            onSchedule(1, "+1 min", System.currentTimeMillis() + 60_000L)
                        }) { Text("+1 min") }
                        Button(onClick = {
                            onSchedule(2, "+5 min", System.currentTimeMillis() + 5 * 60_000L)
                        }) { Text("+5 min") }
                        Button(onClick = {
                            onSchedule(3, "+60 min", System.currentTimeMillis() + 60 * 60_000L)
                        }) { Text("+60 min") }
                    }
                    Button(onClick = {
                        val cal = Calendar.getInstance().apply {
                            add(Calendar.DAY_OF_YEAR, 1)
                            set(Calendar.HOUR_OF_DAY, 7)
                            set(Calendar.MINUTE, 0)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        onSchedule(4, "Tomorrow 07:00", cal.timeInMillis)
                    }) {
                        Text("Tomorrow 07:00")
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onRefresh) { Text("Refresh Log") }
                OutlinedButton(onClick = onClearLogs) { Text("Clear Log") }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Event Log (newest first)", style = MaterialTheme.typography.titleMedium)
                    if (logs.isEmpty()) {
                        Text("No alarms scheduled or fired yet.")
                    } else {
                        logs.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }
        }
    }
}
