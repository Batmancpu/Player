package com.mangoloads.player.ui.cinema

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.mangoloads.player.ui.glass.ConsumerGlassScene
import com.mangoloads.player.ui.glass.LocalAppBackdrop
import com.mangoloads.player.ui.glass.LocalReduceMotion
import com.mangoloads.player.ui.glass.LocalPlayerAppearance
import com.mangoloads.player.ui.icons.PlayerGlyph
import com.mangoloads.player.ui.icons.PlayerGlyphIcon
import io.github.batmancpu.mangoglass.Region
import io.github.batmancpu.mangoglass.compose.GlassSearch

@Composable
internal fun MangoSearchField(scene: ConsumerGlassScene, x: Int, y: Int, width: Int, height: Int,
    windowDelta: Int, value: String, onChange: (String) -> Unit, autofocus: Boolean, floating: () -> Float) {
    val window=scene.bounds
    if (window.width <= 0 || width <= 0 || height <= 0) return
    val density=LocalDensity.current
    fun px(n: Int)=with(density) { n.dp.toPx() }
    val bottom=window.bottom-WindowInsets.navigationBars.getBottom(density)-px(14)
    val rtl=LocalLayoutDirection.current == LayoutDirection.Rtl
    val left=if (rtl) window.left+px(11) else window.right-px(11)-px(52)
    val anchor=Region(left,bottom-px(56),left+px(52),bottom)
    val field=Region(window.left+x,(y+windowDelta).toFloat(),window.left+x+width,(y+windowDelta+height).toFloat())
    if (!anchor.valid || !field.valid) return
    val reduced=LocalReduceMotion.current || !LocalPlayerAppearance.current.glassMotion
    var opening by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { withFrameNanos { }; opening=true }
    val p by animateFloatAsState(if (opening) 1f else 0f, if (reduced) snap() else tween(220), label="Search contour")
    val focus=remember { FocusRequester() }
    val source=LocalAppBackdrop.current
    GlassSearch(scene.engine,scene.source,31,anchor,field,p,true,31,true,
        onOpen={},onFocusEditor={ if (autofocus) focus.requestFocus() },
        icon={ Box(Modifier.fillMaxSize(),contentAlignment=Alignment.Center) { PlayerGlyphIcon(PlayerGlyph.DOCK_SEARCH,"Search") } },
        editor={
            CinemaSearchField(value,onChange,"Search your library",source,
                focusOnMount=false,floating=floating,externalFocus=focus,materialOwned=true)
        })
}
