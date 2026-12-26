package com.mangoloads.player.ui.privacy

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.PersistableBundle
import android.widget.Toast
import com.mangoloads.player.R

/** Only invoked by an explicit copy action; this does not contact a service. */
internal fun copyDiagnosticReport(context: Context, report: String) {
    val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return
    val clip = ClipData.newPlainText(context.getString(R.string.diagnostics_copy_title), boundedDiagnosticReport(report))
    if (Build.VERSION.SDK_INT >= 33) {
        clip.description.extras = PersistableBundle().apply {
            putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
        }
    }
    clipboard.setPrimaryClip(clip)
    if (Build.VERSION.SDK_INT < 33) {
        Toast.makeText(context, R.string.diagnostics_copied, Toast.LENGTH_SHORT).show()
    }
}

/** Keep copied reports within the UTF-8 budget without splitting a Unicode code point. */
internal fun boundedDiagnosticReport(report: String): String {
    val limit = 48 * 1024
    if (report.toByteArray(Charsets.UTF_8).size <= limit) return report
    val suffix = "\n[Report truncated]\n"
    val budget = limit - suffix.toByteArray(Charsets.UTF_8).size
    var end = 0
    var bytes = 0
    while (end < report.length) {
        val point = Character.codePointAt(report, end)
        val count = Character.charCount(point)
        val size = String(Character.toChars(point)).toByteArray(Charsets.UTF_8).size
        if (bytes + size > budget) break
        bytes += size
        end += count
    }
    return report.substring(0, end) + suffix
}
