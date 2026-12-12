package com.example.touchengine

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch

/** 一步一图的摇杆使用教程。 */
@Composable
internal fun UsageGuide(
    strings: UsageGuideStrings,
    common: AccessibilityGuideStrings,
    onDismiss: () -> Unit,
    onPractice: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) { UsageGuideContent(strings, common, onDismiss, onPractice) }
}

@Composable
internal fun UsageGuideContent(
    strings: UsageGuideStrings,
    common: AccessibilityGuideStrings,
    onDismiss: () -> Unit,
    onPractice: () -> Unit,
    initialPage: Int = 0,
    initialHelp: Boolean = false
) {
    val lastPage = strings.steps.lastIndex
    val pager = rememberPagerState(initialPage = initialPage) { strings.steps.size }
    val scope = rememberCoroutineScope()
    var showHelp by remember { mutableStateOf(initialHelp) }

    Surface(modifier = Modifier.fillMaxSize(), color = Color.White, contentColor = GuideText) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (showHelp) strings.helpTitle else strings.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = common.close)
                }
            }
            if (showHelp) {
                Column(
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) { strings.help.forEach { HelpCard(it) } }
                GuideButtons(
                    primary = common.backToSteps,
                    onPrimary = { showHelp = false },
                    secondary = common.close,
                    onSecondary = onDismiss
                )
            } else {
                HorizontalPager(state = pager, modifier = Modifier.weight(1f)) { page ->
                    UsagePage(strings, page, onShowHelp = { showHelp = true })
                }
                GuideDots(current = pager.currentPage, count = strings.steps.size)
                val page = pager.currentPage
                fun go(target: Int) = scope.launch { pager.animateScrollToPage(target) }
                GuideButtons(
                    primary = if (page == lastPage) strings.practice else common.next,
                    onPrimary = { if (page == lastPage) onPractice() else go(page + 1) },
                    secondary = if (page == 0) common.close else common.previous,
                    onSecondary = { if (page == 0) onDismiss() else go(page - 1) }
                )
            }
        }
    }
}

@Composable
private fun UsagePage(strings: UsageGuideStrings, index: Int, onShowHelp: () -> Unit) {
    val step = strings.steps[index]
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        StepHeading(index + 1, step.title)
        Spacer(Modifier.height(16.dp))
        if (index == strings.steps.lastIndex) {
            GestureTable(strings.gestures)
        } else {
            UsageIllustration(index, strings.captions[index])
        }
        Spacer(Modifier.height(16.dp))
        Text(
            step.text,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth()
        )
        TextButton(onClick = onShowHelp) { Text(strings.helpTitle, color = GuideBlue) }
    }
}

