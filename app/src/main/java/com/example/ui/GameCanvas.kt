package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.GameViewModel
import com.example.graphics.PixelSprites
import com.example.model.BiomeType
import com.example.model.BirdSkin
import com.example.model.BossType
import com.example.model.HazardType
import com.example.model.WeatherMode
import com.example.ui.theme.GameBoyPalette
import com.example.ui.theme.LocalGameBoyPalette
import com.example.ui.theme.PressStartFontFamily
import kotlin.math.PI
import kotlin.math.roundToInt

@Composable
fun GameCanvas(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val coinPopups by viewModel.coinPopups.collectAsStateWithLifecycle()
    val pal = LocalGameBoyPalette.current
    val textMeasurer = rememberTextMeasurer()

    val grayscaleFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { sz ->
                viewModel.updateViewport(sz.width.toFloat(), sz.height.toFloat())
            }
            .pointerInput(Unit) {
                detectTapGestures {
                    viewModel.onTapCanvas()
                }
            }
            .testTag("game_canvas")
    ) {
        // Observe frameTick to redraw cleanly every simulation step
        @Suppress("UNUSED_VARIABLE")
        val tick = viewModel.frameTick

        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val vw = viewModel.viewWidth
        val vh = viewModel.viewHeight
        val pxPerUnit = h / vh
        val shakeX = viewModel.cameraShakeX
        val shakeY = viewModel.cameraShakeY

        fun toScreenX(wx: Float): Float = ((wx - shakeX) + vw / 2f) * pxPerUnit
        fun toScreenY(wy: Float): Float = (vh / 2f - (wy - shakeY)) * pxPerUnit

        val useBiomeColors = settings.paletteId == "ORIGINAL" && !settings.retroUltimate
        val skyColor = if (viewModel.lightningFlashTimer > 0f) {
            pal.bg.copy(alpha = 1f)
        } else if (useBiomeColors) {
            Color(viewModel.currentBiome.skyHex)
        } else {
            pal.bg
        }
        val terrainColor = if (useBiomeColors) Color(viewModel.currentBiome.terrainHex) else pal.black
        val starColor = if (useBiomeColors) Color(viewModel.currentBiome.starHex) else pal.dark
        val spriteFilter = if (settings.retroUltimate || settings.paletteId == "GRAYSCALE") grayscaleFilter else null

        // 1. Sky Background
        drawRect(color = skyColor, size = size)

        if (viewModel.lightningFlashTimer > 0f) {
            drawRect(color = Color.White.copy(alpha = 0.55f), size = size)
        }

        // 2. Parallax Stars & Dust
        for (star in viewModel.stars) {
            val sx = toScreenX(star.x)
            val sy = toScreenY(star.y)
            val szPx = (star.scale * 0.14f * pxPerUnit).coerceAtLeast(2f)
            drawRect(
                color = if (star.isDust) pal.light.copy(alpha = 0.65f) else starColor.copy(alpha = 0.7f),
                topLeft = Offset(sx - szPx / 2f, sy - szPx / 2f),
                size = Size(szPx, szPx)
            )
        }

        // 3. Lightning Bolt
        if (viewModel.lightningFlashTimer > 0f) {
            val lx = toScreenX(viewModel.lightningX)
            val lw = 2.6f * pxPerUnit
            val lh = 11f * pxPerUnit
            withTransform({
                if (viewModel.lightningFlip) {
                    scale(scaleX = -1f, scaleY = 1f, pivot = Offset(lx, 0f))
                }
            }) {
                drawImage(
                    image = PixelSprites.lightning,
                    dstOffset = IntOffset((lx - lw / 2f).roundToInt(), 0),
                    dstSize = IntSize(lw.roundToInt(), lh.roundToInt()),
                    filterQuality = FilterQuality.None
                )
            }
        }

        // 4. Procedural Terrain Polygon
        drawTerrainPolygon(
            viewModel = viewModel,
            vw = vw,
            vh = vh,
            pxPerUnit = pxPerUnit,
            toScreenX = ::toScreenX,
            toScreenY = ::toScreenY,
            terrainColor = terrainColor,
            ridgeColor = pal.dark
        )

        // 5. Impact Craters
        for (c in viewModel.craters) {
            val sx = toScreenX(c.worldX - viewModel.terrainOffset)
            val sy = toScreenY(c.y)
            val cw = (1.6f * c.scale * pxPerUnit).roundToInt().coerceAtLeast(8)
            val ch = (0.75f * c.scale * pxPerUnit).roundToInt().coerceAtLeast(4)
            drawImage(
                image = PixelSprites.crater,
                dstOffset = IntOffset((sx - cw / 2).toInt(), (sy - ch / 2).toInt()),
                dstSize = IntSize(cw, ch),
                alpha = (c.life / 12f).coerceIn(0.25f, 1f),
                colorFilter = spriteFilter,
                filterQuality = FilterQuality.None
            )
        }

        // 6. Fake Ground Shadows under Bird & Heavy Airborne Threats
        if (settings.shadowsEnabled) {
            drawGroundShadow(
                wx = viewModel.birdX,
                wy = viewModel.birdY,
                baseWidth = 1.2f,
                viewModel = viewModel,
                vh = vh,
                pxPerUnit = pxPerUnit,
                toScreenX = ::toScreenX,
                toScreenY = ::toScreenY,
                color = pal.black
            )
            for (hz in viewModel.hazards) {
                if (hz.type == HazardType.SPACEX || (hz.type == HazardType.METEOR && hz.scale >= 1.5f)) {
                    drawGroundShadow(
                        wx = hz.x,
                        wy = hz.y,
                        baseWidth = hz.width * 0.7f,
                        viewModel = viewModel,
                        vh = vh,
                        pxPerUnit = pxPerUnit,
                        toScreenX = ::toScreenX,
                        toScreenY = ::toScreenY,
                        color = pal.black
                    )
                }
            }
        }

        // 7. Coins
        for (coin in viewModel.coins) {
            val cx = toScreenX(coin.x)
            val cy = toScreenY(coin.y)
            val cSize = (coin.renderScale * pxPerUnit).roundToInt().coerceAtLeast(10)
            if (settings.glowEnabled) {
                drawCircle(
                    color = pal.light.copy(alpha = 0.35f),
                    radius = cSize * 0.72f,
                    center = Offset(cx, cy)
                )
            }
            drawImage(
                image = PixelSprites.coin,
                dstOffset = IntOffset((cx - cSize / 2f).roundToInt(), (cy - cSize / 2f).roundToInt()),
                dstSize = IntSize(cSize, cSize),
                colorFilter = spriteFilter,
                filterQuality = FilterQuality.None
            )
        }

        // 8. Power-Ups with crisp retro labels
        for (pu in viewModel.powerUps) {
            val px = toScreenX(pu.x)
            val py = toScreenY(pu.y)
            val pSize = (1.15f * pu.pulseScale * pxPerUnit).roundToInt().coerceAtLeast(12)
            if (settings.glowEnabled) {
                drawCircle(
                    color = pal.bg.copy(alpha = 0.40f),
                    radius = pSize * 0.78f,
                    center = Offset(px, py)
                )
            }
            drawImage(
                image = PixelSprites.powerUp(pu.type),
                dstOffset = IntOffset((px - pSize / 2f).roundToInt(), (py - pSize / 2f).roundToInt()),
                dstSize = IntSize(pSize, pSize),
                colorFilter = spriteFilter,
                filterQuality = FilterQuality.None
            )
            drawPixelTag(
                textMeasurer = textMeasurer,
                label = pu.type.label,
                centerX = px,
                topY = py + pSize * 0.52f,
                bg = pal.black,
                fg = pal.bg
            )
        }

        // 9. Hazards + UFO Lasers
        for (hz in viewModel.hazards) {
            val hx = toScreenX(hz.x)
            val hy = toScreenY(hz.y)
            val hw = (hz.width * pxPerUnit).roundToInt().coerceAtLeast(8)
            val hh = (hz.height * pxPerUnit).roundToInt().coerceAtLeast(8)

            // UFO Rotating Laser Beam
            if (hz.type == HazardType.UFO && hz.activeLaserDir != "NONE") {
                val (lx, ly, lwUnits, lhUnits, rotDeg) = when (hz.activeLaserDir) {
                    "DOWN" -> arrayOf(hz.x, hz.y - 2.9f, 0.42f, 4.4f, 0f)
                    "LEFT" -> arrayOf(hz.x - 2.5f, hz.y, 0.42f, 3.4f, 90f)
                    else -> arrayOf(hz.x + 2.5f, hz.y, 0.42f, 3.4f, 90f)
                }
                val lxs = toScreenX(lx as Float)
                val lys = toScreenY(ly as Float)
                val lwp = ((lwUnits as Float) * pxPerUnit).roundToInt().coerceAtLeast(4)
                val lhp = ((lhUnits as Float) * pxPerUnit).roundToInt().coerceAtLeast(8)
                withTransform({
                    rotate(degrees = rotDeg as Float, pivot = Offset(lxs, lys))
                }) {
                    drawImage(
                        image = PixelSprites.laser,
                        dstOffset = IntOffset((lxs - lwp / 2f).roundToInt(), (lys - lhp / 2f).roundToInt()),
                        dstSize = IntSize(lwp, lhp),
                        colorFilter = spriteFilter,
                        filterQuality = FilterQuality.None
                    )
                }
            }

            if (hz.type == HazardType.FALLING_STAR && settings.glowEnabled) {
                drawCircle(
                    color = Color.Red.copy(alpha = 0.25f),
                    radius = hw * 0.75f,
                    center = Offset(hx, hy)
                )
            }

            val sprite = when (hz.type) {
                HazardType.ROCKET -> PixelSprites.rocket
                HazardType.METEOR -> PixelSprites.meteor
                HazardType.AIRPLANE -> PixelSprites.airplane
                HazardType.UFO -> PixelSprites.ufo
                HazardType.JET -> PixelSprites.jet
                HazardType.HELICOPTER -> PixelSprites.helicopter
                HazardType.FALLING_STAR -> PixelSprites.fallingStar
                HazardType.SPACEX -> when (hz.variantBiome) {
                    BiomeType.DESERT -> PixelSprites.tornado
                    BiomeType.SNOW -> PixelSprites.icicle
                    BiomeType.VOLCANO -> PixelSprites.volcanoRock
                    BiomeType.COSMOS -> PixelSprites.giantPlanet
                    BiomeType.GRASSLAND -> PixelSprites.spaceXRocket
                }
            }

            val deg = (hz.rot * 180f / PI.toFloat())
            withTransform({
                rotate(degrees = deg, pivot = Offset(hx, hy))
            }) {
                drawImage(
                    image = sprite,
                    dstOffset = IntOffset((hx - hw / 2f).roundToInt(), (hy - hh / 2f).roundToInt()),
                    dstSize = IntSize(hw, hh),
                    colorFilter = spriteFilter,
                    filterQuality = FilterQuality.None
                )
            }
        }

        // 9B. Biome Boss & Combat Projectiles
        viewModel.activeBoss?.let { boss ->
            val bx = toScreenX(boss.x)
            val by = toScreenY(boss.y)
            val bw = (boss.width * pxPerUnit).roundToInt().coerceAtLeast(32)
            val bh = (boss.height * pxPerUnit).roundToInt().coerceAtLeast(32)
            val bossBmp = when (boss.type) {
                BossType.FROST_TITAN -> PixelSprites.bossFrostTitan
                BossType.CYBER_MOTHERSHIP -> PixelSprites.bossMothership
                BossType.VOID_DRAGON -> PixelSprites.bossVoidDragon
            }
            if (settings.glowEnabled) {
                drawCircle(
                    color = (if (boss.phase == 2) Color.Red else pal.dark).copy(alpha = 0.25f),
                    radius = bw * 0.62f,
                    center = Offset(bx, by)
                )
            }
            drawImage(
                image = bossBmp,
                dstOffset = IntOffset((bx - bw / 2f).roundToInt(), (by - bh / 2f).roundToInt()),
                dstSize = IntSize(bw, bh),
                alpha = if (boss.hitFlashTimer > 0f) 0.45f else 1.0f,
                colorFilter = spriteFilter,
                filterQuality = FilterQuality.None
            )
        }

        for (i in 0 until viewModel.playerShots.size) {
            val s = viewModel.playerShots.getOrNull(i) ?: continue
            val sx = toScreenX(s.x)
            val sy = toScreenY(s.y)
            val sw = (0.95f * pxPerUnit).roundToInt().coerceAtLeast(10)
            val sh = (0.55f * pxPerUnit).roundToInt().coerceAtLeast(6)
            drawImage(
                image = PixelSprites.playerBolt,
                dstOffset = IntOffset((sx - sw / 2f).roundToInt(), (sy - sh / 2f).roundToInt()),
                dstSize = IntSize(sw, sh),
                colorFilter = spriteFilter,
                filterQuality = FilterQuality.None
            )
        }

        for (i in 0 until viewModel.bossProjectiles.size) {
            val orb = viewModel.bossProjectiles.getOrNull(i) ?: continue
            val ox = toScreenX(orb.x)
            val oy = toScreenY(orb.y)
            val osz = (orb.size * pxPerUnit).roundToInt().coerceAtLeast(10)
            withTransform({
                rotate(degrees = orb.rot * 180f / PI.toFloat(), pivot = Offset(ox, oy))
            }) {
                drawImage(
                    image = PixelSprites.bossOrb,
                    dstOffset = IntOffset((ox - osz / 2f).roundToInt(), (oy - osz / 2f).roundToInt()),
                    dstSize = IntSize(osz, osz),
                    colorFilter = spriteFilter,
                    filterQuality = FilterQuality.None
                )
            }
        }

        // 10. Bird + Rotating Shield Aura
        if (viewModel.birdVisible) {
            val bx = toScreenX(viewModel.birdX)
            val by = toScreenY(viewModel.birdY)
            val bw = (1.38f * viewModel.birdScaleX * pxPerUnit).roundToInt().coerceAtLeast(16)
            val bh = (1.38f * viewModel.birdScaleY * pxPerUnit).roundToInt().coerceAtLeast(16)
            val skin = BirdSkin.entries.firstOrNull { it.id == settings.birdSkin } ?: BirdSkin.CLASSIC
            val birdBitmap = PixelSprites.birdSkin(skin, viewModel.wingUp)

            withTransform({
                rotate(degrees = viewModel.birdRotZ * 180f / PI.toFloat(), pivot = Offset(bx, by))
            }) {
                drawImage(
                    image = birdBitmap,
                    dstOffset = IntOffset((bx - bw / 2f).roundToInt(), (by - bh / 2f).roundToInt()),
                    dstSize = IntSize(bw, bh),
                    colorFilter = spriteFilter,
                    filterQuality = FilterQuality.None
                )
            }

            if (viewModel.hudState.value.hasShield) {
                val auraSize = (2.0f * pxPerUnit).roundToInt().coerceAtLeast(24)
                withTransform({
                    rotate(degrees = viewModel.shieldRotation * 180f / PI.toFloat(), pivot = Offset(bx, by))
                }) {
                    drawImage(
                        image = PixelSprites.shieldAura,
                        dstOffset = IntOffset((bx - auraSize / 2f).roundToInt(), (by - auraSize / 2f).roundToInt()),
                        dstSize = IntSize(auraSize, auraSize),
                        colorFilter = spriteFilter,
                        filterQuality = FilterQuality.None
                    )
                }
            }
        }

        // 11. Particles
        for (p in viewModel.particles) {
            val px = toScreenX(p.x)
            val py = toScreenY(p.y)
            val pw = (p.sizeX * pxPerUnit).coerceAtLeast(3f)
            val ph = (p.sizeY * pxPerUnit).coerceAtLeast(3f)
            val pAlpha = (p.life / p.maxLife).coerceIn(0f, 1f)
            drawRect(
                color = Color(p.colorHex).copy(alpha = pAlpha),
                topLeft = Offset(px - pw / 2f, py - ph / 2f),
                size = Size(pw, ph)
            )
        }

        // 12. Rain / Snow Weather Drops
        if (viewModel.activeWeather == WeatherMode.RAIN) {
            for (r in viewModel.rainDrops) {
                val rx = toScreenX(r.x)
                val ry = toScreenY(r.y)
                drawLine(
                    color = pal.dark.copy(alpha = 0.72f),
                    start = Offset(rx, ry),
                    end = Offset(rx - 0.16f * pxPerUnit, ry + 0.55f * pxPerUnit),
                    strokeWidth = (0.06f * pxPerUnit).coerceAtLeast(2f)
                )
            }
        } else if (viewModel.activeWeather == WeatherMode.SNOW) {
            for (s in viewModel.snowDrops) {
                val sx = toScreenX(s.x)
                val sy = toScreenY(s.y)
                val sSz = (0.14f * pxPerUnit).coerceAtLeast(3f)
                drawRect(
                    color = Color.White.copy(alpha = 0.85f),
                    topLeft = Offset(sx - sSz / 2f, sy - sSz / 2f),
                    size = Size(sSz, sSz)
                )
            }
        }

        // 13. Floating Coin / Score Popups
        for (pop in coinPopups) {
            val progress = (pop.age / 1.25f).coerceIn(0f, 1f)
            val px = toScreenX(pop.worldX)
            val py = toScreenY(pop.worldY + progress * 1.4f)
            val alpha = (1f - progress * progress).coerceIn(0f, 1f)
            drawFloatingPopup(
                textMeasurer = textMeasurer,
                text = pop.text,
                cx = px,
                cy = py,
                isBig = pop.isBig,
                alpha = alpha,
                pal = pal
            )
        }

        // 14. CRT Scanlines & Subtle Vignette Overlay
        if (settings.crtScanlines) {
            var yLine = 0f
            val step = 6f
            while (yLine < h) {
                drawLine(
                    color = Color.Black.copy(alpha = 0.18f),
                    start = Offset(0f, yLine),
                    end = Offset(w, yLine),
                    strokeWidth = 2f
                )
                yLine += step
            }
        }
    }
}

