package com.example.graphics

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.model.BirdSkin
import com.example.model.PowerUpType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Generates crisp procedural pixel-art sprites matching the original Game Boy aesthetic,
 * keeping authentic silhouettes for all 9 bird skins, hazards, items, and environmental props.
 */
object PixelSprites {
    private const val GB_BG = 0xFF9BBC0F.toInt()
    private const val GB_LIGHT = 0xFF8BAC0F.toInt()
    private const val GB_DARK = 0xFF306230.toInt()
    private const val GB_BLACK = 0xFF0F380F.toInt()

    private val skinCache = mutableMapOf<Pair<BirdSkin, Boolean>, ImageBitmap>()
    private val powerUpCache = mutableMapOf<PowerUpType, ImageBitmap>()

    val rocket: ImageBitmap by lazy { buildRocket() }
    val meteor: ImageBitmap by lazy { buildMeteor() }
    val fallingStar: ImageBitmap by lazy { buildFallingStar() }
    val tornado: ImageBitmap by lazy { buildTornado() }
    val icicle: ImageBitmap by lazy { buildIcicle() }
    val volcanoRock: ImageBitmap by lazy { buildVolcanoRock() }
    val giantPlanet: ImageBitmap by lazy { buildGiantPlanet() }
    val airplane: ImageBitmap by lazy { buildAirplane() }
    val jet: ImageBitmap by lazy { buildJet() }
    val ufo: ImageBitmap by lazy { buildUfo() }
    val helicopter: ImageBitmap by lazy { buildHelicopter() }
    val laser: ImageBitmap by lazy { buildLaser() }
    val spaceXRocket: ImageBitmap by lazy { buildSpaceXRocket() }
    val coin: ImageBitmap by lazy { buildCoin() }
    val shieldAura: ImageBitmap by lazy { buildShieldAura() }
    val lightning: ImageBitmap by lazy { buildLightning() }
    val crater: ImageBitmap by lazy { buildCrater() }
    val bossFrostTitan: ImageBitmap by lazy { buildBossFrostTitan() }
    val bossMothership: ImageBitmap by lazy { buildBossMothership() }
    val bossVoidDragon: ImageBitmap by lazy { buildBossVoidDragon() }
    val playerBolt: ImageBitmap by lazy { buildPlayerBolt() }
    val bossOrb: ImageBitmap by lazy { buildBossOrb() }

    fun birdSkin(skin: BirdSkin, wingUp: Boolean): ImageBitmap {
        return skinCache.getOrPut(skin to wingUp) {
            createPixelBitmap(32, 32) { canvas, paint ->
                when (skin) {
                    BirdSkin.CLASSIC -> drawBaseBird(canvas, paint, wingUp)
                    BirdSkin.DUCK -> drawDuckBird(canvas, paint, wingUp)
                    BirdSkin.ROBO -> drawRoboBird(canvas, paint, wingUp)
                    BirdSkin.EAGLE -> drawEagleBird(canvas, paint, wingUp)
                    BirdSkin.PENGU -> drawPenguBird(canvas, paint, wingUp)
                    BirdSkin.BAT -> drawBatBird(canvas, paint, wingUp)
                    BirdSkin.GOLD -> drawGoldBird(canvas, paint, wingUp)
                    BirdSkin.NINJA -> drawNinjaBird(canvas, paint, wingUp)
                    BirdSkin.DRAGON -> drawDragonBird(canvas, paint, wingUp)
                }
            }
        }
    }

    fun powerUp(type: PowerUpType): ImageBitmap {
        return powerUpCache.getOrPut(type) {
            when (type) {
                PowerUpType.SHIELD -> buildShieldItem()
                PowerUpType.SPEED -> buildSpeedItem()
                PowerUpType.HEART -> buildHeartItem()
                PowerUpType.SLOWMO -> buildSlowMoItem()
                PowerUpType.CUPCAKE -> buildCupcakeItem()
                PowerUpType.MAGNET -> buildMagnetItem()
            }
        }
    }

    private fun createPixelBitmap(w: Int, h: Int, draw: (Canvas, Paint) -> Unit): ImageBitmap {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val paint = Paint().apply {
            isAntiAlias = false
            isFilterBitmap = false
            style = Paint.Style.FILL
        }
        draw(canvas, paint)
        return bmp.asImageBitmap()
    }

    private fun Canvas.px(paint: Paint, x: Number, y: Number, w: Number, h: Number, color: Int) {
        paint.color = color
        val left = x.toFloat()
        val top = y.toFloat()
        drawRect(left, top, left + w.toFloat(), top + h.toFloat(), paint)
    }

    private fun drawCirclePixels(canvas: Canvas, paint: Paint, cx: Float, cy: Float, r: Float, color: Int) {
        paint.color = color
        val ir = r.toInt() + 1
        for (y in -ir..ir) {
            for (x in -ir..ir) {
                if (x * x + y * y <= r * r) {
                    val px = kotlin.math.round(cx + x)
                    val py = kotlin.math.round(cy + y)
                    canvas.drawRect(px, py, px + 1f, py + 1f, paint)
                }
            }
        }
    }

