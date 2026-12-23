package com.donix.chessmatewhite

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.WindowManager

class OverlayService : Service() {
    companion object {
        var instance: OverlayService? = null
        fun start(ctx: Context) = ctx.startService(Intent(ctx, OverlayService::class.java))
    }

    private lateinit var view: OverlayView
    private var wm: WindowManager? = null

    override fun onCreate() {
        instance = this
        BoardProfile.init(this)
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        view = OverlayView(this)
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        wm?.addView(view, lp)
        NativeBridge.setBoardProfile(
            BoardProfile.bx.toInt(), BoardProfile.by.toInt(), BoardProfile.size.toInt()
        )
    }

    fun showMove(mv: String) { view.setMove(mv) }

    override fun onDestroy() { instance = null; wm?.removeView(view); super.onDestroy() }
    override fun onBind(i: Intent?): IBinder? = null
}
