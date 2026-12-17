package com.abusegpt.duraklord

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class AutoTapService : AccessibilityService() {

    companion object {
        var instance: AutoTapService? = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    fun tapCard(card: DurakEngine.Card): Boolean {
        val root = rootInActiveWindow ?: return false
        val labels = listOf(card.toString(), card.rank, card.suit.sym)
        for (label in labels) {
            val nodes: List<AccessibilityNodeInfo> =
                root.findAccessibilityNodeInfosByText(label) ?: continue
            if (nodes.isNotEmpty()) {
                val n = nodes.first()
                val target = n.parent ?: n
                val r = Rect()
                target.getBoundsInScreen(r)
                return tapAt(r.centerX(), r.centerY())
            }
        }
        return false
    }

    private fun tapAt(x: Int, y: Int): Boolean {
        val path = Path().apply { moveTo(x.toFloat(), y.toFloat()) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 60))
            .build()
        return dispatchGesture(gesture, null, null)
    }
}