private fun DrawScope.drawTerrainPolygon(
    viewModel: GameViewModel,
    vw: Float,
    vh: Float,
    pxPerUnit: Float,
    toScreenX: (Float) -> Float,
    toScreenY: (Float) -> Float,
    terrainColor: Color,
    ridgeColor: Color
) {
    val startX = -vw / 2f - 1.5f
    val endX = vw / 2f + 1.5f
    val step = 0.55f
    val bodyPath = Path()
    val ridgePath = Path()

    val firstGroundY = -vh / 2f + viewModel.getTerrainHeight(startX + viewModel.terrainOffset)
    val sx0 = toScreenX(startX)
    val sy0 = toScreenY(firstGroundY)
    bodyPath.moveTo(sx0, size.height)
    bodyPath.lineTo(sx0, sy0)
    ridgePath.moveTo(sx0, sy0)

    var wx = startX + step
    var lastSx = sx0
    while (wx <= endX) {
        val gy = -vh / 2f + viewModel.getTerrainHeight(wx + viewModel.terrainOffset)
        val sx = toScreenX(wx)
        val sy = toScreenY(gy)
        bodyPath.lineTo(sx, sy)
        ridgePath.lineTo(sx, sy)
        lastSx = sx
        wx += step
    }
    bodyPath.lineTo(lastSx, size.height)
    bodyPath.close()

    drawPath(path = bodyPath, color = terrainColor)
    drawPath(
        path = ridgePath,
        color = ridgeColor,
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = (0.14f * pxPerUnit).coerceAtLeast(3f))
    )
}

