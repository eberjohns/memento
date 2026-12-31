package com.lifeos.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.lifeos.app.ui.DatabaseRecoveryScreen
import com.lifeos.app.ui.LifeOsShell
import com.lifeos.core.device.DeviceIdProvider
import com.lifeos.designsystem.theme.LifeOsTheme
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {

    private val deviceIdProvider: DeviceIdProvider by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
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
