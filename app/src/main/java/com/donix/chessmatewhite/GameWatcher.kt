package com.donix.chessmatewhite

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class GameWatcher : AccessibilityService() {
    companion object {
        val TARGETS = setOf(
            "com.chess",
            "com.chess.puzzle",
            "com.chess.clock"
        )
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg in TARGETS && !CaptureService.running) {
            CaptureService.start(this)
            OverlayService.start(this)
        }
    }

    override fun onInterrupt() {}
}
