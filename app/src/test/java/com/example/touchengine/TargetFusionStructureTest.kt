package com.example.touchengine

import android.graphics.Bitmap
import android.graphics.Rect
import android.graphics.RectF
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** 常见界面结构的融合：一个入口只留下一个焦点，独立动作不能丢。 */
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [28])
class TargetFusionStructureTest {
    private val context = TargetFusionContext(
        screenWidth = 1080,
        screenHeight = 2400,
        density = 3f,
        keyboardTop = null,
        visualOcclusionBounds = null,
        targetPackage = "com.example.test",
        douyinScene = DouyinScene.GENERAL,
        useDouyinVideoAccessibility = false
    )

    @Test
    fun pictureIconAndLabelBecomeOneEntry() {
        val result = fuse(
            yolo(Rect(100, 600, 240, 740), "image", TargetRole.CARD),
            ocr(Rect(110, 755, 230, 800), "外卖")
        )

        val merged = result.single()
        assertEquals("外卖", merged.description)
        assertEquals(Rect(100, 600, 240, 800), merged.bounds)
        assertEquals(Rect(100, 600, 240, 740), merged.interactionBounds)
    }

    @Test
    fun productPhotoDoesNotSwallowItsTitle() {
        val result = fuse(
            yolo(Rect(40, 600, 520, 1080), "image", TargetRole.CARD),
            ocr(Rect(180, 1095, 380, 1140), "夏季新款")
        )
        assertEquals(2, result.size)
    }

    @Test
    fun valueJoinsNameAboveOrBelow() {
        val result = fuse(
            ocr(Rect(250, 520, 350, 560), "优惠券"),
            ocr(Rect(262, 580, 338, 630), "12张"),
            yolo(Rect(600, 580, 700, 630), "textbutton", TargetRole.ACTION, text = "1319"),
            ocr(Rect(580, 645, 720, 685), "天猫积分")
        )

        assertEquals(setOf("优惠券", "天猫积分"), result.map { it.description }.toSet())
        assertEquals(2, result.size)
        val coupon = result.first { it.description == "优惠券" }
        assertEquals(Rect(250, 520, 350, 630), coupon.bounds)
        assertEquals(Rect(250, 520, 350, 560), coupon.interactionBounds)
    }

    @Test
    fun valuesStayInTheirOwnColumn() {
        val nodes = (0 until 4).flatMap { column ->
            val x = 60 + column * 250
            listOf(
                ocr(Rect(x, 520, x + 130, 560), listOf("红包", "优惠券", "淘金币", "充值金")[column]),
                ocr(Rect(x + 20, 580, x + 110, 630), "${column + 1}张")
            )
        }
        val result = fuse(*nodes.toTypedArray())
        assertEquals(4, result.size)
        assertTrue(result.all { it.bounds.width() == 130 })
    }

    @Test
    fun inlineIconJoinsTextButKeepsFunctionNextToSearch() {
        val joined = fuse(
            yolo(Rect(100, 900, 140, 940), "icon", TargetRole.ICON_ENTRY),
            ocr(Rect(150, 900, 330, 940), "新功能上线")
        )
        assertEquals("新功能上线", joined.single().description)

        val separate = fuse(
            yolo(Rect(800, 200, 840, 240), "icon", TargetRole.ICON_ENTRY),
            ocr(Rect(850, 200, 930, 240), "搜索")
        )
        assertEquals(2, separate.size)
    }

    @Test
    fun compactCardAbsorbsCaptionButKeepsButton() {
        val card = yolo(Rect(60, 1400, 300, 1580), "card", TargetRole.CARD)
        assertEquals(1, fuse(card, ocr(Rect(120, 1500, 240, 1545), "消费券")).size)
        assertEquals(2, fuse(card, ocr(Rect(120, 1520, 220, 1555), "去使用")).size)
    }

    @Test
    fun tabBarFrameDoesNotSwallowTabs() {
        val result = fuse(
            yolo(Rect(0, 400, 1080, 520), "multitab", TargetRole.ACTION),
            ocr(Rect(60, 435, 180, 485), "猜你喜欢"),
            ocr(Rect(400, 435, 520, 485), "我的收藏"),
            ocr(Rect(760, 435, 880, 485), "我的评价")
        )
        assertEquals(setOf("猜你喜欢", "我的收藏", "我的评价"), result.map { it.description }.toSet())
        assertEquals(3, result.size)
    }

