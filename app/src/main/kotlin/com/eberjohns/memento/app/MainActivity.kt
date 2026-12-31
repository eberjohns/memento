package com.eberjohns.memento.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.IntentCompat
import androidx.lifecycle.lifecycleScope
import com.eberjohns.memento.app.ui.DatabaseRecoveryScreen
import com.eberjohns.memento.app.ui.LifeOsShell
import com.eberjohns.memento.core.device.DeviceIdProvider
import com.eberjohns.memento.core.parser.EventTextParser
import com.eberjohns.memento.core.repository.IntakeRepository
import com.eberjohns.memento.core.time.Clock
import com.eberjohns.memento.designsystem.theme.LifeOsTheme
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.koin.android.ext.android.inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class MainActivity : ComponentActivity() {

    private val deviceIdProvider: DeviceIdProvider by inject()
    private val intakeRepository: IntakeRepository by inject()
    private val clock: Clock by inject()

    private var sharedProposalTick by mutableIntStateOf(0)
    private var requestedTab by mutableStateOf<String?>(null)
    private var requestedTabTick by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        val createStartNs = System.nanoTime()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleWidgetTab(intent)
        handleIncomingShare(intent)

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
                    LifeOsShell(
                        deviceId = deviceId,
                        sharedProposalTick = sharedProposalTick,
                        requestedTab = requestedTab,
                        requestedTabTick = requestedTabTick,
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleWidgetTab(intent)
        handleIncomingShare(intent)
    }

    private fun handleWidgetTab(intent: Intent?) {
        val tab = intent?.getStringExtra(
            com.eberjohns.memento.app.widget.QuickCaptureWidgetProvider.EXTRA_TAB
        ) ?: return
        requestedTab = tab
        requestedTabTick += 1
        intent.removeExtra(com.eberjohns.memento.app.widget.QuickCaptureWidgetProvider.EXTRA_TAB)
    }

    private fun handleIncomingShare(intent: Intent?) {
        if (intent == null) return
        val action = intent.action
        if (action != Intent.ACTION_SEND && action != Intent.ACTION_SEND_MULTIPLE) return

        val sharedText = listOfNotNull(
            intent.getStringExtra(Intent.EXTRA_SUBJECT)?.takeIf { it.isNotBlank() },
            intent.getStringExtra(Intent.EXTRA_TEXT)?.takeIf { it.isNotBlank() },
        ).joinToString("\n").ifBlank {
            val clip = intent.clipData
            if (clip != null && clip.itemCount > 0) {
                (0 until clip.itemCount)
                    .mapNotNull { clip.getItemAt(it).text?.toString()?.takeIf { s -> s.isNotBlank() } }
                    .joinToString("\n")
                    .ifBlank { null }
            } else {
                null
            }
        }
        val uris = when (action) {
            Intent.ACTION_SEND -> listOfNotNull(
                IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
            )
            Intent.ACTION_SEND_MULTIPLE -> IntentCompat.getParcelableArrayListExtra(
                intent,
                Intent.EXTRA_STREAM,
                Uri::class.java,
            ).orEmpty()
            else -> emptyList()
        }
        if (sharedText == null && uris.isEmpty()) return
        val sourceApp = callingPackage ?: referrer?.host

        lifecycleScope.launch {
            val savedPaths = copySharedUrisToAppStorage(uris)
            val ocrText = runOcrOnUris(uris)
            val parsed = EventTextParser.parse(
                rawText = sharedText,
                ocrText = ocrText,
                nowEpochMs = clock.nowEpochMs(),
            )
            intakeRepository.saveSharedIntakeAndProposal(
                sourceApp = sourceApp,
                rawText = sharedText,
                ocrText = ocrText,
                uris = savedPaths.ifEmpty { uris.map { it.toString() } },
                parsedTitle = parsed.title,
                parsedStartAt = parsed.startAtMs,
                parsedLocation = parsed.location,
                attachmentUri = savedPaths.firstOrNull(),
            )
            sharedProposalTick += 1
        }
        intent.action = null
    }

    private suspend fun copySharedUrisToAppStorage(uris: List<Uri>): List<String> = withContext(Dispatchers.IO) {
        if (uris.isEmpty()) return@withContext emptyList()
        val intakeDir = java.io.File(filesDir, "shared_intake").apply { mkdirs() }
        uris.mapNotNull { uri ->
            runCatching {
                val ext = contentResolver.getType(uri)?.substringAfterLast('/')?.take(8) ?: "img"
                val dest = java.io.File(intakeDir, "share_${System.nanoTime()}.$ext")
                contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { output ->
                        input.copyTo(output)
                    }
                } ?: return@runCatching null
                dest.absolutePath
            }.getOrNull()
        }
    }

    private suspend fun runOcrOnUris(uris: List<Uri>): String? = withContext(Dispatchers.Default) {
        if (uris.isEmpty()) return@withContext null
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val chunks = uris.mapNotNull { uri ->
            runCatching {
                val image = InputImage.fromFilePath(this@MainActivity, uri)
                suspendCancellableCoroutine<String> { cont ->
                    recognizer.process(image)
                        .addOnSuccessListener { cont.resume(it.text) }
                        .addOnFailureListener { cont.resumeWithException(it) }
                }
            }.getOrNull()
        }
        chunks.filter { it.isNotBlank() }.joinToString("\n").ifBlank { null }
    }
}
