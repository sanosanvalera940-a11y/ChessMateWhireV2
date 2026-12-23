package com.donix.chessmatewhite

import android.content.Context

object BoardProfile {
    var bx: Float = 0f
    var by: Float = 704f
    var size: Float = 1080f

    fun init(ctx: Context) {
        val dm = ctx.resources.displayMetrics
        val w = dm.widthPixels.toFloat()
        size = w
        bx = 0f
        by = w * 0.6518f
    }
}
