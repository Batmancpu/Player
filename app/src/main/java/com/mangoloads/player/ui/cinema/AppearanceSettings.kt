package com.mangoloads.player.ui.cinema

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.mangoloads.player.R
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.glass.*
import io.github.neoruaa.glasmio.glass.render.backdrops.layerBackdrop
import io.github.neoruaa.glasmio.glass.render.backdrops.rememberLayerBackdrop
import io.github.neoruaa.glasmio.ui.GlasmioSegmentedControl
import io.github.neoruaa.glasmio.ui.GlasmioSlider
import com.mangoloads.player.io.readSmallDocument
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun AppearanceSettings(
    appearance: PlayerAppearance,
    settings: PlayerUiSettingsStore,
    onChange: (PlayerAppearance) -> Unit,
    listModifier: Modifier = Modifier,
    topInset: androidx.compose.ui.unit.Dp = 0.dp,
    listState: LazyListState = rememberLazyListState(),
    embedded: Boolean = false,
    onBack: () -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var sliderPreview by remember(appearance) { mutableStateOf(appearance) }
    var presets by remember { mutableStateOf(settings.namedAppearances()) }
    var editingName by rememberSaveable { mutableStateOf<String?>(null) }
    var removing by rememberSaveable { mutableStateOf<String?>(null) }
    var advanced by rememberSaveable { mutableStateOf(false) }
    var imported by remember { mutableStateOf<PlayerAppearance?>(null) }
    var message by rememberSaveable { mutableStateOf("") }
    val systemDark = isSystemInDarkTheme()
    val dark = appearance.settingsTheme == SettingsTheme.DARK ||
        (appearance.settingsTheme == SettingsTheme.SYSTEM && systemDark)
    val accent = Color(appearance.accent.argb)
    val amoledLabel = stringResource(R.string.appearance_amoled_backgrounds)
    val scheme = if (dark) darkColorScheme(primary = accent) else lightColorScheme(primary = accent)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            val payload = appearance.encode()
            val written = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { it.write(payload.toByteArray()) } != null
                }.getOrDefault(false)
            }
            message = if (written) "Appearance exported" else "Could not write appearance"
        }
    }
    val import = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            imported = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use {
                        val bytes = it.readSmallDocument(PlayerAppearance.MAX_DOCUMENT_BYTES)
                        PlayerAppearance.decode(bytes.toString(Charsets.UTF_8))
                    }
                }.getOrNull()
            }
            message = if (imported == null) "Could not read a brrPlayer appearance preset" else ""
        }
    }
    fun matches(label: String) = query.isBlank() || label.contains(query.trim(), ignoreCase = true)

    var referencePreview by remember { mutableStateOf(false) }
    var previousReference by remember { mutableStateOf<PlayerAppearance?>(null) }
    val reference = appearance.copy(accent = AppearanceAccent.BLUE, amoledBackgrounds = true, settingsTheme = SettingsTheme.DARK)
    val canvasColor = if (dark && appearance.amoledBackgrounds) Color.Black else scheme.background
    val usingTemporaryMaterial = LocalReduceDynamicBlur.current && !appearance.reduceBlur
    MaterialTheme(colorScheme = scheme) {
        Surface(color = canvasColor,
            contentColor = scheme.onBackground) {
            LazyColumn(
                Modifier.fillMaxSize().then(listModifier).navigationBarsPadding(),
                state = listState,
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp + topInset, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (!embedded) item {
                    TextButton(onClick = onBack) { Text("Back to library settings") }
                    Text("Appearance", style = MaterialTheme.typography.displaySmall)
                }
                item {
                    OutlinedTextField(query, { query = it }, label = { Text("Find an appearance setting") },
                        singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                item(key = "reference-appearance") {
                    TextButton(onClick = { referencePreview = true }) { Text("Match reference appearance") }
                    previousReference?.let { previous ->
                        TextButton(onClick = { onChange(previous); previousReference = null }) { Text("Undo reference appearance") }
                    }
                }
                if (matches(amoledLabel)) {
                    item(key = "amoled-backgrounds") {
                        AppearanceSwitch(amoledLabel, appearance.amoledBackgrounds) {
                            onChange(appearance.copy(amoledBackgrounds = it))
                        }
                    }
                }
                if (matches("Merge Search into dock")) {
                    item(key = "merge-search-dock") {
                        AppearanceSwitch("Merge Search into dock", appearance.mergeSearchIntoDock) {
                            onChange(appearance.copy(mergeSearchIntoDock = it))
                        }
                    }
                }
                // Keep the actual sample in view for advanced or filtered adjustments.
                stickyHeader(key = "glass-preview") {
                    Surface(color = canvasColor) {
                        Column {
                            CompositionLocalProvider(LocalPlayerAppearance provides sliderPreview) {
                                GlassAppearancePreview()
                            }
                            if (usingTemporaryMaterial) {
                                Text(stringResource(R.string.appearance_preview_temporary_material),
                                    modifier = Modifier.padding(top = 6.dp),
                                    style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                if (query.isBlank()) {
                    item {
                        Text("Liquid Glass", style = MaterialTheme.typography.titleLarge)
                        listOf("Dock finish" to true, "Menus & panels" to false).forEach { (label, dock) ->
                            Text(label, style = MaterialTheme.typography.titleSmall)
                            GlasmioSegmentedControl(
                                items = GlassFinish.entries.map { it to it.label },
                                selected = if (dock) appearance.dockFinish else appearance.panelFinish,
                                onSelected = { finish ->
                                    onChange(if (dock) appearance.copy(dockFinish = finish) else appearance.copy(panelFinish = finish))
                                },
                                modifier = Modifier.fillMaxWidth().semantics { contentDescription = label },
                            )
                        }
                    }
                }
                val firstAdvanced = GlassAdjustment.INDICATOR_BLUR.ordinal
                items(GlassAdjustment.entries.take(firstAdvanced).filter { matches(it.label) }, key = { it.name }) { field ->
                    AdjustmentSlider(field, appearance, { sliderPreview = it }, onChange)
                }
                if (query.isBlank()) item {
                    TextButton(onClick = { advanced = !advanced }) {
                        Text(if (advanced) "Hide selection indicator settings" else "Selection indicator settings")
                    }
                }
                if (advanced || query.isNotBlank()) {
                    if (matches("Resting indicator lens")) item {
                        AppearanceSwitch("Resting indicator lens", appearance.restingLens) { onChange(appearance.copy(restingLens = it)) }
                    }
                    if (matches("Indicator depth")) item {
                        AppearanceSwitch("Indicator depth", appearance.indicatorDepth) { onChange(appearance.copy(indicatorDepth = it)) }
                    }
                    items(GlassAdjustment.entries.drop(firstAdvanced).filter {
                        it != GlassAdjustment.GRAPHICS_QUALITY && matches(it.label)
                    }, key = { it.name }) { field ->
                        AdjustmentSlider(field, appearance, { sliderPreview = it }, onChange)
                    }
                }
                if (matches(GlassAdjustment.GRAPHICS_QUALITY.label)) {
                    item(key = "graphics-quality-budget") {
                        AdjustmentSlider(GlassAdjustment.GRAPHICS_QUALITY, appearance, { sliderPreview = it }, onChange)
                        Text(stringResource(R.string.appearance_graphics_quality_help),
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (matches("Settings theme")) item {
                    Text("Settings theme", style = MaterialTheme.typography.titleSmall)
                    GlasmioSegmentedControl(
                        items = SettingsTheme.entries.map { it to it.label },
                        selected = appearance.settingsTheme,
                        onSelected = { theme -> onChange(appearance.copy(settingsTheme = theme)) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (matches("Accent color")) item {
                    Text("Accent color", style = MaterialTheme.typography.titleSmall)
                    GlasmioSegmentedControl(
                        items = AppearanceAccent.entries.map { it to it.label },
                        selected = appearance.accent,
                        onSelected = { color -> onChange(appearance.copy(accent = color)) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (matches("Full-bleed artwork")) item { AppearanceSwitch("Full-bleed artwork", appearance.fullBleed) { onChange(appearance.copy(fullBleed = it)) } }
                if (matches("Liquid controls motion")) item { AppearanceSwitch("Liquid controls motion", appearance.glassMotion) { onChange(appearance.copy(glassMotion = it)) } }
                if (matches("Progressive Blur")) item { AppearanceSwitch("Progressive Blur", appearance.progressiveBlur) { onChange(appearance.copy(progressiveBlur = it)) } }
                if (matches("Lens depth")) item { AppearanceSwitch("Lens depth", appearance.depth) { onChange(appearance.copy(depth = it)) } }
                if (matches("Artwork zoom")) item { AppearanceSwitch("Artwork zoom", appearance.artworkMotion) { onChange(appearance.copy(artworkMotion = it)) } }
                if (matches("Reduce animation")) item { AppearanceSwitch("Reduce animation", appearance.reduceMotion) { onChange(appearance.copy(reduceMotion = it)) } }
                if (matches("Reduce dynamic blur")) item { AppearanceSwitch("Reduce dynamic blur", appearance.reduceBlur) { onChange(appearance.copy(reduceBlur = it)) } }
                if (matches("My presets import export reset")) {
                    item {
                        Text("My presets", style = MaterialTheme.typography.titleLarge)
                        TextButton(onClick = { editingName = "" }) { Text("Save appearance as preset") }
                    }
                    items(presets.entries.toList(), key = { it.key }) { entry ->
                        Column {
                            Text(entry.key)
                            Row {
                                TextButton(onClick = { onChange(entry.value); message = "Preset applied" }) { Text("Apply") }
                                TextButton(onClick = { editingName = entry.key }) { Text("Rename") }
                                TextButton(onClick = { removing = entry.key }) { Text("Remove") }
                            }
                        }
                    }
                    item {
                        TextButton(onClick = { export.launch("brrplayer-appearance.json") }) { Text("Export appearance") }
                        TextButton(onClick = { import.launch(arrayOf("application/json", "text/plain")) }) { Text("Import appearance") }
                        TextButton(onClick = { onChange(PlayerAppearance()); message = "Appearance defaults restored" }) { Text("Reset appearance") }
                        if (message.isNotBlank()) Text(message)
                    }
                }
        }
        }
        if (referencePreview) {
        CinemaActionSheet("Reference appearance", { referencePreview = false }, body = {
            Column(Modifier.fillMaxWidth().background(Color.Black).padding(16.dp)) {
                Text("My library", color = Color.White, style = MaterialTheme.typography.titleLarge)
                Text("Selected tab", color = Color(reference.accent.argb))
            }
        }) {
            TextButton(onClick = { referencePreview = false }) { Text("Cancel") }
            TextButton(onClick = {
                previousReference = appearance
                onChange(reference)
                referencePreview = false
            }) { Text("Apply") }
        }
    }
    editingName?.let { oldName ->
            var name by rememberSaveable(oldName) { mutableStateOf(oldName) }
            val newName = name.trim()
            val valid = newName.isNotEmpty() && presets.keys.none { it != oldName && it.equals(newName, ignoreCase = true) }
            CinemaActionSheet(
                title = if (oldName.isBlank()) "Save preset" else "Rename preset",
                onDismissRequest = { editingName = null },
                body = {
                    OutlinedTextField(
                        name, { name = it.take(48) },
                        label = { Text("Preset name") }, singleLine = true,
                    )
                },
            ) {
                TextButton(onClick = { editingName = null }) { Text("Cancel") }
                TextButton(enabled = valid, onClick = {
                    settings.saveAppearance(newName, presets[oldName] ?: appearance, oldName.takeIf(String::isNotEmpty))
                    presets = settings.namedAppearances()
                    editingName = null
                }) { Text("Save") }
            }
        }
        removing?.let { name ->
            CinemaActionSheet("Remove preset?", { removing = null }, body = { Text(name) }) {
                TextButton(onClick = { removing = null }) { Text("Cancel") }
                TextButton(onClick = {
                    settings.removeAppearance(name)
                    presets = settings.namedAppearances()
                    removing = null
                }) { Text("Remove") }
            }
        }
        imported?.let { candidate ->
            CinemaActionSheet(
                "Apply imported appearance?",
                { imported = null },
                body = { Text("Clarity · ${String.format(Locale.getDefault(), "%.2f", candidate.clarity)}") },
            ) {
                TextButton(onClick = { imported = null }) { Text("Cancel") }
                TextButton(onClick = { onChange(candidate); imported = null }) { Text("Apply") }
            }
        }
    }
}

@Composable
private fun GlassAppearancePreview() {
    val source = rememberLayerBackdrop()
    val enabled = LocalLiquidGlassEnabled.current && isGlassSupported() && !LocalReduceDynamicBlur.current
    var selected by rememberSaveable { mutableStateOf(false) }
    val shape = RoundedCornerShape(24.dp)
    Box(Modifier.fillMaxWidth().height(76.dp), contentAlignment = Alignment.Center) {
        Box(
            Modifier.matchParentSize()
                .then(
                    if (enabled) Modifier.layerBackdrop(source, reuseContent = true)
                        .let { mod -> mod }
                    else Modifier,
                )
                .background(Brush.linearGradient(listOf(Color(0xFF493331), Color(0xFF0A161B), Color(0xFF327D83))), shape),
        )
        TextButton(
            onClick = { selected = !selected },
            modifier = Modifier.cinemaGlass(
                source, enabled,
                tint = if (selected) Color(0x80463331) else Color(0x6023262D),
            ),
        ) { Text(if (selected) "Selected" else "Glass preview", color = Color.White) }
    }
}

@Composable
private fun AdjustmentSlider(field: GlassAdjustment, appearance: PlayerAppearance,
    onPreview: (PlayerAppearance) -> Unit, onChange: (PlayerAppearance) -> Unit) {
    var draft by remember(appearance, field) { mutableFloatStateOf(appearance[field]) }
    val resetLabel = stringResource(R.string.appearance_reset_adjustment, field.label)
    val canReset = appearance[field] != field.default
    val reset = { onChange(appearance.copy(optics = appearance.optics - field)) }
    fun preview(value: Float) {
        draft = value
        onPreview(appearance.with(field, value))
    }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val displayValue = if (field == GlassAdjustment.GRAPHICS_QUALITY) {
                String.format(Locale.getDefault(), "%.0f%%", draft * 100f)
            } else String.format(Locale.getDefault(), "%.2f", draft)
            Text("${field.label} · $displayValue",
                modifier = Modifier.weight(1f).clearAndSetSemantics {},
                style = MaterialTheme.typography.titleSmall)
            TextButton(
                onClick = reset, enabled = canReset,
                modifier = Modifier.clearAndSetSemantics {
                    contentDescription = resetLabel
                    role = Role.Button
                    if (canReset) onClick { reset(); true } else disabled()
                },
            ) {
                Text(stringResource(R.string.appearance_reset_control))
            }
        }
        // Publish one named adjustable node while leaving the real Water slider's touch and keys intact.
        Box(Modifier.fillMaxWidth().clearAndSetSemantics {
            contentDescription = field.label
            progressBarRangeInfo = ProgressBarRangeInfo(draft, field.range)
            setProgress { requested ->
                val value = requested.takeIf(Float::isFinite)?.coerceIn(field.range) ?: draft
                if (value == draft) false else {
                    preview(value)
                    onChange(appearance.with(field, value))
                    true
                }
            }
        }) {
            GlasmioSlider(
                value = draft,
                onValueChange = ::preview,
                valueRange = field.range,
                onValueChangeFinished = { onChange(appearance.with(field, draft)) },
            )
        }
    }
}

@Composable
private fun AppearanceSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    CinemaSettingsGroup { CinemaSettingsSwitch(label, checked, onChange) }
}

