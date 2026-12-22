package com.mangoloads.player.ui.cinema

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.library.KinoCheckTrailer
import com.mangoloads.player.ui.library.KinoCheckTrailerCatalogue
import com.mangoloads.player.ui.library.OnlineTrailerTitle
import com.mangoloads.player.ui.player.OnlineTrailerPanel
import com.mangoloads.player.ui.privacy.PreviewEvidence
import kotlinx.coroutines.launch

/** Online discovery and the visible player require a fresh explicit action. */
@Composable
internal fun OnlinePreviewAction(id: String, series: Boolean, active: Boolean) {
    if (!active || !id.matches(Regex("tt[0-9]{7,12}"))) return
    val context = LocalContext.current.applicationContext
    val protection by PreviewEvidence.state.collectAsState()
    LaunchedEffect(context) { PreviewEvidence.initialize(context) }
    val scope = rememberCoroutineScope()
    var confirm by remember(id, series) { mutableStateOf(false) }
    var loading by remember(id, series) { mutableStateOf(false) }
    var failed by remember(id, series) { mutableStateOf(false) }
    var trailer by remember(id, series) { mutableStateOf<KinoCheckTrailer?>(null) }
    var requestToken by remember(id, series) { mutableIntStateOf(0) }
    val currentActive by rememberUpdatedState(active)
    val currentSuspended by rememberUpdatedState(protection.suspended)
    DisposableEffect(id, series) {
        onDispose {
            requestToken++
            trailer = null
            confirm = false
            loading = false
        }
    }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (trailer != null) {
            OnlineTrailerPanel(trailer!!, Modifier.fillMaxWidth())
            TextButton(onClick = { trailer = null }) { Text("Close online preview") }
        } else {
            TextButton(enabled = protection.ready && !protection.suspended && !loading,
                onClick = { confirm = true }) { Text(if (loading) "Finding preview…" else "Play online preview") }
            if (protection.suspended) Text("Online previews are paused after a previous incident.",
                style = MaterialTheme.typography.bodySmall)
            if (failed) Text("No eligible online preview was available.", style = MaterialTheme.typography.bodySmall)
        }
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false },
        title = { Text("Play an online preview?") },
        text = { Text("KinoCheck receives this IMDb identifier. YouTube receives connection and playback information. Your local files and history stay on this device.") },
        confirmButton = { TextButton(onClick = {
            confirm = false
            loading = true
            failed = false
            val token = ++requestToken
            scope.launch {
                try {
                    val found = KinoCheckTrailerCatalogue.find(OnlineTrailerTitle(id, series))
                    if (requestToken == token && currentActive && !currentSuspended) {
                        trailer = found
                        failed = found == null
                    }
                } finally {
                    if (requestToken == token) loading = false
                }
            }
        }) { Text("Continue") } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancel") } })
}