    private fun drawBaseBird(canvas: Canvas, paint: Paint, wingUp: Boolean) {
        drawCirclePixels(canvas, paint, 16f, 16f, 9f, GB_BLACK)
        drawCirclePixels(canvas, paint, 22f, 12f, 6f, GB_BLACK)
        drawCirclePixels(canvas, paint, 23f, 11f, 2f, GB_BG)
        canvas.px(paint, 24, 11, 1, 1, GB_BLACK)
        canvas.px(paint, 27, 13, 4, 2, GB_DARK)
        canvas.px(paint, 26, 15, 3, 1, GB_DARK)
        canvas.px(paint, 4, 15, 5, 2, GB_DARK)
        canvas.px(paint, 3, 17, 4, 2, GB_DARK)
        paint.color = GB_DARK
        val p = Path()
        if (wingUp) {
            p.moveTo(10f, 16f); p.lineTo(16f, 4f); p.lineTo(20f, 8f); p.lineTo(14f, 18f); p.close()
            canvas.drawPath(p, paint)
            canvas.px(paint, 13, 7, 3, 5, GB_LIGHT)
        } else {
            p.moveTo(10f, 16f); p.lineTo(16f, 28f); p.lineTo(20f, 24f); p.lineTo(14f, 14f); p.close()
            canvas.drawPath(p, paint)
            canvas.px(paint, 13, 20, 3, 5, GB_LIGHT)
        }
    }

    private fun drawDuckBird(canvas: Canvas, paint: Paint, wingUp: Boolean) {
        drawCirclePixels(canvas, paint, 16f, 17f, 9f, GB_BLACK)
        drawCirclePixels(canvas, paint, 15f, 18f, 5f, GB_LIGHT)
        drawCirclePixels(canvas, paint, 22f, 12f, 6f, GB_BLACK)
        drawCirclePixels(canvas, paint, 23f, 11f, 2f, GB_BG)
        canvas.px(paint, 24, 11, 1, 1, GB_BLACK)
        canvas.px(paint, 26, 11, 7, 6, GB_DARK)
        canvas.px(paint, 26, 11, 7, 1, GB_BLACK)
        canvas.px(paint, 26, 16, 7, 1, GB_BLACK)
        canvas.px(paint, 32, 13, 1, 2, GB_BLACK)
        if (wingUp) {
            canvas.px(paint, 8, 6, 8, 5, GB_DARK)
            canvas.px(paint, 9, 7, 5, 2, GB_LIGHT)
        } else {
            canvas.px(paint, 8, 19, 8, 5, GB_DARK)
            canvas.px(paint, 9, 20, 5, 2, GB_LIGHT)
        }
        canvas.px(paint, 3, 15, 5, 2, GB_DARK)
    }

    private fun drawRoboBird(canvas: Canvas, paint: Paint, wingUp: Boolean) {
        canvas.px(paint, 10, 8, 14, 14, GB_BLACK)
        canvas.px(paint, 18, 3, 2, 5, GB_BLACK)
        drawCirclePixels(canvas, paint, 19f, 2f, 1.5f, GB_BLACK)
        drawCirclePixels(canvas, paint, 19f, 2f, 1f, GB_LIGHT)
        canvas.px(paint, 14, 11, 6, 4, GB_BG)
        canvas.px(paint, 15, 12, 1, 1, GB_BLACK)
        canvas.px(paint, 18, 12, 1, 1, GB_BLACK)
        canvas.px(paint, 24, 13, 5, 2, GB_DARK)
        if (wingUp) {
            canvas.px(paint, 5, 5, 6, 4, GB_BLACK)
            canvas.px(paint, 12, 4, 5, 3, GB_BLACK)
        } else {
            canvas.px(paint, 5, 19, 6, 4, GB_BLACK)
            canvas.px(paint, 12, 20, 5, 3, GB_BLACK)
        }
    }

    private fun drawEagleBird(canvas: Canvas, paint: Paint, wingUp: Boolean) {
        drawCirclePixels(canvas, paint, 16f, 16f, 9f, GB_BLACK)
        drawCirclePixels(canvas, paint, 16f, 16f, 4f, GB_DARK)
        drawCirclePixels(canvas, paint, 22f, 11f, 6f, GB_BLACK)
        canvas.px(paint, 18, 6, 6, 3, GB_BLACK)
        canvas.px(paint, 16, 5, 3, 2, GB_BLACK)
        drawCirclePixels(canvas, paint, 23f, 10f, 2f, GB_BG)
        canvas.px(paint, 24, 10, 1, 1, GB_BLACK)
        paint.color = GB_DARK
        val beak = Path().apply { moveTo(26f, 12f); lineTo(32f, 13f); lineTo(26f, 15f); close() }
        canvas.drawPath(beak, paint)
        canvas.px(paint, 26, 15, 2, 2, GB_DARK)
        paint.color = GB_BLACK
        val wing = Path()
        if (wingUp) {
            wing.moveTo(8f, 16f); wing.lineTo(14f, 3f); wing.lineTo(19f, 7f); wing.lineTo(12f, 16f); wing.close()
        } else {
            wing.moveTo(8f, 16f); wing.lineTo(14f, 28f); wing.lineTo(19f, 24f); wing.lineTo(12f, 16f); wing.close()
        }
        canvas.drawPath(wing, paint)
    }

    private fun drawPenguBird(canvas: Canvas, paint: Paint, wingUp: Boolean) {
        drawCirclePixels(canvas, paint, 16f, 17f, 9f, GB_BLACK)
        drawCirclePixels(canvas, paint, 15f, 19f, 6f, GB_BG)
        drawCirclePixels(canvas, paint, 15f, 19f, 3f, GB_LIGHT)
        drawCirclePixels(canvas, paint, 21f, 11f, 6f, GB_BLACK)
        drawCirclePixels(canvas, paint, 21f, 12f, 3f, GB_BG)
        drawCirclePixels(canvas, paint, 22f, 10f, 1.5f, GB_BG)
        canvas.px(paint, 23, 10, 1, 1, GB_BLACK)
        canvas.px(paint, 26, 13, 3, 2, GB_DARK)
        canvas.px(paint, 27, 15, 2, 1, GB_DARK)
        if (wingUp) canvas.px(paint, 7, 12, 5, 4, GB_BLACK)
        else canvas.px(paint, 7, 17, 5, 4, GB_BLACK)
        canvas.px(paint, 5, 22, 6, 2, GB_LIGHT)
        canvas.px(paint, 15, 22, 6, 2, GB_LIGHT)
    }

