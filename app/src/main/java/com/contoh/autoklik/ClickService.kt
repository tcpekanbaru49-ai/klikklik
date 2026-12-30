package com.contoh.autoklik

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast

data class Step(val label: String, val delayMs: Long)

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
        val wait = (startAt - System.currentTimeMillis()).coerceAtLeast(0)
        run(steps, 0, wait)
    }

    private fun run(steps: List<Step>, i: Int, wait: Long) {
        val step = steps.getOrNull(i) ?: return
        handler.postDelayed({ search(steps, i, System.currentTimeMillis() + 10_000) }, wait + if (i == 0) step.delayMs else step.delayMs.coerceAtLeast(300))
    }

    // Cari tombol berdasarkan tulisan; ulangi sampai muncul dan aktif (maks. 10 detik)
    private fun search(steps: List<Step>, i: Int, deadline: Long) {
        val label = steps[i].label
        val target = rootInActiveWindow
            ?.findAccessibilityNodeInfosByText(label)
            ?.filter { node ->
                node.isVisibleToUser && node.isEnabled &&
                    listOf(node.text, node.contentDescription)
                        .any { it?.toString()?.trim().equals(label, ignoreCase = true) }
            }
            ?.maxByOrNull { bounds(it).bottom }

        if (target != null) {
            val r = bounds(target)
            tap(r.exactCenterX(), r.exactCenterY())
            run(steps, i + 1, 0)
        } else if (System.currentTimeMillis() < deadline) {
            handler.postDelayed({ search(steps, i, deadline) }, 100)
        } else {
            Toast.makeText(this, "Tidak ketemu: $label", Toast.LENGTH_LONG).show()
        }
    }

    private fun bounds(node: AccessibilityNodeInfo) = Rect().also { node.getBoundsInScreen(it) }

    private fun tap(x: Float, y: Float) {
        val path = Path().apply { moveTo(x, y) }
        val stroke = GestureDescription.StrokeDescription(path, 0, 40)
        dispatchGesture(GestureDescription.Builder().addStroke(stroke).build(), null, null)
    }
}
