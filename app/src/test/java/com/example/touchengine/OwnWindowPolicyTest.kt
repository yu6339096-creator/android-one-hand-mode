package com.example.touchengine

import android.view.accessibility.AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY
import android.view.accessibility.AccessibilityWindowInfo.TYPE_APPLICATION
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OwnWindowPolicyTest {
    private var visible = false
    private val policy = OwnWindowPolicy(ownPackage = { "own" }, uiVisible = { visible })

    @Test
    fun ownWindowsStayExcludedWhileAnotherAppIsInFront() {
        assertTrue(policy.excludesAppWindow("own"))
        assertTrue(policy.excludesEvent("own") { TYPE_APPLICATION })
    }

    @Test
    fun ownSettingsPageIsSelectableButOverlaysNeverAre() {
        visible = true
        assertFalse(policy.excludesAppWindow("own"))
        assertFalse(policy.excludesEvent("own") { TYPE_APPLICATION })
        assertTrue(policy.excludesEvent("own") { TYPE_ACCESSIBILITY_OVERLAY })
        assertTrue(policy.excludesEvent("own") { null })
    }

    @Test
    fun otherAppsAreNeverAffectedAndSkipTheWindowLookup() {
        listOf(false, true).forEach { shown ->
            visible = shown
            assertFalse(policy.excludesAppWindow("other"))
            assertFalse(policy.excludesAppWindow(null))
            assertFalse(policy.excludesEvent("other") { error("window lookup not needed") })
        }
    }

    @Test
    fun scrollHintIsTranslatedForEveryLanguage() {
        val strings = AppLanguage.entries.map { UiStrings.forLanguage(it) }
        assertEquals(3, strings.map { it.scrollHint }.distinct().size)
        assertEquals(3, strings.map { it.pageFlipHint }.distinct().size)
        assertEquals(3, strings.map { it.hintCountdown }.distinct().size)
        assertTrue(strings.all { it.hintCountdown.contains("{s}") })
    }
}
