package com.donix.chessmatewhite

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.hardware.display.DisplayManager
import android.media.ImageReader
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.IBinder

class CaptureService : Service() {
    companion object {
        var running = false
        private var tokenCode = 0
        private var tokenData: Intent? = null

        fun saveToken(code: Int, data: Intent) { tokenCode = code; tokenData = data }
        fun start(ctx: Context) {
            val i = Intent(ctx, CaptureService::class.java)
            if (Build.VERSION.SDK_INT >= 26) ctx.startForegroundService(i) else ctx.startService(i)
        }
    }

    private var reader: ImageReader? = null
    private var vd: Any? = null

    override fun onStartCommand(i: Intent?, f: Int, id: Int): Int {
        val ch = NotificationChannel("chessmate", "ChessMate", NotificationManager.IMPORTANCE_LOW)
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(ch)
        val notif = Notification.Builder(this, "chessmate")
            .setContentTitle("ChessMateWhite")
            .setContentText("Захват экрана активен")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .build()
        startForeground(1, notif)

        val data = tokenData ?: return START_NOT_STICKY
        val mpm = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        val mp = mpm.getMediaProjection(tokenCode, data)

        val dm = resources.displayMetrics
        val w = dm.widthPixels; val h = dm.heightPixels
        reader = ImageReader.newInstance(w, h, android.graphics.PixelFormat.RGBA_8888, 2)
        val dmgr = getSystemService(DISPLAY_SERVICE) as DisplayManager
        vd = mp.createVirtualDisplay("chessmate", w, h, dm.densityDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, reader!!.surface, null, null)

        reader!!.setOnImageAvailableListener({ r ->
            val img = r.acquireLatestImage() ?: return@setOnImageAvailableListener
            val p = img.planes[0]
            val buf = p.buffer
            NativeBridge.onFrame(buf, w, h, p.rowStride)
            val mv = NativeBridge.bestMove()
            if (mv.length >= 4) OverlayService.instance?.showMove(mv)
            img.close()
        }, null)

        running = true
        return START_STICKY
    }

    override fun onDestroy() { running = false; reader?.close(); super.onDestroy() }
    override fun onBind(intent: Intent?): IBinder? = null
}