    private fun drawBatBird(canvas: Canvas, paint: Paint, wingUp: Boolean) {
        drawCirclePixels(canvas, paint, 16f, 16f, 7f, GB_BLACK)
        drawCirclePixels(canvas, paint, 22f, 12f, 4f, GB_BLACK)
        canvas.px(paint, 22, 6, 1, 2, GB_BLACK)
        canvas.px(paint, 24, 6, 1, 2, GB_BLACK)
        drawCirclePixels(canvas, paint, 23f, 11f, 1.5f, GB_LIGHT)
        canvas.px(paint, 26, 13, 3, 1, GB_DARK)
        paint.color = GB_BLACK
        val p1 = Path()
        val p2 = Path()
        if (wingUp) {
            p1.moveTo(10f, 15f); p1.lineTo(4f, 8f); p1.lineTo(8f, 10f); p1.lineTo(12f, 13f); p1.close()
            p2.moveTo(14f, 14f); p2.lineTo(8f, 4f); p2.lineTo(14f, 8f); p2.close()
        } else {
            p1.moveTo(10f, 17f); p1.lineTo(4f, 24f); p1.lineTo(8f, 22f); p1.lineTo(12f, 19f); p1.close()
            p2.moveTo(14f, 18f); p2.lineTo(8f, 28f); p2.lineTo(14f, 24f); p2.close()
        }
        canvas.drawPath(p1, paint)
        canvas.drawPath(p2, paint)
    }

    private fun drawGoldBird(canvas: Canvas, paint: Paint, wingUp: Boolean) {
        drawBaseBird(canvas, paint, wingUp)
        val goldDark = 0xFFB8860B.toInt()
        val goldBright = 0xFFFFD700.toInt()
        drawCirclePixels(canvas, paint, 16f, 16f, 7f, goldDark)
        canvas.px(paint, 20, 14, 3, 3, goldBright)
        canvas.px(paint, 14, 18, 4, 2, goldBright)
        if (wingUp) canvas.px(paint, 11, 9, 4, 4, goldBright)
        else canvas.px(paint, 11, 21, 4, 4, goldBright)
        drawCirclePixels(canvas, paint, 23f, 11f, 1.5f, goldBright)
        canvas.px(paint, 23, 11, 1, 1, goldDark)
    }

    private fun drawNinjaBird(canvas: Canvas, paint: Paint, wingUp: Boolean) {
        drawCirclePixels(canvas, paint, 16f, 16f, 9f, GB_BLACK)
        drawCirclePixels(canvas, paint, 22f, 12f, 6f, GB_BLACK)
        canvas.px(paint, 18, 9, 8, 5, 0xFF111111.toInt())
        drawCirclePixels(canvas, paint, 23f, 11f, 1.5f, Color.WHITE)
        canvas.px(paint, 23, 11, 1, 1, GB_BLACK)
        canvas.px(paint, 22, 10, 1, 1, Color.RED)
        canvas.px(paint, 24, 10, 1, 1, Color.RED)
        paint.color = 0xFF111111.toInt()
        val p = Path()
        if (wingUp) {
            p.moveTo(10f, 16f); p.lineTo(16f, 5f); p.lineTo(20f, 8f); p.lineTo(14f, 16f); p.close()
        } else {
            p.moveTo(10f, 16f); p.lineTo(16f, 27f); p.lineTo(20f, 24f); p.lineTo(14f, 16f); p.close()
        }
        canvas.drawPath(p, paint)
    }

    private fun drawDragonBird(canvas: Canvas, paint: Paint, wingUp: Boolean) {
        drawCirclePixels(canvas, paint, 16f, 16f, 9f, GB_BLACK)
        drawCirclePixels(canvas, paint, 22f, 12f, 6f, GB_DARK)
        canvas.px(paint, 15, 4, 3, 6, GB_BLACK)
        canvas.px(paint, 19, 2, 3, 6, GB_BLACK)
        canvas.px(paint, 16, 5, 1, 4, GB_LIGHT)
        canvas.px(paint, 20, 3, 1, 4, GB_LIGHT)
        paint.color = GB_BLACK
        val snout = Path().apply { moveTo(24f, 10f); lineTo(31f, 13f); lineTo(24f, 17f); close() }
        canvas.drawPath(snout, paint)
        canvas.px(paint, 28, 14, 2, 1, GB_BG)
        drawCirclePixels(canvas, paint, 23f, 11f, 2f, GB_BG)
        canvas.px(paint, 24, 11, 1, 1, GB_BLACK)
        paint.color = GB_BLACK
        val w1 = Path(); val w2 = Path()
        if (wingUp) {
            w1.moveTo(8f, 16f); w1.lineTo(2f, 4f); w1.lineTo(10f, 8f); w1.lineTo(14f, 16f); w1.close()
            w2.moveTo(12f, 15f); w2.lineTo(8f, 2f); w2.lineTo(16f, 6f); w2.close()
        } else {
            w1.moveTo(8f, 16f); w1.lineTo(2f, 28f); w1.lineTo(10f, 24f); w1.lineTo(14f, 16f); w1.close()
            w2.moveTo(12f, 17f); w2.lineTo(8f, 30f); w2.lineTo(16f, 26f); w2.close()
        }
        canvas.drawPath(w1, paint)
        canvas.drawPath(w2, paint)
        canvas.px(paint, 4, 15, 4, 3, GB_DARK)
        canvas.px(paint, 2, 16, 2, 1, GB_DARK)
    }

