package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.GameScreen
import com.example.model.HudState
import com.example.ui.theme.LocalGameBoyPalette

@Composable
fun PixelPanel(
    modifier: Modifier = Modifier,
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    shadowOffset: Dp = 4.dp,
    contentPadding: PaddingValues = PaddingValues(12.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val pal = LocalGameBoyPalette.current
    val bg = backgroundColor ?: pal.bg
    val border = borderColor ?: pal.black

    Box(
        modifier = modifier
            .padding(end = shadowOffset, bottom = shadowOffset)
            .drawBehind {
                val offsetPx = shadowOffset.toPx()
                drawRect(
                    color = border,
                    topLeft = Offset(offsetPx, offsetPx),
                    size = Size(size.width, size.height)
                )
            }
            .background(bg, RectangleShape)
            .border(3.dp, border, RectangleShape)
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun PixelButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "pixel_button",
    inverted: Boolean = false,
    enabled: Boolean = true,
    compact: Boolean = false
) {
    val pal = LocalGameBoyPalette.current
    val bg = when {
        !enabled -> pal.light.copy(alpha = 0.55f)
        inverted -> pal.black
        else -> pal.bg
    }
    val fg = when {
        !enabled -> pal.dark
        inverted -> pal.bg
        else -> pal.black
    }

    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RectangleShape,
        border = BorderStroke(2.5.dp, pal.black),
        colors = ButtonDefaults.buttonColors(
            containerColor = bg,
            contentColor = fg,
            disabledContainerColor = bg,
            disabledContentColor = fg
        ),
        contentPadding = if (compact) PaddingValues(horizontal = 10.dp, vertical = 8.dp)
        else PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Text(
            text = text,
            style = if (compact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.labelLarge,
            color = fg,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun PixelToggleRow(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val pal = LocalGameBoyPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .border(2.dp, pal.black)
            .background(pal.light.copy(alpha = 0.45f))
            .clickable(onClick = onToggle)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = pal.black,
            modifier = Modifier.weight(1f).padding(end = 8.dp)
        )
        Box(
            modifier = Modifier
                .background(if (checked) pal.black else pal.bg)
                .border(2.dp, pal.black)
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(
                text = if (checked) "ON" else "OFF",
                style = MaterialTheme.typography.labelSmall,
                color = if (checked) pal.bg else pal.black
            )
        }
    }
}

@Composable
fun RetroModalShell(
    title: String,
    onClose: () -> Unit,
    closeTestTag: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val pal = LocalGameBoyPalette.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(pal.black.copy(alpha = 0.65f))
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        PixelPanel(
            modifier = modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            backgroundColor = pal.bg,
            contentPadding = PaddingValues(12.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(pal.black)
                        .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        color = pal.bg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag(closeTestTag)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = pal.bg
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                content()
            }
        }
    }
}

@Composable
fun GameplayHudOverlay(
    hud: HudState,
    onDashClick: () -> Unit,
    onFireClick: () -> Unit,
    onResumeStageClick: () -> Unit,
    onPauseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pal = LocalGameBoyPalette.current
    val pulseTransition = rememberInfiniteTransition(label = "hudPulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(tween(380), RepeatMode.Reverse),
        label = "pulseAlpha"
    )

    Box(modifier = modifier.fillMaxSize()) {
        // Top HUD Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Left Stats Box: Stage, Hearts, Cupcake Energy, Active Powerups
            PixelPanel(
                backgroundColor = pal.bg.copy(alpha = 0.90f),
                shadowOffset = 3.dp,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "STG ${hud.currentStage}",
                            style = MaterialTheme.typography.labelSmall,
                            color = pal.black
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        val heartsToShow = hud.maxLives.coerceAtMost(7)
                        for (i in 0 until heartsToShow) {
                            Icon(
                                imageVector = if (i < hud.lives) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = if (i < hud.lives) "Nyawa aktif" else "Nyawa kosong",
                                tint = pal.black,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        if (hud.hasShield) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Shield aktif",
                                tint = pal.dark,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    // Energy & Coin Bank progress row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "NRG",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.sp),
                            color = pal.black
                        )
                        Box(
                            modifier = Modifier
                                .width(64.dp)
                                .height(8.dp)
                                .border(1.5.dp, pal.black)
                                .background(pal.light)
                        ) {
                            val pct = (hud.cupcakeEnergy / 100f).coerceIn(0f, 1f)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(pct)
                                    .height(8.dp)
                                    .background(pal.black)
                            )
                        }
                        Text(
                            text = "$${hud.coinBankProgress}/10",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.sp),
                            color = pal.dark
                        )
                    }

                    // Active powerup & storm timers
                    val chips = buildList {
                        if (hud.boostSec > 0) add("SPD ${hud.boostSec}s")
                        if (hud.slowMoSec > 0) add("SLW ${hud.slowMoSec}s")
                        if (hud.magnetSec > 0) add("MAG ${hud.magnetSec}s")
                        if (hud.isMeteorStorm) add("STORM ${if (hud.stormSec > 900) "ON" else "${hud.stormSec}s"}")
                    }
                    if (chips.isNotEmpty()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            chips.take(3).forEach { chip ->
                                Box(
                                    modifier = Modifier
                                        .background(pal.black)
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = chip,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 6.5.sp),
                                        color = pal.bg
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Right Stats Box: Score, Distance, Weather + Pause/Menu button
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PixelPanel(
                    backgroundColor = pal.bg.copy(alpha = 0.90f),
                    shadowOffset = 3.dp,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "PTS ${hud.score}",
                            style = MaterialTheme.typography.labelLarge,
                            color = pal.black
                        )
                        Text(
                            text = "${hud.cumulativeDistance + hud.distance}M | HI ${hud.highScore}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.sp),
                            color = pal.dark
                        )
                        Text(
                            text = "${hud.activeWeatherLabel} x${hud.activeWeatherMult}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.sp),
                            color = pal.black
                        )
                    }
                }

                Surface(
                    onClick = onPauseClick,
                    shape = RectangleShape,
                    color = pal.bg.copy(alpha = 0.92f),
                    border = BorderStroke(2.5.dp, pal.black),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .testTag("hud_pause_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Pause,
                            contentDescription = "Jeda Permainan",
                            tint = pal.black,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // Boss Health Bar directly under top HUD strip
        if (hud.bossActive) {
            PixelPanel(
                backgroundColor = pal.black.copy(alpha = 0.92f),
                borderColor = pal.bg,
                shadowOffset = 3.dp,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 78.dp, start = 14.dp, end = 14.dp)
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .testTag("boss_hp_bar")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (hud.bossPhase == 2) "${hud.bossName} [FASE 2]" else hud.bossName,
                            style = MaterialTheme.typography.labelSmall,
                            color = pal.bg
                        )
                        Text(
                            text = "${hud.bossHp}/${hud.bossMaxHp} HP",
                            style = MaterialTheme.typography.labelSmall,
                            color = pal.light
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .border(1.5.dp, pal.bg)
                            .background(pal.dark)
                    ) {
                        val hpPct = (hud.bossHp.toFloat() / hud.bossMaxHp.coerceAtLeast(1)).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(hpPct)
                                .height(10.dp)
                                .background(pal.bg)
                        )
                    }
                }
            }
        }

        // Center Banner Alert (Meteor Storm, Auto-Shield, Stage Cleared)
        hud.bannerAlert?.let { alert ->
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 16.dp)
                    .alpha(if (alert.isPulsing) pulseAlpha else 1f)
            ) {
                PixelPanel(
                    backgroundColor = pal.black,
                    borderColor = pal.bg,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = alert.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = pal.bg,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = alert.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = pal.light,
                            textAlign = TextAlign.Center
                        )
                        if (hud.isStageTransitioning) {
                            Spacer(modifier = Modifier.height(4.dp))
                            PixelButton(
                                text = "LANJUT TERBANG >>",
                                onClick = onResumeStageClick,
                                testTag = "resume_stage_button"
                            )
                        }
                    }
                }
            }
        }

        // Heart pickup floating effect
        hud.heartPulseText?.let { heartTxt ->
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 92.dp)
                    .background(pal.black)
                    .border(2.dp, pal.bg)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = heartTxt,
                    style = MaterialTheme.typography.labelLarge,
                    color = pal.bg
                )
            }
        }

        // Achievement Toast
        AnimatedVisibility(
            visible = hud.achievementToast != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 12.dp, bottom = if (hud.bossActive) 78.dp else 12.dp)
        ) {
            hud.achievementToast?.let { badge ->
                PixelPanel(
                    backgroundColor = pal.black,
                    borderColor = pal.bg,
                    shadowOffset = 3.dp,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Column {
                        Text(
                            text = "BADGE UNLOCKED!",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.sp),
                            color = pal.light
                        )
                        Text(
                            text = badge.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = pal.bg
                        )
                    }
                }
            }
        }

        // Bottom-Left Cupcake Blaster FIRE button during Boss Battles
        if (hud.screen == GameScreen.PLAYING && hud.bossActive && !hud.isStageTransitioning && !hud.isPaused) {
            val canFire = hud.cupcakeEnergy >= 5f
            Surface(
                onClick = onFireClick,
                enabled = canFire,
                shape = RoundedCornerShape(4.dp),
                color = if (canFire) pal.black else pal.dark.copy(alpha = 0.7f),
                border = BorderStroke(2.5.dp, pal.bg),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 14.dp, bottom = 18.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("hud_fire_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = "Tembak Energi Roti",
                        tint = pal.bg,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "FIRE (${(hud.cupcakeEnergy / 5f).toInt()})",
                        style = MaterialTheme.typography.labelSmall,
                        color = pal.bg
                    )
                }
            }
        }

        // Bottom-Right Dash Action Button (also supports triple-tap anywhere)
        if (hud.screen == GameScreen.PLAYING && !hud.isStageTransitioning && !hud.isPaused) {
            val ready = hud.dashCharges > 0 && hud.dashCooldownSec <= 0
            Surface(
                onClick = onDashClick,
                enabled = ready,
                shape = RoundedCornerShape(4.dp),
                color = if (ready) pal.black else pal.dark.copy(alpha = 0.7f),
                border = BorderStroke(2.5.dp, pal.bg),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 14.dp, bottom = 18.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("hud_dash_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = "Dash Cepat",
                        tint = pal.bg,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (hud.dashCooldownSec > 0) "CD ${hud.dashCooldownSec}s"
                        else "DASH ${hud.dashCharges}/${hud.maxDashCharges}",
                        style = MaterialTheme.typography.labelSmall,
                        color = pal.bg
                    )
                }
            }
        }
    }
}
