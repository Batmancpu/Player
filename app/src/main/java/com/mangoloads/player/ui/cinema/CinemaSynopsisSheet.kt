package com.mangoloads.player.ui.cinema

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mangoloads.player.ui.icons.PlayerGlyph
import com.mangoloads.player.ui.icons.PlayerGlyphIcon

/** Reading has a stable, nearly full-height surface even for a short synopsis. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CinemaSynopsisSheet(title: String, synopsis: String, onDismiss: () -> Unit) {
    if (com.mangoloads.player.ui.glass.canUseConsumerSheet()) {
        val scroll = rememberScrollState()
        com.mangoloads.player.ui.glass.ConsumerSheet(title, onDismiss, { scroll.value > 0 }) {
            Column(Modifier.fillMaxSize()) {
                Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text(title, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = onDismiss) { PlayerGlyphIcon(PlayerGlyph.CLOSE, "Close synopsis") }
                }
                Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(scroll)
                    .padding(horizontal = 24.dp, vertical = 16.dp)) {
                    Text(synopsis.ifBlank { "Synopsis unavailable." }, color = Color(0xFFE0E0E4),
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp, lineHeight = 23.sp))
                }
            }
        }
        return
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = Color(0xFF202024),
        contentColor = Color.White,
        dragHandle = null,
    ) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(.92f)) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(Modifier.size(48.dp))
                Text(title, Modifier.weight(1f).semantics { heading() }, textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                    Surface(shape = CircleShape, color = Color(0xFF38383D)) {
                        Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                            PlayerGlyphIcon(PlayerGlyph.CLOSE, "Close synopsis", size = 20.dp, tint = Color.White)
                        }
                    }
                }
            }
            Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp)) {
                Text(synopsis.ifBlank { "Synopsis unavailable." }, color = Color(0xFFE0E0E4),
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp, lineHeight = 23.sp))
            }
        }
    }
}
