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
import android.content.SharedPreferences
import java.text.DateFormat
import java.util.Date

internal val LocalImdbSnapshot = staticCompositionLocalOf<RatingsSnapshot?> { null }

@Composable
internal fun rememberImdbRatings(tree: String, titles: List<LocalTitle>): RatingsSnapshot? {
    val context = LocalContext.current.applicationContext
    val prefs = remember(context, tree) { listingPreferences(context, tree) }
    var revision by remember(prefs) { mutableIntStateOf(0) }
    DisposableEffect(prefs) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> revision++ }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    LaunchedEffect(tree, titles, revision) {
        val ids = withContext(Dispatchers.IO) { selectedImdbIds(context, tree, titles) }
        ImdbRatings.match(context, ids)
    }
    return ImdbRatings.snapshot.collectAsState().value
}

@Composable
internal fun ImdbRatingsSettings() {
    val context = LocalContext.current.applicationContext
    val links = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val snapshot by ImdbRatings.snapshot.collectAsState()
    val status by ImdbRatings.status.collectAsState()
    val progress by ImdbRatings.progress.collectAsState()
    var confirm by remember { mutableStateOf(false) }
    var job by remember { mutableStateOf<Job?>(null) }
    val importFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) job = scope.launch { ImdbRatings.import(context, uri) }
    }
    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("IMDb ratings", style = MaterialTheme.typography.titleLarge)
        Text("Optionally import a dated personal-use ratings snapshot. A download fetches one shared file. Your titles stay on this phone. Refresh is optional.")
        snapshot?.let { Text("Imported ${DateFormat.getDateInstance().format(Date(it.importedAt))}") }
        Text(status, style = MaterialTheme.typography.bodySmall)
        if (progress != null) {
            LinearProgressIndicator(progress = { (progress ?: 0) / 100f }, modifier = Modifier.fillMaxWidth())
            TextButton(onClick = { job?.cancel() }) { Text("Cancel") }
        }
        Button(enabled = progress == null, onClick = { confirm = true }) { Text(if (snapshot == null) "Download ratings" else "Refresh ratings") }
        TextButton(enabled = progress == null, onClick = { importFile.launch(arrayOf("application/gzip", "application/x-gzip", "application/octet-stream")) }) { Text("Import downloaded file") }
        TextButton(onClick = { links.openUri(IMDbPage) }) { Text("Official download page") }
        TextButton(enabled = progress == null, onClick = { job = scope.launch { ImdbRatings.clear(context) } }) { Text("Clear ratings") }
        Text(IMDbCredit, style = MaterialTheme.typography.bodySmall)
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false },
        title = { Text("Download personal-use ratings?") },
        text = { Text("Fetch the official IMDb ratings file over HTTPS. No title names are sent.") },
        confirmButton = { TextButton(onClick = {
            confirm = false
            job = scope.launch { ImdbRatings.import(context, null) }
        }) { Text("Download") } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancel") } })
}

@Composable
internal fun ImdbDetailFact(listing: StoreListing?, onMatch: () -> Unit) {
    val snapshot = LocalImdbSnapshot.current
    val score = listing?.displayAudienceScore(snapshot)
    var settings by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text("IMDb rating", style = MaterialTheme.typography.labelLarge)
        if (score != null) {
            Text("${String.format(java.util.Locale.US, "%.1f", score.value)}/10 · ${score.source}",
                style = MaterialTheme.typography.bodyMedium)
            if (snapshot != null && listing?.audienceScore == null) {
                Text("Snapshot: ${DateFormat.getDateInstance().format(Date(snapshot.importedAt))}",
                    style = MaterialTheme.typography.bodySmall)
            }
        } else {
            Text(if (listing == null || !listing.id.startsWith("tt")) "No confirmed IMDb match"
                else if (snapshot == null) "Import a personal ratings snapshot to check"
                else "No rating in this snapshot", style = MaterialTheme.typography.bodyMedium)
        }
        if (listing == null || !listing.id.startsWith("tt")) {
            TextButton(onClick = onMatch) { Text("Correct title match") }
        }
        TextButton(onClick = { settings = true }) { Text("IMDb ratings settings") }
    }
    if (settings) AlertDialog(onDismissRequest = { settings = false },
        title = { Text("IMDb ratings") },
        text = { androidx.compose.foundation.layout.Box(Modifier.heightIn(max = 480.dp)) { ImdbRatingsSettings() } },
        confirmButton = { TextButton(onClick = { settings = false }) { Text("Done") } })
}
