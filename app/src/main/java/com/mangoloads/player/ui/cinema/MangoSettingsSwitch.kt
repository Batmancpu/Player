package com.mangoloads.player.ui.cinema

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.github.batmancpu.mangoglass.compose.GlassSceneState
import io.github.batmancpu.mangoglass.compose.GlassToggle
import com.mangoloads.player.ui.glass.ConsumerGlassScene

internal val LocalSettingsGlass = staticCompositionLocalOf<ConsumerGlassScene?> { null }

@Composable
internal fun MangoSettingsSwitch(scene: ConsumerGlassScene, label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp)
        .toggleable(checked, role = Role.Switch, onValueChange = onChange)
        .semantics { contentDescription = label }
        .padding(horizontal = 16.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f).padding(end = 12.dp), color = MaterialTheme.colorScheme.onSurface)
        GlassToggle(scene.engine, scene.source, label.hashCode().toLong(), checked, onChange,
            Modifier.width(52.dp).clearAndSetSemantics { })
    }
}
