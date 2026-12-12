package com.mangoloads.player.ui.cinema

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import com.mangoloads.player.R
import com.mangoloads.player.data.backup.CreateLocalCaptionBackupDocument
import com.mangoloads.player.data.backup.OpenLocalBackupDocument
import com.mangoloads.player.data.backup.PortableBackupRuntime
import com.mangoloads.player.ui.library.readSelectedManualMatchSuggestions
import com.mangoloads.player.data.backup.PortableCaptionDocuments
import com.mangoloads.player.data.backup.PortableHistoryChange
import com.mangoloads.player.data.backup.PortableHistoryRecords
import com.mangoloads.player.data.backup.PortableRestorePendingException
import com.mangoloads.player.data.backup.PortableRestorePreview
import com.mangoloads.player.data.backup.StalePortableRestorePreviewException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch

internal data class PortableBackupActions(
    val busy: Boolean,
    val message: Int?,
    val startExport: () -> Unit,
    val startPreview: () -> Unit,
    val finishPending: (() -> Unit)?,
)

/** Own pickers and dialogs at the Settings screen, not in a recyclable lazy row. */
@Composable
internal fun portableBackupActions(selectedLibraryTree: String? = null): PortableBackupActions {
    val app = LocalContext.current.applicationContext
    val scope = rememberCoroutineScope()
    val recovery = remember(app) { PortableBackupRuntime.recovery(app) }
    val documents = remember(app) { PortableCaptionDocuments(app) }
    val create = remember { CreateLocalCaptionBackupDocument() }
    val open = remember { OpenLocalBackupDocument() }
    var busy by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<Int?>(null) }
    var pending by remember { mutableStateOf(false) }
    var exportDialog by remember { mutableStateOf(false) }
    var capturedExportTree by rememberSaveable { mutableStateOf<String?>(null) }
    var opened by remember { mutableStateOf<Uri?>(null) }
    var preview by remember { mutableStateOf<PortableRestorePreview?>(null) }

    val createPicker = rememberLauncherForActivityResult(create) { uri ->
        if (uri != null) {
            // Ask for the password after the result: no secret crosses a picker or Activity recreation.
            exportDialog = true
            opened = uri
        }
    }
    val openPicker = rememberLauncherForActivityResult(open) { uri ->
        if (uri != null) {
            exportDialog = false
            opened = uri
        }
    }

    fun perform(defaultError: Int, action: suspend () -> Unit): Boolean {
        if (busy || pending) return false
        notice = null
        busy = true
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            try {
                action()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: PortableRestorePendingException) {
                pending = true
                notice = R.string.portable_pending_detail
            } catch (_: StalePortableRestorePreviewException) {
                notice = R.string.portable_preview_stale
            } catch (_: Exception) {
                notice = defaultError
                if (defaultError == R.string.portable_apply_failed) {
                    pending = try {
                        recovery.hasPendingRestore()
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        true
                    }
                }
            } finally {
                busy = false
            }
        }
        return true
    }

    opened?.let { uri ->
        val exporting = exportDialog
        val treeAtExport = capturedExportTree
        PortablePassphraseDialog(exporting, onDismiss = {
            opened = null
            if (exporting) notice = R.string.portable_empty_file_cancelled
        }) { password ->
            opened = null
            val started = perform(if (exporting) R.string.portable_export_failed else R.string.portable_preview_failed) {
                try {
                    if (exporting) {
                        documents.exportBundleToNewDocument(uri, password, currentSnapshot = {
                            if (treeAtExport == null) recovery.readForBackup()
                            else recovery.readForExport { readSelectedManualMatchSuggestions(app, treeAtExport) }
                        })
                        notice = R.string.portable_export_saved
                    } else {
                        preview = documents.previewBundle(uri, password, currentSnapshot = recovery::readForBackup)
                    }
                } finally {
                    password.fill(0.toChar())
                }
            }
            if (!started) password.fill(0.toChar())
        }
    }

    preview?.let { candidate ->
        PortableRestoreReview(candidate, onDismiss = { preview = null }) { includeCaptions, includeGlass, includeManual ->
            preview = null
            perform(R.string.portable_apply_failed) {
                recovery.confirmPreview(
                    candidate, includeCaptions, includeIncomingGeneral = includeGlass,
                    includeIncomingManualMatches = includeManual,
                )
                PortableBackupRuntime.refreshConfirmedGlass(app)
                notice = R.string.portable_restore_saved
            }
        }
    }

    return PortableBackupActions(
        busy = busy || pending,
        message = notice,
        startExport = {
            if (!busy && !pending) {
                notice = null
                capturedExportTree = selectedLibraryTree
                createPicker.launch("brrPlayer-backup.brrbackup")
            }
        },
        startPreview = {
            if (!busy && !pending) {
                notice = null
                openPicker.launch(arrayOf("*/*"))
            }
        },
        finishPending = if (pending && !busy) ({
            busy = true
            scope.launch {
                try {
                    PortableBackupRuntime.refreshConfirmedGlass(app)
                    pending = false
                    notice = R.string.portable_restore_saved
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    notice = R.string.portable_pending_detail
                } finally {
                    busy = false
                }
            }
        }) else null,
    )
}