    private fun buildRocket() = createPixelBitmap(48, 24) { canvas, paint ->
        for (x in 8 until 38) {
            var profileH = 6
            if (x < 16) profileH = (2 + (x - 8) * 0.5f).toInt()
            if (x > 32) profileH = (6 - (x - 32) * 0.5f).toInt()
            canvas.px(paint, x, 12 - profileH, 1, profileH * 2, GB_BLACK)
            canvas.px(paint, x, 12 - profileH + 1, 1, 2, GB_LIGHT)
        }
        drawCirclePixels(canvas, paint, 24f, 12f, 3f, GB_BLACK)
        drawCirclePixels(canvas, paint, 24f, 12f, 2f, GB_LIGHT)
        canvas.px(paint, 23, 11, 1, 1, GB_BG)
        paint.color = GB_DARK
        val topFin = Path().apply { moveTo(32f, 6f); lineTo(42f, 2f); lineTo(38f, 10f); close() }
        val botFin = Path().apply { moveTo(32f, 18f); lineTo(42f, 22f); lineTo(38f, 14f); close() }
        canvas.drawPath(topFin, paint)
        canvas.drawPath(botFin, paint)
        canvas.px(paint, 38, 9, 4, 6, GB_BLACK)
    }

    private fun buildMeteor() = createPixelBitmap(40, 40) { canvas, paint ->
        val cx = 20f; val cy = 20f; val r = 17f
        for (y in 0 until 40) {
            for (x in 0 until 40) {
                val dx = x - cx; val dy = y - cy
                val dist = sqrt(dx * dx + dy * dy)
                val bump = sin(x * 0.4) * 1.5 + cos(y * 0.5) * 1.2
                if (dist <= r + bump) {
                    val col = when {
                        dx < -3 && dy < -3 -> GB_LIGHT
                        dx > 4 || dy > 4 -> GB_BLACK
                        else -> GB_DARK
                    }
                    canvas.px(paint, x, y, 1, 1, col)
                }
            }
        }
        drawCirclePixels(canvas, paint, 14f, 14f, 4.5f, GB_BLACK)
        drawCirclePixels(canvas, paint, 13f, 13f, 3.5f, GB_DARK)
        canvas.px(paint, 11, 11, 2, 2, GB_LIGHT)
        drawCirclePixels(canvas, paint, 26f, 24f, 3.5f, GB_BLACK)
        drawCirclePixels(canvas, paint, 25f, 23f, 2.5f, GB_DARK)
        drawCirclePixels(canvas, paint, 22f, 11f, 2.5f, GB_BLACK)
        drawCirclePixels(canvas, paint, 15f, 28f, 3.0f, GB_BLACK)
    }

    private fun buildFallingStar() = createPixelBitmap(24, 24) { canvas, paint ->
        val darkRed = 0xFF5C0000.toInt()
        val midRed = 0xFFBB2222.toInt()
        val brightRed = 0xFFEE3333.toInt()
        canvas.px(paint, 0, 10, 11, 3, darkRed)
        canvas.px(paint, 4, 7, 8, 9, darkRed)
        canvas.px(paint, 3, 10, 11, 2, midRed)
        canvas.px(paint, 7, 6, 7, 12, midRed)
        canvas.px(paint, 9, 4, 6, 16, darkRed)
        canvas.px(paint, 5, 8, 14, 8, darkRed)
        canvas.px(paint, 10, 7, 4, 10, brightRed)
        canvas.px(paint, 7, 10, 10, 4, brightRed)
    }

    private fun buildTornado() = createPixelBitmap(32, 64) { canvas, paint ->
        for (y in 0 until 64) {
            val progress = 1f - (y / 64f)
            val width = (4 + progress * 24).toInt()
            val left = 16 - width / 2 + sin(y * 0.35).toFloat() * 1.8f
            canvas.px(paint, left, y, width, 1, GB_BLACK)
            canvas.px(paint, left + 2, y, maxOf(1, width - 4), 1, GB_DARK)
            if (y % 3 == 0) {
                canvas.px(paint, left + (width * 0.25f).toInt(), y, maxOf(1, (width * 0.5f).toInt()), 1, GB_LIGHT)
            }
        }
    }

    private fun buildIcicle() = createPixelBitmap(64, 96) { canvas, paint ->
        for (y in 0 until 96) {
            val w = (28 * (1.0 - (y / 96.0).pow(0.7))).toInt()
            val left = 32 - w / 2
            canvas.px(paint, left, y, w, 1, GB_BLACK)
            canvas.px(paint, left + 2, y, maxOf(1, w - 4), 1, GB_LIGHT)
            canvas.px(paint, left + 4, y, maxOf(1, (w * 0.35f).toInt()), 1, GB_BG)
        }
        for (y2 in 0 until 60) {
            val w2 = (16 * (1f - y2 / 60f)).toInt()
            val left2 = 14 - w2 / 2
            canvas.px(paint, left2, y2, w2, 1, GB_BLACK)
            canvas.px(paint, left2 + 2, y2, maxOf(1, w2 - 3), 1, GB_LIGHT)
        }
        for (y3 in 0 until 45) {
            val w3 = (14 * (1f - y3 / 45f)).toInt()
            val left3 = 48 - w3 / 2
            canvas.px(paint, left3, y3, w3, 1, GB_BLACK)
            canvas.px(paint, left3 + 1, y3, maxOf(1, w3 - 2), 1, GB_LIGHT)
        }
        canvas.px(paint, 28, 12, 3, 16, Color.WHITE)
        canvas.px(paint, 10, 8, 2, 10, Color.WHITE)
        canvas.px(paint, 46, 6, 2, 8, Color.WHITE)
    }