@Composable
private fun HelpCard(item: GuideStep) {
    Column(
        Modifier.fillMaxWidth().background(Color(0xFFF3F4F6), RoundedCornerShape(16.dp)).padding(16.dp)
    ) {
        Text(item.title, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(item.text, fontSize = 15.sp, lineHeight = 22.sp)
    }
}

/** 所有手势的速查表。 */
@Composable
private fun GestureTable(gestures: List<GuideStep>) {
    Column(Modifier.widthIn(max = 480.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        gestures.forEach { gesture ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF3F4F6), RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(gesture.title, fontSize = 15.sp, modifier = Modifier.weight(1.3f))
                Spacer(Modifier.width(8.dp))
                Text(
                    gesture.text,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = GuideBlue,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// ================= 配图 =================

private val KnobIdle = Color.White
private val KnobReady = Color(0xFF34C759)
private val KnobMoving = Color(0xFFFFCC00)
private val Finger = Color(0xFFF97316)
private val Focus = Color(FocusBoxColor.AUTO_ACCESSIBILITY_ARGB)

/** 一张小手机画面。目标按 2 列 3 行编号 0..5；颜色与真实摇杆、焦点框一致。 */
private data class Scene(
    val focus: Int? = null,
    val trail: List<Int> = emptyList(),
    val knob: Offset = Offset.Zero,
    val knobColor: Color = KnobIdle,
    val countdown: Float = 0f,
    val clicked: Boolean = false,
    /** 摇杆中心，占画面宽高的比例。 */
    val center: Offset = Offset(0.5f, 0.80f),
    val ghost: Offset? = null,
    val scrollHint: Boolean = false,
    val scrolling: Boolean = false,
    val finger: Boolean = true,
    val badge: ImageVector? = null,
    val taps: Int = 0
)

private val Up = Offset(0f, -1f)
private val Down = Offset(0f, 1f)

private val usageScenes: List<List<Scene>> = listOf(
    listOf(Scene()),
    listOf(
        Scene(focus = 2, trail = listOf(4), knob = Up),
        Scene(focus = 0, trail = listOf(4, 2), knob = Up)
    ),
    listOf(
        Scene(focus = 2, knobColor = KnobReady, countdown = 0.7f, finger = false),
        Scene(focus = 2, knobColor = KnobReady, clicked = true, taps = 1)
    ),
    listOf(
        Scene(focus = 4, knob = Down, scrollHint = true),
        Scene(knob = Down, scrolling = true)
    ),
    listOf(
        Scene(badge = Icons.AutoMirrored.Rounded.ArrowBack, taps = 1),
        Scene(badge = Icons.Rounded.Home, taps = 2)
    ),
    listOf(
        Scene(knobColor = KnobMoving),
        Scene(knobColor = KnobMoving, center = Offset(0.66f, 0.52f), ghost = Offset(0.3f, 0.82f)),
        Scene(center = Offset(1f, 0.6f), finger = false)
    )
)

@Composable
private fun UsageIllustration(step: Int, captions: List<String>) =
    Picture(captions.joinToString("；") { it.replace("\n", "") }) {
        val scenes = usageScenes[step]
        val width = when (scenes.size) {
            1 -> 180.dp
            2 -> 130.dp
            else -> 86.dp
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            scenes.forEachIndexed { index, scene ->
                Column(Modifier.width(width), horizontalAlignment = Alignment.CenterHorizontally) {
                    ScenePicture(scene, width)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        captions[index],
                        fontSize = if (scenes.size == 3) 12.sp else 13.sp,
                        lineHeight = 18.sp,
                        color = GuideText,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }

@Composable
private fun ScenePicture(scene: Scene, width: Dp) {
    val height = width * 1.6f
    val base = width * 0.36f
    Box(Modifier.size(width, height).clip(RoundedCornerShape(width * 0.12f))) {
        Canvas(Modifier.fillMaxSize()) { drawScreen(scene, base.toPx()) }
        scene.badge?.let { icon ->
            Icon(
                icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = height * 0.18f)
                    .size(width * 0.36f)
                    .background(GuideBlue, CircleShape)
                    .padding(width * 0.05f)
            )
        }
        if (scene.finger) {
            Icon(
                Icons.Rounded.TouchApp,
                contentDescription = null,
                tint = Finger,
                modifier = Modifier
                    .offset(
                        x = width * scene.center.x + base * 0.22f,
                        y = height * scene.center.y + base * 0.10f
                    )
                    .size(width * (if (width < 100.dp) 0.27f else 0.22f))
                    .background(Color.White, CircleShape)
                    .padding(2.dp)
            )
        }
    }
}

private fun DrawScope.drawScreen(scene: Scene, base: Float) {
    val frame = 4.dp.toPx()
    val corner = CornerRadius(size.width * 0.12f)
    drawRoundRect(Color(0xFFE3E7ED), cornerRadius = corner)

    val tile = Size(size.width * 0.36f, size.height * 0.13f)
    fun origin(index: Int) = Offset(
        size.width * (0.10f + 0.44f * (index % 2)),
        size.height * (0.09f + 0.18f * (index / 2)) - if (scene.scrolling) size.height * 0.05f else 0f
    )
    val radius = CornerRadius(size.width * 0.04f)
    repeat(6) { drawRoundRect(Color.White, origin(it), tile, radius) }
    scene.trail.forEach { drawRoundRect(Focus.copy(alpha = 0.30f), origin(it), tile, radius) }

    scene.focus?.let { index ->
        val at = origin(index)
        if (scene.clicked) drawRoundRect(KnobReady.copy(alpha = 0.45f), at, tile, radius)
        drawRoundRect(Color.Black.copy(alpha = 0.45f), at, tile, radius, style = Stroke(5.dp.toPx()))
        drawRoundRect(Focus, at, tile, radius, style = Stroke(3.dp.toPx()))
        if (scene.countdown > 0f) {
            val y = at.y + tile.height + 7.dp.toPx()
            val end = at.x + tile.width
            drawLine(Color.Black.copy(alpha = 0.45f), Offset(at.x, y), Offset(end, y), 5.dp.toPx(), StrokeCap.Round)
            drawLine(Focus, Offset(at.x, y), Offset(at.x + tile.width * scene.countdown, y), 3.dp.toPx(), StrokeCap.Round)
        }
        // 选中框经过的路线
        scene.trail.firstOrNull()?.let { start ->
            val middle = Offset(tile.width / 2, tile.height / 2)
            drawArrow(origin(start) + middle, at + middle)
        }
    }

    if (scene.scrolling) {
        // 往下推时内容向上移动
        listOf(0.28f, 0.72f).forEach { x ->
            drawArrow(Offset(size.width * x, size.height * 0.50f), Offset(size.width * x, size.height * 0.14f))
        }
    }
    if (scene.scrollHint) drawScrollHint()

    val center = Offset(size.width * scene.center.x, size.height * scene.center.y)
    scene.ghost?.let { ghost ->
        val from = Offset(size.width * ghost.x, size.height * ghost.y)
        drawCircle(Color(0xFF1C1C1E).copy(alpha = 0.18f), base / 2, from)
        drawArrow(from, from + (center - from) * 0.52f)
    }
    repeat(scene.taps) { ring ->
        drawCircle(
            Finger.copy(alpha = 0.85f - ring * 0.25f),
            base * (0.60f + ring * 0.14f),
            center,
            style = Stroke(2.5f.dp.toPx())
        )
    }
    drawCircle(Color(0xFF1C1C1E), base / 2, center)
    if (scene.knobColor != KnobIdle) {
        drawCircle(scene.knobColor, base / 2, center, style = Stroke(1.5f.dp.toPx()))
    }
    drawCircle(scene.knobColor, base * 0.21f, center + scene.knob * (base * 0.23f))

    drawRoundRect(
        GuideText,
        Offset(frame / 2, frame / 2),
        Size(size.width - frame, size.height - frame),
        corner,
        style = Stroke(frame)
    )
}

/** 对应真实的滑动倒计时提示条。 */
private fun DrawScope.drawScrollHint() {
    val bubble = Size(size.width * 0.62f, size.height * 0.085f)
    val at = Offset((size.width - bubble.width) / 2, size.height * 0.59f)
    drawRoundRect(Color.Black.copy(alpha = 0.75f), at, bubble, CornerRadius(bubble.height * 0.35f))
    val y = at.y + bubble.height / 2
    val start = at.x + bubble.width * 0.14f
    val end = at.x + bubble.width * 0.86f
    drawLine(Color.White.copy(alpha = 0.3f), Offset(start, y), Offset(end, y), 4.dp.toPx(), StrokeCap.Round)
    drawLine(Focus, Offset(start, y), Offset(start + (end - start) * 0.65f, y), 4.dp.toPx(), StrokeCap.Round)
}

private fun DrawScope.drawArrow(from: Offset, to: Offset) {
    val stroke = 3.dp.toPx()
    val delta = to - from
    val unit = delta / delta.getDistance().coerceAtLeast(1f)
    val side = Offset(-unit.y, unit.x)
    val head = 7.dp.toPx()
    drawLine(Finger, from, to, stroke, StrokeCap.Round)
    drawLine(Finger, to, to - unit * head + side * (head * 0.7f), stroke, StrokeCap.Round)
    drawLine(Finger, to, to - unit * head - side * (head * 0.7f), stroke, StrokeCap.Round)
}
