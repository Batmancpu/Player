package com.mangoloads.player.ui.cinema

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp

internal data class LanguageSummary(val text: String, val hidden: Int = 0)

internal fun languageSummary(tracks: List<String>, fits: (String) -> Boolean): LanguageSummary {
    val groups = tracks.groupingBy { it.substringBefore(" · ").substringBefore(" (").trim() }.eachCount()
    val names = groups.keys.filter { it.isNotBlank() && it != "Unknown language" }
        .sortedWith(compareBy<String> { !it.startsWith("English") }.thenBy { it })
    if (names.isEmpty()) return LanguageSummary(if (tracks.isEmpty()) "None detected" else "Unknown language")
    if (names.size == 1) {
        val count = groups.getValue(names.first())
        return LanguageSummary(names.first() + if (count > 1) " · $count tracks" else
            tracks.first().removePrefix(names.first()))
    }
    val all = names.joinToString(", ")
    if (names.size <= 3 && fits(all)) return LanguageSummary(all)
    for (count in minOf(3, names.size - 1) downTo 1) {
        val hidden = names.size - count
        val text = names.take(count).joinToString(", ") + " and $hidden more"
        if (fits(text)) return LanguageSummary(text, hidden)
    }
    return LanguageSummary("${names.size} languages", names.size)
}

@Composable
internal fun DetailTrackFact(label: String, tracks: List<String>?, complete: Boolean, onOpen: () -> Unit) {
    if (tracks.isNullOrEmpty()) {
        val status = when {
            complete -> "None detected"
            tracks == null -> "Checking tracks…"
            else -> "Unavailable"
        }
        DetailEmptyTrackFact(label, status)
        return
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val measurer = rememberTextMeasurer()
        val style = MaterialTheme.typography.bodyMedium
        val width = with(LocalDensity.current) { maxWidth.roundToPx().coerceAtLeast(1) }
        val summary = remember(tracks, width, style, measurer) {
            languageSummary(tracks) { text ->
                !measurer.measure(text, style = style, maxLines = 2, constraints = Constraints(maxWidth = width)).hasVisualOverflow
            }
        }
        Column(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onOpen)) {
            Text(label, style = MaterialTheme.typography.labelLarge)
            val text = buildAnnotatedString {
                val split = summary.text.lastIndexOf(" and ")
                if (summary.hidden > 0 && split >= 0) {
                    append(summary.text.substring(0, split))
                    withStyle(SpanStyle(color = Color(0xFF2DA5EF))) { append(summary.text.substring(split)) }
                } else append(summary.text)
            }
            Text(text, color = Color(0xFFA6A5AB), style = style)
        }
    }
}

@Composable
private fun DetailEmptyTrackFact(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Text(value, color = Color(0xFFA6A5AB), style = MaterialTheme.typography.bodyMedium)
    }
}

/** Measure the complete suffix with the same typography used for drawing. */
@Composable
internal fun ExpandableSynopsis(text: String, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val measurer = rememberTextMeasurer()
        val style = MaterialTheme.typography.bodyMedium
        val width = with(LocalDensity.current) { maxWidth.roundToPx().coerceAtLeast(1) }
        val result = remember(text, width, style, measurer) {
            fun fits(value: String) = !measurer.measure(value, style = style, maxLines = 2,
                constraints = Constraints(maxWidth = width)).hasVisualOverflow
            if (fits(text)) text to false else {
                val words = text.trimEnd().split(Regex("\\s+"))
                var low = 0
                var high = words.size
                while (low < high) {
                    val mid = (low + high + 1) / 2
                    if (fits(words.take(mid).joinToString(" ") + "… MORE")) low = mid else high = mid - 1
                }
                words.take(low).joinToString(" ") to true
            }
        }
        val value: AnnotatedString = buildAnnotatedString {
            append(result.first)
            if (result.second) {
                append("… ")
                withStyle(SpanStyle(color = Color(0xFF2DA5EF))) { append("MORE") }
            }
        }
        Text(value, if (result.second) Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onOpen)
            else Modifier.fillMaxWidth(), color = Color(0xFFA6A5AB), style = style)
    }
}