    @Test
    fun visualFrameDoesNotCollapseNativeButtons() {
        val first = native(Rect(80, 720, 480, 800), "左")
        val second = native(Rect(560, 720, 960, 800), "右")
        val inButtonFrame = fuse(
            yolo(Rect(40, 680, 1040, 840), "textbutton", TargetRole.ACTION), first, second
        )
        assertEquals(setOf("左", "右"), inButtonFrame.map { it.description }.toSet())

        val inCard = fuse(yolo(Rect(40, 500, 1040, 840), "card", TargetRole.CARD), first, second)
        assertTrue(inCard.map { it.description }.containsAll(listOf("左", "右")))
        assertEquals(3, inCard.size)
    }

    @Test
    fun resultNeverKeepsTwoFramesThatStillNeedMerging() {
        // 三个逐渐偏移的同一按钮：先保留的两个互不重复，第三个把它们连起来。
        val result = fuse(
            yolo(Rect(100, 600, 400, 700), "textbutton", TargetRole.ACTION, confidence = 0.9f),
            yolo(Rect(220, 600, 520, 700), "textbutton", TargetRole.ACTION, confidence = 0.8f),
            yolo(Rect(90, 590, 530, 710), "textbutton", TargetRole.ACTION, confidence = 0.3f)
        )
        assertEquals(1, result.size)
    }

    @Test
    fun fusionIsStableWhenRunOnItsOwnResult() {
        val once = fuse(
            yolo(Rect(100, 600, 190, 690), "icon", TargetRole.ICON_ENTRY),
            ocr(Rect(90, 705, 200, 755), "收藏"),
            ocr(Rect(250, 520, 350, 560), "优惠券"),
            ocr(Rect(262, 580, 338, 630), "12张")
        )
        val twice = TargetFusionEngine().fuse(once, context).nodes
        assertEquals(once.map { it.bounds }, twice.map { it.bounds })
    }

    @Test
    fun weakIconIsPromotedOnlyWithItsOwnLabel() {
        val paired = candidates(
            detections = listOf(YoloDetection("Icon", 0.06f, RectF(100f, 600f, 190f, 690f))),
            ocr = listOf(VisualOcrCandidate(Rect(90, 705, 200, 755), "待收货"))
        )
        val merged = TargetFusionEngine().fuse(paired, context).nodes.single()
        assertEquals("待收货", merged.description)
        assertEquals(Rect(90, 600, 200, 755), merged.bounds)
        assertEquals(Rect(100, 600, 190, 690), merged.interactionBounds)

        assertTrue(
            candidates(
                detections = listOf(YoloDetection("Icon", 0.06f, RectF(100f, 600f, 190f, 690f))),
                ocr = emptyList()
            ).isEmpty()
        )
    }

    @Test
    fun weakIconCannotStealLabelFromReliableIcon() {
        val nodes = candidates(
            detections = listOf(
                YoloDetection("Icon", 0.06f, RectF(120f, 620f, 200f, 690f)),
                YoloDetection("Icon", 0.80f, RectF(100f, 610f, 190f, 700f))
            ),
            ocr = listOf(VisualOcrCandidate(Rect(90, 705, 200, 755), "收藏"))
        )
        assertFalse(
            nodes.any { FusionMergeRelation.ICON_LABEL_PAIR in it.visualEvidence!!.mergeRelations }
        )
    }

    @Test
    fun promotedIconReplacesDirectTextInCanvasAndSurvivesRescan() {
        val label = ocr(Rect(90, 705, 200, 755), "待收货").copy(stableId = null)
        val pair = candidates(
            detections = listOf(YoloDetection("Icon", 0.06f, RectF(100f, 600f, 190f, 690f))),
            ocr = listOf(VisualOcrCandidate(Rect(90, 705, 200, 755), "待收货"))
        ).map { it.copy(windowId = 1) }
        val canvas = PersistentVisualCanvas()
        commit(canvas, pending(VisualUpdateStage.DIRECT_OCR, 1L, listOf(label)))
        commit(canvas, pending(VisualUpdateStage.FUSED, 1L, pair))
        val fused = TargetFusionEngine().fuse(canvas.committedNodes, context).nodes
        assertEquals(Rect(90, 600, 200, 755), fused.single().bounds)

        // 下一轮扫描先到达的仍是单独文字；融合后必须还是同一个入口。
        commit(canvas, pending(VisualUpdateStage.DIRECT_OCR, 2L, listOf(label)))
        assertTrue(VisualNavigationProjection.needsFusion(VisualUpdateStage.DIRECT_OCR, fused))
        val rescanned = TargetFusionEngine().fuse(canvas.committedNodes, context).nodes
        assertEquals(Rect(90, 600, 200, 755), rescanned.single().bounds)
    }

