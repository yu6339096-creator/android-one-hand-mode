package com.example.touchengine

import android.view.accessibility.AccessibilityWindowInfo

/**
 * 区分本应用的设置页面和本服务的悬浮窗（摇杆、焦点框）：两者包名相同，只有前者可以被摇杆选择。
 *
 * [uiVisible] 只在设置页面处于前台时为 true；使用其他应用时，本应用的窗口和事件一律排除。
 */
class OwnWindowPolicy(
    private val ownPackage: () -> String?,
    private val uiVisible: () -> Boolean
) {
    fun isOwn(packageName: String?): Boolean = packageName != null && packageName == ownPackage()

    /** 调用方已确认窗口类型是 TYPE_APPLICATION，这里只按包名判断。 */
    fun excludesAppWindow(packageName: String?): Boolean = isOwn(packageName) && !uiVisible()

    /** 事件可能来自悬浮窗，因此还要求窗口确实是应用窗口；查不到窗口时按悬浮窗处理。 */
    inline fun excludesEvent(packageName: String?, windowType: () -> Int?): Boolean =
        isOwn(packageName) &&
            (excludesAppWindow(packageName) || windowType() != AccessibilityWindowInfo.TYPE_APPLICATION)
}
