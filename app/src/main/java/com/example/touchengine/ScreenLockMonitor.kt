package com.example.touchengine

import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Handler
import android.os.Looper
import android.os.PowerManager

/**
 * 报告屏幕是否处于息屏或锁屏（含指纹解锁、息屏显示）状态，只在状态变化时回调。
 *
 * 无障碍悬浮窗的层级高于锁屏，系统不会自动隐藏它，必须由服务自己判断。
 */
internal class ScreenLockMonitor(
    private val context: Context,
    private val onChanged: (locked: Boolean) -> Unit
) {
    private val power = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    private val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
    private val handler = Handler(Looper.getMainLooper())
    private var locked = false
    private var started = false

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> update(true)
                Intent.ACTION_USER_PRESENT -> update(false)
                Intent.ACTION_SCREEN_ON -> refresh()
            }
        }
    }

    // 部分系统的指纹/人脸解锁不保证及时发送 USER_PRESENT；亮屏且仍锁定时低频复查。
    private val recheck = Runnable { refresh() }

    /** 开始监听并返回当前状态。 */
    fun start(): Boolean {
        context.registerReceiver(
            receiver,
            IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_OFF)
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_USER_PRESENT)
            }
        )
        started = true
        locked = isLockedNow()
        scheduleRecheck()
        return locked
    }

    fun stop() {
        if (!started) return
        started = false
        handler.removeCallbacks(recheck)
        context.unregisterReceiver(receiver)
    }

    private fun isLockedNow(): Boolean = !power.isInteractive || keyguard.isKeyguardLocked

    private fun refresh() = update(isLockedNow())

    private fun update(value: Boolean) {
        if (!started) return
        val changed = value != locked
        locked = value
        scheduleRecheck()
        if (changed) onChanged(value)
    }

    private fun scheduleRecheck() {
        handler.removeCallbacks(recheck)
        // 息屏时不轮询，等待亮屏广播，避免额外耗电。
        if (locked && power.isInteractive) handler.postDelayed(recheck, RECHECK_MS)
    }

    private companion object {
        const val RECHECK_MS = 500L
    }
}
