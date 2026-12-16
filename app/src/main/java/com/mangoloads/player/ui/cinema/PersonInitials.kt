package com.mangoloads.player.ui.cinema

import java.util.Locale

/** Select whole graphemes from the first and last meaningful display-name tokens. */
internal fun personInitials(name: String, locale: Locale = Locale.getDefault()): String {
    val tokens = name.trim().split(Regex("\\s+")).filter { token -> token.codePoints().anyMatch { Character.isLetterOrDigit(it) } }
    if (tokens.isEmpty()) return "•"
    fun first(token: String): String {
        val match = Regex("\\X").findAll(token).firstOrNull { cluster ->
            cluster.value.codePoints().anyMatch { Character.isLetterOrDigit(it) }
        }
        return match?.value.orEmpty().uppercase(locale)
    }
    return if (tokens.size == 1) first(tokens.first()) else first(tokens.first()) + first(tokens.last())
}
