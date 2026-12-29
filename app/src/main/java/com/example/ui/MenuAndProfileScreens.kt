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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameViewModel
import com.example.graphics.PixelSprites
import com.example.model.BiomeType
import com.example.model.BirdSkin
import com.example.model.GameMode
import com.example.model.HudState
import com.example.model.PilotProfile
import com.example.model.WeatherMode
import com.example.ui.theme.LocalGameBoyPalette

@Composable
fun SplashOverlay(
    hud: HudState,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pal = LocalGameBoyPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(pal.black)
            .clickable(onClick = onSkip)
            .padding(24.dp)
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.widthIn(max = 460.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Image(
                bitmap = PixelSprites.birdSkin(BirdSkin.CLASSIC, true),
                contentDescription = "Burung Flappy",
                filterQuality = FilterQuality.None,
                modifier = Modifier
                    .size(88.dp)
                    .background(pal.bg)
                    .border(3.dp, pal.light)
                    .padding(10.dp)
            )
            Text(
                text = "BURUNG FLAPPY",
                style = MaterialTheme.typography.displayLarge,
                color = pal.bg,
                textAlign = TextAlign.Center
            )
            Text(
                text = "GAME BOY CLASSIC EDITION",
                style = MaterialTheme.typography.labelLarge,
                color = pal.light,
                textAlign = TextAlign.Center
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .border(2.5.dp, pal.bg)
                    .background(pal.dark)
                    .padding(3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(hud.splashProgress.coerceIn(0f, 1f))
                        .fillMaxSize()
                        .background(pal.bg)
                )
            }
            Text(
                text = hud.splashStatus,
                style = MaterialTheme.typography.bodyMedium,
                color = pal.bg,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "TAP UNTUK LEWATI",
                style = MaterialTheme.typography.labelSmall,
                color = pal.light
            )
        }
    }
}

@Composable
fun NarrativeOverlay(
    hud: HudState,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pal = LocalGameBoyPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(pal.black)
            .clickable(onClick = onSkip)
            .padding(24.dp)
            .testTag("narrative_screen"),
        contentAlignment = Alignment.Center
    ) {
        PixelPanel(
            backgroundColor = pal.black,
            borderColor = pal.bg,
            modifier = Modifier.widthIn(max = 480.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.padding(12.dp)
            ) {
                Text(
                    text = hud.narrativeText,
                    style = MaterialTheme.typography.titleMedium,
                    color = pal.bg,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )
                PixelButton(
                    text = "SKIP >>",
                    onClick = onSkip,
                    testTag = "narrative_skip_button"
                )
            }
        }
    }
}

