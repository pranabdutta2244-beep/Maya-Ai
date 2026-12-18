package com.example.services

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Bundle
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.example.data.ScriptStep
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TAG = "MayaAccessibility"

class MayaAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        _isConnected.value = true
        Log.d(TAG, "Maya AccessibilityService connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Events stay passive unless the user explicitly invokes an action or touch script.
    }

    override fun onInterrupt() {
        Log.w(TAG, "Maya AccessibilityService interrupted")
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
        _isConnected.value = false
        serviceScope.cancel()
    }

    fun tapNormalized(xNorm: Float, yNorm: Float): Boolean {
        val metrics = resources.displayMetrics
        val px = (xNorm.coerceIn(0.02f, 0.98f) * metrics.widthPixels)
        val py = (yNorm.coerceIn(0.02f, 0.98f) * metrics.heightPixels)
        return tapPixel(px, py)
    }

    fun tapPixel(x: Float, y: Float): Boolean {
        val path = Path().apply { moveTo(x, y) }
        val stroke = GestureDescription.StrokeDescription(path, 0, 80)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        return dispatchGesture(gesture, null, null)
    }

    fun swipeDirection(direction: String): Boolean {
        val metrics = resources.displayMetrics
        val w = metrics.widthPixels.toFloat()
        val h = metrics.heightPixels.toFloat()
        val (sx, sy, ex, ey) = when (direction.uppercase()) {
            "UP" -> listOf(w * 0.5f, h * 0.78f, w * 0.5f, h * 0.24f)
            "DOWN" -> listOf(w * 0.5f, h * 0.28f, w * 0.5f, h * 0.78f)
            "LEFT" -> listOf(w * 0.82f, h * 0.5f, w * 0.18f, h * 0.5f)
            "RIGHT" -> listOf(w * 0.18f, h * 0.5f, w * 0.82f, h * 0.5f)
            else -> listOf(w * 0.5f, h * 0.78f, w * 0.5f, h * 0.24f)
        }
        val path = Path().apply {
            moveTo(sx, sy)
            lineTo(ex, ey)
        }
        val stroke = GestureDescription.StrokeDescription(path, 0, 320)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        return dispatchGesture(gesture, null, null)
    }

    fun clickByText(target: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val normalized = target.trim().lowercase()
        val match = findNodeMatching(root) { node ->
            val t = node.text?.toString()?.lowercase().orEmpty()
            val d = node.contentDescription?.toString()?.lowercase().orEmpty()
            t.contains(normalized) || d.contains(normalized)
        }
        return if (match != null) {
            performClickUpTree(match)
        } else {
            false
        }
    }

    fun skipAd(): Boolean {
        val candidates = listOf("skip ad", "skip ads", "skip", "skip video", "छोड़ें", "स्किप")
        return candidates.any { clickByText(it) }
    }

    fun typeIntoFocusedOrEditable(text: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val editable = findNodeMatching(root) { it.isEditable } ?: return false
        val args = Bundle().apply {
            putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
        }
        return editable.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
    }

    fun pressBackGlobal(): Boolean = performGlobalAction(GLOBAL_ACTION_BACK)
    fun pressHomeGlobal(): Boolean = performGlobalAction(GLOBAL_ACTION_HOME)

    fun runTouchScript(steps: List<ScriptStep>, onStepStatus: (String) -> Unit) {
        serviceScope.launch {
            steps.forEachIndexed { idx, step ->
                onStepStatus("Step ${idx + 1}/${steps.size}: ${step.displaySummary()}")
                when (step.type) {
                    "OPEN_APP" -> PhoneActionExecutor.openAppByName(this@MayaAccessibilityService, step.value)
                    "PLAY_MEDIA" -> PhoneActionExecutor.playYouTubeSearch(this@MayaAccessibilityService, step.value)
                    "TAP_TEXT" -> clickByText(step.value)
                    "TAP_COORDS" -> tapNormalized(step.x, step.y)
                    "SWIPE" -> swipeDirection(step.value.ifBlank { "UP" })
                    "TYPE_TEXT" -> typeIntoFocusedOrEditable(step.value)
                    "SKIP_AD" -> skipAd()
                    "PRESS_BACK" -> pressBackGlobal()
                    "PRESS_HOME" -> pressHomeGlobal()
                    "WAIT" -> Unit
                }
                delay(step.delayMs.coerceIn(250L, 5000L))
            }
            onStepStatus("Touch script complete ho gaya.")
        }
    }

    private fun performClickUpTree(node: AccessibilityNodeInfo): Boolean {
        var current: AccessibilityNodeInfo? = node
        var depth = 0
        while (current != null && depth < 6) {
            if (current.isClickable) {
                return current.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            }
            current = current.parent
            depth++
        }
        val bounds = android.graphics.Rect()
        node.getBoundsInScreen(bounds)
        return if (!bounds.isEmpty) {
            tapPixel(bounds.exactCenterX(), bounds.exactCenterY())
        } else {
            false
        }
    }

    private fun findNodeMatching(
        root: AccessibilityNodeInfo,
        predicate: (AccessibilityNodeInfo) -> Boolean
    ): AccessibilityNodeInfo? {
        if (predicate(root)) return root
        for (i in 0 until root.childCount) {
            val child = root.getChild(i) ?: continue
            val found = findNodeMatching(child, predicate)
            if (found != null) return found
        }
        return null
    }

    companion object {
        @Volatile
        var instance: MayaAccessibilityService? = null
            private set

        private val _isConnected = MutableStateFlow(false)
        val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()
    }
}