@Composable
internal fun PortableBackupSettingsRow(actions: PortableBackupActions) {
    CinemaSettingsGroup(stringResource(R.string.portable_backup_title)) {
        Text(
            stringResource(actions.message ?: R.string.portable_backup_description),
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            color = if (actions.message == null) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyMedium,
        )
        HorizontalDivider(Modifier.padding(start = 16.dp))
        actions.finishPending?.let { CinemaSettingsAction(stringResource(R.string.portable_finish_pending), it) }
        if (!actions.busy) {
            CinemaSettingsAction(stringResource(R.string.portable_export_action), actions.startExport)
            HorizontalDivider(Modifier.padding(start = 16.dp))
            CinemaSettingsAction(stringResource(R.string.portable_preview_action), actions.startPreview)
        } else if (actions.message == null && actions.finishPending == null) {
            Text(
                stringResource(R.string.portable_working),
                Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PortablePassphraseDialog(exporting: Boolean, onDismiss: () -> Unit, onSubmit: (CharArray) -> Unit) {
    // Intentionally not saveable or part of the ActivityResult payload.
    var password by remember { mutableStateOf("") }
    var repeated by remember { mutableStateOf("") }
    val options = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrectEnabled = false)
    fun close() {
        password = ""
        repeated = ""
        onDismiss()
    }
    AlertDialog(
        onDismissRequest = ::close,
        properties = DialogProperties(securePolicy = SecureFlagPolicy.SecureOn),
        title = { Text(stringResource(if (exporting) R.string.portable_export_action else R.string.portable_preview_action)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (exporting) Text(stringResource(R.string.portable_passphrase_help))
                OutlinedTextField(
                    value = password, onValueChange = { if (it.length <= 1024) password = it },
                    label = { Text(stringResource(R.string.portable_passphrase)) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    visualTransformation = PasswordVisualTransformation(), keyboardOptions = options,
                )
                if (exporting) OutlinedTextField(
                    value = repeated, onValueChange = { if (it.length <= 1024) repeated = it },
                    label = { Text(stringResource(R.string.portable_repeat_passphrase)) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    visualTransformation = PasswordVisualTransformation(), keyboardOptions = options,
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = password.isNotEmpty() && (!exporting || (password.length >= 12 && password == repeated)),
                onClick = {
                    val owned = password.toCharArray()
                    password = ""
                    repeated = ""
                    onSubmit(owned)
                },
            ) { Text(stringResource(if (exporting) R.string.portable_write_encrypted else R.string.portable_preview_button)) }
        },
        dismissButton = { TextButton(onClick = ::close) { Text(stringResource(android.R.string.cancel)) } },
    )
}

@Composable
private fun PortableRestoreReview(
    preview: PortableRestorePreview,
    onDismiss: () -> Unit,
    onConfirm: (Boolean, Boolean, Boolean) -> Unit,
) {
    var includeGlass by remember(preview) { mutableStateOf(false) }
    var includeManual by remember(preview) { mutableStateOf(false) }
    var includeCaptions by remember(preview) { mutableStateOf(false) }
    val added = preview.records.count { it.change == PortableHistoryChange.NEW }
    val advanced = preview.records.count { it.change == PortableHistoryChange.ADVANCES }
    val retained = preview.mergedCount - added - advanced
    val conflict = preview.records.count { it.change == PortableHistoryChange.CONFLICT }
    val captionsChanged = preview.captions.changedFields.size
    val fits = preview.mergedCount <= PortableHistoryRecords.MAX_RECORDS
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.portable_review_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (added == 0 && advanced == 0 && conflict == 0) {
                    Text(stringResource(R.string.portable_preview_history_unchanged))
                } else {
                    Text(stringResource(R.string.portable_preview_summary, added, advanced, retained))
                }
                if (conflict > 0) Text(stringResource(R.string.portable_preview_conflicts, conflict))
                if (!fits) Text(stringResource(R.string.portable_preview_too_large))
                if (captionsChanged > 0) CinemaSettingsSwitch(
                    pluralStringResource(R.plurals.portable_include_captions, captionsChanged, captionsChanged),
                    includeCaptions,
                ) { includeCaptions = it }
                if (preview.hasGeneralChanges) {
                    val incomingGlass = checkNotNull(preview.incomingGeneral).glassEnabled
                    CinemaSettingsSwitch(
                        stringResource(if (incomingGlass) R.string.portable_include_glass_on else R.string.portable_include_glass_off),
                        includeGlass,
                    ) { includeGlass = it }
                }
                if (preview.hasManualMatchConflicts || !preview.manualMatchMergeFits) {
                    Text(stringResource(R.string.portable_manual_matches_conflict))
                } else if (preview.manualMatchAdditions > 0) {
                    CinemaSettingsSwitch(
                        pluralStringResource(
                            R.plurals.portable_include_manual_matches, preview.manualMatchAdditions, preview.manualMatchAdditions,
                        ),
                        includeManual,
                    ) { includeManual = it }
                    Text(stringResource(R.string.portable_manual_matches_unbound))
                }
                Text(stringResource(R.string.portable_keep_originals))
            }
        },
        confirmButton = {
            TextButton(
                enabled = !preview.hasConflicts && fits && (added > 0 || advanced > 0 || includeCaptions || includeGlass || includeManual),
                onClick = { onConfirm(includeCaptions, includeGlass, includeManual) },
            ) { Text(stringResource(R.string.portable_apply)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(android.R.string.cancel)) } },
    )
}
