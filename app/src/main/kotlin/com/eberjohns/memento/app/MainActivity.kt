package com.eberjohns.memento.app

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.eberjohns.memento.app.ui.DatabaseRecoveryScreen
import com.eberjohns.memento.app.ui.LifeOsShell
import com.eberjohns.memento.core.device.DeviceIdProvider
import com.eberjohns.memento.designsystem.theme.LifeOsTheme
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val deviceIdProvider: DeviceIdProvider by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        val createStartNs = System.nanoTime()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            LifeOsTheme {
                var deviceId by remember { mutableStateOf<String?>(null) }
                var dbError by remember { mutableStateOf<String?>(null) }

                LaunchedEffect(Unit) {
                    runCatching {
                        deviceIdProvider.getOrCreateDeviceId()
                    }.onSuccess { id ->
                        deviceId = id
                        val ms = (System.nanoTime() - createStartNs) / 1_000_000.0
                        Log.i("MEMENTO_PERF", "onCreate_to_ready_ms=%.2f".format(ms))
                    }.onFailure { err ->
                        dbError = err.message ?: "Unknown database error"
                    }
                }

                val error = dbError
                if (error != null) {
                    DatabaseRecoveryScreen(errorMessage = error)
                } else {
                    LifeOsShell(deviceId = deviceId)
                }
            }
        }
    }
}
