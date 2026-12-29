package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.RetroMelodies
import com.example.game.GameViewModel
import com.example.graphics.PixelSprites
import com.example.model.AchievementCatalog
import com.example.model.AppSettings
import com.example.model.BirdSkin
import com.example.model.HudState
import com.example.model.LeaderboardEntry
import com.example.model.PowerUpType
import com.example.model.ShopCatalog
import com.example.ui.theme.GameBoyPalettes
import com.example.ui.theme.LocalGameBoyPalette

@Composable
fun LeaderboardModal(
    entries: List<LeaderboardEntry>,
    isLoading: Boolean,
    status: String,
    onRefresh: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val pal = LocalGameBoyPalette.current
    RetroModalShell(
        title = "HALL OF FAME",
        onClose = onClose,
        closeTestTag = "close_leaderboard_modal"
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = status.ifBlank { "Global Pilot Ranking" },
                    style = MaterialTheme.typography.labelSmall,
                    color = pal.dark,
                    modifier = Modifier.weight(1f)
                )
                PixelButton(
                    text = if (isLoading) "..." else "REFRESH",
                    onClick = onRefresh,
                    enabled = !isLoading,
                    compact = true,
                    testTag = "refresh_leaderboard_button"
                )
            }

            if (entries.isEmpty() && !isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, pal.black)
                        .background(pal.light.copy(alpha = 0.35f))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "BELUM ADA SKOR / DATA KOSONG",
                        style = MaterialTheme.typography.bodyMedium,
                        color = pal.black
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(entries) { idx, entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(2.dp, pal.black)
                                .background(if (idx == 0) pal.black else pal.light.copy(alpha = 0.35f))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "#${idx + 1} ${entry.name}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (idx == 0) pal.bg else pal.black,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${entry.mode} | ${entry.distance}M",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (idx == 0) pal.light else pal.dark
                                )
                            }
                            Text(
                                text = "${entry.score} PTS",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (idx == 0) pal.bg else pal.black
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ShopModal(
    hud: HudState,
    inventory: Map<String, Int>,
    onBuy: (String) -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val pal = LocalGameBoyPalette.current
    RetroModalShell(
        title = "PILOT SHOP ($${hud.playerCoins})",
        onClose = onClose,
        closeTestTag = "close_shop_modal"
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 390.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(ShopCatalog.items) { item ->
                val owned = inventory[item.id] ?: 0
                val maxed = owned >= item.max
                val canAfford = hud.playerCoins >= item.cost
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, pal.black)
                        .background(pal.light.copy(alpha = 0.35f))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = pal.black
                        )
                        Text(
                            text = item.desc,
                            style = MaterialTheme.typography.labelSmall,
                            color = pal.dark
                        )
                        Text(
                            text = "OWNED: $owned/${item.max}",
                            style = MaterialTheme.typography.labelSmall,
                            color = pal.black
                        )
                    }
                    PixelButton(
                        text = if (maxed) "MAX" else "$${item.cost}",
                        onClick = { onBuy(item.id) },
                        enabled = !maxed && canAfford,
                        inverted = !maxed && canAfford,
                        compact = true,
                        testTag = "buy_${item.id}"
                    )
                }
            }
        }
    }
}