    private fun buildVolcanoRock() = createPixelBitmap(48, 48) { canvas, paint ->
        val cx = 24f; val cy = 24f; val r = 20f
        for (y in 0 until 48) {
            for (x in 0 until 48) {
                val dx = x - cx; val dy = y - cy
                val dist = sqrt(dx * dx + dy * dy)
                val bump = sin(x * 0.5) * 2.0 + cos(y * 0.6) * 2.0
                if (dist <= r + bump) {
                    var col = if (dx + dy < 0) GB_LIGHT else GB_BLACK
                    if (dist < 10f && (x + y) % 3 == 0) col = GB_BG
                    canvas.px(paint, x, y, 1, 1, col)
                }
            }
        }
    }

    private fun buildGiantPlanet() = createPixelBitmap(64, 64) { canvas, paint ->
        val cx = 32f; val cy = 32f; val r = 28f
        for (y in 0 until 64) {
            for (x in 0 until 64) {
                val dx = x - cx; val dy = y - cy
                if (sqrt(dx * dx + dy * dy) <= r) {
                    val col = when {
                        dx * 0.5f + dy < -5f -> GB_BG
                        dx * 0.5f + dy > 10f -> GB_BLACK
                        else -> GB_DARK
                    }
                    canvas.px(paint, x, y, 1, 1, col)
                }
            }
        }
        canvas.px(paint, 4, 28, 56, 6, GB_LIGHT)
        canvas.px(paint, 2, 30, 60, 2, GB_BLACK)
    }

    private fun buildAirplane() = createPixelBitmap(64, 32) { canvas, paint ->
        for (x in 4 until 56) {
            val h = when {
                x < 16 -> (2 + sin(((x - 4) / 12.0) * PI * 0.5) * 4).toInt()
                x > 46 -> (2 + ((56 - x) / 10.0) * 4).toInt()
                else -> 6
            }
            canvas.px(paint, x, 16 - h, 1, h * 2, GB_BLACK)
            canvas.px(paint, x, 16 - h, 1, 1, GB_LIGHT)
        }
        canvas.px(paint, 10, 12, 4, 3, GB_LIGHT)
        canvas.px(paint, 14, 11, 3, 2, GB_LIGHT)
        canvas.px(paint, 11, 12, 2, 2, GB_BG)
        for (wx in 18..46 step 4) {
            canvas.px(paint, wx, 15, 2, 2, GB_LIGHT)
        }
        paint.color = GB_DARK
        val wing = Path().apply { moveTo(26f, 16f); lineTo(40f, 27f); lineTo(46f, 27f); lineTo(32f, 16f); close() }
        canvas.drawPath(wing, paint)
        drawCirclePixels(canvas, paint, 31f, 23f, 2.5f, GB_BLACK)
        canvas.px(paint, 28, 21, 2, 4, GB_LIGHT)
        paint.color = GB_DARK
        val tail = Path().apply { moveTo(46f, 11f); lineTo(58f, 2f); lineTo(62f, 2f); lineTo(54f, 13f); close() }
        canvas.drawPath(tail, paint)
        canvas.px(paint, 54, 5, 4, 3, GB_LIGHT)
        canvas.px(paint, 57, 14, 3, 2, GB_DARK)
        canvas.px(paint, 61, 13, 2, 2, GB_DARK)
        canvas.px(paint, 60, 15, 3, 1, GB_LIGHT)
    }

    private fun buildJet() = createPixelBitmap(64, 24) { canvas, paint ->
        for (x in 2 until 54) {
            var h = minOf(4, ((x / 20f) * 4).toInt())
            if (x > 42) h = (4 - ((x - 42) / 12f) * 4).toInt()
            canvas.px(paint, x, 12 - h, 1, h * 2, GB_BLACK)
            canvas.px(paint, x, 12 - h, 1, 1, GB_LIGHT)
        }
        canvas.px(paint, 16, 9, 10, 2, GB_LIGHT)
        canvas.px(paint, 18, 9, 4, 1, GB_BG)
        paint.color = GB_DARK
        val w1 = Path().apply { moveTo(26f, 8f); lineTo(44f, 1f); lineTo(46f, 12f); close() }
        val w2 = Path().apply { moveTo(26f, 16f); lineTo(44f, 23f); lineTo(46f, 12f); close() }
        canvas.drawPath(w1, paint)
        canvas.drawPath(w2, paint)
        canvas.px(paint, 48, 2, 6, 8, GB_DARK)
        canvas.px(paint, 48, 14, 6, 8, GB_DARK)
        canvas.px(paint, 54, 10, 6, 4, GB_LIGHT)
        canvas.px(paint, 56, 11, 4, 2, GB_BG)
    }

    private fun buildUfo() = createPixelBitmap(48, 24) { canvas, paint ->
        drawCirclePixels(canvas, paint, 24f, 10f, 7f, GB_BLACK)
        drawCirclePixels(canvas, paint, 24f, 10f, 5f, GB_LIGHT)
        canvas.px(paint, 23, 8, 3, 2, GB_BG)
        for (x in 6 until 42) {
            val h = (4 * sin(((x - 6) / 36.0) * PI)).toInt()
            canvas.px(paint, x, 14 - h, 1, h * 2, GB_BLACK)
            canvas.px(paint, x, 14, 1, h, GB_DARK)
        }
        listOf(12f, 20f, 28f, 36f).forEachIndexed { idx, lx ->
            drawCirclePixels(canvas, paint, lx, if (idx == 0 || idx == 3) 14f else 15f, 1.5f, GB_BG)
        }
    }

