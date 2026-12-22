package com.mangoloads.player.ui.cinema

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.library.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.collectLatest
import android.content.SharedPreferences
import java.text.DateFormat
import java.util.Date

internal val LocalImdbSnapshot = staticCompositionLocalOf<RatingsSnapshot?> { null }

@Composable
internal fun rememberImdbRatings(tree: String, titles: List<LocalTitle>): RatingsSnapshot? {
    val context = LocalContext.current.applicationContext
    val prefs = remember(context, tree) { listingPreferences(context, tree) }
    val keys = remember(titles) { imdbBindingPreferenceKeys(titles) }
    LaunchedEffect(prefs, titles, keys) {
        callbackFlow<Unit> {
            val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
                if (key == null || key in keys) trySend(Unit)
            }
            prefs.registerOnSharedPreferenceChangeListener(listener)
            trySend(Unit)
            awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
        }.conflate().collectLatest {
            delay(100)
            val ids = withContext(Dispatchers.IO) { selectedImdbIds(context, tree, titles) }
            ImdbRatings.match(context, ids)
        }
    }
    return ImdbRatings.snapshot.collectAsState().value
}

@Composable
internal fun ImdbRatingsSettings() {
    val context = LocalContext.current.applicationContext
    val links = LocalUriHandler.current
    val snapshot by ImdbRatings.snapshot.collectAsState()
    val status by ImdbRatings.status.collectAsState()
    val progress by ImdbRatings.progress.collectAsState()
    var confirm by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }
    val importFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) ImdbRatings.startImport(context, uri)
    }
    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("IMDb ratings", style = MaterialTheme.typography.titleLarge)
        Text("Optionally import a dated personal-use ratings snapshot. A download fetches one shared file. Your titles stay on this phone. Refresh is optional.")
        snapshot?.let { Text("Imported ${DateFormat.getDateInstance().format(Date(it.importedAt))}") }
        Text(status, style = MaterialTheme.typography.bodySmall)
        if (progress != null) {
            LinearProgressIndicator(progress = { (progress ?: 0) / 100f }, modifier = Modifier.fillMaxWidth())
            TextButton(onClick = { ImdbRatings.cancelImport() }) { Text("Cancel") }
        }
        Button(enabled = progress == null, onClick = { confirm = true }) { Text(if (snapshot == null) "Download ratings" else "Refresh ratings") }
        TextButton(enabled = progress == null, onClick = { importFile.launch(arrayOf("application/gzip", "application/x-gzip", "application/octet-stream")) }) { Text("Import downloaded file") }
        TextButton(onClick = {
            try { links.openUri(IMDbPage) } catch (_: android.content.ActivityNotFoundException) {}
        }) { Text("Official download page") }
        TextButton(enabled = progress == null, onClick = { confirmClear = true }) { Text("Clear ratings") }
        Text(IMDbCredit, style = MaterialTheme.typography.bodySmall)
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false },
        title = { Text("Download personal-use ratings?") },
        text = { Text("Fetch the official IMDb ratings file over HTTPS. No title names are sent.") },
        confirmButton = { TextButton(onClick = {
            confirm = false
            ImdbRatings.startImport(context, null)
        }) { Text("Download") } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancel") } })
    if (confirmClear) AlertDialog(onDismissRequest = { confirmClear = false },
        title = { Text("Clear imported ratings?") },
        text = { Text("Removes the local ratings copy from this app. Your imported source file is not deleted.") },
        confirmButton = { TextButton(onClick = {
            confirmClear = false
            ImdbRatings.startClear(context)
        }) { Text("Clear") } },
        dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Cancel") } })
}

@Composable
internal fun ImdbDetailFact(listing: StoreListing?, onMatch: () -> Unit) {
    val snapshot = LocalImdbSnapshot.current
    val score = listing?.displayAudienceScore(snapshot)
    if (score != null) {
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("IMDb rating", style = MaterialTheme.typography.labelLarge)
            Text("${String.format(java.util.Locale.US, "%.1f", score.value)}/10 · ${score.source}",
                style = MaterialTheme.typography.bodyMedium)
            if (snapshot != null && listing?.audienceScore == null) {
                Text("Snapshot: ${DateFormat.getDateInstance().format(Date(snapshot.importedAt))}",
                    style = MaterialTheme.typography.bodySmall)
                snapshot.ratings[listing?.id]?.let {
                    Text("${java.text.NumberFormat.getIntegerInstance().format(it.votes)} votes",
                        style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    } else if (listing == null || !listing.id.startsWith("tt")) {
        TextButton(onClick = onMatch) { Text("Correct title match") }
    }
}