@Composable
fun AchievementsModal(
    unlockedIds: Set<String>,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val pal = LocalGameBoyPalette.current
    RetroModalShell(
        title = "BADGES (${unlockedIds.size}/${AchievementCatalog.badges.size})",
        onClose = onClose,
        closeTestTag = "close_badges_modal"
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 390.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(AchievementCatalog.badges) { badge ->
                val unlocked = unlockedIds.contains(badge.id)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, pal.black)
                        .background(if (unlocked) pal.black else pal.light.copy(alpha = 0.25f))
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (unlocked) Icons.Default.CheckCircle else Icons.Default.Lock,
                        contentDescription = if (unlocked) "Terbuka" else "Terkunci",
                        tint = if (unlocked) pal.bg else pal.dark,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = badge.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (unlocked) pal.bg else pal.black
                        )
                        Text(
                            text = badge.desc,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (unlocked) pal.light else pal.dark
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsModal(
    settings: AppSettings,
    viewModel: GameViewModel,
    onClose: () -> Unit
) {
    BackHandler(onBack = {
        viewModel.stopMelodyPreview()
        onClose()
    })
    val pal = LocalGameBoyPalette.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("AUDIO", "GRAFIK", "PERF", "SKIN", "ITEM")

    RetroModalShell(
        title = "SETTINGS & INFO",
        onClose = {
            viewModel.stopMelodyPreview()
            onClose()
        },
        closeTestTag = "close_settings_modal"
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tabs.forEachIndexed { idx, title ->
                    PixelButton(
                        text = title,
                        onClick = { selectedTab = idx },
                        inverted = selectedTab == idx,
                        compact = true,
                        testTag = "settings_tab_${title.lowercase()}",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (selectedTab) {
                    0 -> AudioSettingsTab(settings, viewModel)
                    1 -> GraphicsSettingsTab(settings, viewModel)
                    2 -> PerformanceSettingsTab(settings, viewModel)
                    3 -> BirdSkinsTab(settings, viewModel)
                    4 -> EncyclopediaTab()
                }
            }
        }
    }
}

@Composable
private fun AudioSettingsTab(settings: AppSettings, viewModel: GameViewModel) {
    val pal = LocalGameBoyPalette.current
    PixelToggleRow(
        label = "EFEK SUARA (SFX)",
        checked = settings.sfxEnabled,
        onToggle = { viewModel.updateSettings { it.copy(sfxEnabled = !it.sfxEnabled) } },
        testTag = "toggle_sfx"
    )
    PixelToggleRow(
        label = "MUSIK LATAR (BGM)",
        checked = settings.bgmEnabled,
        onToggle = { viewModel.updateSettings { it.copy(bgmEnabled = !it.bgmEnabled) } },
        testTag = "toggle_bgm"
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, pal.black)
            .background(pal.light.copy(alpha = 0.35f))
            .padding(10.dp)
    ) {
        Text(
            text = "VOLUME UTAMA: ${(settings.masterVolume * 100).toInt()}%",
            style = MaterialTheme.typography.labelSmall,
            color = pal.black
        )
        Slider(
            value = settings.masterVolume,
            onValueChange = { v -> viewModel.updateSettings { it.copy(masterVolume = v) } },
            colors = SliderDefaults.colors(
                thumbColor = pal.black,
                activeTrackColor = pal.black,
                inactiveTrackColor = pal.bg
            ),
            modifier = Modifier.testTag("master_volume_slider")
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "12 PRESET MELODI BGM:",
            style = MaterialTheme.typography.labelSmall,
            color = pal.black
        )
        PixelButton(
            text = "STOP PREVIEW",
            onClick = { viewModel.stopMelodyPreview() },
            compact = true,
            testTag = "stop_melody_preview"
        )
    }

    RetroMelodies.presets.forEach { preset ->
        val active = settings.melodyPresetId == preset.id
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .border(2.dp, pal.black)
                .background(if (active) pal.black else pal.light.copy(alpha = 0.3f))
                .clickable { viewModel.previewMelody(preset.id) }
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .testTag("melody_${preset.id}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = preset.title,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) pal.bg else pal.black,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = if (active) Icons.Default.MusicNote else Icons.Default.Stop,
                contentDescription = preset.title,
                tint = if (active) pal.bg else pal.dark,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun GraphicsSettingsTab(settings: AppSettings, viewModel: GameViewModel) {
    val pal = LocalGameBoyPalette.current
    PixelToggleRow(
        label = "RETRO ULTIMATE (DMG + CRT + 8-BIT)",
        checked = settings.retroUltimate,
        onToggle = { viewModel.toggleRetroUltimate() },
        testTag = "toggle_retro_ultimate"
    )
    PixelToggleRow(
        label = "CRT SCANLINES",
        checked = settings.crtScanlines,
        onToggle = { viewModel.updateSettings { it.copy(crtScanlines = !it.crtScanlines) } },
        testTag = "toggle_crt"
    )
    PixelToggleRow(
        label = "BAYANGAN TANAH (SHADOWS)",
        checked = settings.shadowsEnabled,
        onToggle = { viewModel.updateSettings { it.copy(shadowsEnabled = !it.shadowsEnabled) } },
        testTag = "toggle_shadows"
    )
    PixelToggleRow(
        label = "EFEK KILAU (GLOW)",
        checked = settings.glowEnabled,
        onToggle = { viewModel.updateSettings { it.copy(glowEnabled = !it.glowEnabled) } },
        testTag = "toggle_glow"
    )
    PixelToggleRow(
        label = "PARTIKEL TINGGI",
        checked = settings.particleQualityHigh,
        onToggle = { viewModel.updateSettings { it.copy(particleQualityHigh = !it.particleQualityHigh) } },
        testTag = "toggle_particles"
    )

    Text(
        text = "PALET WARNA GAME BOY:",
        style = MaterialTheme.typography.labelSmall,
        color = pal.black
    )
    GameBoyPalettes.all.forEach { p ->
        val selected = settings.paletteId == p.id
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .border(2.dp, pal.black)
                .background(if (selected) pal.black else pal.light.copy(alpha = 0.35f))
                .clickable { viewModel.updateSettings { it.copy(paletteId = p.id) } }
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .testTag("palette_${p.id.lowercase()}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = p.name,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) pal.bg else pal.black,
                modifier = Modifier.weight(1f)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                listOf(p.bg, p.light, p.dark, p.black).forEach { col ->
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .background(col)
                            .border(1.dp, pal.black)
                    )
                }
            }
        }
    }
}

@Composable
private fun PerformanceSettingsTab(settings: AppSettings, viewModel: GameViewModel) {
    val pal = LocalGameBoyPalette.current
    PixelToggleRow(
        label = "GETAR HAPTIK (VIBRATION)",
        checked = settings.hapticsEnabled,
        onToggle = { viewModel.updateSettings { it.copy(hapticsEnabled = !it.hapticsEnabled) } },
        testTag = "toggle_haptics"
    )
    Text(
        text = "BATAS FRAME RATE (FPS CAP):",
        style = MaterialTheme.typography.labelSmall,
        color = pal.black
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf(30 to "30 FPS", 60 to "60 FPS", 120 to "MAX").forEach { (fps, label) ->
            PixelButton(
                text = label,
                onClick = { viewModel.updateSettings { it.copy(fpsCap = fps) } },
                inverted = settings.fpsCap == fps,
                compact = true,
                testTag = "fps_$fps",
                modifier = Modifier.weight(1f)
            )
        }
    }
    Spacer(modifier = Modifier.height(6.dp))
    PixelButton(
        text = "RESET PENGATURAN DEFAULT",
        onClick = { viewModel.resetSettingsToDefault() },
        testTag = "reset_settings_button",
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun BirdSkinsTab(settings: AppSettings, viewModel: GameViewModel) {
    val pal = LocalGameBoyPalette.current
    val skins = BirdSkin.entries
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        skins.chunked(3).forEach { rowSkins ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowSkins.forEach { skin ->
                    val unlocked = viewModel.isSkinUnlocked(skin)
                    val selected = settings.birdSkin == skin.id
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .border(2.5.dp, pal.black)
                            .background(if (selected) pal.black else pal.light.copy(alpha = if (unlocked) 0.4f else 0.15f))
                            .clickable { viewModel.selectBirdSkin(skin.id) }
                            .padding(8.dp)
                            .testTag("skin_${skin.id.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Image(
                            bitmap = PixelSprites.birdSkin(skin, true),
                            contentDescription = skin.title,
                            filterQuality = FilterQuality.None,
                            modifier = Modifier.size(38.dp)
                        )
                        Text(
                            text = skin.title,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.sp),
                            color = if (selected) pal.bg else pal.black,
                            maxLines = 1
                        )
                        Text(
                            text = if (selected) "AKTIF" else if (unlocked) "PILIH" else "$${skin.cost}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 6.5.sp),
                            color = if (selected) pal.light else pal.dark
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EncyclopediaTab() {
    val entries: List<Triple<ImageBitmap, String, String>> = listOf(
        Triple(PixelSprites.powerUp(PowerUpType.CUPCAKE), "ROTI ENERGI", "Isi +28% Energi & +20 Poin"),
        Triple(PixelSprites.powerUp(PowerUpType.SHIELD), "SHIELD", "Tahan 1x benturan bahaya"),
        Triple(PixelSprites.powerUp(PowerUpType.SPEED), "SPEED BOOST", "Terbang kencang + kebal sementara"),
        Triple(PixelSprites.powerUp(PowerUpType.SLOWMO), "SLOW MOTION", "Melambatkan rintangan selama 5.5 detik"),
        Triple(PixelSprites.powerUp(PowerUpType.MAGNET), "COIN MAGNET", "Tarik koin otomatis di sekitar burung"),
        Triple(PixelSprites.powerUp(PowerUpType.HEART), "EXTRA LIFE", "+1 Nyawa (atau +50 PTS jika penuh)"),
        Triple(PixelSprites.coin, "DOLAR KOIN", "Kumpulkan $10 untuk Auto-Shield gratis"),
        Triple(PixelSprites.meteor, "METEOR", "Meteor besar terbelah dua saat kena!"),
        Triple(PixelSprites.ufo, "UFO LASER", "Menembak laser bawah/kiri/kanan"),
        Triple(PixelSprites.spaceXRocket, "ROKET SPACEX", "Jatuh vertikal dari orbit"),
        Triple(PixelSprites.fallingStar, "FALLING STAR", "Bintang merah cepat berjejak api"),
        Triple(PixelSprites.bossFrostTitan, "FROST TITAN (STG 3)", "Boss penutup bioma kutub! Tembak dengan FIRE"),
        Triple(PixelSprites.bossMothership, "CYBER MOTHERSHIP (STG 6)", "Kapal induk Cosmos bersenjata plasma"),
        Triple(PixelSprites.bossVoidDragon, "VOID DRAGON CORE (STG 9)", "Penguasa akhir Singularitas!")
    )
    val pal = LocalGameBoyPalette.current
    entries.forEach { (bmp, name, desc) ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, pal.black)
                .background(pal.light.copy(alpha = 0.35f))
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Image(
                bitmap = bmp,
                contentDescription = name,
                filterQuality = FilterQuality.None,
                modifier = Modifier.size(34.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = name, style = MaterialTheme.typography.labelLarge, color = pal.black)
                Text(text = desc, style = MaterialTheme.typography.labelSmall, color = pal.dark)
            }
        }
    }
}

@Composable
fun GuideModal(onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    val pal = LocalGameBoyPalette.current
    val sections = listOf(
        "KONTROL TERBANG & JEDA" to "Tap layar untuk mengepakkan sayap. Tekan ikon Jeda (||) di kanan atas atau tombol Back untuk Pause dan lanjutkan kapan saja.",
        "TRIPLE-TAP / TOMBOL DASH" to "Tap cepat 3x atau tekan tombol DASH di kanan bawah untuk meluncur maju cepat (3 charge, isi ulang 5 detik).",
        "BOSS BATTLE AKHIR BIOMA" to "Di akhir Stage 3, 6, & 9 muncul Boss raksasa! Tekan tombol FIRE di kiri bawah untuk menembakkan Energi Roti (atau bertahan hingga boss mundur).",
        "SECOND CHANCE" to "Saat nyawa habis untuk pertama kali dalam ronde, burung bangkit otomatis dengan 2 nyawa & kebal 3 detik.",
        "ENERGI ROTI" to "Energi perlahan menurun saat terbang. Ambil powerup ROTI agar kecepatan tidak melambat & mengisi amunisi FIRE!",
        "BANK KOIN $10" to "Setiap mengumpulkan 10 koin dolar dalam 1 ronde, AUTO-SHIELD aktif otomatis!",
        "9 STAGE & 5 BIOMA" to "Lewati Grassland, Desert, Snow, Volcano, hingga Cosmos! Double tap atau tekan LANJUT setelah stage clear."
    )
    RetroModalShell(
        title = "PANDUAN BERMAIN",
        onClose = onClose,
        closeTestTag = "close_guide_modal"
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 380.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            sections.forEach { (title, body) ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, pal.black)
                        .background(pal.light.copy(alpha = 0.35f))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = title, style = MaterialTheme.typography.labelLarge, color = pal.black)
                    Text(text = body, style = MaterialTheme.typography.labelSmall, color = pal.dark, lineHeight = 14.sp)
                }
            }
        }
    }
}

@Composable
fun ExitConfirmModal(
    onConfirmExit: () -> Unit,
    onCancel: () -> Unit
) {
    BackHandler(onBack = onCancel)
    val pal = LocalGameBoyPalette.current
    RetroModalShell(
        title = "KELUAR GAME?",
        onClose = onCancel,
        closeTestTag = "close_exit_modal"
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Yakin ingin kembali ke Menu Utama? Progres penerbangan saat ini akan dihentikan.",
                style = MaterialTheme.typography.bodyMedium,
                color = pal.black,
                lineHeight = 16.sp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PixelButton(
                    text = "LANJUT MAIN",
                    onClick = onCancel,
                    inverted = true,
                    testTag = "cancel_exit_button",
                    modifier = Modifier.weight(1f)
                )
                PixelButton(
                    text = "KE MENU",
                    onClick = onConfirmExit,
                    testTag = "confirm_exit_button",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun PauseModal(
    hud: HudState,
    settings: AppSettings,
    viewModel: GameViewModel,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onExitToMenu: () -> Unit
) {
    BackHandler(onBack = onResume)
    val pal = LocalGameBoyPalette.current
    RetroModalShell(
        title = "PERMAINAN DIJEDA",
        onClose = onResume,
        closeTestTag = "close_pause_modal"
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, pal.black)
                    .background(pal.light.copy(alpha = 0.4f))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "STAGE ${hud.currentStage} | SKOR ${hud.score} PTS",
                    style = MaterialTheme.typography.labelLarge,
                    color = pal.black
                )
                Text(
                    text = "JARAK ${hud.cumulativeDistance + hud.distance}M | NYAWA ${hud.lives}/${hud.maxLives}",
                    style = MaterialTheme.typography.labelSmall,
                    color = pal.dark
                )
                if (hud.bossActive) {
                    Text(
                        text = "BOSS: ${hud.bossName} (${hud.bossHp}/${hud.bossMaxHp} HP)",
                        style = MaterialTheme.typography.labelSmall,
                        color = pal.black
                    )
                }
            }

            PixelToggleRow(
                label = "SFX (EFEK SUARA)",
                checked = settings.sfxEnabled,
                onToggle = { viewModel.updateSettings { it.copy(sfxEnabled = !it.sfxEnabled) } },
                testTag = "pause_toggle_sfx"
            )
            PixelToggleRow(
                label = "BGM (MUSIK LATAR)",
                checked = settings.bgmEnabled,
                onToggle = { viewModel.updateSettings { it.copy(bgmEnabled = !it.bgmEnabled) } },
                testTag = "pause_toggle_bgm"
            )

            PixelButton(
                text = "LANJUT MAIN",
                onClick = onResume,
                inverted = true,
                testTag = "pause_resume_button",
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PixelButton(
                    text = "ULANGI",
                    onClick = onRestart,
                    testTag = "pause_restart_button",
                    modifier = Modifier.weight(1f)
                )
                PixelButton(
                    text = "MENU UTAMA",
                    onClick = onExitToMenu,
                    testTag = "pause_exit_button",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