    @Test
    fun rescanDoesNotSplitAnExistingPair() {
        val icon = yolo(Rect(100, 600, 190, 690), "icon", TargetRole.ICON_ENTRY).copy(stableId = null)
        val label = ocr(Rect(90, 705, 200, 755), "收藏").copy(stableId = null)
        val canvas = PersistentVisualCanvas()
        commit(canvas, pending(VisualUpdateStage.FUSED, 1L, listOf(icon, label)))
        val shown = VisualNavigationProjection.project(
            emptyList(), TargetFusionEngine().fuse(canvas.committedNodes, context).nodes
        )
        commit(canvas, pending(VisualUpdateStage.DIRECT_YOLO, 2L, listOf(icon)))
        val rescanned = VisualNavigationProjection.project(
            shown, TargetFusionEngine().fuse(canvas.committedNodes, context).nodes
        )
        assertTrue(VisualNavigationProjection.sameTargets(shown, rescanned))
        assertFalse(VisualNavigationProjection.needsFusion(VisualUpdateStage.DIRECT_YOLO, emptyList()))
    }

    private fun fuse(vararg nodes: NavNode): List<NavNode> =
        TargetFusionEngine().fuse(nodes.toList(), context).nodes

    private fun native(bounds: Rect, text: String) = NavNode(bounds, text, 1, stableId = text)

    private fun ocr(bounds: Rect, text: String) =
        visual(bounds, TargetSource.OCR, TargetRole.ACTION, null, text, null)

    private fun yolo(
        bounds: Rect,
        yoloClass: String,
        role: TargetRole,
        text: String? = null,
        confidence: Float = 0.9f
    ) = visual(bounds, TargetSource.YOLO, role, yoloClass, text, confidence)

    private fun visual(
        bounds: Rect,
        source: TargetSource,
        role: TargetRole,
        yoloClass: String?,
        text: String?,
        confidence: Float?
    ): NavNode {
        val sources = if (text != null) setOf(source, TargetSource.OCR) else setOf(source)
        return NavNode(
            bounds = Rect(bounds),
            description = text ?: yoloClass,
            windowId = 1,
            origin = NavNodeOrigin.VISION,
            clickMethod = ClickMethod.GESTURE_CENTER,
            sourceSet = sources,
            visualEvidence = VisualTargetEvidence(
                sources = sources,
                yoloClass = yoloClass,
                yoloConfidence = confidence,
                ocrText = text,
                role = role,
                score = 72,
                clickMethod = ClickMethod.GESTURE_CENTER,
                directEligible = true
            ),
            stableId = "${text ?: yoloClass}:${bounds.left}:${bounds.top}"
        )
    }

    private fun candidates(
        detections: List<YoloDetection>,
        ocr: List<VisualOcrCandidate>
    ): List<NavNode> {
        val bitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
        return VisualCandidateEngine(
            VisualProcessingContext(1080, 2400, 3f, null, null, false, emptyList())
        ).buildNavigationNodes(
            candidates = ocr,
            targetPackage = "com.example.test",
            cropped = bitmap,
            cropBounds = Rect(0, 0, 1080, 2400),
            allowTextStructures = false,
            yoloResult = YoloUiResult(detections, "test", 1, detections.size)
        )
    }

    private fun pending(stage: VisualUpdateStage, scanId: Long, nodes: List<NavNode>) = PendingVisualCache(
        token = VisualScanToken(1L, 1L, scanId, "com.example.test", 1),
        stage = stage,
        nodes = nodes,
        candidates = emptyList(),
        targetPackage = "com.example.test",
        bands = emptySet(),
        surfaceKey = VisualSurfaceKey("com.example.test", 10, 20, emptySet()),
        fingerprints = emptyMap(),
        actionableSignature = 0,
        textEvidenceCount = 0,
        rejectedEvidenceCount = 0,
        elapsedMs = 1L,
        reason = VisualCacheInvalidationReason.CONTENT_CHANGE
    )

    private fun commit(canvas: PersistentVisualCanvas, pending: PendingVisualCache) {
        canvas.stage(pending)
        canvas.commit(canvas.prepareUpdate(pending)!!, null)!!
    }
}
