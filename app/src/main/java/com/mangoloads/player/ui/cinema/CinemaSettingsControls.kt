/*
 * Grouped settings rows and pill switch treatment adapted from brrMusic's
 * SettingsSheet.kt and IosSwitch.kt at 20be225 (GPL-3.0).
 */
package com.mangoloads.player.ui.cinema

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.mangoloads.player.ui.icons.PlayerGlyph
import com.mangoloads.player.ui.icons.PlayerGlyphIcon
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.glass.LocalReduceMotion
import java.util.Locale

@Composable
internal fun CinemaSettingsGroup(label: String? = null, content: @Composable ColumnScope.() -> Unit) {
    if (label != null) {
        Text(label.uppercase(Locale.getDefault()),
            Modifier.padding(start = 4.dp, bottom = 8.dp).semantics { heading() },
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
        .background(MaterialTheme.colorScheme.surfaceVariant), content = content)
}

@Composable
internal fun CinemaSettingsAction(title: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface)
        PlayerGlyphIcon(PlayerGlyph.CHEVRON_RIGHT, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 20.dp)
    }
}

@Composable
internal fun CinemaSettingsSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val scene = LocalSettingsGlass.current
    if (scene != null && androidx.compose.ui.platform.LocalView.current.rootView === scene.view.rootView) { MangoSettingsSwitch(scene, label, checked, onChange); return }
    val reduced = LocalReduceMotion.current
    val thumb by animateDpAsState(if (checked) 23.dp else 2.dp,
        if (reduced) snap() else spring(dampingRatio = .62f, stiffness = 430f), label = "Settings switch")
    val track by animateColorAsState(if (checked) Color(0xFF34C759) else MaterialTheme.colorScheme.outline,
        animationSpec = if (reduced) snap() else spring(), label = "Settings switch color")
    Row(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).toggleable(checked, role = Role.Switch, onValueChange = onChange)
            .semantics { contentDescription = label }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, Modifier.weight(1f).padding(end = 12.dp), color = MaterialTheme.colorScheme.onSurface)
        Box(Modifier.size(51.dp, 31.dp).background(track, CircleShape), contentAlignment = Alignment.CenterStart) {
            Box(Modifier.offset(x = thumb).size(26.dp, 27.dp).shadow(2.dp, CircleShape)
                .background(Color.White, CircleShape))
        }
    }
}
