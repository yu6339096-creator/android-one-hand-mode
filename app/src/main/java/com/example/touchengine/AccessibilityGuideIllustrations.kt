package com.example.touchengine

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap

// 教程配图全部用代码绘制：随界面语言变化、任何分辨率都清晰，也不含任何真实截图。

private val Ink = Color(0xFF1F2937)
private val Faint = Color(0xFF9CA3AF)
private val Blue = Color(0xFF2E6BFF)
private val Green = Color(0xFF10B981)
private val Mark = Color(0xFFF97316)
private val Screen = Color(0xFFF3F4F6)

@Composable
internal fun GuideIllustration(
    step: Int,
    labels: GuidePictureStrings,
    appName: String,
    description: String
) = Picture(description) {
    when (step) {
        // 总览：编号与后面几页的步骤编号一致。
        0 -> Phone(labels.accessibility) {
            FakeRow(labels.downloadedApps, strong = true, icon = { NumberBadge(2) })
            FakeRow(appName, strong = true, icon = { NumberBadge(3) })
            FakeRow(labels.useService, strong = true, chevron = false, icon = { NumberBadge(4) }, end = { FakeSwitch(on = true) })
            FakeRow(labels.allow, strong = true, chevron = false, icon = { NumberBadge(5) })
        }

        1 -> Phone(labels.accessibility) {
            FakeRow(labels.otherService)
            FakeRow(labels.otherDisplay)
            Marked { FakeRow(labels.downloadedApps, strong = true) }
            FakeRow(labels.otherAudio)
        }

        2 -> Phone(labels.downloadedApps) {
            Marked { FakeRow(appName, strong = true, trailing = labels.off, icon = { AppIcon(28.dp) }) }
            FakeRow(labels.otherApp, trailing = labels.off, icon = { GreyIcon() })
            FakeRow(labels.otherApp, trailing = labels.off, icon = { GreyIcon() })
        }

        3 -> Phone(appName) {
            Spacer(Modifier.height(12.dp))
            AppIcon(48.dp)
            Spacer(Modifier.height(12.dp))
            Marked {
                FakeRow(labels.useService, strong = true, chevron = false, end = { FakeSwitch(on = true) })
            }
            TextLines()
        }

        4 -> Phone(appName) {
            Spacer(Modifier.height(18.dp))
            Plate {
                AppIcon(34.dp)
                Spacer(Modifier.height(8.dp))
                Text(
                    labels.allowQuestion.replace("{app}", appName),
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = Ink,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                TextLines()
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    FakeButton(labels.deny, Screen, Faint, Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.weight(1.3f)) {
                        Marked { FakeButton(labels.allow, Blue, Color.White, Modifier.fillMaxWidth()) }
                    }
                }
            }
        }

        else -> UsagePicture(labels)
    }
}

@Composable
internal fun RestrictedIllustration(
    step: Int,
    labels: GuidePictureStrings,
    appName: String,
    description: String
) = Picture(description) {
    when (step) {
        0 -> Phone(appName, height = 190.dp) {
            Marked {
                FakeRow(labels.useService, chevron = false, end = { FakeSwitch(on = false) })
            }
            Spacer(Modifier.height(6.dp))
            Plate {
                Icon(Icons.Rounded.Lock, null, tint = Faint, modifier = Modifier.size(20.dp))
                Spacer(Modifier.height(4.dp))
                Text(labels.restrictedPrompt, fontSize = 12.sp, color = Ink, fontWeight = FontWeight.Bold)
            }
        }

        1 -> Phone(
            labels.appInfo,
            height = 190.dp,
            action = {
                Marked(spread = 2.dp, fingerY = 24.dp) {
                    Icon(Icons.Rounded.MoreVert, null, tint = Ink, modifier = Modifier.size(20.dp))
                }
            }
        ) {
            Spacer(Modifier.height(10.dp))
            AppIcon(40.dp)
            Spacer(Modifier.height(6.dp))
            Text(appName, fontSize = 12.sp, color = Ink, fontWeight = FontWeight.Bold)
            TextLines()
        }

        else -> Phone(labels.appInfo, height = 190.dp) {
            Spacer(Modifier.height(4.dp))
            Box(Modifier.fillMaxWidth().padding(horizontal = 10.dp), contentAlignment = Alignment.TopEnd) {
                Marked {
                    Box(
                        Modifier
                            .background(Color.White, RoundedCornerShape(10.dp))
                            .padding(horizontal = 14.dp, vertical = 14.dp)
                    ) {
                        Text(labels.allowRestricted, fontSize = 12.sp, color = Ink, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            AppIcon(36.dp)
        }
    }
}

/** 图内文字固定比例，避免系统大字体把示意图撑坏；读屏软件只读一句说明。 */
@Composable
internal fun Picture(description: String, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    Box(Modifier.clearAndSetSemantics { contentDescription = description }) {
        CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 1f), content)
    }
}

@Composable
private fun Phone(
    title: String,
    height: Dp = 290.dp,
    action: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .width(258.dp)
            .height(height)
            .border(6.dp, Ink, RoundedCornerShape(28.dp))
            .padding(6.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Screen),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = Ink, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            action()
        }
        Spacer(Modifier.height(6.dp))
        content()
    }
}

