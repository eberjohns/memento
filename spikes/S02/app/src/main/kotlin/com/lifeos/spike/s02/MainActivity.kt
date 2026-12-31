package com.lifeos.spike.s02

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.IntentCompat
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class ShareSnapshot(
    val action: String?,
    val mimeType: String?,
    val sourceApp: String?,
    val subject: String?,
    val text: String?,
    val streamUris: List<Uri>,
)

data class OcrResultItem(
    val label: String,
    val elapsedMs: Long,
    val textLength: Int,
    val recognizedText: String,
    val error: String? = null,
)

class MainActivity : ComponentActivity() {

    private var snapshot by mutableStateOf<ShareSnapshot?>(null)
    private var ocrResults by mutableStateOf<List<OcrResultItem>>(emptyList())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIncomingIntent(intent)

        setContent {
            MaterialTheme {
                val scope = rememberCoroutineScope()
                val pickerLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.GetMultipleContents()
                ) { uris ->
                    if (uris.isNotEmpty()) {
                        scope.launch {
                            ocrResults = runOcrBatch(uris)
                        }
                    }
                }

                S02Screen(
                    snapshot = snapshot,
                    ocrResults = ocrResults,
                    onPickPosters = { pickerLauncher.launch("image/*") },
                    onRunOcrOnShared = {
                        val uris = snapshot?.streamUris.orEmpty()
                        if (uris.isNotEmpty()) {
                            scope.launch {
                                ocrResults = runOcrBatch(uris)
                            }
                        }
                    },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        val action = intent.action
        if (action != Intent.ACTION_SEND && action != Intent.ACTION_SEND_MULTIPLE) return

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

        snapshot = ShareSnapshot(
            action = action,
            mimeType = intent.type,
            sourceApp = callingPackage ?: referrer?.host ?: referrer?.toString(),
            subject = intent.getStringExtra(Intent.EXTRA_SUBJECT),
            text = intent.getStringExtra(Intent.EXTRA_TEXT),
            streamUris = uris,
        )
    }

    private suspend fun runOcrBatch(uris: List<Uri>): List<OcrResultItem> = withContext(Dispatchers.Default) {
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        uris.mapIndexed { index, uri ->
            val t0 = System.nanoTime()
            runCatching {
                val image = InputImage.fromFilePath(this@MainActivity, uri)
                val resultText = suspendCancellableCoroutine { cont ->
                    recognizer.process(image)
                        .addOnSuccessListener { visionText ->
                            cont.resume(visionText.text)
                        }
                        .addOnFailureListener { err ->
                            cont.resumeWithException(err)
                        }
                }
                val ms = (System.nanoTime() - t0) / 1_000_000L
                OcrResultItem(
                    label = "Poster #${index + 1} (${uri.lastPathSegment ?: uri.toString()})",
                    elapsedMs = ms,
                    textLength = resultText.length,
                    recognizedText = resultText,
                )
            }.getOrElse { err ->
                val ms = (System.nanoTime() - t0) / 1_000_000L
                OcrResultItem(
                    label = "Poster #${index + 1}",
                    elapsedMs = ms,
                    textLength = 0,
                    recognizedText = "",
                    error = err.message ?: "OCR failed",
                )
            }
        }
    }
}

@Composable
private fun S02Screen(
    snapshot: ShareSnapshot?,
    ocrResults: List<OcrResultItem>,
    onPickPosters: () -> Unit,
    onRunOcrOnShared: () -> Unit,
) {
    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("S02: Share Intake & Poster OCR", style = MaterialTheme.typography.titleLarge)

            Button(onClick = onPickPosters, modifier = Modifier.fillMaxWidth()) {
                Text("Pick Poster(s) for OCR (Gallery)")
            }

            if (snapshot != null && snapshot.streamUris.isNotEmpty()) {
                Button(onClick = onRunOcrOnShared, modifier = Modifier.fillMaxWidth()) {
                    Text("Run OCR on ${snapshot.streamUris.size} Shared Image(s)")
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                SelectionContainer {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Last Shared Intent", style = MaterialTheme.typography.titleMedium)
                        if (snapshot == null) {
                            Text("Nothing shared yet. Share from WhatsApp, Instagram, Browser, or Gallery to 'S02 Share & OCR'.")
                        } else {
                            Text("Action: ${snapshot.action}")
                            Text("MIME: ${snapshot.mimeType}")
                            Text("Source app / referrer: ${snapshot.sourceApp ?: "(unavailable)"}")
                            Text("Subject: ${snapshot.subject ?: "(null)"}")
                            Text("EXTRA_TEXT: ${snapshot.text ?: "(null)"}")
                            Text("EXTRA_STREAM count: ${snapshot.streamUris.size}")
                            snapshot.streamUris.forEachIndexed { idx, uri ->
                                Text("  [$idx] $uri", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            ocrResults.forEach { item ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    SelectionContainer {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(item.label, style = MaterialTheme.typography.titleMedium)
                            Text("Time: ${item.elapsedMs} ms | Length: ${item.textLength} chars")
                            if (item.error != null) {
                                Text("Error: ${item.error}", color = MaterialTheme.colorScheme.error)
                            } else {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = item.recognizedText.ifBlank { "(no text detected)" },
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
