package com.mangoloads.player.data.addons

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * One-tap versioned JSON backup & restore for Add-on keys, preferences, folder rules,
 * watch states, and manual match/artwork overrides.
 */
internal data class BackupRestoreSummary(
    val restoredKeys: Int,
    val restoredWatchStates: Int,
    val restoredOverrides: Int,
)

internal object BackupManager {
    const val SCHEMA_VERSION = 1

    suspend fun exportToUri(
        context: Context,
        uri: Uri,
        includeKeys: Boolean,
        folderRules: List<Pair<String, String>> = emptyList(),
        watchStates: JSONArray = JSONArray(),
        manualOverrides: JSONArray = JSONArray(),
        playbackDefaults: JSONObject = JSONObject(),
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val config = ApiKeyStore.load(context)
            val root = JSONObject().apply {
                put("schemaVersion", SCHEMA_VERSION)
                put("exportedAtMs", System.currentTimeMillis())
                put("addons", config.toJson(includeKeys = includeKeys))
                put("folderRules", JSONArray().apply {
                    folderRules.forEach { (path, mode) ->
                        put(JSONObject().put("folderPath", path).put("mode", mode))
                    }
                })
                put("playbackDefaults", playbackDefaults)
                put("watchStates", watchStates)
                put("manualOverrides", manualOverrides)
            }
            val out = context.contentResolver.openOutputStream(uri)
                ?: error("Unable to open backup destination")
            out.bufferedWriter(Charsets.UTF_8).use { writer ->
                writer.write(root.toString(2))
            }
        }
    }

    suspend fun importFromUri(
        context: Context,
        uri: Uri,
        onRestoreWatchStates: suspend (JSONArray) -> Int = { 0 },
        onRestoreOverrides: suspend (JSONArray) -> Int = { 0 },
    ): Result<BackupRestoreSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val input = context.contentResolver.openInputStream(uri)
                ?: error("Unable to open backup file")
            val text = input.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val root = JSONObject(text)
            val schemaVersion = root.optInt("schemaVersion", 0)
            require(schemaVersion in 1..SCHEMA_VERSION) { "Unsupported backup schema version: $schemaVersion" }

            var restoredKeys = 0
            root.optJSONObject("addons")?.let { addonsJson ->
                val existing = ApiKeyStore.load(context)
                val updated = AddonConfig.fromJson(addonsJson, existing)
                ApiKeyStore.save(context, updated)
                if (addonsJson.optString("tmdbKey").isNotBlank()) restoredKeys++
                if (addonsJson.optString("fanartPersonalKey").isNotBlank()) restoredKeys++
                if (addonsJson.optString("mdblistKey").isNotBlank()) restoredKeys++
                if (addonsJson.optString("omdbKey").isNotBlank()) restoredKeys++
                if (addonsJson.optString("subdlKey").isNotBlank()) restoredKeys++
            }

            val restoredWatch = root.optJSONArray("watchStates")?.let { onRestoreWatchStates(it) } ?: 0
            val restoredOverrides = root.optJSONArray("manualOverrides")?.let { onRestoreOverrides(it) } ?: 0

            BackupRestoreSummary(
                restoredKeys = restoredKeys,
                restoredWatchStates = restoredWatch,
                restoredOverrides = restoredOverrides,
            )
        }
    }
}
