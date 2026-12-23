package com.donix.chessmatewhite

import android.annotation.SuppressLint
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var web: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.loadWithOverviewMode = true
        web.settings.useWideViewPort = true
        web.webViewClient = WebViewClient()
        web.addJavascriptInterface(Bridge(), "ChessMate")
        web.loadUrl("https://www.chess.com/play/online")
        setContentView(web)

        // периодически вытаскиваем FEN из страницы
        val h = Handler(Looper.getMainLooper())
        h.postDelayed(object : Runnable {
            override fun run() {
                web.evaluateJavascript(JS_FEN, null)
                h.postDelayed(this, 1500)
            }
        }, 3000)
    }

    inner class Bridge {
        @JavascriptInterface
        fun onFen(fen: String) {
            if (fen.length < 10) return
            // отправляем FEN в нативный код (Stockfish)
            // пока заглушка: NativeBridge может принять FEN
        }
    }

    override fun onBackPressed() {
        if (web.canGoBack()) web.goBack() else super.onBackPressed()
    }

    companion object {
        // JS: пробуем вытащить FEN из chess.com / chessboard
        private const val JS_FEN = """
            (function(){
              try {
                // 1) глобальный объект игры
                if (window.chesscom && window.chesscom.game && window.chesscom.game.getFEN) {
                  ChessMate.onFen(window.chesscom.game.getFEN()); return;
                }
                // 2) DOM: ищем элемент с data-fen
                var el = document.querySelector('[data-fen]');
                if (el) { ChessMate.onFen(el.getAttribute('data-fen')); return; }
                // 3) chessboard.js / chessground
                if (window.board && window.board.fen) { ChessMate.onFen(window.board.fen()); return; }
                // 4) мета-тег
                var m = document.querySelector('meta[name="fen"]');
                if (m) { ChessMate.onFen(m.content); return; }
              } catch(e) {}
            })();
        """
    }
}
