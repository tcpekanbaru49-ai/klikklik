package com.contoh.autoklik

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent

data class Step(val x: Float, val y: Float, val delayMs: Long)

class ClickService : AccessibilityService() {
    companion object { var instance: ClickService? = null }
    private val handler = Handler(Looper.getMainLooper())

    override fun onServiceConnected() { instance = this }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
    override fun onDestroy() { stop(); instance = null; super.onDestroy() }

    fun stop() = handler.removeCallbacksAndMessages(null)

    fun schedule(startAt: Long, steps: List<Step>) {
        stop()
        var wait = (startAt - System.currentTimeMillis()).coerceAtLeast(0)
        for (s in steps) {
            wait += s.delayMs
            handler.postDelayed({ tap(s.x, s.y) }, wait)
        }
    }

    private fun tap(x: Float, y: Float) {
        val path = Path().apply { moveTo(x, y) }
        val stroke = GestureDescription.StrokeDescription(path, 0, 40)
        dispatchGesture(GestureDescription.Builder().addStroke(stroke).build(), null, null)
    }
}
