package com.mangoloads.player.ui.cinema

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mangoloads.player.data.addons.AddonConfig
import com.mangoloads.player.data.addons.AddonConnectionState
import com.mangoloads.player.data.addons.AddonConnectionTester
import com.mangoloads.player.data.addons.ApiKeyStore
import com.mangoloads.player.data.addons.BackupManager
import kotlinx.coroutines.launch

/**
 * Dedicated "Add-ons & APIs" settings screen with 6 dark translucent cards
 * (TMDB, Fanart.tv, MDBList, OMDb, SubDL, Wikipedia) and 1-tap JSON Backup & Restore.
 */
@Composable
internal fun AddonsSettingsScreen(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    embedded: Boolean = false,
    topInset: androidx.compose.ui.unit.Dp = 0.dp,
    scrollState: androidx.compose.foundation.ScrollState = rememberScrollState(),
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val config by ApiKeyStore.config.collectAsState()

    LaunchedEffect(Unit) { ApiKeyStore.load(context) }

    var tmdbStatus by remember { mutableStateOf(AddonConnectionState.NOT_CONFIGURED) }
    var fanartStatus by remember { mutableStateOf(AddonConnectionState.NOT_CONFIGURED) }
    var mdblistStatus by remember { mutableStateOf(AddonConnectionState.NOT_CONFIGURED) }
    var omdbStatus by remember { mutableStateOf(AddonConnectionState.NOT_CONFIGURED) }
    var subdlStatus by remember { mutableStateOf(AddonConnectionState.NOT_CONFIGURED) }

    var showExportDialog by remember { mutableStateOf(false) }
    var includeKeysInExport by remember { mutableStateOf(true) }
    var backupMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(config.tmdbKey, config.fanartPersonalKey, config.mdblistKey, config.omdbKey, config.subdlKey) {
        if (tmdbStatus == AddonConnectionState.NOT_CONFIGURED && config.tmdbKey.isNotBlank()) {
            tmdbStatus = AddonConnectionState.CONNECTED
        }
        if (fanartStatus == AddonConnectionState.NOT_CONFIGURED && config.fanartPersonalKey.isNotBlank()) {
            fanartStatus = AddonConnectionState.CONNECTED
        }
        if (mdblistStatus == AddonConnectionState.NOT_CONFIGURED && config.mdblistKey.isNotBlank()) {
            mdblistStatus = AddonConnectionState.CONNECTED
        }
        if (omdbStatus == AddonConnectionState.NOT_CONFIGURED && config.omdbKey.isNotBlank()) {
            omdbStatus = AddonConnectionState.CONNECTED
        }
        if (subdlStatus == AddonConnectionState.NOT_CONFIGURED && config.subdlKey.isNotBlank()) {
            subdlStatus = AddonConnectionState.CONNECTED
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val res = BackupManager.exportToUri(context, uri, includeKeys = includeKeysInExport)
                backupMessage = res.fold(
                    onSuccess = { "Backup exported successfully." },
                    onFailure = { "Export failed: ${it.message ?: "unknown error"}" },
                )
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val res = BackupManager.importFromUri(context, uri)
                backupMessage = res.fold(
                    onSuccess = { "Restored ${it.restoredKeys} keys, ${it.restoredWatchStates} watch states." },
                    onFailure = { "Import failed: ${it.message ?: "invalid file"}" },
                )
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .then(if (embedded) Modifier else Modifier.background(Color(0xFF0E0E10)))
            .verticalScroll(scrollState)
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = if (embedded) topInset + 8.dp else 14.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (!embedded) Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Add-ons & APIs",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
            TextButton(onClick = onClose) {
                Text("Done", color = Color(0xFF0A84FF))
            }
        }

        // 1. TMDB (Optional)
        KeyedAddonCard(
            title = "TMDB (Optional)",
            subtitle = "Optional extra cast headshots, studio logos & franchise collections",
            signupUrl = "https://www.themoviedb.org/settings/api",
            keyLabel = "v3 API Key or v4 Read Access Token",
            keyValue = config.tmdbKey,
            enabled = config.tmdbEnabled,
            status = tmdbStatus,
            onEnabledChange = { checked ->
                scope.launch { ApiKeyStore.update(context) { it.copy(tmdbEnabled = checked) } }
            },
            onKeyChange = { value ->
                scope.launch { ApiKeyStore.update(context) { it.copy(tmdbKey = value.trim()) } }
            },
            onTest = {
                scope.launch {
                    tmdbStatus = AddonConnectionState.TESTING
                    tmdbStatus = AddonConnectionTester.testTmdb(config.tmdbKey)
                }
            },
        )

        // 2. Fanart.tv
        var showProjectKey by remember { mutableStateOf(false) }
        KeyedAddonCard(
            title = "Fanart.tv",
            subtitle = "4K textless backdrops, HD transparent ClearLogos & landscape thumbs",
            signupUrl = "https://fanart.tv/get-an-api-key/",
            keyLabel = "Personal API Key",
            keyValue = config.fanartPersonalKey,
            enabled = config.fanartEnabled,
            status = fanartStatus,
            onEnabledChange = { checked ->
                scope.launch { ApiKeyStore.update(context) { it.copy(fanartEnabled = checked) } }
            },
            onKeyChange = { value ->
                scope.launch { ApiKeyStore.update(context) { it.copy(fanartPersonalKey = value.trim()) } }
            },
            onTest = {
                scope.launch {
                    fanartStatus = AddonConnectionState.TESTING
                    fanartStatus = AddonConnectionTester.testFanart(
                        config.fanartPersonalKey,
                        config.fanartProjectKey,
                    )
                }
            },
            extraContent = {
                Text(
                    text = if (showProjectKey) "Hide optional Project Key" else "Add optional Project Key",
                    color = Color(0xFF8E8E93),
                    fontSize = 12.sp,
                    modifier = Modifier.clickable { showProjectKey = !showProjectKey },
                )
                AnimatedVisibility(visible = showProjectKey) {
                    MaskedKeyField(
                        label = "Project Key (Optional)",
                        value = config.fanartProjectKey,
                        onValueChange = { value ->
                            scope.launch { ApiKeyStore.update(context) { it.copy(fanartProjectKey = value.trim()) } }
                        },
                    )
                }
            },
        )

        // 3. MDBList
        KeyedAddonCard(
            title = "MDBList",
            subtitle = "IMDb, Rotten Tomatoes, Metacritic & Letterboxd ratings in 1 batch call",
            signupUrl = "https://mdblist.com/preferences/",
            keyLabel = "API Key",
            keyValue = config.mdblistKey,
            enabled = config.mdblistEnabled,
            status = mdblistStatus,
            onEnabledChange = { checked ->
                scope.launch { ApiKeyStore.update(context) { it.copy(mdblistEnabled = checked) } }
            },
            onKeyChange = { value ->
                scope.launch { ApiKeyStore.update(context) { it.copy(mdblistKey = value.trim()) } }
            },
            onTest = {
                scope.launch {
                    mdblistStatus = AddonConnectionState.TESTING
                    mdblistStatus = AddonConnectionTester.testMdblist(config.mdblistKey)
                }
            },
        )

        // 4. OMDb
        KeyedAddonCard(
            title = "OMDb",
            subtitle = "Oscars, awards summary & Box Office (Optional)",
            signupUrl = "https://www.omdbapi.com/apikey.aspx",
            keyLabel = "API Key",
            keyValue = config.omdbKey,
            enabled = config.omdbEnabled,
            status = omdbStatus,
            onEnabledChange = { checked ->
                scope.launch { ApiKeyStore.update(context) { it.copy(omdbEnabled = checked) } }
            },
            onKeyChange = { value ->
                scope.launch { ApiKeyStore.update(context) { it.copy(omdbKey = value.trim()) } }
            },
            onTest = {
                scope.launch {
                    omdbStatus = AddonConnectionState.TESTING
                    omdbStatus = AddonConnectionTester.testOmdb(config.omdbKey)
                }
            },
        )

        // 5. SubDL
        KeyedAddonCard(
            title = "SubDL",
            subtitle = "Download synced .srt subtitles inside the player (Optional)",
            signupUrl = "https://subdl.com/panel/api",
            keyLabel = "API Key",
            keyValue = config.subdlKey,
            enabled = config.subdlEnabled,
            status = subdlStatus,
            onEnabledChange = { checked ->
                scope.launch { ApiKeyStore.update(context) { it.copy(subdlEnabled = checked) } }
            },
            onKeyChange = { value ->
                scope.launch { ApiKeyStore.update(context) { it.copy(subdlKey = value.trim()) } }
            },
            onTest = {
                scope.launch {
                    subdlStatus = AddonConnectionState.TESTING
                    subdlStatus = AddonConnectionTester.testSubdl(config.subdlKey)
                }
            },
        )

        // 6. Wikipedia (Keyless)
        AddonCardContainer {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Wikipedia", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        StatusBadge(label = "Active", color = Color(0xFF30D158))
                    }
                    Text(
                        "Production history & critical reception — No API key needed",
                        color = Color(0xFF98989D),
                        fontSize = 12.sp,
                    )
                }
                io.github.neoruaa.glasmio.ui.GlasmioSwitch(
                    checked = config.wikipediaEnabled,
                    onCheckedChange = { checked ->
                        scope.launch { ApiKeyStore.update(context) { it.copy(wikipediaEnabled = checked) } }
                    },
                )
            }
        }

        // Backup & Restore Card
        AddonCardContainer {
            Text("Backup & Restore", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Text(
                "Export or import API keys, watch history, playback defaults, and manual match overrides as a local JSON file.",
                color = Color(0xFF98989D),
                fontSize = 12.sp,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                io.github.neoruaa.glasmio.ui.GlasmioButton(
                    onClick = { showExportDialog = true },
                    emphasis = io.github.neoruaa.glasmio.glass.GlassEmphasis.Prominent,
                    size = io.github.neoruaa.glasmio.ui.GlasmioButtonSize.Medium,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Export JSON")
                }
                io.github.neoruaa.glasmio.ui.GlasmioButton(
                    onClick = { importLauncher.launch(arrayOf("application/json")) },
                    size = io.github.neoruaa.glasmio.ui.GlasmioButtonSize.Medium,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Import JSON")
                }
            }
            backupMessage?.let { msg ->
                Text(msg, color = Color(0xFF30D158), fontSize = 12.sp)
            }
        }

        Spacer(Modifier.height(24.dp))
    }

    if (showExportDialog) {
        CinemaActionSheet(
            title = "Export Backup",
            onDismissRequest = { showExportDialog = false },
            body = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Checkbox(
                        checked = includeKeysInExport,
                        onCheckedChange = { includeKeysInExport = it },
                    )
                    Text("Include API Keys in Backup?", color = Color.White, fontSize = 14.sp)
                }
            },
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                io.github.neoruaa.glasmio.ui.GlasmioButton(
                    onClick = { showExportDialog = false },
                    size = io.github.neoruaa.glasmio.ui.GlasmioButtonSize.Small,
                ) { Text("Cancel") }
                io.github.neoruaa.glasmio.ui.GlasmioButton(
                    onClick = {
                        showExportDialog = false
                        exportLauncher.launch("brrplayer_backup.json")
                    },
                    emphasis = io.github.neoruaa.glasmio.glass.GlassEmphasis.Prominent,
                    size = io.github.neoruaa.glasmio.ui.GlasmioButtonSize.Small,
                ) { Text("Export") }
            }
        }
    }
}

