package com.donix.chessmatewhite

import android.content.Context
import android.graphics.*
import android.view.View

class OverlayView(ctx: Context) : View(ctx) {
    private var move = ""

    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xCC00FF66.toInt(); strokeWidth = 18f
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND
    }
    private val head = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xCC00FF66.toInt() }

    fun setMove(m: String) { move = m; invalidate() }

    override fun onDraw(c: Canvas) {
        if (move.length < 4) return
        val cs = BoardProfile.size / 8f
        val fc = move[0] - 'a'; val fr = 8 - (move[1] - '0')
        val tc = move[2] - 'a'; val tr = 8 - (move[3] - '0')
        val x1 = BoardProfile.bx + (fc + .5f) * cs
        val y1 = BoardProfile.by + (fr + .5f) * cs
        val x2 = BoardProfile.bx + (tc + .5f) * cs
        val y2 = BoardProfile.by + (tr + .5f) * cs

        c.drawLine(x1, y1, x2, y2, line)

        val ang = Math.atan2((y2 - y1).toDouble(), (x2 - x1).toDouble())
        val len = cs * 0.45f
        val path = Path().apply {
            moveTo(x2, y2)
            lineTo((x2 + len * Math.cos(ang + 2.6)).toFloat(),
                   (y2 + len * Math.sin(ang + 2.6)).toFloat())
            lineTo((x2 + len * Math.cos(ang - 2.6)).toFloat(),
                   (y2 + len * Math.sin(ang - 2.6)).toFloat())
            close()
        }
        c.drawPath(path, head)
    }
}