    private fun buildHelicopter() = createPixelBitmap(56, 28) { canvas, paint ->
        drawCirclePixels(canvas, paint, 22f, 14f, 8f, GB_BLACK)
        drawCirclePixels(canvas, paint, 16f, 14f, 6f, GB_BLACK)
        drawCirclePixels(canvas, paint, 15f, 13f, 4f, GB_LIGHT)
        canvas.px(paint, 14, 12, 2, 2, GB_BG)
        canvas.px(paint, 28, 12, 18, 4, GB_BLACK)
        canvas.px(paint, 44, 6, 4, 12, GB_DARK)
        canvas.px(paint, 47, 4, 2, 16, GB_LIGHT)
        canvas.px(paint, 16, 22, 2, 4, GB_BLACK)
        canvas.px(paint, 26, 22, 2, 4, GB_BLACK)
        canvas.px(paint, 10, 25, 22, 2, GB_BLACK)
        canvas.px(paint, 21, 4, 3, 3, GB_BLACK)
        canvas.px(paint, 2, 3, 42, 2, GB_LIGHT)
        canvas.px(paint, 18, 3, 8, 2, GB_BG)
    }

    private fun buildLaser() = createPixelBitmap(16, 48) { canvas, paint ->
        canvas.px(paint, 5, 0, 6, 48, GB_DARK)
        canvas.px(paint, 6, 0, 4, 48, GB_LIGHT)
        canvas.px(paint, 7, 0, 2, 48, GB_BG)
        canvas.px(paint, 4, 0, 8, 2, GB_BLACK)
        canvas.px(paint, 4, 46, 8, 2, GB_BLACK)
    }

    private fun buildSpaceXRocket() = createPixelBitmap(32, 96) { canvas, paint ->
        for (y in 0 until 18) {
            val noseWidth = maxOf(2, (4 + sin((y / 18.0) * PI * 0.5) * 16).toInt())
            val noseLeft = 16 - noseWidth / 2
            canvas.px(paint, noseLeft, y, noseWidth, 1, GB_BLACK)
            canvas.px(paint, noseLeft + 2, y, maxOf(1, noseWidth - 5), 1, GB_BG)
        }
        canvas.px(paint, 5, 18, 22, 57, GB_BLACK)
        canvas.px(paint, 7, 18, 18, 57, GB_LIGHT)
        canvas.px(paint, 9, 20, 3, 51, GB_BG)
        canvas.px(paint, 22, 21, 2, 50, GB_DARK)
        canvas.px(paint, 6, 53, 20, 3, GB_BLACK)
        canvas.px(paint, 5, 75, 22, 8, GB_BLACK)
        canvas.px(paint, 7, 77, 18, 4, GB_DARK)
        canvas.px(paint, 2, 61, 4, 8, GB_BLACK)
        canvas.px(paint, 26, 61, 4, 8, GB_BLACK)
        paint.color = GB_BLACK
        val f1 = Path().apply { moveTo(5f, 70f); lineTo(0f, 82f); lineTo(6f, 80f); close() }
        val f2 = Path().apply { moveTo(27f, 70f); lineTo(32f, 82f); lineTo(26f, 80f); close() }
        canvas.drawPath(f1, paint)
        canvas.drawPath(f2, paint)
        canvas.px(paint, 8, 82, 4, 5, GB_BLACK)
        canvas.px(paint, 14, 82, 4, 5, GB_BLACK)
        canvas.px(paint, 20, 82, 4, 5, GB_BLACK)
        canvas.px(paint, 14, 90, 4, 5, GB_LIGHT)
        canvas.px(paint, 15, 92, 2, 4, GB_BG)
    }

    private fun buildShieldItem() = createPixelBitmap(32, 32) { canvas, paint ->
        val darkBlue = 0xFF0A1A3A.toInt()
        val midBlue = 0xFF3377BB.toInt()
        val lightBlue = 0xFF55AADD.toInt()
        drawCirclePixels(canvas, paint, 16f, 16f, 14f, darkBlue)
        drawCirclePixels(canvas, paint, 16f, 16f, 12f, midBlue)
        drawCirclePixels(canvas, paint, 16f, 16f, 10f, darkBlue)
        paint.color = lightBlue
        val shield = Path().apply {
            moveTo(16f, 7f); lineTo(24f, 10f); lineTo(24f, 19f)
            lineTo(16f, 26f); lineTo(8f, 19f); lineTo(8f, 10f); close()
        }
        canvas.drawPath(shield, paint)
        canvas.px(paint, 14, 12, 4, 8, darkBlue)
        canvas.px(paint, 12, 14, 8, 4, darkBlue)
    }

    private fun buildSpeedItem() = createPixelBitmap(32, 32) { canvas, paint ->
        val dark = 0xFF332610.toInt()
        val mid = 0xFFC5B078.toInt()
        val bright = 0xFFE8D8A8.toInt()
        drawCirclePixels(canvas, paint, 16f, 16f, 14f, dark)
        drawCirclePixels(canvas, paint, 16f, 16f, 12f, mid)
        drawCirclePixels(canvas, paint, 16f, 16f, 10f, dark)
        paint.color = bright
        val bolt = Path().apply {
            moveTo(18f, 5f); lineTo(9f, 17f); lineTo(16f, 17f)
            lineTo(13f, 27f); lineTo(23f, 14f); lineTo(16f, 14f); close()
        }
        canvas.drawPath(bolt, paint)
    }

