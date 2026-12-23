package com.donix.chessmatewhite

import java.nio.ByteBuffer

object NativeBridge {
    init { System.loadLibrary("chessmate") }
    external fun onFrame(buf: ByteBuffer, w: Int, h: Int, stride: Int)
    external fun bestMove(): String
    external fun setBoardProfile(bx: Int, by: Int, size: Int)
    external fun resetGame()
}
