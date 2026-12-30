package com.example.ui

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.SurfaceView
import android.view.SurfaceHolder
import kotlinx.coroutines.*
import com.example.game.GameViewModel
import com.example.graphics.PixelSprites

// ⚠️ Ukuran resolusi virtual dasar game (sesuaikan dengan desain awalmu)
// Jika gamemu awal dibuat untuk 320x200, maka di layar landscape modern akan di-scale up otomatis
private const val BASE_WIDTH = 320
private const val BASE_HEIGHT = 200

class GameCanvas(context: Context, attrs: AttributeSet) : SurfaceView(context, attrs), SurfaceHolder.Callback {

    private var holder: SurfaceHolder? = null
    private val viewModel: GameViewModel by lazy { GameViewModel() }
    private val sprites = PixelSprites()
    private val coroutineScope = lifecycleScope
    private var currentScale = 1f

    init {
        holder = holderOf
        holder?.addCallback(this)
        coroutineScope.launch { gameLoop() }
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        // Ukuran surface sudah valid, hitung scale awal
        updateScale(holder.width, holder.height)
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        // Jika user memutar/resize (meski manifest sudah lock landscape, tapi jaga-jaga)
        updateScale(width, height)
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        // Lepaskan resource jika perlu
    }

    private fun updateScale(width: Int, height: Int) {
        // Hitung scale berdasarkan perbandingan resolusi layar dengan resolusi virtual dasar
        val scaleX = width / BASE_WIDTH.toFloat()
        val scaleY = height / BASE_HEIGHT.toFloat()
        // Gunakan scale terkecil agar tidak distorsi, atau ambil rata-rata jika mau
        currentScale = if (scaleX > 0 && scaleY > 0) (Math.min(scaleX, scaleY)).coerceAtLeast(1f) else 1f
    }

    private suspend fun gameLoop() {
        var lastTime = System.nanoTime()
        var fps = 0
        var frameCount = 0

        while (!isCancelled) {
            val now = System.nanoTime()
            val delta = (now - lastTime) / 1_000_000L // ms
            lastTime = now

            viewModel.gameState.update(delta.toFloat())

            if (holder?.surfaceValid == true) {
                val canvas = holder.lockCanvas()
                canvas?.apply {
                    drawBackground(Color.BLACK)

                    // ✅ TERBAIK: Terapkan scale agar sprite/burung terlihat lebih besar di landscape
                    save()
                    scale(currentScale, currentScale) // Skala seluruh canvas
                    
                    // Gambar sprite di koordinat 0,0 dengan ukuran asli (akan ter-scale)
                    val currentSprite = sprites.getSprite(R.drawable.player_sprite) // ganti ID sesuai burung/mu
                    drawBitmap(currentSprite, 0f, 0f, null)

                    restore()

                    // Opsional: Gambar UI/FPS di atas scale (biasanya tidak di-scale)
                    // atau kalau mau semuanya skala, letakkan di sini sebelum restore

                    holder.unlockCanvasAndPost(canvas)
                }
            }

            frameCount++
            if (delta > 1000) {
                fps = frameCount
                frameCount = 0
                lastTime = System.nanoTime()
            }
            Thread.sleep(16 - delta.coerceAtMost(16))
        }
    }
}