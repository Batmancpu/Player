package com.mangoloads.player.ui.library

import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.platform.app.InstrumentationRegistry

/** Navigate the actual scrolling player menu during accessibility tests. */
internal object PlayerTestMenuScroll {
    private var last = 0L
    private var forward = true
    fun step() {
        val now = SystemClock.uptimeMillis()
        if (now - last < 450) return
        fun find(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
            if (node.isVisibleToUser && node.isScrollable) return node
            for (i in 0 until node.childCount) {
                val child = try { node.getChild(i) } catch (_: IndexOutOfBoundsException) { null }
                if (child != null) find(child)?.let { return it }
            }
            return null
        }
        val root = InstrumentationRegistry.getInstrumentation().uiAutomation.rootInActiveWindow ?: return
        val scroll = find(root) ?: return
        val action = if (forward) AccessibilityNodeInfo.ACTION_SCROLL_FORWARD else AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD
        if (!scroll.performAction(action)) forward = !forward
        last = now
    }
}