/** 橙色圈＋手指，标出这一步唯一要点的位置。 */
@Composable
private fun Marked(spread: Dp = 0.dp, fingerY: Dp = 14.dp, content: @Composable () -> Unit) {
    Box {
        Box(
            Modifier
                .border(3.dp, Mark, RoundedCornerShape(14.dp))
                .padding(3.dp + spread)
        ) { content() }
        Icon(
            Icons.Rounded.TouchApp,
            contentDescription = null,
            tint = Mark,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 4.dp, y = fingerY)
                .size(26.dp)
                .background(Color.White, CircleShape)
                .padding(2.dp)
        )
    }
}

@Composable
private fun Plate(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .padding(horizontal = 12.dp)
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(16.dp))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content
    )
}

@Composable
private fun FakeRow(
    text: String,
    strong: Boolean = false,
    chevron: Boolean = true,
    trailing: String? = null,
    icon: (@Composable () -> Unit)? = null,
    end: @Composable () -> Unit = {}
) {
    Row(
        Modifier
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(10.dp))
            .heightIn(min = 44.dp)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            icon()
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            color = if (strong) Ink else Faint,
            fontWeight = if (strong) FontWeight.Bold else FontWeight.Normal,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (trailing != null) Text(trailing, fontSize = 11.sp, color = Faint)
        end()
        if (chevron) {
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                null,
                tint = Faint,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun FakeButton(text: String, container: Color, content: Color, modifier: Modifier) {
    Box(
        modifier.background(container, RoundedCornerShape(11.dp)).padding(horizontal = 6.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            fontSize = 12.sp,
            color = content,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun FakeSwitch(on: Boolean) {
    Box(
        Modifier
            .size(width = 38.dp, height = 22.dp)
            .background(if (on) Blue else Color(0xFFD1D5DB), CircleShape)
            .padding(3.dp),
        contentAlignment = if (on) Alignment.CenterEnd else Alignment.CenterStart
    ) { Box(Modifier.size(16.dp).background(Color.White, CircleShape)) }
}

@Composable
private fun TextLines() {
    Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        listOf(1f, 0.85f, 0.6f).forEach { width ->
            Box(Modifier.fillMaxWidth(width).height(6.dp).background(Color(0xFFE5E7EB), CircleShape))
        }
    }
}

@Composable
private fun GreyIcon() = Box(Modifier.size(28.dp).background(Color(0xFFE5E7EB), RoundedCornerShape(8.dp)))

@Composable
private fun NumberBadge(number: Int) {
    Box(Modifier.size(24.dp).background(Mark, CircleShape), contentAlignment = Alignment.Center) {
        Text("$number", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
    }
}

/** 使用本应用真实图标，用户在系统列表里看到的就是它。 */
@Composable
private fun AppIcon(size: Dp) {
    val context = LocalContext.current
    val icon = remember(context) {
        runCatching { context.packageManager.getApplicationIcon(context.packageName).toBitmap(144, 144).asImageBitmap() }
            .getOrNull()
    }
    if (icon != null) Image(icon, contentDescription = null, modifier = Modifier.size(size)) else GreyIcon()
}

/** 完成页：拖动选择 → 松手 → 点一下确认。 */
@Composable
private fun UsagePicture(labels: GuidePictureStrings) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Rounded.CheckCircle, null, tint = Green, modifier = Modifier.size(56.dp))
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.Top) {
            UsageTile(labels.dragToSelect, 0)
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = Faint, modifier = Modifier.padding(top = 57.dp).size(18.dp))
            UsageTile(labels.release, 1)
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = Faint, modifier = Modifier.padding(top = 57.dp).size(18.dp))
            UsageTile(labels.tapToConfirm, 2)
        }
    }
}

@Composable
private fun UsageTile(text: String, stage: Int) {
    Column(Modifier.width(92.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(width = 86.dp, height = 132.dp).background(Screen, RoundedCornerShape(14.dp))) {
            Canvas(Modifier.fillMaxSize().padding(8.dp)) {
                val targetSize = Size(size.width * 0.62f, size.height * 0.20f)
                val targetLeft = (size.width - targetSize.width) / 2f
                val radius = CornerRadius(6.dp.toPx())
                drawRoundRect(Color.White, Offset(targetLeft, size.height * 0.06f), targetSize, radius)
                drawRoundRect(
                    if (stage == 2) Green else Mark,
                    Offset(targetLeft, size.height * 0.06f),
                    targetSize,
                    radius,
                    style = Stroke(3.dp.toPx())
                )
                val ball = Offset(size.width / 2f, size.height * 0.74f)
                drawCircle(Ink, 19.dp.toPx(), ball)
                val knob = if (stage == 0) ball.copy(y = ball.y - 11.dp.toPx()) else ball
                drawCircle(Color.White, 8.dp.toPx(), knob)
                if (stage == 0) {
                    val x = size.width / 2f
                    val top = size.height * 0.33f
                    val stroke = 3.dp.toPx()
                    drawLine(Mark, Offset(x, size.height * 0.50f), Offset(x, top), stroke)
                    drawLine(Mark, Offset(x, top), Offset(x - 5.dp.toPx(), top + 6.dp.toPx()), stroke)
                    drawLine(Mark, Offset(x, top), Offset(x + 5.dp.toPx(), top + 6.dp.toPx()), stroke)
                }
            }
            if (stage != 1) {
                Icon(
                    Icons.Rounded.TouchApp,
                    null,
                    tint = Mark,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .size(24.dp)
                        .background(Color.White, CircleShape)
                        .padding(2.dp)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            color = Ink,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}
