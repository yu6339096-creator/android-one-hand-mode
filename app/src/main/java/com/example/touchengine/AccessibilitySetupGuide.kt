package com.example.touchengine

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch

internal val GuideText = Color(0xFF1F2937)
private val GuideMuted = Color(0xFF6B7280)
internal val GuideBlue = Color(0xFF2E6BFF)
private val GuideGreen = Color(0xFF0E9F6E)
private val GuideOrange = Color(0xFFB45309)

/**
 * 一步一图的无障碍开启教程；权限始终由用户在系统设置里自己授予。
 *
 * 系统设置页会盖住本应用，所以先用图片让用户知道接下来会看到什么，再跳转。
 */
@Composable
internal fun AccessibilitySetupGuide(
    strings: AccessibilityGuideStrings,
    appName: String,
    enabled: Boolean,
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onOpenUsage: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        AccessibilityGuideContent(strings, appName, enabled, onDismiss, onOpenSettings, onOpenAppInfo, onOpenUsage)
    }
}

@Composable
internal fun AccessibilityGuideContent(
    strings: AccessibilityGuideStrings,
    appName: String,
    enabled: Boolean,
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAppInfo: () -> Unit,
    onOpenUsage: () -> Unit,
    initialPage: Int = 0,
    initialHelp: Boolean = false
) {
    val lastPage = strings.steps.lastIndex
    val pager = rememberPagerState(initialPage = initialPage) { strings.steps.size }
    val scope = rememberCoroutineScope()
    var showHelp by remember { mutableStateOf(initialHelp) }
    var wasEnabled by remember { mutableStateOf(enabled) }

    // 从系统设置开启成功回来时，直接显示“完成”页。
    LaunchedEffect(enabled) {
        if (enabled && !wasEnabled) {
            showHelp = false
            pager.scrollToPage(lastPage)
        }
        wasEnabled = enabled
    }

    Surface(modifier = Modifier.fillMaxSize(), color = Color.White, contentColor = GuideText) {
        Column(Modifier.fillMaxSize().safeDrawingPadding()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (showHelp) strings.restrictedTitle else strings.title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = strings.close)
                }
            }
            GuideStatus(strings, enabled)

            if (showHelp) {
                RestrictedHelp(strings, appName, Modifier.weight(1f))
                GuideButtons(
                    primary = strings.openAppInfo,
                    onPrimary = onOpenAppInfo,
                    secondary = strings.backToSteps,
                    onSecondary = { showHelp = false }
                )
            } else {
                HorizontalPager(state = pager, modifier = Modifier.weight(1f)) { page ->
                    GuidePage(
                        strings = strings,
                        index = page,
                        appName = appName,
                        onShowHelp = { showHelp = true }
                    )
                }
                GuideDots(current = pager.currentPage, count = strings.steps.size)
                val page = pager.currentPage
                fun go(target: Int) = scope.launch { pager.animateScrollToPage(target) }
                // 看完最后一张操作图再跳转；未开启时“完成”页也给出去设置的按钮。
                val opensSettings = !enabled && page >= lastPage - 1
                GuideButtons(
                    primary = when {
                        opensSettings -> strings.openSettings
                        page == lastPage -> strings.openUsage
                        else -> strings.next
                    },
                    onPrimary = {
                        when {
                            opensSettings -> onOpenSettings()
                            page == lastPage -> onOpenUsage()
                            else -> go(page + 1)
                        }
                    },
                    secondary = when {
                        page > 0 -> strings.previous
                        enabled -> strings.close
                        else -> strings.skipToSettings
                    },
                    onSecondary = {
                        when {
                            page > 0 -> go(page - 1)
                            enabled -> onDismiss()
                            else -> onOpenSettings()
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun GuideStatus(strings: AccessibilityGuideStrings, enabled: Boolean) {
    val color = if (enabled) GuideGreen else GuideOrange
    Row(
        modifier = Modifier
            .padding(horizontal = 20.dp, vertical = 4.dp)
            .background(color.copy(alpha = 0.10f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            if (enabled) Icons.Rounded.CheckCircle else Icons.Rounded.Info,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            if (enabled) strings.enabled else strings.disabled,
            color = color,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun GuidePage(
    strings: AccessibilityGuideStrings,
    index: Int,
    appName: String,
    onShowHelp: () -> Unit
) {
    val step = strings.steps[index]
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        StepHeading(index + 1, step.title.replace("{app}", appName))
        Spacer(Modifier.height(14.dp))
        GuideIllustration(index, strings.picture, appName, description = step.title.replace("{app}", appName))
        Spacer(Modifier.height(14.dp))
        Text(
            step.text.replace("{app}", appName),
            fontSize = 16.sp,
            lineHeight = 24.sp,
            modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth()
        )
        if (index == SWITCH_STEP || index == CONFIRM_STEP) {
            TextButton(onClick = onShowHelp) { Text(strings.restrictedTitle, color = GuideBlue) }
        }
        if (index != strings.steps.lastIndex) {
            Text(
                strings.pictureNote,
                fontSize = 12.sp,
                color = GuideMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
internal fun StepHeading(number: Int, title: String) {
    Row(
        modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.defaultMinSize(30.dp, 30.dp).background(GuideBlue, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("$number", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(10.dp))
        Text(title, fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun RestrictedHelp(strings: AccessibilityGuideStrings, appName: String, modifier: Modifier) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(strings.restrictedDescription, fontSize = 15.sp, lineHeight = 22.sp)
        strings.restrictedSteps.forEachIndexed { index, step ->
            Spacer(Modifier.height(20.dp))
            StepHeading(index + 1, step.title)
            Spacer(Modifier.height(10.dp))
            RestrictedIllustration(index, strings.picture, appName, description = step.title)
            Spacer(Modifier.height(10.dp))
            Text(
                step.text.replace("{app}", appName),
                fontSize = 15.sp,
                lineHeight = 22.sp,
                modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth()
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(strings.pictureNote, fontSize = 12.sp, color = GuideMuted, textAlign = TextAlign.Center)
    }
}

@Composable
internal fun GuideDots(current: Int, count: Int) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.Center) {
        repeat(count) { index ->
            Box(
                Modifier
                    .padding(horizontal = 4.dp)
                    .size(width = if (index == current) 20.dp else 8.dp, height = 8.dp)
                    .background(if (index == current) GuideBlue else Color(0xFFD1D5DB), CircleShape)
            )
        }
    }
}

@Composable
internal fun GuideButtons(
    primary: String,
    onPrimary: () -> Unit,
    secondary: String,
    onSecondary: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 16.dp, top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            onClick = onSecondary,
            modifier = Modifier.weight(1f).heightIn(min = 52.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
        ) { Text(secondary, color = GuideText, textAlign = TextAlign.Center) }
        Button(
            onClick = onPrimary,
            modifier = Modifier.weight(1.4f).heightIn(min = 52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GuideBlue, contentColor = Color.White),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
        ) { Text(primary, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center) }
    }
}

internal const val SWITCH_STEP = 3
internal const val CONFIRM_STEP = 4