private fun DrawScope.drawGroundShadow(
    wx: Float,
    wy: Float,
    baseWidth: Float,
    viewModel: GameViewModel,
    vh: Float,
    pxPerUnit: Float,
    toScreenX: (Float) -> Float,
    toScreenY: (Float) -> Float,
    color: Color
) {
    val groundY = -vh / 2f + viewModel.getTerrainHeight(wx + viewModel.terrainOffset)
    val dist = (wy - groundY).coerceAtLeast(0f)
    val factor = (1f - dist / 14f).coerceIn(0.25f, 1f)
    val wPx = baseWidth * factor * pxPerUnit
    val hPx = wPx * 0.28f
    val sx = toScreenX(wx)
    val sy = toScreenY(groundY + 0.08f)
    drawOval(
        color = color.copy(alpha = 0.28f * factor),
        topLeft = Offset(sx - wPx / 2f, sy - hPx / 2f),
        size = Size(wPx, hPx)
    )
}

private fun DrawScope.drawPixelTag(
    textMeasurer: TextMeasurer,
    label: String,
    centerX: Float,
    topY: Float,
    bg: Color,
    fg: Color
) {
    val measured = textMeasurer.measure(
        text = label,
        style = TextStyle(
            fontFamily = PressStartFontFamily,
            fontSize = 7.sp,
            color = fg
        )
    )
    val padX = 6f
    val padY = 3f
    val boxW = measured.size.width + padX * 2
    val boxH = measured.size.height + padY * 2
    val left = centerX - boxW / 2f
    drawRect(
        color = bg,
        topLeft = Offset(left, topY),
        size = Size(boxW, boxH)
    )
    drawText(
        textLayoutResult = measured,
        topLeft = Offset(left + padX, topY + padY)
    )
}

private fun DrawScope.drawFloatingPopup(
    textMeasurer: TextMeasurer,
    text: String,
    cx: Float,
    cy: Float,
    isBig: Boolean,
    alpha: Float,
    pal: GameBoyPalette
) {
    val measured = textMeasurer.measure(
        text = text,
        style = TextStyle(
            fontFamily = PressStartFontFamily,
            fontSize = if (isBig) 12.sp else 9.sp,
            color = pal.black.copy(alpha = alpha)
        )
    )
    val bgW = measured.size.width + 10f
    val bgH = measured.size.height + 6f
    drawRect(
        color = pal.bg.copy(alpha = alpha * 0.88f),
        topLeft = Offset(cx - bgW / 2f, cy - bgH / 2f),
        size = Size(bgW, bgH)
    )
    drawText(
        textLayoutResult = measured,
        topLeft = Offset(cx - measured.size.width / 2f, cy - measured.size.height / 2f)
    )
}
