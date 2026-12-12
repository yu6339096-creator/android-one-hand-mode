package com.example.touchengine

/**
 * 选中目标焦点框的外观设置（外观页 → 焦点框）。
 *
 * AUTO 保持原来的配色：无障碍目标用青绿色，视觉识别目标用蓝色，便于区分来源。
 * 其他选项对所有目标使用同一种颜色。
 */
internal enum class FocusBoxColor(val key: String, val argb: Long?) {
    AUTO("auto", null),
    YELLOW("yellow", 0xFFFFD60A),
    MAGENTA("magenta", 0xFFFF2D95),
    ORANGE("orange", 0xFFFF9500),
    BLUE("blue", 0xFF0A84FF),
    GREEN("green", 0xFF30D158);

    companion object {
        const val PREF_KEY = "focus_box_color"
        const val AUTO_ACCESSIBILITY_ARGB = 0xFF00FFCC
        const val AUTO_VISION_ARGB = 0xFF25A6FF

        fun fromPreference(value: String?): FocusBoxColor =
            entries.firstOrNull { it.key == value } ?: AUTO
    }
}

internal object FocusBoxStroke {
    const val PREF_KEY = "focus_box_stroke_dp"
    const val DEFAULT_DP = 3f
    const val MIN_DP = 2f
    const val MAX_DP = 6f

    fun sanitize(value: Float): Float = value.coerceIn(MIN_DP, MAX_DP)
}
