package com.example.touchengine

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.runtime.BroadcastFrameClock
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Recomposer
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ComposeView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.android.asCoroutineDispatcher
import kotlinx.coroutines.launch
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.Duration

/** 真实绘制教程的每一页；设置 -Dguide.out=目录 时另存图片供人工检查。 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(manifest = Config.NONE, sdk = [34], qualifiers = "w390dp-h800dp-xhdpi")
class AccessibilityGuideScreenTest {
    private val appName = "TouchEngine 流畅度验证"

    @Test
    fun everyPageDrawsDifferentPictureInEveryLanguage() {
        AppLanguage.entries.forEach { language ->
            val strings = UiStrings.forLanguage(language).accessibilityGuide
            val pages = strings.steps.indices.map { page ->
                render("${language.code}-${page + 1}", strings, enabled = page == strings.steps.lastIndex, page = page)
            } + render("${language.code}-help", strings, enabled = false, page = 0, help = true)
            assertTrue(pages.distinct().size == pages.size)
        }
    }

    @Test
    @Config(qualifiers = "w320dp-h568dp-xhdpi")
    fun smallScreenWithLargeFontStillDraws() {
        RuntimeFontScale.set(1.5f)
        val strings = UiStrings.forLanguage(AppLanguage.JAPANESE).accessibilityGuide
        render("small-large-font", strings, enabled = false, page = CONFIRM_STEP)
    }

    @Test
    fun enablingInSettingsJumpsToFinishedPage() {
        val strings = UiStrings.forLanguage(AppLanguage.CHINESE).accessibilityGuide
        val enabled = mutableStateOf(false)
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        val view = ComposeView(activity)
        // Compose 的全局帧时钟会绑定在前一个测试的主线程上，这里用自己的时钟驱动重组。
        val clock = BroadcastFrameClock()
        val context = Handler(Looper.getMainLooper()).asCoroutineDispatcher() + clock
        val recomposer = Recomposer(context)
        val job = CoroutineScope(context).launch { recomposer.runRecomposeAndApplyChanges() }
        fun frames() = repeat(10) {
            Snapshot.sendApplyNotifications()
            settle()
            clock.sendFrame(System.nanoTime())
            settle()
        }
        view.setParentCompositionContext(recomposer)
        activity.setContentView(view)
        view.setContent {
            AccessibilityGuideContent(strings, appName, enabled.value, {}, {}, {}, {}, initialPage = 2)
        }
        frames()
        enabled.value = true
        frames()
        val finished = render("expected-finished", strings, enabled = true, page = strings.steps.lastIndex)
        val actual = draw(activity, view)
        save("actual-finished", actual)
        assertTrue(actual.contentHash() == finished)
        recomposer.cancel()
        job.cancel()
    }

    @Test
    fun usageGuideDrawsEveryStepInEveryLanguage() {
        AppLanguage.entries.forEach { language ->
            val usage = UsageGuideStrings.forLanguage(language)
            val common = UiStrings.forLanguage(language).accessibilityGuide
            assertTrue(usage.steps.size == 7 && usage.captions.size == usage.steps.size)
            assertTrue(usage.gestures.size == 6 && usage.help.size == 6)
            val pages = usage.steps.indices.map { page ->
                renderContent("usage-${language.code}-${page + 1}") {
                    UsageGuideContent(usage, common, {}, {}, initialPage = page)
                }
            } + renderContent("usage-${language.code}-help") {
                UsageGuideContent(usage, common, {}, {}, initialHelp = true)
            }
            assertTrue(pages.distinct().size == pages.size)
        }
    }

    @Test
    @Config(qualifiers = "w320dp-h568dp-xhdpi")
    fun usageGuideDrawsOnSmallScreenWithLargeFont() {
        RuntimeFontScale.set(1.5f)
        val common = UiStrings.forLanguage(AppLanguage.JAPANESE).accessibilityGuide
        listOf(1, 5, 6).forEach { page ->
            renderContent("usage-small-${page + 1}") {
                UsageGuideContent(UsageGuideStrings.forLanguage(AppLanguage.JAPANESE), common, {}, {}, initialPage = page)
            }
        }
    }

    @Test
    fun scrollHintAndAdvancedPageDrawInEveryLanguage() {
        val hints = AppLanguage.entries.map { language ->
            val strings = UiStrings.forLanguage(language)
            renderContent("advanced-${language.code}") {
                CompositionLocalProvider(LocalUiStrings provides strings) {
                    AdvancedScreen(
                        true, {}, {}, true, Color.Blue, false, {}, YoloInputSize.entries.first(), {}, ScrollConfig(), {}
                    )
                }
            }
            renderContent("hint-${language.code}") {
                ScrollHintOverlay(ScrollHintData(ScrollDir.DOWN, 0.5f), 500L, strings)
            }
        }
        assertTrue(hints.distinct().size == 3)
    }

    private fun render(
        name: String,
        strings: AccessibilityGuideStrings,
        enabled: Boolean,
        page: Int,
        help: Boolean = false
    ): Int = renderContent(name) {
        AccessibilityGuideContent(
            strings, appName, enabled, {}, {}, {}, {}, initialPage = page, initialHelp = help
        )
    }

    private fun renderContent(name: String, content: @Composable () -> Unit): Int {
        val activity = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        val view = ComposeView(activity)
        activity.setContentView(view)
        view.setContent(content)
        settle()
        val bitmap = draw(activity, view)
        save(name, bitmap)
        return bitmap.contentHash()
    }

    private fun save(name: String, bitmap: Bitmap) {
        val out = System.getProperty("guide.out") ?: return
        File(out).mkdirs()
        File(out, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun settle() = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1))

    private fun draw(activity: Activity, view: View): Bitmap {
        val metrics = activity.resources.displayMetrics
        view.measure(
            View.MeasureSpec.makeMeasureSpec(metrics.widthPixels, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(metrics.heightPixels, View.MeasureSpec.EXACTLY)
        )
        view.layout(0, 0, metrics.widthPixels, metrics.heightPixels)
        val bitmap = Bitmap.createBitmap(metrics.widthPixels, metrics.heightPixels, Bitmap.Config.ARGB_8888)
        view.draw(Canvas(bitmap))
        return bitmap
    }

    private fun Bitmap.contentHash(): Int {
        val pixels = IntArray(width * height)
        getPixels(pixels, 0, width, 0, 0, width, height)
        assertTrue("page must not be blank", pixels.distinct().size > 10)
        return pixels.contentHashCode()
    }

    private object RuntimeFontScale {
        fun set(scale: Float) = org.robolectric.RuntimeEnvironment.setFontScale(scale)
    }
}
