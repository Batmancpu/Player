package com.mangoloads.player.ui.cinema

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.testTag
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import com.mangoloads.player.R
import com.mangoloads.player.ui.glass.*
import com.mangoloads.player.ui.icons.PlayerGlyph
import com.mangoloads.player.ui.icons.PlayerGlyphIcon
import io.github.batmancpu.mangoglass.*
import io.github.batmancpu.mangoglass.compose.GlassRail

@Composable
internal fun MangoCinemaDock(
    scene: ConsumerGlassScene, selected: Int, collapsed: Boolean,
    onSelected: (Int, Boolean) -> Unit, modifier: Modifier = Modifier,
    homeActions: () -> List<CustomAccessibilityAction>,
) {
    val reduced = LocalReduceMotion.current || !LocalPlayerAppearance.current.glassMotion
    val collapse by animateFloatAsState(if (collapsed) 1f else 0f,
        if (reduced) snap() else spring(dampingRatio=.62f, stiffness=320f), label="Mango dock")
    var committed by remember { mutableIntStateOf(if (selected in 0..2) selected else 0) }
    LaunchedEffect(selected) { if (selected in 0..2) committed=selected }
    var preview by remember { mutableStateOf<Float?>(null) }
    var bounds by remember { mutableStateOf<Region?>(null) }
    val density=LocalDensity.current
    val rtl=LocalLayoutDirection.current == LayoutDirection.Rtl
    val labels=listOf(stringResource(R.string.nav_home),stringResource(R.string.nav_movies),
        stringResource(R.string.nav_shows),stringResource(R.string.nav_search))
    val selectedLabel=stringResource(R.string.nav_item_selected)
    val unselectedLabel=stringResource(R.string.nav_item_not_selected)
    val icons=listOf(PlayerGlyph.DOCK_HOME,PlayerGlyph.DOCK_MOVIES,PlayerGlyph.DOCK_SHOWS,PlayerGlyph.DOCK_SEARCH)
    Box(modifier.fillMaxWidth().heightIn(min=DockMetrics.wrapperHeight)) {
        Box(Modifier.align(Alignment.BottomCenter)
            .padding(horizontal=DockMetrics.horizontalInset,vertical=DockMetrics.bottomInset)
            .widthIn(max=520.dp).fillMaxWidth().height(58.dp).onGloballyPositioned {
                val p=it.positionInWindow()
                bounds=Region(p.x,p.y,p.x+it.size.width,p.y+it.size.height)
            }) {
            bounds?.takeIf { it.valid }?.let { b ->
                fun px(n: Int)=with(density) { n.dp.toPx() }
                val width=b.right-b.left
                val searchWidth=px(44).coerceAtMost(width*.23f)
                val gap=px(10)
                val railWidth=(width-searchWidth-gap).coerceAtLeast(1f)
                val cellWidth=railWidth/3
                fun rect(start: Float, end: Float, top: Float=b.top+px(3), bottom: Float=b.bottom-px(3)): Region =
                    if (!rtl) Region(b.left+start,top,b.left+end,bottom)
                    else Region(b.right-end,top,b.right-start,bottom)
                val cells=(0..2).map { i -> RailCell(i.toLong(),rect(i*cellWidth+px(2), (i+1)*cellWidth-px(2))) }
                val compact=rect(0f,px(44).coerceAtMost(railWidth))
                val searchRest=rect(railWidth+gap,width)
                val searchDetached=rect(width-searchWidth,width)
                val railPose=RailMotion.pose(cells,committed.toLong(),preview ?: committed.toFloat(),collapse,
                    compact,searchRest,searchDetached)
                val pose=if (selected == 3) railPose.copy(selected=railPose.detached ?: searchDetached) else railPose
                GlassRail(scene.engine,scene.source,30,pose,
                    onSelect={ key -> onSelected(if (key==RailPose.SEARCH_KEY) 3 else key.toInt(),collapse >= .55f) },
                    onPreview={ preview=it },
                    cellModifier={ key ->
                        val index=if (key==RailPose.SEARCH_KEY) 3 else key.toInt()
                        Modifier.semantics {
                            testTagsAsResourceId=true; testTag="player-dock-tab-$index"
                            stateDescription=if (index==selected) selectedLabel else unselectedLabel
                        }
                    },
                    // Expose committed selection to accessibility. Physical reactivation remains available.
                    isSelected={ key -> (if (key==RailPose.SEARCH_KEY) 3 else key.toInt()) == selected }
                ) { key, active ->
                    val index=if (key==RailPose.SEARCH_KEY) 3 else key.toInt()
                    val tint=if (active || selected==index) Color.White else Color.White.copy(alpha=.86f)
                    val actions=if (index==0 && !active) homeActions() else emptyList()
                    Row(Modifier.fillMaxSize().semantics {
                        contentDescription=labels[index]
                        if (actions.isNotEmpty()) customActions=actions
                    }, horizontalArrangement=Arrangement.Center, verticalAlignment=Alignment.CenterVertically) {
                        PlayerGlyphIcon(icons[index],null,size=DockMetrics.glyph,tint=tint)
                        if (index != 3 && collapse < .5f) {
                            Spacer(Modifier.width(4.dp))
                            Text(labels[index],color=tint,style=MaterialTheme.typography.labelMedium,maxLines=1)
                        }
                    }
                }
            }
        }
    }
}