@Composable
private fun KeyedAddonCard(
    title: String,
    subtitle: String,
    signupUrl: String,
    keyLabel: String,
    keyValue: String,
    enabled: Boolean,
    status: AddonConnectionState,
    onEnabledChange: (Boolean) -> Unit,
    onKeyChange: (String) -> Unit,
    onTest: () -> Unit,
    extraContent: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val context = LocalContext.current
    val (badgeLabel, badgeColor) = when (status) {
        AddonConnectionState.CONNECTED -> "Connected" to Color(0xFF30D158)
        AddonConnectionState.INVALID_KEY -> "Invalid Key" to Color(0xFFFF453A)
        AddonConnectionState.TESTING -> "Testing..." to Color(0xFF0A84FF)
        AddonConnectionState.NOT_CONFIGURED -> "Not Configured" to Color(0xFF636366)
    }

    AddonCardContainer {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    StatusBadge(label = badgeLabel, color = badgeColor)
                }
                Text(subtitle, color = Color(0xFF98989D), fontSize = 12.sp)
            }
            io.github.neoruaa.glasmio.ui.GlasmioSwitch(checked = enabled, onCheckedChange = onEnabledChange)
        }

        MaskedKeyField(label = keyLabel, value = keyValue, onValueChange = onKeyChange)
        extraContent?.invoke(this)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(onClick = onTest, enabled = keyValue.isNotBlank() && status != AddonConnectionState.TESTING) {
                Text("Test Connection", color = Color(0xFF0A84FF))
            }
            TextButton(onClick = {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(signupUrl))
                context.startActivity(intent)
            }) {
                Text("Get Free Key ↗", color = Color(0xFF98989D))
            }
        }
    }
}

@Composable
private fun MaskedKeyField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    var visible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 12.sp) },
        singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            Row {
                Text(
                    text = if (visible) "Hide" else "Show",
                    color = Color(0xFF0A84FF),
                    fontSize = 11.sp,
                    modifier = Modifier
                        .clickable { visible = !visible }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                )
                Text(
                    text = "Paste",
                    color = Color(0xFF98989D),
                    fontSize = 11.sp,
                    modifier = Modifier
                        .clickable {
                            clipboard.getText()?.text?.let { onValueChange(it.trim()) }
                        }
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                )
            }
        },
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedBorderColor = Color(0xFF0A84FF),
            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
        ),
    )
}

@Composable
private fun StatusBadge(label: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.18f))
            .border(0.75.dp, color.copy(alpha = 0.55f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        Text(label, color = color, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun AddonCardContainer(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(0.75.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}