    private fun buildHeartItem() = createPixelBitmap(32, 32) { canvas, paint ->
        val darkRed = 0xFF5C0000.toInt()
        val midRed = 0xFFCC2222.toInt()
        val brightRed = 0xFFFF3333.toInt()
        drawCirclePixels(canvas, paint, 16f, 16f, 14f, darkRed)
        drawCirclePixels(canvas, paint, 16f, 16f, 12f, midRed)
        drawCirclePixels(canvas, paint, 12f, 13f, 4.5f, darkRed)
        drawCirclePixels(canvas, paint, 20f, 13f, 4.5f, darkRed)
        paint.color = brightRed
        val heart = Path().apply { moveTo(8f, 14f); lineTo(24f, 14f); lineTo(16f, 24f); close() }
        canvas.drawPath(heart, paint)
        canvas.px(paint, 11, 10, 2, 2, darkRed)
    }

    private fun buildSlowMoItem() = createPixelBitmap(32, 32) { canvas, paint ->
        val dark = 0xFF1A0A2E.toInt()
        val mid = 0xFF8844CC.toInt()
        val bright = 0xFFCC66FF.toInt()
        drawCirclePixels(canvas, paint, 16f, 16f, 14f, dark)
        drawCirclePixels(canvas, paint, 16f, 16f, 12f, mid)
        drawCirclePixels(canvas, paint, 16f, 16f, 10f, dark)
        canvas.px(paint, 10, 7, 12, 3, bright)
        canvas.px(paint, 10, 22, 12, 3, bright)
        canvas.px(paint, 11, 10, 10, 1, bright)
        canvas.px(paint, 12, 11, 8, 2, bright)
        canvas.px(paint, 14, 13, 4, 2, bright)
        canvas.px(paint, 13, 15, 6, 2, bright)
        canvas.px(paint, 12, 17, 8, 2, bright)
        canvas.px(paint, 11, 19, 10, 2, bright)
    }

    private fun buildCupcakeItem() = createPixelBitmap(32, 32) { canvas, paint ->
        val dark = 0xFF4A0000.toInt()
        val mid = 0xFFCC2222.toInt()
        val bright = 0xFFFF4444.toInt()
        drawCirclePixels(canvas, paint, 16f, 16f, 14f, dark)
        drawCirclePixels(canvas, paint, 16f, 16f, 12f, mid)
        drawCirclePixels(canvas, paint, 16f, 16f, 10f, dark)
        canvas.px(paint, 11, 17, 10, 8, bright)
        canvas.px(paint, 9, 23, 14, 3, bright)
        drawCirclePixels(canvas, paint, 16f, 12f, 7f, bright)
        drawCirclePixels(canvas, paint, 16f, 5f, 2.5f, bright)
    }

    private fun buildMagnetItem() = createPixelBitmap(32, 32) { canvas, paint ->
        val dark = 0xFF0E2442.toInt()
        val mid = 0xFF8AC0F0.toInt()
        val bright = 0xFFC8E6FF.toInt()
        drawCirclePixels(canvas, paint, 16f, 16f, 14f, dark)
        drawCirclePixels(canvas, paint, 16f, 16f, 12f, mid)
        drawCirclePixels(canvas, paint, 16f, 16f, 10f, dark)
        canvas.px(paint, 9, 8, 4, 13, bright)
        canvas.px(paint, 19, 8, 4, 13, bright)
        canvas.px(paint, 9, 18, 14, 4, bright)
        canvas.px(paint, 10, 9, 2, 4, dark)
        canvas.px(paint, 20, 9, 2, 4, dark)
    }

    private fun buildCoin() = createPixelBitmap(32, 32) { canvas, paint ->
        drawCirclePixels(canvas, paint, 16f, 16f, 15f, GB_BLACK)
        drawCirclePixels(canvas, paint, 16f, 16f, 13f, GB_BG)
        drawCirclePixels(canvas, paint, 16f, 16f, 11f, GB_LIGHT)
        canvas.px(paint, 15, 7, 2, 18, GB_BLACK)
        canvas.px(paint, 11, 9, 8, 2, GB_BLACK)
        canvas.px(paint, 11, 11, 2, 4, GB_BLACK)
        canvas.px(paint, 11, 15, 10, 2, GB_BLACK)
        canvas.px(paint, 19, 17, 2, 4, GB_BLACK)
        canvas.px(paint, 13, 21, 8, 2, GB_BLACK)
        canvas.px(paint, 12, 10, 2, 2, GB_BG)
    }

    private fun buildShieldAura() = createPixelBitmap(32, 32) { canvas, paint ->
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        paint.color = GB_BLACK
        canvas.drawCircle(16f, 16f, 12f, paint)
    }

    private fun buildLightning() = createPixelBitmap(32, 64) { canvas, paint ->
        canvas.px(paint, 14, 0, 4, 14, GB_BLACK)
        canvas.px(paint, 8, 12, 10, 4, GB_BLACK)
        canvas.px(paint, 8, 16, 4, 18, GB_BLACK)
        canvas.px(paint, 10, 32, 10, 4, GB_BLACK)
        canvas.px(paint, 14, 36, 4, 18, GB_BLACK)
        canvas.px(paint, 10, 52, 8, 4, GB_BLACK)
        canvas.px(paint, 8, 56, 4, 8, GB_BLACK)
    }

    private fun buildCrater() = createPixelBitmap(48, 24) { canvas, paint ->
        paint.color = GB_BLACK
        canvas.drawOval(6f, 7f, 42f, 21f, paint)
        paint.color = GB_DARK
        canvas.drawOval(10f, 10f, 38f, 18f, paint)
    }

