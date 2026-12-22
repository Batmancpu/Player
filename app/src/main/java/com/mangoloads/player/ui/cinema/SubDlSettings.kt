package com.mangoloads.player.ui.cinema

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import com.mangoloads.player.R
import com.mangoloads.player.ui.player.SubDlCaptionJobs
import com.mangoloads.player.ui.player.SubDlConfiguration
import com.mangoloads.player.ui.player.SubDlConsent
import com.mangoloads.player.ui.player.SubDlKey
import java.io.IOException
import kotlinx.coroutines.launch

@Composable
internal fun SubDlSettings() {
    val context = LocalContext.current
    val consent = remember(context) { SubDlConsent(context) }
    SubDlSettings(consent) { enabled ->
        if (enabled) SubDlCaptionJobs.resumeIfQueued(context) else SubDlCaptionJobs.cancel(context)
    }
}

@Composable
internal fun SubDlSettings(consent: SubDlConsent, onChange: suspend (Boolean) -> Unit = {}) {
    var state by remember(consent) { mutableStateOf<SubDlConfiguration?>(null) }
    var editing by remember(consent) { mutableStateOf(false) }
    var busy by remember(consent) { mutableStateOf(false) }
    var operationError by remember(consent) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(consent) {
        state = try { consent.state() } catch (_: IOException) { SubDlConfiguration.UNAVAILABLE }
    }
    fun change(action: suspend () -> Unit) {
        if (busy) return
        busy = true
        operationError = false
        scope.launch {
            try {
                action()
                state = consent.state()
            } catch (_: IOException) {
                operationError = true
            } finally {
                busy = false
            }
        }
    }
    CinemaSettingsGroup(stringResource(R.string.subdl_section)) {
        Text(
            stringResource(R.string.subdl_preview_description),
            Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        val status = when (state) {
            SubDlConfiguration.OFF -> R.string.subdl_status_off
            SubDlConfiguration.READY -> R.string.subdl_status_ready
            SubDlConfiguration.KEY_REQUIRED -> R.string.subdl_status_missing
            SubDlConfiguration.KEY_REJECTED -> R.string.subdl_status_rejected
            SubDlConfiguration.UNAVAILABLE -> R.string.subdl_status_unavailable
            null -> R.string.subdl_status_loading
        }
        Text(stringResource(status), Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
        if (state == SubDlConfiguration.OFF || state == SubDlConfiguration.READY) {
            HorizontalDivider(Modifier.padding(start = 16.dp))
            CinemaSettingsSwitch(stringResource(R.string.subdl_enable), state == SubDlConfiguration.READY) { chosen ->
                if (!busy) change {
                    if (!consent.enable(chosen)) throw IOException("Subtitle opt-in unavailable")
                    onChange(chosen)
                }
            }
        }
        if (state != null) {
            HorizontalDivider(Modifier.padding(start = 16.dp))
            CinemaSettingsAction(stringResource(if (state == SubDlConfiguration.KEY_REQUIRED) R.string.subdl_add else R.string.subdl_replace)) {
                if (!busy) editing = true
            }
        }
        if (state == SubDlConfiguration.OFF || state == SubDlConfiguration.READY ||
            state == SubDlConfiguration.KEY_REJECTED || state == SubDlConfiguration.UNAVAILABLE
        ) {
            HorizontalDivider(Modifier.padding(start = 16.dp))
            CinemaSettingsAction(stringResource(R.string.subdl_remove)) { change { consent.clearKey(); onChange(false) } }
        }
        if (operationError) {
            Text(stringResource(R.string.subdl_save_error), Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }

    if (editing) {
        // Deliberately not saveable; closing or rotating discards the in-progress secret.
        var token by remember { mutableStateOf("") }
        val parsed = remember(token) { SubDlKey.parse(token) }
        fun close() { token = ""; editing = false }
        AlertDialog(
            onDismissRequest = ::close,
            properties = DialogProperties(securePolicy = SecureFlagPolicy.SecureOn),
            title = { Text(stringResource(R.string.subdl_key_title)) },
            text = {
                OutlinedTextField(
                    value = token, onValueChange = { if (it.toByteArray(Charsets.UTF_8).size <= SubDlKey.MAX_BYTES) token = it },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false),
                    label = { Text(stringResource(R.string.subdl_key_title)) },
                )
            },
            dismissButton = { TextButton(onClick = ::close) { Text(stringResource(R.string.subdl_cancel)) } },
            confirmButton = {
                TextButton(enabled = parsed != null && !busy, onClick = {
                    val key = parsed ?: return@TextButton
                    close()
                    change { consent.replaceKey(key); onChange(false) }
                }) { Text(stringResource(R.string.subdl_save)) }
            },
        )
    }
}
