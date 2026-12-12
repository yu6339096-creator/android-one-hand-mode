package com.example.touchengine

import android.content.res.Resources
import android.graphics.Rect
import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 焦点高亮叠加层。
 *
 * 完全无状态：所有数据从调用方传入，不持有任何 Service 引用。
 * 调用方（TouchEngineService.initFloatingUI）负责将 StateFlow 值传递进来。
 */
@Composable
internal fun FocusHighlightUI(
    targetNode: NavNode?,
    hintData: ScrollHintData?,
    visualHoles: List<Rect>,
    visualOcr: VisualOcrDisplay,
    showRecognitionBoxes: Boolean,
    objectEvidence: ObjectEvidenceDisplay,
    objectEvidenceEnabled: Boolean,
    scrollConfig: ScrollConfig,
    focusBoxColor: FocusBoxColor = FocusBoxColor.AUTO,
    focusBoxStrokeDp: Float = FocusBoxStroke.DEFAULT_DP,
    confirmDeadlineMs: Long? = null,
    strings: UiStrings = UiStrings.forLanguage(AppLanguage.CHINESE),
) {
    val density = LocalDensity.current
    val accentColor = focusBoxColor.argb?.let { Color(it) } ?: if (targetNode?.origin == NavNodeOrigin.VISION) {
        Color(FocusBoxColor.AUTO_VISION_ARGB)
    } else {
        Color(FocusBoxColor.AUTO_ACCESSIBILITY_ARGB)
    }

    // [FIX UI-1] 状态栏高度补偿
    val statusBarHeightPx = remember {
        val id = Resources.getSystem().getIdentifier("status_bar_height", "dimen", "android")
        if (id > 0) Resources.getSystem().getDimensionPixelSize(id) else 0
    }

    // 拆成独立的可跳过组件：切换焦点时识别框和提示气泡不再跟着重组。
    ScrollHintOverlay(hintData, scrollConfig.hintDurationMs, strings)
    if (showRecognitionBoxes) {
        RecognitionOverlay(
            visualHoles = visualHoles,
            visualOcr = visualOcr,
            objectEvidence = objectEvidence,
            objectEvidenceEnabled = objectEvidenceEnabled,
            statusBarHeightPx = statusBarHeightPx
        )
    }

    val lastNode = remember(targetNode) { targetNode } ?: return
    AnimatedVisibility(
        visible = targetNode != null,
        enter   = fadeIn(tween(120)),
        exit    = fadeOut(tween(200))
    ) {
        val node        = lastNode
        // 焦点框向外扩出一点，边框不压住目标本身的内容。
        val outset       = 4.dp
        val targetLeft   = with(density) { node.bounds.left.toDp() } - outset
        val targetTop    = with(density) { (node.bounds.top - statusBarHeightPx).toDp() } - outset
        val targetWidth  = with(density) { node.bounds.width().toDp() } + outset * 2
        val targetHeight = with(density) { node.bounds.height().toDp() } + outset * 2
        val shape        = RoundedCornerShape(8.dp)
        val strokeDp     = FocusBoxStroke.sanitize(focusBoxStrokeDp)

        // 确认倒计时：1 = 刚选中，0 = 即将消失。按截止时间计算，重新选中或重按时自动重置。
        val countdown = remember { Animatable(0f) }
        LaunchedEffect(confirmDeadlineMs) {
            val deadline = confirmDeadlineMs
            if (deadline == null) {
                countdown.snapTo(0f)
                return@LaunchedEffect
            }
            val remainingMs = (deadline - SystemClock.uptimeMillis()).coerceAtLeast(0L)
            countdown.snapTo((remainingMs.toFloat() / CONFIRM_TIMEOUT_MS).coerceIn(0f, 1f))
            countdown.animateTo(0f, tween(remainingMs.toInt(), easing = LinearEasing))
        }

        // 只让四角的短线沿边框移动来吸引视线；边框和底色保持常亮，不再整体呼吸闪烁。
        val infiniteTransition = rememberInfiniteTransition(label = "lockOn")
        val flowProgress by infiniteTransition.animateFloat(
            initialValue  = 0f,
            targetValue   = 1f,
            animationSpec = infiniteRepeatable(
                animation  = tween(3000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "flow"
        )

        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .absoluteOffset(x = targetLeft, y = targetTop)
                    .size(width = targetWidth, height = targetHeight)
                    .background(accentColor.copy(alpha = 0.16f), shape)
                    // 深色外描边：在白色背景上也能看清亮色边框（比彩色边框宽 2dp，内外各露出 1dp）。
                    .border((strokeDp + 2f).dp, Color.Black.copy(alpha = 0.45f), shape)
                    .padding(1.dp)
                    .border(strokeDp.dp, accentColor, shape)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w      = size.width
                    val h      = size.height
                    val stroke = strokeDp * 1.5f * density.density

                    // ── 倒计时线：画在框外、底边下方，不遮挡目标内容 ──
                    val progress = countdown.value
                    if (progress > 0f) {
                        val barY      = h + (1f + 6f) * density.density
                        val barTrack  = 5f * density.density
                        val barStroke = 3f * density.density
                        drawLine(
                            color = Color.Black.copy(alpha = 0.45f),
                            start = Offset(0f, barY),
                            end = Offset(w, barY),
                            strokeWidth = barTrack,
                            cap = androidx.compose.ui.graphics.StrokeCap.Round
                        )
                        drawLine(
                            color = accentColor,
                            start = Offset(0f, barY),
                            end = Offset(w * progress, barY),
                            strokeWidth = barStroke,
                            cap = androidx.compose.ui.graphics.StrokeCap.Round
                        )
                    }

                    val armX   = w * 0.20f
                    val armY   = h * 0.20f
                    val perimeter = 2f * (w + h)
                    val offset    = flowProgress * perimeter
                    val paint = androidx.compose.ui.graphics.Paint().apply {
                        this.color       = Color.White
                        this.strokeWidth = stroke
                        this.style       = androidx.compose.ui.graphics.PaintingStyle.Stroke
                        strokeCap        = androidx.compose.ui.graphics.StrokeCap.Round
                    }
                    drawContext.canvas.apply {
                        for (i in 0..3) {
                            val cornerOffset = (offset + i * perimeter / 4f) % perimeter
                            val cx: Float
                            val cy: Float
                            when {
                                cornerOffset < w       -> { cx = cornerOffset; cy = 0f }
                                cornerOffset < w + h   -> { cx = w; cy = cornerOffset - w }
                                cornerOffset < 2*w + h -> { cx = w - (cornerOffset - w - h); cy = h }
                                else                   -> { cx = 0f; cy = h - (cornerOffset - 2*w - h) }
                            }
                            val isTop    = cy == 0f
                            val isRight  = cx == w
                            val isBottom = cy == h
                            when {
                                isTop    -> drawLine(Offset(cx - armX * 0.5f, cy), Offset(cx + armX * 0.5f, cy), paint)
                                isRight  -> drawLine(Offset(cx, cy - armY * 0.5f), Offset(cx, cy + armY * 0.5f), paint)
                                isBottom -> drawLine(Offset(cx - armX * 0.5f, cy), Offset(cx + armX * 0.5f, cy), paint)
                                else     -> drawLine(Offset(cx, cy - armY * 0.5f), Offset(cx, cy + armY * 0.5f), paint)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ScrollHintOverlay(hintData: ScrollHintData?, hintDurationMs: Long, strings: UiStrings) {
    // ── 提示气泡（方案B倒计时）────────────────────────
    AnimatedVisibility(
        visible = hintData != null,
        enter   = fadeIn(tween(200)) + androidx.compose.animation.slideInVertically { it / 2 },
        exit    = fadeOut(tween(200)) + androidx.compose.animation.slideOutVertically { it / 2 }
    ) {
        val hint = hintData ?: return@AnimatedVisibility
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            Column(
                modifier = Modifier
                    .padding(bottom = 80.dp)
                    .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val actionText = when (hint.type) {
                    HintType.PAGE_FLIP -> strings.pageFlipHint
                    HintType.SCROLL    -> strings.scrollHint
                }
                val arrowText = when (hint.dir) {
                    ScrollDir.DOWN  -> "↓"
                    ScrollDir.UP    -> "↑"
                    ScrollDir.RIGHT -> "→"
                    ScrollDir.LEFT  -> "←"
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(arrowText, color = Color.White, fontSize = 18.sp)
                    Text(
                        actionText,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    )
                    Text(arrowText, color = Color.White, fontSize = 18.sp)
                }
                Spacer(Modifier.height(8.dp))
                val barColors = if (hint.type == HintType.PAGE_FLIP) {
                    listOf(Color(0xFFFFCC00), Color(0xFFFF6B00))
                } else {
                    listOf(Color(0xFF00FFCC), Color(0xFF00AAFF))
                }
                Box(
                    modifier = Modifier
                        .width(160.dp).height(4.dp)
                        .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(2.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(hint.progress)
                            .background(
                                androidx.compose.ui.graphics.Brush.horizontalGradient(barColors),
                                RoundedCornerShape(2.dp)
                            )
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    strings.hintCountdown.replace("{s}", "%.1f".format((1f - hint.progress) * (hintDurationMs / 1000f))),
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 10.sp
                )
            }
        }
    }
}

/**
 * 所有识别框合并到一个 Canvas 绘制。以前每个框是一个 Box 节点，
 * 复杂页面有上百个，每次刷新都要重新测量和布局。
 *
 * 「识别框」开关统一控制所有识别相关的框；关闭后只保留当前选中目标的焦点框。
 */
@Composable
private fun RecognitionOverlay(
    visualHoles: List<Rect>,
    visualOcr: VisualOcrDisplay,
    objectEvidence: ObjectEvidenceDisplay,
    objectEvidenceEnabled: Boolean,
    statusBarHeightPx: Int
) {
    val density = LocalDensity.current
    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            visualHoles.forEach { hole ->
                drawRecognitionBox(hole, statusBarHeightPx, Color(0xFFFF8A3D), 0.06f, 0.85f, 2.dp, 8.dp)
            }
            visualOcr.diagnostics.forEach { diagnostic ->
                val color = when (diagnostic.kind) {
                    VisualDebugKind.YOLO_STRUCTURE -> Color(0xFF1E88E5)
                    VisualDebugKind.OCR_PROMOTED   -> Color(0xFF8E24AA)
                    VisualDebugKind.TEXT_EVIDENCE  -> Color(0xFF8E24AA)
                    VisualDebugKind.FUSED_CANDIDATE -> Color(0xFFFFC107)
                    VisualDebugKind.FILTERED_LOW   -> Color(0xFF9E9E9E)
                }
                drawRecognitionBox(diagnostic.bounds, statusBarHeightPx, color, 0.035f, 0.58f, 1.dp, 3.dp)
            }
            visualOcr.candidates.forEach { candidate ->
                drawRecognitionBox(candidate.bounds, statusBarHeightPx, Color(0xFF20C05C), 0.07f, 0.92f, 2.dp, 3.dp)
            }
            if (objectEvidenceEnabled) {
                objectEvidence.boxes.forEach { evidence ->
                    drawRecognitionBox(evidence.bounds, statusBarHeightPx, Color(0xFF9C4DFF), 0.06f, 0.90f, 1.dp, 3.dp)
                }
            }
        }
        visualHoles.forEach { hole ->
            Text(
                text = "visual-hole",
                color = Color(0xFFFF6B00),
                fontSize = 12.sp,
                modifier = Modifier.absoluteOffset(
                    with(density) { hole.left.toDp() } + 8.dp,
                    with(density) { (hole.top - statusBarHeightPx).toDp() } + 8.dp
                )
            )
        }
        val anchor = visualHoles.firstOrNull()
        if (anchor != null) {
            visualOcr.status?.let { status ->
                RecognitionStatusText(status, Color(0xFF0077CC), anchor, 28, statusBarHeightPx)
            }
            if (objectEvidenceEnabled) {
                objectEvidence.status?.let { status ->
                    RecognitionStatusText(status, Color(0xFF6D28D9), anchor, 48, statusBarHeightPx)
                }
            }
        }
    }
}

@Composable
private fun RecognitionStatusText(
    status: String,
    color: Color,
    anchor: Rect,
    offsetYPx: Int,
    statusBarHeightPx: Int
) {
    val density = LocalDensity.current
    Text(
        text = status,
        color = color,
        fontSize = 11.sp,
        modifier = Modifier
            .absoluteOffset(
                with(density) { (anchor.left + 8).toDp() },
                with(density) { (anchor.top + offsetYPx - statusBarHeightPx).toDp() }
            )
            .background(Color.White.copy(alpha = 0.82f), RoundedCornerShape(4.dp))
            .padding(horizontal = 5.dp, vertical = 2.dp)
    )
}

private fun DrawScope.drawRecognitionBox(
    bounds: Rect,
    statusBarHeightPx: Int,
    color: Color,
    fillAlpha: Float,
    strokeAlpha: Float,
    strokeWidth: Dp,
    cornerRadius: Dp
) {
    val width = bounds.width().toFloat()
    val height = bounds.height().toFloat()
    if (width <= 0f || height <= 0f) return
    val topLeft = Offset(bounds.left.toFloat(), (bounds.top - statusBarHeightPx).toFloat())
    val radius = cornerRadius.toPx()
    drawRoundRect(
        color = color.copy(alpha = fillAlpha),
        topLeft = topLeft,
        size = Size(width, height),
        cornerRadius = CornerRadius(radius)
    )
    // 描边画在框内侧，与原来的 Modifier.border 一致。
    val stroke = strokeWidth.toPx()
    if (width <= stroke || height <= stroke) return
    drawRoundRect(
        color = color.copy(alpha = strokeAlpha),
        topLeft = topLeft + Offset(stroke / 2f, stroke / 2f),
        size = Size(width - stroke, height - stroke),
        cornerRadius = CornerRadius((radius - stroke / 2f).coerceAtLeast(0f)),
        style = Stroke(stroke)
    )
}
