package com.example.touchengine

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Looper
import android.os.PowerManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.LooperMode
import java.time.Duration

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [28])
@LooperMode(LooperMode.Mode.PAUSED)
class ScreenLockMonitorTest {
    private val app = RuntimeEnvironment.getApplication()
    private val power = shadowOf(app.getSystemService(Context.POWER_SERVICE) as PowerManager)
    private val keyguard = shadowOf(app.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager)
    private val changes = mutableListOf<Boolean>()
    private val monitor = ScreenLockMonitor(app) { changes += it }

    private fun state(interactive: Boolean, locked: Boolean) {
        power.setIsInteractive(interactive)
        keyguard.setKeyguardLocked(locked)
    }

    private fun send(action: String) {
        app.sendBroadcast(Intent(action))
        shadowOf(Looper.getMainLooper()).idle()
    }

    @Test
    fun staysHiddenThroughLockScreenUntilUnlocked() {
        state(interactive = true, locked = false)
        assertFalse(monitor.start())

        state(interactive = false, locked = true)
        send(Intent.ACTION_SCREEN_OFF)
        state(interactive = true, locked = true)
        send(Intent.ACTION_SCREEN_ON)
        assertEquals(listOf(true), changes)

        state(interactive = true, locked = false)
        send(Intent.ACTION_USER_PRESENT)
        assertEquals(listOf(true, false), changes)
        monitor.stop()
    }

    @Test
    fun recoversWhenUnlockBroadcastIsMissing() {
        state(interactive = true, locked = true)
        assertTrue(monitor.start())
        state(interactive = true, locked = false)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1))
        assertEquals(listOf(false), changes)
        monitor.stop()
    }

    @Test
    fun restoresOnScreenOnWithoutLockScreenAndStopsCleanly() {
        state(interactive = true, locked = false)
        monitor.start()
        state(interactive = false, locked = false)
        send(Intent.ACTION_SCREEN_OFF)
        state(interactive = true, locked = false)
        send(Intent.ACTION_SCREEN_ON)
        assertEquals(listOf(true, false), changes)

        monitor.stop()
        monitor.stop()
        send(Intent.ACTION_SCREEN_OFF)
        assertEquals(listOf(true, false), changes)
    }
}
