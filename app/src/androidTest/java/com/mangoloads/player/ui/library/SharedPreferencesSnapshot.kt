package com.mangoloads.player.ui.library

import android.content.SharedPreferences

/** Restore target-app preferences after a test so running instrumentation cannot erase user state. */
internal class SharedPreferencesSnapshot(private val preferences: SharedPreferences) {
    private val values: Map<String, Any> = preferences.all.mapValues { (key, value) ->
        val present = requireNotNull(value) { "SharedPreferences returned null for key $key" }
        if (present is Set<*>) present.filterIsInstance<String>().toSet() else present
    }

    fun clearForTest() {
        check(preferences.edit().clear().commit()) { "Unable to isolate test preferences" }
    }

    fun restore() {
        val editor = preferences.edit().clear()
        values.forEach { (key, value) ->
            when (value) {
                is String -> editor.putString(key, value)
                is Boolean -> editor.putBoolean(key, value)
                is Int -> editor.putInt(key, value)
                is Long -> editor.putLong(key, value)
                is Float -> editor.putFloat(key, value)
                is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
                else -> error("Unsupported SharedPreferences value for key $key: ${value::class.java.name}")
            }
        }
        check(editor.commit()) { "Unable to restore test preferences" }
    }
}