@Composable
fun IntroCinematicOverlay(
    hud: HudState,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pal = LocalGameBoyPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("intro_cinematic_overlay")
    ) {
        PixelButton(
            text = "SKIP INTRO >>",
            onClick = onFinish,
            testTag = "intro_skip_button",
            compact = true,
            modifier = Modifier.align(Alignment.TopEnd)
        )

        if (hud.introShowGameOver) {
            PixelPanel(
                backgroundColor = pal.bg,
                modifier = Modifier
                    .align(Alignment.Center)
                    .widthIn(max = 420.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "LANGIT PENUH ANCAMAN!",
                        style = MaterialTheme.typography.titleMedium,
                        color = pal.black,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "ROKET, METEOR & UFO SIAP MENGHADANG. BUKTIKAN NYALIMU!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = pal.dark,
                        textAlign = TextAlign.Center
                    )
                    PixelButton(
                        text = "MULAI PETUALANGAN",
                        onClick = onFinish,
                        inverted = true,
                        testTag = "intro_continue_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
fun ProfilesOverlay(
    hud: HudState,
    profiles: List<PilotProfile>,
    activeIndex: Int,
    onSelectProfile: (Int) -> Unit,
    onAddProfile: (String) -> String?,
    onDeleteProfile: (Int) -> Unit,
    onBackToMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToMenu)
    val pal = LocalGameBoyPalette.current
    var nameInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(pal.black.copy(alpha = 0.6f))
            .padding(14.dp)
            .testTag("profiles_screen"),
        contentAlignment = Alignment.Center
    ) {
        PixelPanel(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 540.dp),
            backgroundColor = pal.bg
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(pal.black)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "PILOT PROFILES",
                        style = MaterialTheme.typography.titleMedium,
                        color = pal.bg
                    )
                    Text(
                        text = "LV.${hud.rankInfo.level} ${hud.rankInfo.title}",
                        style = MaterialTheme.typography.labelSmall,
                        color = pal.light
                    )
                }

                // Active Pilot Rank & XP bar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, pal.black)
                        .background(pal.light.copy(alpha = 0.4f))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "AKTIF: ${hud.activePilotName}",
                            style = MaterialTheme.typography.labelLarge,
                            color = pal.black
                        )
                        Text(
                            text = "${hud.rankInfo.currentXp} XP",
                            style = MaterialTheme.typography.labelLarge,
                            color = pal.dark
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .border(1.5.dp, pal.black)
                            .background(pal.bg)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((hud.rankInfo.percent / 100f).coerceIn(0f, 1f))
                                .fillMaxSize()
                                .background(pal.black)
                        )
                    }
                    Text(
                        text = "NEXT RANK: ${hud.rankInfo.nextLevelXp} XP (${hud.rankInfo.percent}%)",
                        style = MaterialTheme.typography.labelSmall,
                        color = pal.dark
                    )
                }

                // Add New Pilot
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = {
                            nameInput = it.take(12)
                            errorMsg = null
                        },
                        placeholder = {
                            Text(
                                "NAMA PILOT BARU",
                                style = MaterialTheme.typography.bodyMedium,
                                color = pal.dark
                            )
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = pal.black),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = pal.black,
                            unfocusedBorderColor = pal.dark,
                            focusedContainerColor = pal.light.copy(alpha = 0.25f),
                            unfocusedContainerColor = pal.light.copy(alpha = 0.15f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("new_pilot_input")
                    )
                    PixelButton(
                        text = "DAFTAR",
                        onClick = {
                            val err = onAddProfile(nameInput)
                            if (err != null) {
                                errorMsg = err
                            } else {
                                nameInput = ""
                                errorMsg = null
                            }
                        },
                        inverted = true,
                        compact = true,
                        testTag = "add_pilot_button"
                    )
                }

                errorMsg?.let { msg ->
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelSmall,
                        color = pal.black,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(pal.light)
                            .border(1.5.dp, pal.black)
                            .padding(6.dp)
                    )
                }

                // Saved Pilots List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(profiles) { idx, prof ->
                        val isSelected = idx == activeIndex
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .border(2.dp, pal.black)
                                .background(if (isSelected) pal.black else pal.light.copy(alpha = 0.3f))
                                .clickable { onSelectProfile(idx) }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .testTag("pilot_item_$idx"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isSelected) "> ${prof.name}" else prof.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) pal.bg else pal.black
                                )
                                Text(
                                    text = "BEST ${prof.bestScore} PTS | ${prof.bestDistance}M | ${prof.totalPlays} PLAYS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) pal.light else pal.dark
                                )
                            }
                            if (profiles.size > 1) {
                                IconButton(
                                    onClick = { onDeleteProfile(idx) },
                                    modifier = Modifier.testTag("delete_pilot_$idx")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Hapus Profil ${prof.name}",
                                        tint = if (isSelected) pal.bg else pal.black
                                    )
                                }
                            }
                        }
                    }
                }

                PixelButton(
                    text = "MASUK KE MENU UTAMA",
                    onClick = onBackToMenu,
                    inverted = true,
                    testTag = "profiles_continue_button",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun MainMenuOverlay(
    hud: HudState,
    birdSkinId: String,
    onStartGame: () -> Unit,
    onSelectMode: (GameMode) -> Unit,
    onChangeStage: (Int) -> Unit,
    onOpenEnvironment: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenBadges: () -> Unit,
    onOpenProfiles: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pal = LocalGameBoyPalette.current
    val skin = BirdSkin.entries.firstOrNull { it.id == birdSkinId } ?: BirdSkin.CLASSIC

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(12.dp)
            .testTag("main_menu_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 540.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Title + Coin Wallet Banner
            PixelPanel(
                backgroundColor = pal.bg.copy(alpha = 0.94f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Image(
                            bitmap = PixelSprites.birdSkin(skin, true),
                            contentDescription = "Preview Skin ${skin.title}",
                            filterQuality = FilterQuality.None,
                            modifier = Modifier
                                .size(50.dp)
                                .background(pal.light)
                                .border(2.dp, pal.black)
                                .padding(4.dp)
                        )
                        Column {
                            Text(
                                text = "BURUNG FLAPPY",
                                style = MaterialTheme.typography.titleLarge,
                                color = pal.black
                            )
                            Text(
                                text = "LV.${hud.rankInfo.level} ${hud.activePilotName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = pal.dark
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier
                            .background(pal.black)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "$${hud.playerCoins}",
                            style = MaterialTheme.typography.labelLarge,
                            color = pal.bg
                        )
                        Text(
                            text = "HI ${hud.highScore}",
                            style = MaterialTheme.typography.labelSmall,
                            color = pal.light
                        )
                    }
                }
            }

            // Mode, Stage & Weather Control Panel
            PixelPanel(
                backgroundColor = pal.bg.copy(alpha = 0.94f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "MODE KESULITAN",
                        style = MaterialTheme.typography.labelSmall,
                        color = pal.dark
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        GameMode.entries.forEach { mode ->
                            val selected = hud.selectedMode == mode
                            PixelButton(
                                text = "${mode.label}\n${mode.scoreMultiplier}x",
                                onClick = { onSelectMode(mode) },
                                inverted = selected,
                                compact = true,
                                testTag = "mode_${mode.label.lowercase()}",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Stage selector + Environment selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .border(2.dp, pal.black)
                                .background(pal.light.copy(alpha = 0.4f)),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = { onChangeStage(-1) },
                                enabled = hud.startingStage > 1,
                                modifier = Modifier.testTag("stage_prev_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChevronLeft,
                                    contentDescription = "Stage Sebelumnya",
                                    tint = if (hud.startingStage > 1) pal.black else pal.dark
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "STAGE ${hud.startingStage}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = pal.black
                                )
                                Text(
                                    text = "MAX ${hud.maxStageUnlocked}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = pal.dark
                                )
                            }
                            IconButton(
                                onClick = { onChangeStage(1) },
                                enabled = hud.startingStage < hud.maxStageUnlocked,
                                modifier = Modifier.testTag("stage_next_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = "Stage Berikutnya",
                                    tint = if (hud.startingStage < hud.maxStageUnlocked) pal.black else pal.dark
                                )
                            }
                        }

                        PixelButton(
                            text = "CUACA:\n${hud.selectedWeather.label}",
                            onClick = onOpenEnvironment,
                            compact = true,
                            testTag = "open_environment_button",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Primary Start Game CTA
                    PixelButton(
                        text = "MULAI TERBANG!",
                        onClick = onStartGame,
                        inverted = true,
                        testTag = "start_game_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 6-Tile Navigation Grid
            PixelPanel(
                backgroundColor = pal.bg.copy(alpha = 0.94f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MenuTileButton("SHOP", Icons.Default.ShoppingCart, onOpenShop, "nav_shop", Modifier.weight(1f))
                        MenuTileButton("RANK", Icons.Default.Leaderboard, onOpenLeaderboard, "nav_leaderboard", Modifier.weight(1f))
                        MenuTileButton("BADGES", Icons.Default.EmojiEvents, onOpenBadges, "nav_badges", Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MenuTileButton("GUIDE", Icons.Default.HelpOutline, onOpenGuide, "nav_guide", Modifier.weight(1f))
                        MenuTileButton("SETTING", Icons.Default.Settings, onOpenSettings, "nav_settings", Modifier.weight(1f))
                        MenuTileButton("PILOTS", Icons.Default.Person, onOpenProfiles, "nav_profiles", Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuTileButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val pal = LocalGameBoyPalette.current
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .border(2.dp, pal.black)
            .background(pal.light.copy(alpha = 0.45f))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 6.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = pal.black,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = pal.black,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun EnvironmentModal(
    hud: HudState,
    viewModel: GameViewModel,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val pal = LocalGameBoyPalette.current
    RetroModalShell(
        title = "CUACA & RINTANGAN",
        onClose = onClose,
        closeTestTag = "close_environment_modal"
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 420.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "PILIH CUACA:",
                style = MaterialTheme.typography.labelLarge,
                color = pal.black
            )
            WeatherMode.entries.forEach { w ->
                val active = hud.selectedWeather == w
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .border(2.dp, pal.black)
                        .background(if (active) pal.black else pal.light.copy(alpha = 0.35f))
                        .clickable { viewModel.selectWeather(w) }
                        .padding(10.dp)
                        .testTag("weather_${w.label.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${w.label} (x${w.multiplier} SKOR)",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) pal.bg else pal.black
                        )
                        Text(
                            text = w.description,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) pal.light else pal.dark
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.WbSunny,
                        contentDescription = w.label,
                        tint = if (active) pal.bg else pal.black,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "SPESIAL DROP RINTANGAN:",
                style = MaterialTheme.typography.labelLarge,
                color = pal.black
            )
            val hazardModes = listOf("AUTO") + BiomeType.entries.map { it.id }
            hazardModes.forEach { hId ->
                val unlocked = viewModel.isHazardBiomeUnlocked(hId)
                val active = hud.selectedHazardMode == hId
                val labelText = when (hId) {
                    "AUTO" -> "AUTO (SEMUA YANG TERBUKA)"
                    "GRASSLAND" -> "ROKET SPACEX"
                    "DESERT" -> "ANGIN TOPAN GURUN"
                    "SNOW" -> "STALAKTIT ES"
                    "VOLCANO" -> "HUJAN BATU LAHAR"
                    else -> "PLANET RAKSASA KOSMOS"
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .border(2.dp, pal.black)
                        .background(if (active) pal.black else pal.light.copy(alpha = if (unlocked) 0.35f else 0.15f))
                        .clickable { viewModel.selectHazardMode(hId) }
                        .padding(10.dp)
                        .testTag("hazard_mode_${hId.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = labelText,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) pal.bg else pal.black,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = if (!unlocked) "TERKUNCI (SHOP)" else if (active) "AKTIF" else "PILIH",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) pal.bg else pal.dark
                    )
                }
            }
        }
    }
}

@Composable
fun GameOverModal(
    hud: HudState,
    isSubmitting: Boolean,
    submitted: Boolean,
    submitStatus: String,
    onSubmitScore: () -> Unit,
    onPlayAgain: () -> Unit,
    onMainMenu: () -> Unit
) {
    val pal = LocalGameBoyPalette.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(pal.black.copy(alpha = 0.72f))
            .padding(14.dp)
            .testTag("game_over_modal"),
        contentAlignment = Alignment.Center
    ) {
        PixelPanel(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp),
            backgroundColor = pal.bg
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "GAME OVER!",
                    style = MaterialTheme.typography.displayLarge,
                    color = pal.black
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, pal.black)
                        .background(pal.light.copy(alpha = 0.4f))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatRow("SKOR AKHIR", "${hud.score} PTS")
                    StatRow("REKOR TERTINGGI", "${hud.highScore} PTS")
                    StatRow("TOTAL JARAK", "${hud.cumulativeDistance} M (STG ${hud.currentStage})")
                    StatRow("KOIN DIDAPAT", "+$${hud.runCoinsEarned} (TOTAL $${hud.playerCoins})")
                    StatRow("XP DIDAPAT", "+${hud.runXpGained} XP")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "LV.${hud.rankInfo.level} ${hud.rankInfo.title} (${hud.rankInfo.percent}%)",
                        style = MaterialTheme.typography.labelSmall,
                        color = pal.black
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .border(1.5.dp, pal.black)
                            .background(pal.bg)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((hud.rankInfo.percent / 100f).coerceIn(0f, 1f))
                                .fillMaxSize()
                                .background(pal.black)
                        )
                    }
                }

                if (submitStatus.isNotBlank()) {
                    Text(
                        text = submitStatus,
                        style = MaterialTheme.typography.labelSmall,
                        color = pal.black,
                        textAlign = TextAlign.Center
                    )
                }

                PixelButton(
                    text = when {
                        submitted -> "SCORE TERSIMPAN!"
                        isSubmitting -> "MENYIMPAN..."
                        else -> "SIMPAN KE LEADERBOARD"
                    },
                    onClick = onSubmitScore,
                    enabled = !submitted && !isSubmitting,
                    inverted = !submitted,
                    testTag = "submit_score_button",
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PixelButton(
                        text = "MAIN LAGI",
                        onClick = onPlayAgain,
                        inverted = true,
                        testTag = "play_again_button",
                        modifier = Modifier.weight(1f)
                    )
                    PixelButton(
                        text = "MENU",
                        onClick = onMainMenu,
                        testTag = "gameover_menu_button",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    val pal = LocalGameBoyPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = pal.dark)
        Text(text = value, style = MaterialTheme.typography.labelSmall, color = pal.black)
    }
}
