package com.example.touchengine

import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo

internal enum class TargetClickPath {
    NATIVE_ACTION,
    NATIVE_PARENT_ACTION,
    GESTURE_CENTER,
    GESTURE_SAFE_LEFT,
    GESTURE_FALLBACK,
    NONE
}

internal enum class TargetClickOutcome { NATIVE_ACCEPTED, DISPATCHED, COMPLETED, CANCELLED, REJECTED, TIMEOUT }

internal data class TargetClickResult(
    val clicked: Boolean,
    val requestedMethod: ClickMethod,
    val path: TargetClickPath,
    val x: Float?,
    val y: Float?,
    val outcome: TargetClickOutcome = TargetClickOutcome.NATIVE_ACCEPTED,
    val attempts: Int = 1,
    val elapsedMs: Long = 0L
)

internal class TargetClickExecutor(
    private val host: Host
) {
    interface Host {
        val screenWidth: Int
        val screenHeight: Int
        val density: Float
        fun activeTargetPackage(): String?
        fun obtainPrimaryContentRoot(): AccessibilityNodeInfo?
        fun dispatchGesture(gesture: GestureDescription, onResult: (TargetClickOutcome) -> Unit): Boolean
    }

    fun performClick(target: NavNode, onResult: (TargetClickResult) -> Unit = {}): TargetClickResult {
        return when (target.clickMethod) {
            ClickMethod.ACCESSIBILITY_ACTION -> performAccessibilityClick(target, onResult)
            ClickMethod.GESTURE_CENTER,
            ClickMethod.GESTURE_SAFE_LEFT -> performGestureClick(target, target.clickMethod, onResult = onResult)
        }
    }

    private fun performAccessibilityClick(target: NavNode, onResult: (TargetClickResult) -> Unit): TargetClickResult {
        val root = host.obtainPrimaryContentRoot()
        val native = root?.let { findNativeNodeByBounds(it, target.interactionBounds ?: target.bounds) }
        try {
            if (native != null && native.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
                return TargetClickResult(
                    clicked = true,
                    requestedMethod = target.clickMethod,
                    path = TargetClickPath.NATIVE_ACTION,
                    x = null,
                    y = null
                ).also(onResult)
            }

            var parent = native?.parent
            while (parent != null) {
                try {
                    if (parent.isClickable &&
                        parent.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    ) {
                        parent.recycle()
                        return TargetClickResult(
                            clicked = true,
                            requestedMethod = target.clickMethod,
                            path = TargetClickPath.NATIVE_PARENT_ACTION,
                            x = null,
                            y = null
                        ).also(onResult)
                    }
                    val grandParent = parent.parent
                    parent.recycle()
                    parent = grandParent
                } catch (error: Throwable) {
                    parent.recycle()
                    parent = null
                }
            }
        } finally {
            native?.recycle()
            root?.recycle()
        }

        return performGestureClick(target, ClickMethod.GESTURE_CENTER, TargetClickPath.GESTURE_FALLBACK, onResult)
    }

    private fun performGestureClick(
        target: NavNode,
        method: ClickMethod,
        forcedPath: TargetClickPath? = null,
        onResult: (TargetClickResult) -> Unit
    ): TargetClickResult {
        val (x, y) = clickPointForTarget(target, method)
        val gesture = GestureDescription.Builder()
            .addStroke(
                GestureDescription.StrokeDescription(
                    Path().apply { moveTo(x, y) },
                    0L,
                    GESTURE_TAP_DURATION_MS
                )
            )
            .build()
        val startedAtMs = SystemClock.uptimeMillis()
        val path = forcedPath ?: when (method) {
            ClickMethod.GESTURE_SAFE_LEFT -> TargetClickPath.GESTURE_SAFE_LEFT
            else -> TargetClickPath.GESTURE_CENTER
        }
        val pending = TargetClickResult(
            clicked = false,
            requestedMethod = target.clickMethod,
            path = path,
            x = x,
            y = y,
            outcome = TargetClickOutcome.DISPATCHED
        )
        var delivered = false
        var attempts = 1
        fun finish(outcome: TargetClickOutcome) {
            if (delivered) return
            delivered = true
            onResult(
                pending.copy(
                    clicked = outcome == TargetClickOutcome.COMPLETED,
                    outcome = outcome,
                    attempts = attempts,
                    elapsedMs = SystemClock.uptimeMillis() - startedAtMs
                )
            )
        }
        // 手势被系统取消（例如和悬浮窗的触摸事件冲突）时重试一次，不要求用户再按一次。
        // 超时不重试：超时时手势可能已经生效，重试会造成重复点击。
        fun onGestureResult(outcome: TargetClickOutcome) {
            if (outcome == TargetClickOutcome.CANCELLED && attempts < MAX_GESTURE_ATTEMPTS && !delivered) {
                attempts++
                if (host.dispatchGesture(gesture, ::onGestureResult)) return
                finish(TargetClickOutcome.REJECTED)
                return
            }
            finish(outcome)
        }
        val accepted = host.dispatchGesture(gesture, ::onGestureResult)
        if (!accepted) finish(TargetClickOutcome.REJECTED)
        return if (accepted) pending else pending.copy(outcome = TargetClickOutcome.REJECTED)
    }

    private companion object {
        const val GESTURE_TAP_DURATION_MS = 50L
        const val MAX_GESTURE_ATTEMPTS = 2
    }

    private fun clickPointForTarget(target: NavNode, method: ClickMethod): Pair<Float, Float> {
        val bounds = target.interactionBounds ?: target.bounds
        val rawX = when (method) {
            ClickMethod.GESTURE_SAFE_LEFT -> bounds.left + bounds.width() * 0.38f
            else -> bounds.exactCenterX()
        }
        val rawY = bounds.exactCenterY()
        val minX = bounds.left.toFloat() + 1f
        val maxX = (bounds.right.toFloat() - 1f).coerceAtLeast(minX)
        val minY = bounds.top.toFloat() + 1f
        val maxY = (bounds.bottom.toFloat() - 1f).coerceAtLeast(minY)
        return rawX.coerceIn(minX, maxX) to rawY.coerceIn(minY, maxY)
    }

    private fun findNativeNodeByBounds(
        root: AccessibilityNodeInfo,
        targetBounds: Rect
    ): AccessibilityNodeInfo? {
        var result: AccessibilityNodeInfo? = null
        fun traverse(node: AccessibilityNodeInfo) {
            if (result != null) return
            val rect = Rect()
            node.getBoundsInScreen(rect)
            if (rect == targetBounds && (node.isClickable || node.isFocusable)) {
                result = AccessibilityNodeInfo.obtain(node)
                return
            }
            for (index in 0 until node.childCount) {
                val child = node.getChild(index) ?: continue
                traverse(child)
                child.recycle()
                if (result != null) return
            }
        }
        traverse(root)
        return result
    }

}