    private fun buildBossFrostTitan() = createPixelBitmap(64, 64) { canvas, paint ->
        // Ice Titan mech silhouette facing left
        canvas.px(paint, 14, 14, 42, 40, GB_BLACK)
        canvas.px(paint, 18, 18, 34, 32, GB_DARK)
        // Crown & ice spikes
        canvas.px(paint, 18, 4, 6, 12, GB_BLACK)
        canvas.px(paint, 28, 2, 8, 14, GB_BLACK)
        canvas.px(paint, 40, 6, 6, 10, GB_BLACK)
        canvas.px(paint, 30, 5, 4, 9, GB_BG)
        // Visor facing left
        canvas.px(paint, 12, 24, 18, 8, GB_BLACK)
        canvas.px(paint, 14, 26, 12, 4, GB_BG)
        canvas.px(paint, 16, 27, 4, 2, Color.WHITE)
        // Left arm ice cannon
        canvas.px(paint, 2, 34, 16, 10, GB_BLACK)
        canvas.px(paint, 4, 36, 12, 6, GB_LIGHT)
        canvas.px(paint, 2, 37, 3, 4, GB_BG)
        // Shoulder armor plates
        canvas.px(paint, 34, 20, 16, 12, GB_LIGHT)
        canvas.px(paint, 36, 22, 10, 6, GB_BG)
        // Thruster vents
        canvas.px(paint, 54, 20, 8, 8, GB_BLACK)
        canvas.px(paint, 54, 38, 8, 8, GB_BLACK)
        canvas.px(paint, 58, 22, 4, 4, GB_LIGHT)
        canvas.px(paint, 58, 40, 4, 4, GB_LIGHT)
    }

    private fun buildBossMothership() = createPixelBitmap(72, 48) { canvas, paint ->
        // Alien Dreadnought saucer facing left
        drawCirclePixels(canvas, paint, 38f, 16f, 12f, GB_BLACK)
        drawCirclePixels(canvas, paint, 36f, 15f, 8f, GB_LIGHT)
        canvas.px(paint, 32, 12, 6, 4, GB_BG)
        // Main armored hull
        for (x in 4 until 68) {
            val h = (11f * sin(((x - 4) / 64.0) * PI)).toInt().coerceAtLeast(3)
            canvas.px(paint, x, 26 - h, 1, h * 2, GB_BLACK)
            canvas.px(paint, x, 26 - h + 2, 1, maxOf(1, h - 2), GB_DARK)
        }
        // Core ports & front laser barrel
        canvas.px(paint, 2, 23, 10, 6, GB_BLACK)
        canvas.px(paint, 2, 25, 5, 2, GB_BG)
        listOf(18f, 28f, 38f, 48f, 58f).forEach { cx ->
            drawCirclePixels(canvas, paint, cx, 26f, 2.5f, GB_BG)
        }
        // Lower laser turret
        canvas.px(paint, 28, 36, 16, 8, GB_BLACK)
        canvas.px(paint, 32, 38, 8, 4, GB_LIGHT)
    }

    private fun buildBossVoidDragon() = createPixelBitmap(72, 64) { canvas, paint ->
        // Cosmic Dragon skull/mech facing left
        canvas.px(paint, 16, 16, 44, 34, GB_BLACK)
        canvas.px(paint, 20, 20, 36, 26, GB_DARK)
        // Horns
        canvas.px(paint, 32, 4, 8, 14, GB_BLACK)
        canvas.px(paint, 44, 2, 10, 16, GB_BLACK)
        canvas.px(paint, 48, 5, 4, 10, GB_LIGHT)
        // Snout & Jaw facing left
        canvas.px(paint, 4, 22, 16, 12, GB_BLACK)
        canvas.px(paint, 6, 36, 14, 10, GB_BLACK)
        // Fangs
        canvas.px(paint, 8, 33, 3, 4, GB_BG)
        canvas.px(paint, 14, 33, 3, 4, GB_BG)
        // Glowing red core & eye
        drawCirclePixels(canvas, paint, 16f, 26f, 3.5f, 0xFFFF3333.toInt())
        canvas.px(paint, 15, 25, 2, 2, Color.WHITE)
        drawCirclePixels(canvas, paint, 38f, 32f, 7f, GB_BLACK)
        drawCirclePixels(canvas, paint, 38f, 32f, 5f, 0xFFCC2222.toInt())
        drawCirclePixels(canvas, paint, 38f, 32f, 2.5f, GB_BG)
        // Wings
        val wing = Path().apply {
            moveTo(42f, 18f); lineTo(68f, 4f); lineTo(64f, 28f); close()
        }
        paint.color = GB_BLACK
        canvas.drawPath(wing, paint)
        canvas.px(paint, 52, 12, 8, 8, GB_LIGHT)
    }

    private fun buildPlayerBolt() = createPixelBitmap(20, 12) { canvas, paint ->
        val dark = 0xFF4A0000.toInt()
        val mid = 0xFFFF4444.toInt()
        val core = 0xFFFFEEAA.toInt()
        canvas.px(paint, 0, 3, 18, 6, dark)
        canvas.px(paint, 4, 2, 16, 8, dark)
        canvas.px(paint, 3, 4, 15, 4, mid)
        canvas.px(paint, 9, 4, 9, 4, core)
    }

    private fun buildBossOrb() = createPixelBitmap(20, 20) { canvas, paint ->
        drawCirclePixels(canvas, paint, 10f, 10f, 8.5f, GB_BLACK)
        drawCirclePixels(canvas, paint, 10f, 10f, 6f, 0xFFCC2222.toInt())
        drawCirclePixels(canvas, paint, 9f, 9f, 3f, GB_BG)
    }
}
