package com.example.game

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.ChiptuneAudioEngine
import com.example.audio.SfxType
import com.example.data.GameStorage
import com.example.model.AchievementBadge
import com.example.model.AchievementCatalog
import com.example.model.BannerAlert
import com.example.model.BiomeType
import com.example.model.BirdSkin
import com.example.model.BossType
import com.example.model.CoinPopup
import com.example.model.GameMode
import com.example.model.GameScreen
import com.example.model.HazardType
import com.example.model.HudState
import com.example.model.LeaderboardEntry
import com.example.model.PilotProfile
import com.example.model.PowerUpType
import com.example.model.RankSystem
import com.example.model.ShopCatalog
import com.example.model.WeatherMode
import com.example.network.GasApiClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

class WorldHazard(
    val type: HazardType,
    var x: Float,
    var y: Float,
    val width: Float,
    val height: Float,
    val wHit: Float,
    val hHit: Float,
    var vx: Float,
    var vy: Float,
    var rot: Float = 0f,
    var rotSpeed: Float = 0f,
    var scale: Float = 1f,
    var passed: Boolean = false,
    var variantBiome: BiomeType = BiomeType.GRASSLAND,
    var activeLaserDir: String = "DOWN",
    var lastLaserPhase: Int = -1
)

class WorldPowerUp(
    val type: PowerUpType,
    var x: Float,
    var y: Float,
    val wHit: Float = 1.12f,
    val hHit: Float = 1.12f,
    val vx: Float = -0.10f,
    var rot: Float = 0f,
    var pulseScale: Float = 1f
)

class WorldCoin(
    var x: Float,
    var y: Float,
    val value: Int,
    val baseSize: Float,
    var vx: Float = -0.12f,
    val bobPhase: Float = Random.nextFloat() * (2f * PI.toFloat()),
    val bobBaseY: Float = y,
    var time: Float = 0f,
    var renderScale: Float = baseSize
)

class WorldParticle(
    var x: Float,
    var y: Float,
    var sizeX: Float,
    var sizeY: Float,
    var colorHex: Long,
    var vx: Float,
    var vy: Float,
    var life: Float,
    val maxLife: Float,
    var rot: Float = 0f,
    var rotSpeed: Float = 0f,
    val applyGravity: Boolean = false
)

class WorldCrater(
    val worldX: Float,
    var y: Float,
    val scale: Float,
    var life: Float = 12f
)

class ParallaxStar(
    var x: Float,
    var y: Float,
    val scale: Float,
    val speed: Float,
    val isDust: Boolean = false
)

class WeatherDrop(
    var x: Float,
    var y: Float,
    val speedY: Float,
    val speedX: Float,
    val driftFreq: Float = 0f,
    val driftAmp: Float = 0f,
    val seed: Float = 0f
)

class WorldBoss(
    val type: BossType,
    var x: Float,
    var y: Float,
    val width: Float,
    val height: Float,
    val wHit: Float,
    val hHit: Float,
    var hp: Int,
    val maxHp: Int,
    var phase: Int = 1,
    var attackTimer: Float = 1.6f,
    var hitFlashTimer: Float = 0f,
    var enterComplete: Boolean = false
)

class PlayerShot(
    var x: Float,
    var y: Float,
    val vx: Float = 0.36f,
    val vy: Float = 0f,
    val damage: Int = 1
)

class BossProjectile(
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    var rot: Float = 0f,
    val size: Float = 1.0f
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    val storage = GameStorage(application)
    val api = GasApiClient()
    val audio = ChiptuneAudioEngine()

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        (application.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        application.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    private val _hudState = MutableStateFlow(HudState())
    val hudState: StateFlow<HudState> = _hudState.asStateFlow()

    private val _settings = MutableStateFlow(storage.getSettings())
    val settings: StateFlow<com.example.model.AppSettings> = _settings.asStateFlow()

    private val _profiles = MutableStateFlow(storage.getProfiles())
    val profiles: StateFlow<List<PilotProfile>> = _profiles.asStateFlow()

    private val _activeProfileIndex = MutableStateFlow(storage.getActiveProfileIndex())
    val activeProfileIndex: StateFlow<Int> = _activeProfileIndex.asStateFlow()

    private val _shopInventory = MutableStateFlow(storage.getShopInventory())
    val shopInventory: StateFlow<Map<String, Int>> = _shopInventory.asStateFlow()

    private val _unlockedAchievements = MutableStateFlow(storage.getUnlockedAchievements())
    val unlockedAchievements: StateFlow<Set<String>> = _unlockedAchievements.asStateFlow()

    private val _leaderboard = MutableStateFlow<List<LeaderboardEntry>>(emptyList())
    val leaderboard: StateFlow<List<LeaderboardEntry>> = _leaderboard.asStateFlow()

    private val _leaderboardLoading = MutableStateFlow(false)
    val leaderboardLoading: StateFlow<Boolean> = _leaderboardLoading.asStateFlow()

    private val _leaderboardStatus = MutableStateFlow("")
    val leaderboardStatus: StateFlow<String> = _leaderboardStatus.asStateFlow()

    private val _scoreSubmitStatus = MutableStateFlow("")
    val scoreSubmitStatus: StateFlow<String> = _scoreSubmitStatus.asStateFlow()

    private val _isScoreSubmitting = MutableStateFlow(false)
    val isScoreSubmitting: StateFlow<Boolean> = _isScoreSubmitting.asStateFlow()

    private val _scoreSubmitted = MutableStateFlow(false)
    val scoreSubmitted: StateFlow<Boolean> = _scoreSubmitted.asStateFlow()

    private val _coinPopups = MutableStateFlow<List<CoinPopup>>(emptyList())
    val coinPopups: StateFlow<List<CoinPopup>> = _coinPopups.asStateFlow()

    // World coordinates: height is always 20f (-10..10), width scales by aspect
    var viewHeight = 20f
    var viewWidth = 11.25f

    // Frame tick forces Canvas redraw smoothly at 60/120fps without recreating compose trees
    var frameTick by mutableLongStateOf(0L)
        private set

    // Mutable simulation state rendered on Canvas
    var birdX = -3f
    var birdY = 0f
    var birdVelocity = 0f
    var birdExtraX = 0f
    var birdHVelX = 0f
    var birdRotZ = 0f
    var birdScaleX = 1f
    var birdScaleY = 1f
    var birdVisible = true
    var wingUp = true
    var shieldRotation = 0f

    var terrainOffset = 0f
    var terrainDifficulty = 0f
    var currentBiome = BiomeType.GRASSLAND
    var activeWeather = WeatherMode.CLEAR
    var lightningFlashTimer = 0f
    var lightningX = 0f
    var lightningFlip = false
    var cameraShakeX = 0f
    var cameraShakeY = 0f

    val hazards = mutableListOf<WorldHazard>()
    val powerUps = mutableListOf<WorldPowerUp>()
    val coins = mutableListOf<WorldCoin>()
    val particles = mutableListOf<WorldParticle>()
    val craters = mutableListOf<WorldCrater>()
    val stars = mutableListOf<ParallaxStar>()
    val rainDrops = mutableListOf<WeatherDrop>()
    val snowDrops = mutableListOf<WeatherDrop>()
    var activeBoss: WorldBoss? = null
    val playerShots = mutableListOf<PlayerShot>()
    val bossProjectiles = mutableListOf<BossProjectile>()

    private var gameLoopJob: Job? = null
    private var splashJob: Job? = null
    private var narrativeJob: Job? = null
    private var bannerClearJob: Job? = null
    private var toastClearJob: Job? = null
    private var heartClearJob: Job? = null
    private var popupIdCounter = 1L

    // Internal simulation timers
    private var distanceFloat = 0f
    private var runCumulativeDistance = 0
    private var score = 0
    private var lives = 4
    private var maxLives = 5
    private var invincibleTimer = 0f
    private var blinkTimer = 0f
    private var wingFrameTimer = 0f
    private var hasShield = false
    private var speedBoostTimer = 0f
    private var slowMoTimer = 0f
    private var magnetTimer = 0f
    private var cupcakeEnergy = 100f
    private var cupcakeSpeedBonus = 0f
    private var coinsCollectedRun = 0
    private var coinBankProgress = 0
    private var secondChanceUsed = false
    private var currentStage = 1
    private var isStageTransitioning = false
    private var stageTransitionTimer = 0f
    private var lastTransitionTapTime = 0L

    private var weatherCycleTimer = 0f
    private var weatherLocked = false
    private var lightningTimer = 0f
    private var isMeteorStorm = false
    private var stormTimer = 0f
    private var nextStormDistance = 500
    private var nextStormWarningDistance = 420

    private var spawnTimer = 0f
    private var itemSpawnTimer = 0f
    private var coinSpawnTimer = 0f
    private var spaceXSpawnTimer = 0f
    private var spaceXNextSpawn = 7f

    private var shakeTimer = 0f
    private var shakeDuration = 0f
    private var shakeIntensity = 0f

    private var dyingHitGround = false
    private var dyingDelayTimer = 0f

    private var introTime = 0f
    private var introSpawnTimer = 0f
    private var introDead = false

    private val tapTimestamps = ArrayDeque<Long>()
    private var dashCharges = 3
    private val maxDashCharges = 3
    private var dashCooldownTimer = 0f
    private var dashVisualTimer = 0f
    private var isPaused = false
    private var fireCooldownTimer = 0f
    private var bossSurvivalTimer = 0f
    private val bossDefeatedStages = mutableSetOf<Int>()

    private var totalTimeSec = 0f
    private var totalCoinsWallet = storage.getCoins()
    private var maxStageUnlocked = storage.getMaxStage()
    private var startingStage = maxStageUnlocked
    private var highScore = storage.getHighScore()
    private var selectedMode = GameMode.NORMAL
    private var selectedWeather = WeatherMode.entries.firstOrNull { it.label == storage.getSelectedWeather() } ?: WeatherMode.AUTO
    private var selectedHazardMode = storage.getSelectedHazardMode()

    var preRetroSettings: com.example.model.AppSettings? = null

    init {
        applySettingsToAudio(_settings.value)
        initBackgroundPools()
        syncInitialProfileState()
        startGameLoop()
        startSplashSequence()
    }

    private fun initBackgroundPools() {
        stars.clear()
        for (i in 0 until 45) {
            val layer = i % 3
            stars += ParallaxStar(
                x = (Random.nextFloat() - 0.5f) * 28f,
                y = (Random.nextFloat() - 0.5f) * 20f,
                scale = 0.6f + layer * 0.35f,
                speed = 0.012f + layer * 0.014f + Random.nextFloat() * 0.008f,
                isDust = false
            )
        }
        for (i in 0 until 12) {
            stars += ParallaxStar(
                x = (Random.nextFloat() - 0.5f) * 28f,
                y = (Random.nextFloat() - 0.5f) * 20f,
                scale = 0.5f + Random.nextFloat() * 0.9f,
                speed = 0.14f + Random.nextFloat() * 0.08f,
                isDust = true
            )
        }
        rainDrops.clear()
        for (i in 0 until 70) {
            rainDrops += WeatherDrop(
                x = (Random.nextFloat() - 0.5f) * 32f,
                y = (Random.nextFloat() - 0.5f) * 26f,
                speedY = 0.45f + Random.nextFloat() * 0.25f,
                speedX = 0.12f + Random.nextFloat() * 0.08f
            )
        }
        snowDrops.clear()
        for (i in 0 until 60) {
            snowDrops += WeatherDrop(
                x = (Random.nextFloat() - 0.5f) * 32f,
                y = (Random.nextFloat() - 0.5f) * 26f,
                speedY = 0.06f + Random.nextFloat() * 0.05f,
                speedX = 0.02f,
                driftFreq = 1.5f + Random.nextFloat() * 2.5f,
                driftAmp = 0.02f + Random.nextFloat() * 0.03f,
                seed = Random.nextFloat() * 100f
            )
        }
    }

    private fun syncInitialProfileState() {
        val list = _profiles.value
        val idx = _activeProfileIndex.value.coerceIn(0, (list.size - 1).coerceAtLeast(0))
        val active = list.getOrNull(idx)
        val xp = active?.let { storage.getLocalXp(it.id) } ?: 0
        _hudState.update {
            it.copy(
                highScore = highScore,
                playerCoins = totalCoinsWallet,
                maxStageUnlocked = maxStageUnlocked,
                startingStage = startingStage,
                selectedWeather = selectedWeather,
                selectedHazardMode = selectedHazardMode,
                activePilotName = active?.name ?: "PILOT",
                activePilotId = active?.id ?: "",
                rankInfo = RankSystem.compute(xp)
            )
        }
        active?.let { syncPilotWithBackend(it.id, it.name) }
    }

    fun updateViewport(widthPx: Float, heightPx: Float) {
        if (heightPx <= 0f) return
        val aspect = widthPx / heightPx
        viewHeight = 20f
        viewWidth = (viewHeight * aspect).coerceIn(8f, 44f)
        if (_hudState.value.screen == GameScreen.MENU) {
            birdX = -viewWidth / 4f
        }
    }

    // --- SPLASH, NARRATIVE & INTRO CINEMATIC ---
    private fun startSplashSequence() {
        splashJob?.cancel()
        splashJob = viewModelScope.launch {
            val steps = listOf(
                0.25f to "BOOTING SYSTEM...",
                0.50f to "LOADING PILOT DATABASE...",
                0.75f to "CALIBRATING WINGS...",
                1.00f to "READY FOR TAKEOFF!"
            )
            for ((pct, txt) in steps) {
                _hudState.update { it.copy(screen = GameScreen.SPLASH, splashProgress = pct, splashStatus = txt) }
                delay(550)
            }
            delay(250)
            startNarrativeSequence()
        }
    }

    fun skipSplash() {
        splashJob?.cancel()
        startNarrativeSequence()
    }

    private fun startNarrativeSequence() {
        narrativeJob?.cancel()
        val lines = listOf(
            "DAHULU KALA, SEEKOR BURUNG KECIL BERMIMPI TERBANG TINGGI...",
            "BURUNG ITU INGIN MELIHAT DUNIA DARI ATAS AWAN...",
            "NAMUN LANGIT PENUH DENGAN BAHAYA..."
        )
        narrativeJob = viewModelScope.launch {
            for (line in lines) {
                _hudState.update { it.copy(screen = GameScreen.NARRATIVE, narrativeText = line) }
                delay(1800)
            }
            startIntroCinematic()
        }
    }

    fun skipNarrative() {
        narrativeJob?.cancel()
        startIntroCinematic()
    }

    private fun startIntroCinematic() {
        introTime = 0f
        introSpawnTimer = 0f
        introDead = false
        birdY = 2f
        birdVelocity = 0f
        birdX = -viewWidth / 4f
        birdVisible = true
        clearWorldObjects()
        terrainOffset = 0f
        currentBiome = BiomeType.GRASSLAND
        _hudState.update { it.copy(screen = GameScreen.INTRO_CINEMATIC, introShowGameOver = false) }
        if (_settings.value.bgmEnabled) audio.startBgm()
    }

    fun finishIntroToProfilesOrMenu() {
        clearWorldObjects()
        birdVisible = true
        birdY = 0f
        birdVelocity = 0f
        birdRotZ = 0f
        audio.stopBgm()
        val hasNamedProfile = _profiles.value.any { it.name != "PILOT" }
        _hudState.update {
            it.copy(
                screen = if (hasNamedProfile) GameScreen.MENU else GameScreen.PROFILES,
                introShowGameOver = false
            )
        }
    }

    // --- PROFILE & BACKEND SYNC ---
    fun openProfiles() {
        audio.stopBgm()
        _hudState.update { it.copy(screen = GameScreen.PROFILES) }
        val active = currentActiveProfile()
        if (active != null) fetchPilotXp(active.id)
    }

    fun goToMenu() {
        _hudState.update { it.copy(screen = GameScreen.MENU) }
    }

    fun currentActiveProfile(): PilotProfile? {
        val list = _profiles.value
        val idx = _activeProfileIndex.value
        return list.getOrNull(idx) ?: list.firstOrNull()
    }

    fun selectProfile(index: Int) {
        val list = _profiles.value
        if (index !in list.indices) return
        _activeProfileIndex.value = index
        storage.setActiveProfileIndex(index)
        val prof = list[index]
        val xp = storage.getLocalXp(prof.id)
        _hudState.update {
            it.copy(
                activePilotName = prof.name,
                activePilotId = prof.id,
                rankInfo = RankSystem.compute(xp),
                screen = GameScreen.MENU
            )
        }
        playSfx(SfxType.FLAP)
        syncPilotWithBackend(prof.id, prof.name)
    }

    fun addProfile(rawName: String): String? {
        val clean = rawName.trim().uppercase().take(12)
        if (clean.isEmpty()) {
            playSfx(SfxType.HURT)
            return "MASUKKAN NAMA PILOT!"
        }
        val list = _profiles.value.toMutableList()
        if (list.any { it.name == clean }) {
            playSfx(SfxType.HURT)
            return "NAMA \"$clean\" SUDAH ADA!"
        }
        val newProfile = PilotProfile(
            id = storage.generatePlayerId(),
            name = clean,
            registeredAt = java.time.Instant.now().toString()
        )
        list.add(newProfile)
        _profiles.value = list
        storage.saveProfiles(list)
        val newIdx = list.lastIndex
        _activeProfileIndex.value = newIdx
        storage.setActiveProfileIndex(newIdx)
        _hudState.update {
            it.copy(
                activePilotName = newProfile.name,
                activePilotId = newProfile.id,
                rankInfo = RankSystem.compute(0)
            )
        }
        playSfx(SfxType.POWERUP)
        syncPilotWithBackend(newProfile.id, newProfile.name)
        return null
    }

    fun deleteProfile(index: Int) {
        val list = _profiles.value.toMutableList()
        if (list.size <= 1 || index !in list.indices) {
            playSfx(SfxType.HURT)
            return
        }
        list.removeAt(index)
        _profiles.value = list
        storage.saveProfiles(list)
        val nextIdx = _activeProfileIndex.value.coerceIn(0, list.lastIndex)
        _activeProfileIndex.value = nextIdx
        storage.setActiveProfileIndex(nextIdx)
        val active = list[nextIdx]
        _hudState.update {
            it.copy(
                activePilotName = active.name,
                activePilotId = active.id,
                rankInfo = RankSystem.compute(storage.getLocalXp(active.id))
            )
        }
        playSfx(SfxType.HURT)
    }

    private fun syncPilotWithBackend(pilotId: String, pilotName: String) {
        viewModelScope.launch {
            api.registerPlayer(pilotId, pilotName).onSuccess { data ->
                if (data.maxStage > maxStageUnlocked) {
                    maxStageUnlocked = data.maxStage
                    startingStage = maxStageUnlocked
                    storage.saveMaxStage(maxStageUnlocked)
                    _hudState.update { it.copy(maxStageUnlocked = maxStageUnlocked, startingStage = startingStage) }
                } else if (maxStageUnlocked > data.maxStage) {
                    api.saveMaxStage(pilotId, maxStageUnlocked)
                }
                if (data.coins > totalCoinsWallet) {
                    totalCoinsWallet = data.coins
                    storage.saveCoins(totalCoinsWallet)
                    _hudState.update { it.copy(playerCoins = totalCoinsWallet) }
                } else if (totalCoinsWallet > data.coins) {
                    api.saveCoins(pilotId, totalCoinsWallet)
                }
            }
            fetchPilotXp(pilotId)
        }
    }

    private fun fetchPilotXp(pilotId: String) {
        viewModelScope.launch {
            api.getPilotXP(pilotId).onSuccess { xpData ->
                val localXp = storage.getLocalXp(pilotId)
                val bestXp = maxOf(localXp, xpData.xp)
                storage.saveLocalXp(pilotId, bestXp)
                _hudState.update { it.copy(rankInfo = RankSystem.compute(bestXp)) }
            }
        }
    }

    // --- MENU SELECTIONS ---
    fun selectMode(mode: GameMode) {
        selectedMode = mode
        _hudState.update { it.copy(selectedMode = mode) }
        playSfx(SfxType.FLAP)
    }

    fun selectWeather(weather: WeatherMode) {
        selectedWeather = weather
        storage.saveSelectedWeather(weather.label)
        _hudState.update { it.copy(selectedWeather = weather) }
        playSfx(SfxType.FLAP)
    }

    fun selectHazardMode(biomeId: String): Boolean {
        if (!isHazardBiomeUnlocked(biomeId)) {
            playSfx(SfxType.HURT)
            return false
        }
        selectedHazardMode = biomeId
        storage.saveSelectedHazardMode(biomeId)
        _hudState.update { it.copy(selectedHazardMode = biomeId) }
        playSfx(SfxType.FLAP)
        return true
    }

    fun isHazardBiomeUnlocked(biomeId: String): Boolean {
        val inv = _shopInventory.value
        return when (biomeId) {
            "AUTO", "GRASSLAND" -> true
            "DESERT" -> (inv["biome_desert"] ?: 0) > 0
            "SNOW" -> (inv["biome_snow"] ?: 0) > 0
            "VOLCANO" -> (inv["biome_volcano"] ?: 0) > 0
            "COSMOS" -> (inv["biome_cosmos"] ?: 0) > 0
            else -> false
        }
    }

    fun isSkinUnlocked(skin: BirdSkin): Boolean {
        val inv = _shopInventory.value
        return when (skin) {
            BirdSkin.CLASSIC, BirdSkin.DUCK, BirdSkin.ROBO -> true
            BirdSkin.EAGLE -> (inv["skin_eagle"] ?: 0) > 0
            BirdSkin.PENGU -> (inv["skin_pengu"] ?: 0) > 0
            BirdSkin.BAT -> (inv["skin_bat"] ?: 0) > 0
            BirdSkin.GOLD -> (inv["skin_gold"] ?: 0) > 0
            BirdSkin.NINJA -> (inv["skin_ninja"] ?: 0) > 0
            BirdSkin.DRAGON -> (inv["skin_dragon"] ?: 0) > 0
        }
    }

    fun changeStartingStage(delta: Int) {
        startingStage = (startingStage + delta).coerceIn(1, maxStageUnlocked)
        _hudState.update { it.copy(startingStage = startingStage) }
        playSfx(SfxType.FLAP)
    }

    // --- SHOP ---
    fun buyShopItem(itemId: String): Boolean {
        val item = ShopCatalog.items.firstOrNull { it.id == itemId } ?: return false
        val inv = _shopInventory.value.toMutableMap()
        val owned = inv[itemId] ?: 0
        if (owned >= item.max || totalCoinsWallet < item.cost) {
            playSfx(SfxType.HURT)
            return false
        }
        totalCoinsWallet -= item.cost
        inv[itemId] = owned + 1
        _shopInventory.value = inv
        storage.saveCoins(totalCoinsWallet)
        storage.saveShopInventory(inv)
        if (item.type == "skin" && item.unlockId.isNotBlank()) {
            selectBirdSkin(item.unlockId)
        }
        _hudState.update { it.copy(playerCoins = totalCoinsWallet) }
        playSfx(SfxType.ACHIEVEMENT)
        vibrate(40)
        currentActiveProfile()?.let { p ->
            viewModelScope.launch { api.saveCoins(p.id, totalCoinsWallet) }
        }
        return true
    }

    // --- SETTINGS ---
    fun updateSettings(transform: (com.example.model.AppSettings) -> com.example.model.AppSettings) {
        val updated = transform(_settings.value)
        _settings.value = updated
        storage.saveSettings(updated)
        applySettingsToAudio(updated)
    }

    fun selectBirdSkin(skinId: String) {
        val skin = BirdSkin.entries.firstOrNull { it.id == skinId } ?: BirdSkin.CLASSIC
        if (!isSkinUnlocked(skin)) {
            playSfx(SfxType.HURT)
            return
        }
        updateSettings { it.copy(birdSkin = skin.id) }
        playSfx(SfxType.FLAP)
    }

    fun toggleRetroUltimate() {
        val currentlyOn = _settings.value.retroUltimate
        if (!currentlyOn) {
            preRetroSettings = _settings.value
            updateSettings {
                it.copy(
                    retroUltimate = true,
                    paletteId = "GRAYSCALE",
                    crtScanlines = true,
                    glowEnabled = false,
                    shadowsEnabled = false
                )
            }
            _hudState.update { it.copy(bootFlashActive = true) }
            viewModelScope.launch {
                delay(1800)
                _hudState.update { it.copy(bootFlashActive = false) }
            }
        } else {
            val prev = preRetroSettings
            preRetroSettings = null
            updateSettings {
                if (prev != null) prev.copy(retroUltimate = false)
                else it.copy(retroUltimate = false, paletteId = "ORIGINAL", crtScanlines = false)
            }
        }
        playSfx(SfxType.POWERUP)
    }

    fun previewMelody(presetId: String) {
        updateSettings { it.copy(melodyPresetId = presetId) }
        audio.previewMelody(presetId)
    }

    fun stopMelodyPreview() {
        audio.stopPreview()
    }

    fun resetSettingsToDefault() {
        preRetroSettings = null
        val def = com.example.model.AppSettings()
        _settings.value = def
        storage.saveSettings(def)
        applySettingsToAudio(def)
    }

    private fun applySettingsToAudio(s: com.example.model.AppSettings) {
        audio.masterVolume = s.masterVolume
        audio.sfxEnabled = s.sfxEnabled
        audio.bgmEnabled = s.bgmEnabled
        audio.retroBitcrush = s.retroUltimate
        audio.currentPresetId = s.melodyPresetId
        if (!s.bgmEnabled) audio.stopBgm()
        else if (_hudState.value.screen == GameScreen.PLAYING && !isPaused) audio.startBgm()
    }

    // --- LEADERBOARD ---
    fun fetchLeaderboard() {
        viewModelScope.launch {
            _leaderboardLoading.value = true
            _leaderboardStatus.value = "Syncing sheet..."
            api.getLeaderboard()
                .onSuccess { list ->
                    _leaderboard.value = list
                    _leaderboardStatus.value = "Updated now"
                }
                .onFailure {
                    _leaderboardStatus.value = "Offline / gagal muat"
                }
            _leaderboardLoading.value = false
        }
    }

    fun submitScore() {
        if (_isScoreSubmitting.value || _scoreSubmitted.value) return
        val profile = currentActiveProfile() ?: return
        _isScoreSubmitting.value = true
        _scoreSubmitStatus.value = "Menyimpan score..."
        val totalDist = runCumulativeDistance + distanceFloat.toInt()
        viewModelScope.launch {
            api.saveScore(
                playerId = profile.id,
                playerName = profile.name,
                distance = totalDist,
                score = score,
                mode = selectedMode.label,
                coins = totalCoinsWallet
            ).onSuccess {
                _scoreSubmitted.value = true
                _scoreSubmitStatus.value = "SCORE TER-UPDATE!"
                playSfx(SfxType.ACHIEVEMENT)
                fetchLeaderboard()
            }.onFailure {
                _scoreSubmitStatus.value = "Gagal simpan, coba lagi."
                playSfx(SfxType.HURT)
            }
            _isScoreSubmitting.value = false
        }
    }

    fun skipScoreSave() {
        _scoreSubmitted.value = true
        _scoreSubmitStatus.value = "SCORE DILEWATI"
        returnToMainMenu()
    }

    // --- GAMEPLAY START / EXIT ---
    fun startGame() {
        clearWorldObjects()
        val inv = _shopInventory.value
        val extraLives = inv["extra_life"] ?: 0
        val startWithShield = (inv["shield_start"] ?: 0) > 0

        score = 0
        distanceFloat = 0f
        runCumulativeDistance = 0
        currentStage = startingStage
        isStageTransitioning = false
        stageTransitionTimer = 0f
        lives = selectedMode.startLives + extraLives
        maxLives = maxOf(5, lives)
        invincibleTimer = 3.0f
        blinkTimer = 0f
        birdVisible = true
        hasShield = startWithShield
        speedBoostTimer = 0f
        slowMoTimer = 0f
        magnetTimer = 0f
        cupcakeEnergy = 100f
        cupcakeSpeedBonus = 0f
        coinsCollectedRun = 0
        coinBankProgress = 0
        secondChanceUsed = false
        isMeteorStorm = false
        stormTimer = 0f
        nextStormDistance = getStageLimit(currentStage) / 2
        nextStormWarningDistance = nextStormDistance - 80

        birdY = 0f
        birdVelocity = selectedMode.flapImpulse
        birdExtraX = 0f
        birdHVelX = 0f
        birdX = -viewWidth / 4f
        birdRotZ = 0f
        birdScaleX = 1f
        birdScaleY = 1f
        tapTimestamps.clear()
        dashCharges = maxDashCharges
        dashCooldownTimer = 0f
        dashVisualTimer = 0f

        terrainOffset = 0f
        terrainDifficulty = 0f
        currentBiome = getBiomeForStage(currentStage)

        if (selectedWeather == WeatherMode.AUTO) {
            weatherLocked = false
            activeWeather = when (currentBiome) {
                BiomeType.SNOW -> WeatherMode.SNOW
                BiomeType.VOLCANO -> WeatherMode.RAIN
                else -> WeatherMode.CLEAR
            }
            weatherCycleTimer = 0f
        } else {
            weatherLocked = true
            activeWeather = selectedWeather
            if (selectedWeather == WeatherMode.STORM) {
                isMeteorStorm = true
                stormTimer = 99999f
                showBanner("WARNING! METEOR STORM!", "EXTREME METEOR SHOWER DETECTED!", pulsing = true)
                playSfx(SfxType.SIREN)
                triggerScreenShake(0.3f, 0.6f)
            }
        }

        spawnTimer = 0f
        itemSpawnTimer = 0f
        coinSpawnTimer = 0f
        spaceXSpawnTimer = 0f
        spaceXNextSpawn = 5f + Random.nextFloat() * 3f
        isPaused = false
        activeBoss = null
        bossDefeatedStages.clear()
        fireCooldownTimer = 0f
        bossSurvivalTimer = 0f
        _coinPopups.value = emptyList()
        _scoreSubmitted.value = false
        _scoreSubmitStatus.value = ""

        _hudState.update {
            it.copy(
                screen = GameScreen.PLAYING,
                score = 0,
                distance = 0,
                cumulativeDistance = 0,
                lives = lives,
                maxLives = maxLives,
                cupcakeEnergy = 100f,
                hasShield = hasShield,
                boostSec = 0,
                slowMoSec = 0,
                magnetSec = 0,
                coinBankProgress = 0,
                secondChanceUsed = false,
                isMeteorStorm = isMeteorStorm,
                stormSec = stormTimer.toInt(),
                dashCharges = dashCharges,
                dashCooldownSec = 0,
                isDashActive = false,
                currentStage = currentStage,
                isStageTransitioning = false,
                isPaused = false,
                bossActive = false,
                bossName = "",
                bossHp = 0,
                bossMaxHp = 1,
                bossPhase = 1,
                activeWeatherLabel = if (selectedWeather == WeatherMode.AUTO) activeWeather.label else selectedWeather.label,
                activeWeatherMult = selectedWeather.multiplier,
                bannerAlert = null
            )
        }

        if (_settings.value.bgmEnabled) audio.startBgm()
        playSfx(SfxType.FLAP)
    }

    fun returnToMainMenu() {
        audio.stopBgm()
        clearWorldObjects()
        isPaused = false
        activeBoss = null
        bossDefeatedStages.clear()
        birdY = 0f
        birdVelocity = 0f
        birdExtraX = 0f
        birdHVelX = 0f
        birdX = -viewWidth / 4f
        birdRotZ = 0f
        birdVisible = true
        terrainOffset = 0f
        currentBiome = BiomeType.GRASSLAND
        activeWeather = WeatherMode.CLEAR
        _coinPopups.value = emptyList()
        _hudState.update {
            it.copy(
                screen = GameScreen.MENU,
                bannerAlert = null,
                isStageTransitioning = false,
                isPaused = false,
                bossActive = false,
                heartPulseText = null
            )
        }
    }

    fun pauseGame() {
        if (_hudState.value.screen != GameScreen.PLAYING || isPaused) return
        isPaused = true
        audio.stopBgm()
        _hudState.update { it.copy(isPaused = true) }
    }

    fun resumeGame() {
        if (!isPaused) return
        isPaused = false
        if (_settings.value.bgmEnabled && _hudState.value.screen == GameScreen.PLAYING) {
            audio.startBgm()
        }
        _hudState.update { it.copy(isPaused = false) }
        playSfx(SfxType.FLAP)
    }

    fun restartRun() {
        startGame()
    }

    // --- INPUT CONTROLS ---
    fun onTapCanvas() {
        val screen = _hudState.value.screen
        when (screen) {
            GameScreen.SPLASH -> skipSplash()
            GameScreen.NARRATIVE -> skipNarrative()
            GameScreen.PLAYING -> if (!isPaused) triggerFlap()
            else -> Unit
        }
    }

    fun triggerDashButton() {
        if (_hudState.value.screen != GameScreen.PLAYING || isPaused || isStageTransitioning) return
        executeDash()
    }

    fun fireCupcakeBolt() {
        if (_hudState.value.screen != GameScreen.PLAYING || isPaused || isStageTransitioning) return
        if (fireCooldownTimer > 0f || cupcakeEnergy < 5f) return

        cupcakeEnergy = (cupcakeEnergy - 5f).coerceAtLeast(0f)
        fireCooldownTimer = 0.16f
        val dmg = if (speedBoostTimer > 0f) 2 else 1
        playerShots += PlayerShot(
            x = birdX + 0.7f,
            y = birdY,
            vx = 0.38f,
            vy = 0f,
            damage = dmg
        )
        if (activeBoss?.phase == 2 && speedBoostTimer > 0f) {
            playerShots += PlayerShot(x = birdX + 0.6f, y = birdY + 0.35f, vx = 0.36f, vy = 0.04f, damage = 1)
        }
        playSfx(SfxType.POWERUP)
        vibrate(12)
        syncHud()
    }

    private fun triggerFlap() {
        if (_hudState.value.screen != GameScreen.PLAYING) return

        if (isStageTransitioning) {
            if (stageTransitionTimer > 0f) return
            val now = System.currentTimeMillis()
            val gap = now - lastTransitionTapTime
            lastTransitionTapTime = now
            if (gap in 1..400) {
                resumeAfterStageTransition()
            }
            return
        }

        val tapNow = System.currentTimeMillis()
        tapTimestamps.addLast(tapNow)
        while (tapTimestamps.size > 3) tapTimestamps.removeFirst()

        var didDash = false
        if (tapTimestamps.size == 3) {
            val span = tapTimestamps.last() - tapTimestamps.first()
            if (span <= 450L) {
                didDash = executeDash()
                tapTimestamps.clear()
            }
        }

        if (!didDash) {
            birdVelocity = selectedMode.flapImpulse
            playSfx(SfxType.FLAP)
            vibrate(10)
            spawnBirdFlapPuff(birdX - 0.55f, birdY)
        }
    }

    fun resumeAfterStageTransition() {
        if (!isStageTransitioning) return
        isStageTransitioning = false
        stageTransitionTimer = 0f
        _hudState.update { it.copy(isStageTransitioning = false, bannerAlert = null) }
        playSfx(SfxType.POWERUP)
    }

    private fun executeDash(): Boolean {
        if (dashCooldownTimer > 0f || dashCharges <= 0) return false
        dashCharges -= 1
        birdHVelX = (birdHVelX + 0.10f).coerceAtMost(0.18f)
        birdVelocity = 0f
        dashVisualTimer = 0.45f
        spawnBirdDashSmoke(birdX - 0.65f, birdY)
        playSfx(SfxType.POWERUP)
        vibrate(25)
        if (dashCharges <= 0) {
            dashCooldownTimer = 5.0f
        }
        syncHud()
        return true
    }

    // --- MAIN 60FPS GAME LOOP ---
    private fun startGameLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = viewModelScope.launch {
            var lastNs = System.nanoTime()
            while (isActive) {
                val cap = _settings.value.fpsCap
                val targetFrameMs = when (cap) {
                    30 -> 33L
                    60 -> 16L
                    else -> 8L
                }
                val nowNs = System.nanoTime()
                val rawDelta = (nowNs - lastNs) / 1_000_000_000f
                lastNs = nowNs
                val delta = rawDelta.coerceIn(0.001f, 0.05f)
                totalTimeSec += delta

                stepSimulation(delta)
                frameTick++

                delay(targetFrameMs)
            }
        }
    }

    private fun stepSimulation(delta: Float) {
        if (_hudState.value.screen == GameScreen.PLAYING && isPaused) {
            return
        }
        updateShake(delta)
        updateStars()
        updateCoinPopups(delta)

        when (_hudState.value.screen) {
            GameScreen.PLAYING -> stepPlaying(delta)
            GameScreen.DYING -> stepDying(delta)
            GameScreen.INTRO_CINEMATIC -> stepIntro(delta)
            else -> Unit
        }
    }

    private fun stepIntro(delta: Float) {
        introTime += delta
        terrainOffset += delta * 6.0f
        val targetY = when {
            introTime > 5f -> 0f
            introTime > 2.5f -> 0.5f
            else -> 1.5f
        }
        val diff = targetY - birdY
        birdVelocity = (birdVelocity + diff * 0.05f).coerceIn(-0.15f, 0.25f)
        if (introTime < 6.5f && birdY < targetY - 0.3f) birdVelocity = 0.22f
        birdVelocity += GameMode.NORMAL.gravity
        birdY += birdVelocity
        birdX = -viewWidth / 4f

        wingFrameTimer += delta
        if (wingFrameTimer > 0.12f) {
            wingFrameTimer = 0f
            wingUp = birdVelocity > 0f
        }

        introSpawnTimer += delta
        if (introSpawnTimer > 2.2f && introTime < 5.5f) {
            introSpawnTimer = 0f
            spawnIntroHazard()
        }

        val scaleFactor = delta * 60f
        val iter = hazards.listIterator()
        while (iter.hasNext()) {
            val h = iter.next()
            h.x += h.vx * scaleFactor
            h.y += h.vy * scaleFactor
            h.rot += h.rotSpeed * scaleFactor
            if ((h.type == HazardType.ROCKET || h.type == HazardType.JET) && Random.nextFloat() < 0.35f) {
                spawnThrusterParticle(h.x + 1.0f, h.y)
            }
            if (h.x < -viewWidth / 2f - 4f) {
                iter.remove()
            } else if (!introDead && aabbHit(birdX, birdY, 0.8f, 0.8f, h.x, h.y, h.wHit, h.hHit)) {
                triggerIntroDeath()
                iter.remove()
                break
            }
        }
        if (introTime > 6.5f && !introDead) {
            triggerIntroDeath()
        }
        updateParticles(delta)
    }

    private fun triggerIntroDeath() {
        if (introDead) return
        introDead = true
        playSfx(SfxType.CRASH)
        spawnExplosion(birdX, birdY, 1.2f)
        birdVisible = false
        viewModelScope.launch {
            delay(950)
            if (_hudState.value.screen == GameScreen.INTRO_CINEMATIC) {
                _hudState.update { it.copy(introShowGameOver = true) }
            }
        }
    }

    private fun spawnIntroHazard() {
        if (Random.nextFloat() < 0.5f) {
            hazards += WorldHazard(
                type = HazardType.ROCKET,
                x = viewWidth / 2f + 2f,
                y = birdY + (Random.nextFloat() - 0.5f) * 3f,
                width = 2.0f,
                height = 1.0f,
                wHit = 1.4f,
                hHit = 0.7f,
                vx = -(0.18f + Random.nextFloat() * 0.08f),
                vy = 0f
            )
        } else {
            val sx = viewWidth / 2f + 2f
            val sy = birdY + (Random.nextFloat() - 0.5f) * 4f
            val angle = atan2(birdY - sy, -viewWidth / 4f - sx)
            val spd = 0.12f + Random.nextFloat() * 0.05f
            hazards += WorldHazard(
                type = HazardType.METEOR,
                x = sx,
                y = sy,
                width = 1.6f,
                height = 1.6f,
                wHit = 1.12f,
                hHit = 1.12f,
                vx = cos(angle) * spd,
                vy = sin(angle) * spd,
                rotSpeed = (Random.nextFloat() - 0.5f) * 0.08f
            )
        }
    }

    private fun stepPlaying(delta: Float) {
        if (!weatherLocked) {
            weatherCycleTimer += delta
            if (weatherCycleTimer > 16f) {
                weatherCycleTimer = 0f
                val pool = listOf(WeatherMode.CLEAR, WeatherMode.RAIN, WeatherMode.SNOW)
                activeWeather = pool.filter { it != activeWeather }.random()
            }
        }

        updateWeather(delta)
        updateParticles(delta)
        updateCraters(delta)

        if (activeBoss != null) {
            // Passive energy trickle during Boss Fight so player is never out of ammo
            if (cupcakeEnergy < 45f) {
                cupcakeEnergy = (cupcakeEnergy + delta * 8.5f).coerceAtMost(45f)
            }
        } else {
            cupcakeEnergy = (cupcakeEnergy - delta * 1.05f).coerceAtLeast(0f)
        }
        val energyFactor = if (cupcakeEnergy > 0f) 1.0f else 0.65f
        val stageSpeedBonus = (currentStage - 1) * 0.12f
        var effectiveBase = selectedMode.baseSpeed + cupcakeSpeedBonus + stageSpeedBonus
        if (selectedMode == GameMode.NORMAL && distanceFloat < 100f) {
            effectiveBase = 0.55f + (distanceFloat / 100f) * (selectedMode.baseSpeed - 0.55f)
        }
        val slowFactor = if (slowMoTimer > 0f) 0.45f else 1.0f
        val boostFactor = if (speedBoostTimer > 0f) 1.8f else 1.0f
        val speedMultiplier = effectiveBase * boostFactor * slowFactor * energyFactor

        if (speedBoostTimer > 0f) speedBoostTimer = (speedBoostTimer - delta).coerceAtLeast(0f)
        if (slowMoTimer > 0f) slowMoTimer = (slowMoTimer - delta).coerceAtLeast(0f)
        if (magnetTimer > 0f) magnetTimer = (magnetTimer - delta).coerceAtLeast(0f)
        if (fireCooldownTimer > 0f) fireCooldownTimer = (fireCooldownTimer - delta).coerceAtLeast(0f)

        if (isStageTransitioning) {
            if (stageTransitionTimer > 0f) stageTransitionTimer = (stageTransitionTimer - delta).coerceAtLeast(0f)
            birdVelocity = 0f
            birdY += (0f - birdY) * delta * 4.0f
        } else if (activeBoss == null) {
            distanceFloat += delta * 12f * speedMultiplier
            val limit = getStageLimit(currentStage)
            if (currentStage in setOf(3, 6, 9) &&
                distanceFloat >= limit &&
                !bossDefeatedStages.contains(currentStage)
            ) {
                triggerBossBattle(currentStage)
            } else if (currentStage < 9 && distanceFloat >= limit) {
                triggerStageTransition(currentStage + 1)
            }
        }

        if (activeBoss == null) {
            if (distanceFloat >= nextStormWarningDistance) {
                nextStormWarningDistance = 999999
                showBanner("WARNING! METEOR STORM!", "EXTREME METEOR SHOWER DETECTED!", pulsing = true)
                playSfx(SfxType.SIREN)
                triggerScreenShake(0.16f, 0.25f)
            }

            if (distanceFloat >= nextStormDistance) {
                nextStormDistance = 999999
                isMeteorStorm = true
                stormTimer = 22f
                playSfx(SfxType.SIREN)
                triggerScreenShake(0.3f, 0.6f)
                showBanner("WARNING! METEOR STORM!", "EXTREME METEOR SHOWER DETECTED!", pulsing = true)
            }

            if (isMeteorStorm && selectedWeather != WeatherMode.STORM) {
                stormTimer -= delta
                if (stormTimer <= 0f) {
                    isMeteorStorm = false
                    stormTimer = 0f
                    val stormBonus = (100f * selectedMode.scoreMultiplier * selectedWeather.multiplier).toInt()
                    score += stormBonus
                    playSfx(SfxType.ACHIEVEMENT)
                    triggerScreenShake(0.12f, 0.2f)
                    showBanner("STORM SURVIVED! +$stormBonus PTS", "EXCELLENT PILOTING!", pulsing = false)
                }
            }

            if (!isStageTransitioning) {
                spaceXSpawnTimer += delta
                if (spaceXSpawnTimer > spaceXNextSpawn) {
                    spaceXSpawnTimer = 0f
                    spaceXNextSpawn = 8f + Random.nextFloat() * 7f
                    spawnThemedDropHazard()
                }
            } else {
                spaceXSpawnTimer = 0f
            }
        } else {
            stepBossBattle(delta, speedMultiplier)
        }

        val totalDist = runCumulativeDistance + distanceFloat.toInt()
        if (totalDist >= 100) unlockAchievement("dist_100")
        if (totalDist >= 500) unlockAchievement("dist_500")

        val targetDiff = min(1f, distanceFloat / 1800f)
        terrainDifficulty += (targetDiff - terrainDifficulty) * delta * 0.35f
        currentBiome = getBiomeForStage(currentStage)

        terrainOffset += delta * 6.0f * speedMultiplier

        // Bird flight trails
        if (speedBoostTimer > 0f) {
            val count = if (_settings.value.particleQualityHigh) 3 else 1
            repeat(count) {
                spawnBoostFlame(birdX - 0.55f, birdY + (Random.nextFloat() - 0.5f) * 0.25f)
            }
            if (Random.nextFloat() < 0.5f) spawnWindStreak(birdX - 0.7f, birdY)
        } else if (dashVisualTimer > 0f) {
            if (Random.nextFloat() < 0.5f) spawnBirdDashSmoke(birdX - 0.65f, birdY)
        } else if (Random.nextFloat() < 0.08f) {
            spawnWindStreak(birdX - 0.5f, birdY + (Random.nextFloat() - 0.5f) * 0.2f)
        }

        if (invincibleTimer > 0f) {
            invincibleTimer = (invincibleTimer - delta).coerceAtLeast(0f)
            blinkTimer += delta
            birdVisible = ((blinkTimer * 16f).toInt() % 2 == 0) || invincibleTimer <= 0f
        } else {
            birdVisible = true
        }

        if (dashVisualTimer > 0f) {
            birdVelocity = 0f
        } else if (!isStageTransitioning) {
            birdVelocity += selectedMode.gravity
        }
        birdY += birdVelocity

        birdHVelX *= 0.975f
        birdExtraX += birdHVelX
        val maxRightOffset = viewWidth * 0.68f
        if (birdExtraX > maxRightOffset) {
            birdExtraX = maxRightOffset
            birdHVelX *= -0.12f
        }
        if (birdExtraX < -1.8f) {
            birdExtraX = -1.8f
            birdHVelX = 0f
        }
        birdExtraX += (0f - birdExtraX) * 0.006f
        birdX = -viewWidth / 4f + birdExtraX

        if (dashCooldownTimer > 0f) {
            dashCooldownTimer = (dashCooldownTimer - delta).coerceAtLeast(0f)
            if (dashCooldownTimer <= 0f) {
                dashCharges = maxDashCharges
                playSfx(SfxType.POWERUP)
            }
        }
        if (dashVisualTimer > 0f) {
            dashVisualTimer = (dashVisualTimer - delta).coerceAtLeast(0f)
        }

        wingFrameTimer += delta
        if (wingFrameTimer > 0.12f) {
            wingFrameTimer = 0f
            wingUp = !wingUp
        }

        if (hasShield) shieldRotation += delta * 3f

        birdRotZ = (-birdVelocity * 2.0f).coerceIn(-0.5f, 0.6f)
        val depthPulse = 1.0f + sin(totalTimeSec * 6f) * 0.04f
        val bankSquash = (1.0f - abs(birdHVelX) * 0.6f).coerceIn(0.84f, 1.06f)
        if (dashVisualTimer > 0f) {
            birdScaleX = 1.18f
            birdScaleY = 1.08f
        } else {
            birdScaleX = depthPulse * bankSquash
            birdScaleY = depthPulse
        }

        if (birdY > viewHeight / 2f - 0.8f) {
            birdY = viewHeight / 2f - 0.8f
            birdVelocity = 0f
        }

        val groundAtBird = -viewHeight / 2f + getTerrainHeight(birdX + terrainOffset)
        if (birdY - 0.6f <= groundAtBird) {
            handleDamage()
            if (_hudState.value.screen == GameScreen.PLAYING) {
                birdY = 0f
                birdVelocity = selectedMode.flapImpulse
                birdExtraX = 0f
                birdHVelX = 0f
                birdX = -viewWidth / 4f
            }
        }

        // Powerups
        if (!isStageTransitioning) {
            itemSpawnTimer += delta
            if (itemSpawnTimer > 4.5f) {
                itemSpawnTimer = 0f
                if (Random.nextFloat() < 0.7f) spawnPowerUp()
            }
        } else {
            itemSpawnTimer = 0f
        }

        val itemIter = powerUps.listIterator()
        while (itemIter.hasNext()) {
            val it = itemIter.next()
            it.x += it.vx * speedMultiplier
            it.rot += delta * 3.5f
            it.pulseScale = if (it.type == PowerUpType.HEART) {
                1.0f + sin(totalTimeSec * 12f) * 0.22f
            } else {
                1.0f + sin(totalTimeSec * 8f) * 0.12f
            }
            if (aabbHit(birdX, birdY, 0.9f, 0.9f, it.x, it.y, it.wHit, it.hHit)) {
                collectPowerUp(it)
                itemIter.remove()
                continue
            }
            if (it.x < -viewWidth / 2f - 4f) itemIter.remove()
        }

        // Coins
        if (!isStageTransitioning) {
            coinSpawnTimer += delta
            if (coinSpawnTimer > 2.0f) {
                coinSpawnTimer = 0f
                val bunch = if (Random.nextFloat() < 0.25f) 2 + Random.nextInt(2) else 1
                for (b in 0 until bunch) {
                    spawnCoin(b * 1.4f)
                }
            }
        } else {
            coinSpawnTimer = 0f
        }

        val coinIter = coins.listIterator()
        while (coinIter.hasNext()) {
            val c = coinIter.next()
            c.time += delta
            if (magnetTimer > 0f) {
                val dx = birdX - c.x
                val dy = birdY - c.y
                val dist = sqrt(dx * dx + dy * dy)
                if (dist < 6.5f) {
                    c.x += dx * 0.045f
                    c.y += dy * 0.045f
                }
            } else {
                c.y = c.bobBaseY + sin(c.time * 3.5f + c.bobPhase) * 0.45f
            }
            c.x += c.vx * speedMultiplier
            c.renderScale = c.baseSize * (1f + sin(c.time * 5f) * 0.12f)

            if (aabbHit(birdX, birdY, 0.9f, 0.9f, c.x, c.y, c.baseSize * 0.75f, c.baseSize * 0.75f)) {
                val coinMult = 1.0f + (_shopInventory.value["coin_multiplier"] ?: 0) * 0.1f
                val coinVal = (c.value * selectedWeather.multiplier * coinMult).toInt().coerceAtLeast(1)
                score += coinVal
                coinsCollectedRun += coinVal
                coinBankProgress += 1
                playSfx(SfxType.SCORE)
                vibrate(14)
                addCoinPopup(c.x, c.y, "+$$coinVal", coinVal >= 20)
                coinIter.remove()
                if (coinBankProgress >= 10) {
                    coinBankProgress = 0
                    hasShield = true
                    playSfx(SfxType.ACHIEVEMENT)
                    showBanner("$10 TERKUMPUL = AUTO SHIELD!", "Dolar membantu bertahan hidup", pulsing = false)
                }
                continue
            }
            if (c.x < -viewWidth / 2f - 4f) coinIter.remove()
        }

        // Hazards (suppressed during Boss Fight)
        if (!isStageTransitioning && activeBoss == null) {
            spawnTimer += delta
            val baseInterval = if (isMeteorStorm) 0.28f else (0.95f / sqrt(speedMultiplier.coerceAtLeast(0.2f)))
            val requiredInterval = baseInterval / currentBiome.meteorMult
            if (spawnTimer > requiredInterval) {
                spawnTimer = 0f
                if (isMeteorStorm) spawnStormMeteor() else spawnRegularHazard()
            }
        } else {
            spawnTimer = 0f
        }

        val pendingSplitMeteors = mutableListOf<WorldHazard>()
        val hIter = hazards.listIterator()
        while (hIter.hasNext()) {
            val h = hIter.next()
            h.x += h.vx * speedMultiplier
            h.y += h.vy * speedMultiplier
            h.rot += h.rotSpeed

            if ((h.type == HazardType.ROCKET || h.type == HazardType.JET) && Random.nextFloat() < 0.35f) {
                spawnThrusterParticle(h.x + if (h.type == HazardType.ROCKET) 0.95f else 2.0f, h.y)
            } else if (h.type == HazardType.AIRPLANE && Random.nextFloat() < 0.35f) {
                spawnSmokeParticle(h.x + 2.85f, h.y - 0.35f)
            } else if (h.type == HazardType.SPACEX && Random.nextFloat() < 0.45f) {
                spawnSpaceXThruster(h.x, h.y + 3.6f)
            } else if (h.type == HazardType.FALLING_STAR && Random.nextFloat() < 0.35f) {
                spawnFallingStarTrail(h.x, h.y)
            }

            if (h.type == HazardType.UFO) {
                h.y += sin(totalTimeSec * 4f + h.x) * 0.012f
                val laserPhase = (totalTimeSec * 2.5f).toInt() % 6
                if (h.lastLaserPhase != laserPhase) {
                    if (laserPhase == 5 || laserPhase == 1 || laserPhase == 3) {
                        playSfx(SfxType.UFO_CHARGE)
                    }
                    h.lastLaserPhase = laserPhase
                }
                h.activeLaserDir = when (laserPhase) {
                    0 -> "DOWN"
                    2 -> "LEFT"
                    4 -> "RIGHT"
                    else -> "NONE"
                }
            } else if (h.type == HazardType.HELICOPTER) {
                h.y += sin(totalTimeSec * 8f + h.x) * 0.015f
            }

            if (h.type == HazardType.METEOR || h.type == HazardType.FALLING_STAR) {
                val terrainY = -viewHeight / 2f + getTerrainHeight(h.x + terrainOffset)
                if (h.y - h.hHit * 0.35f <= terrainY) {
                    val sc = h.wHit / 1.1f
                    spawnExplosion(h.x, terrainY, sc)
                    if (sc >= 1.2f) playSfx(SfxType.THUNDER) else playSfx(SfxType.CRASH)
                    if (sc >= 1.3f) addCrater(h.x, terrainY, sc)
                    hIter.remove()
                    continue
                }
            } else if (h.type == HazardType.SPACEX) {
                val terrainY = -viewHeight / 2f + getTerrainHeight(h.x + terrainOffset)
                if (h.y - h.hHit * 0.45f <= terrainY) {
                    spawnSpaceXDebris(h.x, terrainY)
                    playSfx(SfxType.THUNDER)
                    triggerScreenShake(0.5f, 0.7f)
                    vibrate(70)
                    addCrater(h.x, terrainY, 2.2f)
                    hIter.remove()
                    continue
                }
            }

            if (!h.passed && h.x < birdX) {
                h.passed = true
                val basePts = if (speedBoostTimer > 0f) 20f else 10f
                score += (basePts * selectedMode.scoreMultiplier * selectedWeather.multiplier).toInt()
                playSfx(SfxType.SCORE)
                if (score >= 50) unlockAchievement("score_50")
                if (score >= 100) unlockAchievement("score_100")
            }

            val laserHit = if (h.type == HazardType.UFO && h.activeLaserDir != "NONE") {
                val (lx, ly, lw, lh) = when (h.activeLaserDir) {
                    "DOWN" -> listOf(h.x, h.y - 2.9f, 0.26f, 4.2f)
                    "LEFT" -> listOf(h.x - 2.5f, h.y, 3.3f, 0.26f)
                    else -> listOf(h.x + 2.5f, h.y, 3.3f, 0.26f)
                }
                aabbHit(birdX, birdY, 0.9f, 0.9f, lx, ly, lw, lh)
            } else false

            if (laserHit || aabbHit(birdX, birdY, 0.9f, 0.9f, h.x, h.y, h.wHit, h.hHit)) {
                if (invincibleTimer <= 0f) {
                    if (h.type == HazardType.METEOR && h.scale >= 1.0f) {
                        val splitX = h.x; val splitY = h.y; val splitScale = h.scale
                        hIter.remove()
                        splitMeteor(splitX, splitY, splitScale, pendingSplitMeteors)
                    } else {
                        if (h.type == HazardType.SPACEX) spawnSpaceXDebris(h.x, h.y)
                        else spawnExplosion(h.x, h.y, 1.0f)
                        hIter.remove()
                    }
                    handleDamage()
                    if (_hudState.value.screen != GameScreen.PLAYING) break
                    continue
                }
            }

            if (h.x < -viewWidth / 2f - 4f || h.x > viewWidth / 2f + 4f || h.y < -viewHeight / 2f - 2f || h.y > viewHeight / 2f + 12f) {
                hIter.remove()
            }
        }
        if (pendingSplitMeteors.isNotEmpty() && _hudState.value.screen == GameScreen.PLAYING) {
            hazards.addAll(pendingSplitMeteors)
        }

        syncHud()
    }

    private fun stepDying(delta: Float) {
        updateWeather(delta)
        updateParticles(delta)
        birdVelocity += selectedMode.gravity * delta * 60f
        birdY += birdVelocity
        birdRotZ += delta * 12f

        val groundAtBird = -viewHeight / 2f + getTerrainHeight(birdX + terrainOffset)
        if (birdY - 0.6f <= groundAtBird) {
            birdY = groundAtBird + 0.6f
            birdVelocity = 0f
            if (!dyingHitGround) {
                dyingHitGround = true
                spawnGroundSplash(birdX, birdY)
                playSfx(SfxType.CRASH)
                vibrate(80)
                dyingDelayTimer = 0.8f
            }
        }
        if (dyingHitGround) {
            dyingDelayTimer -= delta
            if (dyingDelayTimer <= 0f) {
                triggerGameOver()
            }
        }
    }

    private fun handleDamage() {
        if (isStageTransitioning || invincibleTimer > 0f) return

        if (hasShield) {
            hasShield = false
            playSfx(SfxType.SHIELD_BREAK)
            vibrate(45)
            invincibleTimer = 1.2f
            blinkTimer = 0f
            birdVelocity = 0.2f
            syncHud()
            return
        }

        lives -= 1
        vibrate(60)
        if (lives <= 0) {
            if (!secondChanceUsed) {
                secondChanceUsed = true
                lives = 2
                invincibleTimer = 3.0f
                blinkTimer = 0f
                birdVelocity = 0.3f
                playSfx(SfxType.HEAL)
                showBanner("SECOND CHANCE!", "KESEMPATAN KE-2 AKTIF - 3 DETIK KEBAL!", pulsing = true)
                syncHud()
                return
            }
            audio.stopBgm()
            playSfx(SfxType.HURT)
            birdVelocity = 0.15f
            dyingHitGround = false
            dyingDelayTimer = 0.8f
            _hudState.update { it.copy(screen = GameScreen.DYING, lives = 0) }
        } else {
            playSfx(SfxType.HURT)
            invincibleTimer = 2.0f
            blinkTimer = 0f
            birdVelocity = 0.18f
            syncHud()
        }
    }

    private fun triggerGameOver() {
        audio.stopBgm()
        playSfx(SfxType.CRASH)

        unlockAchievement("first_flight")
        if (score >= 30 && selectedMode == GameMode.HARDCORE) unlockAchievement("hardcore_win")
        if (score >= 30 && selectedMode == GameMode.INSANE) unlockAchievement("insane_win")

        if (score > highScore) {
            highScore = score
            storage.saveHighScore(highScore)
        }

        val netCoinsEarned = if (coinsCollectedRun > 0) max(1, coinsCollectedRun / 10) else 0
        totalCoinsWallet += netCoinsEarned
        storage.saveCoins(totalCoinsWallet)

        val totalDist = runCumulativeDistance + distanceFloat.toInt()
        val runXpGained = score + totalDist

        val list = _profiles.value.toMutableList()
        val idx = _activeProfileIndex.value
        val active = list.getOrNull(idx)
        var newRank = _hudState.value.rankInfo
        if (active != null) {
            val updatedProf = active.copy(
                totalPlays = active.totalPlays + 1,
                bestScore = max(active.bestScore, score),
                bestDistance = max(active.bestDistance, totalDist),
                lastMode = selectedMode.label
            )
            list[idx] = updatedProf
            _profiles.value = list
            storage.saveProfiles(list)

            val newXp = storage.getLocalXp(active.id) + runXpGained
            storage.saveLocalXp(active.id, newXp)
            newRank = RankSystem.compute(newXp)

            viewModelScope.launch {
                api.saveCoins(active.id, totalCoinsWallet)
                api.addXP(active.id, runXpGained, score, totalDist).onSuccess { xpRes ->
                    val syncedXp = max(newXp, xpRes.xp)
                    storage.saveLocalXp(active.id, syncedXp)
                    _hudState.update { it.copy(rankInfo = RankSystem.compute(syncedXp)) }
                }
            }
        }

        _hudState.update {
            it.copy(
                screen = GameScreen.GAMEOVER,
                score = score,
                distance = distanceFloat.toInt(),
                cumulativeDistance = totalDist,
                highScore = highScore,
                currentStage = currentStage,
                playerCoins = totalCoinsWallet,
                runCoinsEarned = netCoinsEarned,
                runXpGained = runXpGained,
                rankInfo = newRank,
                bannerAlert = null
            )
        }
    }

    private fun collectPowerUp(item: WorldPowerUp) {
        val inv = _shopInventory.value
        val boostBonus = (inv["boost_time"] ?: 0) * 1.0f
        val magnetBonus = (inv["magnet_time"] ?: 0) * 2.0f
        val wMult = selectedWeather.multiplier

        when (item.type) {
            PowerUpType.CUPCAKE -> {
                playSfx(SfxType.ITEM_CUPCAKE)
                cupcakeEnergy = min(100f, cupcakeEnergy + 28f)
                cupcakeSpeedBonus = min(0.25f, cupcakeSpeedBonus + 0.04f)
                val pts = (20f * wMult).toInt()
                score += pts
                addCoinPopup(item.x, item.y, "+$pts", false)
            }
            PowerUpType.SHIELD -> {
                playSfx(SfxType.ITEM_SHIELD)
                hasShield = true
                unlockAchievement("shield_up")
            }
            PowerUpType.SPEED -> {
                playSfx(SfxType.ITEM_BOOST)
                speedBoostTimer = 6.0f + boostBonus
                score += (25f * wMult).toInt()
                unlockAchievement("speed_boost")
            }
            PowerUpType.SLOWMO -> {
                playSfx(SfxType.ITEM_SLOWMO)
                slowMoTimer = 5.5f
                score += (15f * wMult).toInt()
            }
            PowerUpType.MAGNET -> {
                playSfx(SfxType.ITEM_MAGNET)
                magnetTimer = 7.0f + magnetBonus
                score += (15f * wMult).toInt()
            }
            PowerUpType.HEART -> {
                playSfx(SfxType.ITEM_HEART)
                val full = lives >= maxLives
                if (!full) lives += 1 else score += (50f * wMult).toInt()
                showHeartEffect(if (full) "FULL LIFE +50 SCORE" else "LIFE +1")
            }
        }
        vibrate(20)
        syncHud()
    }

    private fun triggerStageTransition(targetStage: Int) {
        isStageTransitioning = true
        stageTransitionTimer = 0.5f
        runCumulativeDistance += getStageLimit(currentStage)
        currentStage = targetStage
        distanceFloat = 0f
        isMeteorStorm = false
        stormTimer = 0f
        nextStormDistance = getStageLimit(currentStage) / 2
        nextStormWarningDistance = nextStormDistance - 80

        if (targetStage > maxStageUnlocked) {
            maxStageUnlocked = targetStage
            storage.saveMaxStage(maxStageUnlocked)
            currentActiveProfile()?.let { p ->
                viewModelScope.launch { api.saveMaxStage(p.id, maxStageUnlocked) }
            }
        }

        hazards.clear()
        powerUps.clear()
        coins.clear()
        spaceXSpawnTimer = 0f
        coinsCollectedRun += 30
        playSfx(SfxType.ACHIEVEMENT)
        vibrate(50)
        addCoinPopup(birdX, birdY + 0.8f, "+$30", true)

        currentBiome = getBiomeForStage(currentStage)
        if (!weatherLocked) {
            activeWeather = when (currentBiome) {
                BiomeType.SNOW -> WeatherMode.SNOW
                BiomeType.VOLCANO -> WeatherMode.RAIN
                else -> WeatherMode.CLEAR
            }
        }

        val biomeName = when (targetStage) {
            1 -> "GRASSLAND"
            2 -> "DESERT"
            3 -> "SNOW"
            4 -> "VOLCANO"
            5 -> "COSMOS"
            6 -> "COSMOS DEEP SPACE"
            7 -> "COSMOS NEBULA"
            8 -> "COSMOS WORMHOLE"
            else -> "COSMOS SINGULARITY"
        }

        _hudState.update {
            it.copy(
                currentStage = currentStage,
                isStageTransitioning = true,
                maxStageUnlocked = maxStageUnlocked,
                bannerAlert = BannerAlert(
                    title = "STAGE ${targetStage - 1} CLEARED!",
                    subtitle = "BONUS +30 COINS | STAGE $targetStage: $biomeName (DOBEL TAP / TOMBOL LANJUT)",
                    isPulsing = true
                )
            )
        }
    }

    // --- SPAWNERS ---
    private fun spawnRegularHazard() {
        val types = when (currentStage) {
            1 -> listOf(HazardType.METEOR, HazardType.METEOR, HazardType.METEOR, HazardType.ROCKET)
            2 -> listOf(HazardType.METEOR, HazardType.METEOR, HazardType.ROCKET, HazardType.AIRPLANE, HazardType.HELICOPTER)
            3 -> listOf(HazardType.METEOR, HazardType.ROCKET, HazardType.ROCKET, HazardType.JET, HazardType.HELICOPTER)
            4 -> listOf(HazardType.METEOR, HazardType.METEOR, HazardType.METEOR, HazardType.FALLING_STAR, HazardType.ROCKET)
            else -> listOf(HazardType.METEOR, HazardType.ROCKET, HazardType.UFO, HazardType.SPACEX, HazardType.FALLING_STAR)
        }
        val chosen = types.random()
        val spawnX = viewWidth / 2f + 3f

        when (chosen) {
            HazardType.ROCKET -> hazards += WorldHazard(
                type = HazardType.ROCKET,
                x = spawnX,
                y = (Random.nextFloat() - 0.3f) * (viewHeight / 2f - 3f),
                width = 2.0f,
                height = 1.0f,
                wHit = 1.4f,
                hHit = 0.7f,
                vx = -(0.18f + Random.nextFloat() * 0.08f),
                vy = 0f
            )
            HazardType.METEOR -> {
                val roll = Random.nextFloat()
                val (sc, spdMult) = if (currentStage == 4) {
                    when {
                        roll < 0.05f -> 0.6f to 1.7f
                        roll < 0.15f -> 1.1f to 1.0f
                        roll < 0.40f -> 2.4f to 0.72f
                        else -> 3.8f to 0.45f
                    }
                } else {
                    when {
                        roll < 0.10f -> 0.6f to 1.7f
                        roll < 0.22f -> 1.1f to 1.0f
                        roll < 0.55f -> 2.4f to 0.72f
                        else -> 3.5f to 0.50f
                    }
                }
                val w = 1.6f * sc
                hazards += WorldHazard(
                    type = HazardType.METEOR,
                    x = spawnX,
                    y = viewHeight / 2f + w / 2f,
                    width = w,
                    height = w,
                    wHit = w * 0.7f,
                    hHit = w * 0.7f,
                    vx = -(0.08f + Random.nextFloat() * 0.06f) * spdMult,
                    vy = -(0.08f + Random.nextFloat() * 0.05f) * spdMult,
                    rotSpeed = ((Random.nextFloat() - 0.5f) * 0.1f) / sqrt(sc),
                    scale = sc
                )
            }
            HazardType.AIRPLANE -> hazards += WorldHazard(
                type = HazardType.AIRPLANE,
                x = spawnX,
                y = 1f + Random.nextFloat() * (viewHeight / 2f - 5f),
                width = 5.8f,
                height = 2.9f,
                wHit = 5.8f * 0.7f,
                hHit = 2.9f * 0.7f,
                vx = -(0.11f + Random.nextFloat() * 0.04f),
                vy = 0f
            )
            HazardType.UFO -> hazards += WorldHazard(
                type = HazardType.UFO,
                x = spawnX,
                y = 3f + Random.nextFloat() * (viewHeight / 2f - 6f),
                width = 2.4f,
                height = 1.2f,
                wHit = 2.4f * 0.7f,
                hHit = 1.2f * 0.7f,
                vx = -(0.07f + Random.nextFloat() * 0.02f),
                vy = 0f
            )
            HazardType.JET -> hazards += WorldHazard(
                type = HazardType.JET,
                x = spawnX,
                y = (Random.nextFloat() - 0.2f) * (viewHeight / 2f - 3f),
                width = 4.2f,
                height = 1.6f,
                wHit = 4.2f * 0.7f,
                hHit = 1.6f * 0.7f,
                vx = -(0.18f + Random.nextFloat() * 0.06f),
                vy = 0f
            )
            HazardType.HELICOPTER -> hazards += WorldHazard(
                type = HazardType.HELICOPTER,
                x = spawnX,
                y = (Random.nextFloat() - 0.2f) * (viewHeight / 2f - 3f),
                width = 4.2f,
                height = 2.1f,
                wHit = 4.2f * 0.7f,
                hHit = 2.1f * 0.7f,
                vx = -(0.09f + Random.nextFloat() * 0.04f),
                vy = 0f
            )
            HazardType.SPACEX -> spawnThemedDropHazard()
            HazardType.FALLING_STAR -> spawnFallingStar()
        }
    }

    private fun spawnStormMeteor() {
        if (Random.nextFloat() < 0.12f) {
            spawnFallingStar()
            return
        }
        val roll = Random.nextFloat()
        val sc = when {
            roll < 0.62f -> 0.42f + Random.nextFloat() * 0.48f
            roll < 0.88f -> 1.0f + Random.nextFloat() * 0.65f
            else -> 2.0f + Random.nextFloat() * 0.9f
        }
        val w = 1.6f * sc
        hazards += WorldHazard(
            type = HazardType.METEOR,
            x = (Random.nextFloat() - 0.2f) * viewWidth,
            y = viewHeight / 2f + w / 2f,
            width = w,
            height = w,
            wHit = w * 0.7f,
            hHit = w * 0.7f,
            vx = -(0.04f + Random.nextFloat() * 0.06f),
            vy = -(0.06f + Random.nextFloat() * 0.07f),
            rotSpeed = (Random.nextFloat() - 0.5f) * 0.08f,
            scale = sc
        )
    }

    private fun spawnFallingStar() {
        hazards += WorldHazard(
            type = HazardType.FALLING_STAR,
            x = (Random.nextFloat() - 0.25f) * viewWidth,
            y = viewHeight / 2f + 2f,
            width = 1.8f,
            height = 1.8f,
            wHit = 1.8f * 0.62f,
            hHit = 1.8f * 0.62f,
            vx = -(0.11f + Random.nextFloat() * 0.07f),
            vy = -(0.04f + Random.nextFloat() * 0.03f),
            rot = -0.72f,
            rotSpeed = -0.015f,
            scale = 0.6f
        )
    }

    private fun spawnThemedDropHazard() {
        val pool = buildList {
            add(BiomeType.GRASSLAND)
            if (isHazardBiomeUnlocked("DESERT")) add(BiomeType.DESERT)
            if (isHazardBiomeUnlocked("SNOW")) add(BiomeType.SNOW)
            if (isHazardBiomeUnlocked("VOLCANO")) add(BiomeType.VOLCANO)
            if (isHazardBiomeUnlocked("COSMOS")) add(BiomeType.COSMOS)
        }
        val activeVariant = if (selectedHazardMode != "AUTO") {
            BiomeType.entries.firstOrNull { it.id == selectedHazardMode } ?: BiomeType.GRASSLAND
        } else {
            pool.random()
        }

        data class DropSpec(val w: Float, val h: Float, val rotInit: Float, val count: Int, val rotSpd: Float)
        val spec = when (activeVariant) {
            BiomeType.DESERT -> DropSpec(3.4f, 6.8f, 0f, 2, 0f)
            BiomeType.SNOW -> DropSpec(3.6f, 7.6f, 0f, 3, 0f)
            BiomeType.VOLCANO -> DropSpec(4.2f, 4.2f, Random.nextFloat() * PI.toFloat(), 3, 0.03f)
            BiomeType.COSMOS -> DropSpec(6.2f, 6.2f, 0.2f, 2, 0.025f)
            BiomeType.GRASSLAND -> DropSpec(2.4f, 7.2f, PI.toFloat(), 1, 0f)
        }
        val wf = spec.w
        val hf = spec.h
        val cnt = spec.count
        val rInit = spec.rotInit
        val rSpd = spec.rotSpd

        for (s in 0 until cnt) {
            val ox = if (cnt > 1) {
                (s - (cnt - 1) / 2f) * (wf * 1.3f) + (Random.nextFloat() - 0.5f) * 1.5f
            } else {
                (Random.nextFloat() - 0.5f) * (viewWidth - 6f).coerceAtLeast(4f)
            }
            val oy = viewHeight / 2f + 6f + s * 3.5f + Random.nextFloat() * 1.5f
            hazards += WorldHazard(
                type = HazardType.SPACEX,
                x = ox,
                y = oy,
                width = wf,
                height = hf,
                wHit = wf * 0.68f,
                hHit = hf * 0.82f,
                vx = (Random.nextFloat() - 0.5f) * 0.025f,
                vy = -(0.09f + Random.nextFloat() * 0.07f),
                rot = rInit,
                rotSpeed = rSpd,
                scale = 4.2f,
                variantBiome = activeVariant
            )
        }

        val (title, sub) = when (activeVariant) {
            BiomeType.DESERT -> "AWAS! ANGIN TOPAN GURUN!" to "PUSARAN TOPAN DARI ATAS!"
            BiomeType.SNOW -> "AWAS! KRISTAL STALAKTIT ES!" to "POTONGAN ES JATUH TAJAM!"
            BiomeType.VOLCANO -> "AWAS! HUJAN BATU BERAPI!" to "BATU LAHAR PANAS JATUH!"
            BiomeType.COSMOS -> "AWAS! PLANET RAKSASA JATUH!" to "PLANET KOSMIK TURUN!"
            BiomeType.GRASSLAND -> "AWAS! ROKET SPACEX JATUH!" to "ROKET TURUN - MENGHINDAR!"
        }
        showBanner(title, sub, pulsing = true)
        playSfx(SfxType.SIREN)
        triggerScreenShake(0.18f, 0.3f)
    }

    private fun splitMeteor(
        x: Float,
        y: Float,
        parentScale: Float,
        targetList: MutableList<WorldHazard> = hazards
    ) {
        val childScale = max(0.5f, parentScale * 0.55f)
        val w = 1.6f * childScale
        for (s in 0..1) {
            val angle = if (s == 0) PI.toFloat() * 0.75f else PI.toFloat() * 1.15f
            val speed = 0.10f + Random.nextFloat() * 0.04f
            targetList += WorldHazard(
                type = HazardType.METEOR,
                x = x + if (s == 0) -0.2f else 0.2f,
                y = y + if (s == 0) 0.3f else -0.3f,
                width = w,
                height = w,
                wHit = w * 0.7f,
                hHit = w * 0.7f,
                vx = cos(angle) * speed,
                vy = sin(angle) * speed,
                rotSpeed = if (s == 0) 0.08f else -0.08f,
                scale = childScale
            )
        }
        spawnExplosion(x, y, parentScale)
    }

    private fun spawnPowerUp() {
        val r = Random.nextFloat()
        var type = when {
            r < 0.22f -> PowerUpType.CUPCAKE
            r < 0.42f -> PowerUpType.SHIELD
            r < 0.60f -> PowerUpType.SPEED
            r < 0.75f -> PowerUpType.MAGNET
            r < 0.88f -> PowerUpType.SLOWMO
            else -> PowerUpType.HEART
        }
        if (selectedMode == GameMode.HARDCORE && type == PowerUpType.SHIELD) {
            type = if (Random.nextBoolean()) PowerUpType.SLOWMO else PowerUpType.CUPCAKE
        }
        powerUps += WorldPowerUp(
            type = type,
            x = viewWidth / 2f + 3f,
            y = (Random.nextFloat() - 0.2f) * (viewHeight / 2f - 3f)
        )
    }

    private fun spawnCoin(offsetX: Float) {
        val pool = intArrayOf(5, 10, 10, 20, 20, 20, 30)
        val v = pool.random()
        val size = 0.6f + (v / 30f) * 0.5f
        coins += WorldCoin(
            x = viewWidth / 2f + 3f + offsetX,
            y = (Random.nextFloat() - 0.15f) * (viewHeight / 2f - 3f),
            value = v,
            baseSize = size
        )
    }

    // --- PARTICLES & EFFECTS ---
    private fun maxParticlesLimit() = if (_settings.value.particleQualityHigh) 160 else 65

    private fun addParticle(p: WorldParticle) {
        if (particles.size >= maxParticlesLimit()) particles.removeAt(0)
        particles += p
    }

    private fun spawnBirdDashSmoke(x: Float, y: Float) {
        val cols = longArrayOf(0xFF0F380F, 0xFF306230, 0xFF8BAC0F)
        repeat(8) {
            val s = 0.12f + Random.nextFloat() * 0.2f
            addParticle(WorldParticle(x - Random.nextFloat() * 0.5f, y + (Random.nextFloat() - 0.5f) * 0.5f, s, s, cols.random(), -(0.08f + Random.nextFloat() * 0.14f), (Random.nextFloat() - 0.5f) * 0.08f, 0.25f + Random.nextFloat() * 0.25f, 0.5f))
        }
    }

    private fun spawnBirdFlapPuff(x: Float, y: Float) {
        val cols = longArrayOf(0xFF8BAC0F, 0xFF306230, 0xFF9BBC0F)
        repeat(3) {
            val s = 0.07f + Random.nextFloat() * 0.12f
            addParticle(WorldParticle(x - Random.nextFloat() * 0.15f, y + (Random.nextFloat() - 0.5f) * 0.35f, s, s, cols.random(), -(0.04f + Random.nextFloat() * 0.08f), (Random.nextFloat() - 0.5f) * 0.06f, 0.18f + Random.nextFloat() * 0.18f, 0.36f))
        }
    }

    private fun spawnBoostFlame(x: Float, y: Float) {
        val cols = longArrayOf(0xFF9BBC0F, 0xFF8BAC0F, 0xFF306230, 0xFF0F380F)
        addParticle(WorldParticle(x, y, 0.24f + Random.nextFloat() * 0.16f, 0.12f + Random.nextFloat() * 0.1f, cols.random(), -(0.18f + Random.nextFloat() * 0.18f), (Random.nextFloat() - 0.5f) * 0.04f, 0.15f + Random.nextFloat() * 0.18f, 0.33f))
    }

    private fun spawnWindStreak(x: Float, y: Float) {
        addParticle(WorldParticle(x, y, 0.28f, 0.08f, 0xFF306230, -(0.22f + Random.nextFloat() * 0.12f), 0f, 0.12f + Random.nextFloat() * 0.12f, 0.24f))
    }

    private fun spawnThrusterParticle(x: Float, y: Float) {
        val cols = longArrayOf(0xFF0F380F, 0xFF306230, 0xFF8BAC0F, 0xFF9BBC0F)
        val s = 0.15f + Random.nextFloat() * 0.2f
        addParticle(WorldParticle(x, y + (Random.nextFloat() - 0.5f) * 0.2f, s, s, cols.random(), 0.05f + Random.nextFloat() * 0.08f, (Random.nextFloat() - 0.5f) * 0.02f, 0.12f + Random.nextFloat() * 0.15f, 0.27f))
    }

    private fun spawnSmokeParticle(x: Float, y: Float) {
        val cols = longArrayOf(0xFF306230, 0xFF8BAC0F, 0xFF9BBC0F)
        val s = 0.10f + Random.nextFloat() * 0.18f
        addParticle(WorldParticle(x, y + (Random.nextFloat() - 0.5f) * 0.22f, s, s, cols.random(), 0.025f + Random.nextFloat() * 0.045f, (Random.nextFloat() - 0.5f) * 0.018f, 0.35f + Random.nextFloat() * 0.30f, 0.65f))
    }

    private fun spawnSpaceXThruster(x: Float, y: Float) {
        val cols = longArrayOf(0xFF0F380F, 0xFF306230, 0xFF8BAC0F, 0xFF9BBC0F)
        val s = 0.20f + Random.nextFloat() * 0.28f
        addParticle(WorldParticle(x + (Random.nextFloat() - 0.5f) * 0.35f, y, s, s, cols.random(), (Random.nextFloat() - 0.5f) * 0.04f, 0.16f + Random.nextFloat() * 0.18f, 0.18f + Random.nextFloat() * 0.22f, 0.40f))
    }

    private fun spawnFallingStarTrail(x: Float, y: Float) {
        val cols = longArrayOf(0xFFBB2222, 0xFFEE3333, 0xFF5C0000)
        val s = 0.14f + Random.nextFloat() * 0.14f
        addParticle(WorldParticle(x + 0.35f, y + 0.35f, s, s, cols.random(), 0.04f + Random.nextFloat() * 0.05f, 0.04f + Random.nextFloat() * 0.05f, 0.15f + Random.nextFloat() * 0.18f, 0.33f))
    }

    private fun spawnExplosion(x: Float, y: Float, scale: Float) {
        val count = ((if (_settings.value.particleQualityHigh) 10 else 5) * min(scale, 2.0f)).toInt()
        val cols = longArrayOf(0xFF0F380F, 0xFF306230, 0xFF8BAC0F)
        if (scale >= 0.8f) triggerScreenShake(0.22f * min(scale, 2.2f), 0.2f + min(scale * 0.12f, 0.35f))
        repeat(count) {
            val s = (0.15f + Random.nextFloat() * 0.25f) * min(scale, 1.8f)
            val ang = PI.toFloat() * (0.12f + Random.nextFloat() * 0.76f)
            val spd = (0.07f + Random.nextFloat() * 0.18f) * sqrt(scale)
            addParticle(WorldParticle(x, y, s, s, cols.random(), cos(ang) * spd, sin(ang) * spd, 0.35f + Random.nextFloat() * 0.45f, 0.8f, applyGravity = true))
        }
    }

    private fun spawnSpaceXDebris(x: Float, y: Float) {
        val count = if (_settings.value.particleQualityHigh) 36 else 16
        val cols = longArrayOf(0xFF0F380F, 0xFF306230, 0xFF8BAC0F, 0xFF9BBC0F)
        repeat(count) {
            val s = 0.20f + Random.nextFloat() * 0.4f
            val ang = Random.nextFloat() * 2f * PI.toFloat()
            val spd = 0.12f + Random.nextFloat() * 0.25f
            addParticle(WorldParticle(x + (Random.nextFloat() - 0.5f) * 1.5f, y + Random.nextFloat() * 0.5f, s, s, cols.random(), cos(ang) * spd, sin(ang) * spd + 0.08f, 0.5f + Random.nextFloat() * 0.6f, 1.1f, applyGravity = true))
        }
    }

    private fun spawnGroundSplash(x: Float, y: Float) {
        val count = if (_settings.value.particleQualityHigh) 30 else 14
        val cols = longArrayOf(0xFF306230, 0xFF0F380F)
        triggerScreenShake(0.18f, 0.3f)
        repeat(count) {
            val s = 0.15f + Random.nextFloat() * 0.3f
            val ang = PI.toFloat() * (0.2f + Random.nextFloat() * 0.6f)
            val spd = 0.08f + Random.nextFloat() * 0.22f
            addParticle(WorldParticle(x, y, s, s, cols.random(), cos(ang) * spd, sin(ang) * spd + 0.04f, 0.4f + Random.nextFloat() * 0.5f, 0.9f, applyGravity = true))
        }
    }

    private fun updateParticles(delta: Float) {
        val groundY = -viewHeight / 2f + 0.3f
        val iter = particles.listIterator()
        while (iter.hasNext()) {
            val p = iter.next()
            p.life -= delta
            p.x += p.vx
            p.y += p.vy
            if (p.applyGravity) p.vy -= 0.009f
            p.rot += p.rotSpeed
            if (p.life <= 0f || p.y < groundY || abs(p.x) > viewWidth / 2f + 6f) {
                iter.remove()
            }
        }
    }

    private fun addCrater(screenX: Float, groundY: Float, scale: Float) {
        craters += WorldCrater(worldX = screenX + terrainOffset, y = groundY - 0.15f, scale = min(scale, 2.5f))
    }

    private fun updateCraters(delta: Float) {
        val iter = craters.listIterator()
        while (iter.hasNext()) {
            val c = iter.next()
            c.life -= delta
            val sx = c.worldX - terrainOffset
            if (c.life <= 0f || sx < -viewWidth / 2f - 5f) iter.remove()
        }
    }

    private fun updateStars() {
        for (s in stars) {
            s.x -= s.speed
            if (s.x < -viewWidth / 2f - 2f) {
                s.x = viewWidth / 2f + 2f
                s.y = (Random.nextFloat() - 0.5f) * viewHeight
            }
        }
    }

    private fun updateWeather(delta: Float) {
        if (activeWeather == WeatherMode.RAIN) {
            for (r in rainDrops) {
                r.y -= r.speedY
                r.x -= r.speedX
                if (r.y < -viewHeight / 2f - 2f) {
                    r.y = viewHeight / 2f + 2f
                    r.x = (Random.nextFloat() - 0.5f) * (viewWidth + 10f)
                }
            }
            lightningTimer += delta
            if (lightningTimer > 3.5f + Random.nextFloat() * 3.5f) {
                lightningTimer = 0f
                lightningFlashTimer = 0.10f
                lightningX = (Random.nextFloat() - 0.5f) * (viewWidth - 4f).coerceAtLeast(2f)
                lightningFlip = Random.nextBoolean()
                playSfx(SfxType.THUNDER)
            }
            if (lightningFlashTimer > 0f) {
                lightningFlashTimer = (lightningFlashTimer - delta).coerceAtLeast(0f)
            }
        } else if (activeWeather == WeatherMode.SNOW) {
            for (s in snowDrops) {
                s.y -= s.speedY
                s.x -= sin(totalTimeSec * s.driftFreq + s.seed) * s.driftAmp + 0.02f
                if (s.y < -viewHeight / 2f - 2f) {
                    s.y = viewHeight / 2f + 2f
                    s.x = (Random.nextFloat() - 0.5f) * (viewWidth + 10f)
                }
            }
        }
    }

    private fun triggerScreenShake(intensity: Float, duration: Float) {
        shakeIntensity = intensity
        shakeDuration = duration
        shakeTimer = duration
    }

    private fun updateShake(delta: Float) {
        if (shakeTimer > 0f) {
            shakeTimer = (shakeTimer - delta).coerceAtLeast(0f)
            val factor = shakeTimer / shakeDuration.coerceAtLeast(0.01f)
            cameraShakeX = (Random.nextFloat() - 0.5f) * shakeIntensity * factor
            cameraShakeY = (Random.nextFloat() - 0.5f) * shakeIntensity * factor
        } else {
            cameraShakeX = 0f
            cameraShakeY = 0f
        }
    }

    // --- TERRAIN & HELPERS ---
    fun getTerrainHeight(x: Float): Float {
        val stageScale = min(1.0f, (currentStage - 1) / 8.0f)
        val effDiff = max(terrainDifficulty, stageScale)

        val longRange = sin(x * 0.055f + 0.7f) * (0.5f + effDiff * 1.2f)
        var rollingHills = (sin(x * 0.14f) * 0.85f + cos(x * 0.095f + 1.8f) * 0.65f) * (0.3f + effDiff * 0.9f)
        var smallDetails = (sin(x * 0.34f + 0.4f) * 0.24f + cos(x * 0.52f) * 0.14f) * (0.2f + effDiff * 1.1f)
        val mountainWave = (sin(x * 0.027f - 1.1f) + 1f) * 0.5f
        var mountainRange = mountainWave.pow(3) * (0.2f + effDiff * 2.8f)
        var baseHeight = 1.6f + effDiff * 1.8f

        if (currentBiome == BiomeType.DESERT) {
            rollingHills += sin(x * 0.075f + 2.4f) * 0.95f
            smallDetails *= 0.35f
            mountainRange *= 0.65f
            baseHeight += 0.35f
        } else if (currentBiome == BiomeType.SNOW) {
            rollingHills *= 0.7f
            smallDetails *= 0.55f
            mountainRange *= 1.3f
            baseHeight += 0.65f
        }

        var calc = baseHeight + longRange + rollingHills + smallDetails + mountainRange
        if (isStageTransitioning) {
            calc = 1.2f + (calc - 1.2f) * 0.15f
        }
        return calc.coerceIn(0.6f, 7.6f)
    }

    private fun getBiomeForStage(stage: Int): BiomeType = when (stage) {
        2 -> BiomeType.DESERT
        3 -> BiomeType.SNOW
        4 -> BiomeType.VOLCANO
        in 5..9 -> BiomeType.COSMOS
        else -> BiomeType.GRASSLAND
    }

    private fun getStageLimit(stage: Int): Int = stage.coerceIn(1, 9) * 1000

    private fun aabbHit(ax: Float, ay: Float, aw: Float, ah: Float, bx: Float, by: Float, bw: Float, bh: Float): Boolean {
        return abs(ax - bx) * 2f < (aw + bw) && abs(ay - by) * 2f < (ah + bh)
    }

    private fun addCoinPopup(wx: Float, wy: Float, text: String, isBig: Boolean) {
        val list = _coinPopups.value.toMutableList()
        list += CoinPopup(popupIdCounter++, wx, wy, text, isBig, 0f)
        _coinPopups.value = list
    }

    private fun updateCoinPopups(delta: Float) {
        val cur = _coinPopups.value
        if (cur.isEmpty()) return
        val next = cur.mapNotNull { p ->
            val newAge = p.age + delta
            if (newAge >= 1.25f) null else p.copy(age = newAge)
        }
        _coinPopups.value = next
    }

    private fun unlockAchievement(id: String) {
        val cur = _unlockedAchievements.value
        if (cur.contains(id)) return
        val badge: AchievementBadge = AchievementCatalog.badges.firstOrNull { it.id == id } ?: return
        val next = cur + id
        _unlockedAchievements.value = next
        storage.saveUnlockedAchievements(next)
        playSfx(SfxType.ACHIEVEMENT)
        toastClearJob?.cancel()
        _hudState.update { it.copy(achievementToast = badge) }
        toastClearJob = viewModelScope.launch {
            delay(3000)
            _hudState.update { it.copy(achievementToast = null) }
        }
    }

    private fun showBanner(title: String, sub: String, pulsing: Boolean) {
        bannerClearJob?.cancel()
        _hudState.update { it.copy(bannerAlert = BannerAlert(title, sub, pulsing)) }
        bannerClearJob = viewModelScope.launch {
            delay(2600)
            if (!isStageTransitioning) {
                _hudState.update { it.copy(bannerAlert = null) }
            }
        }
    }

    private fun showHeartEffect(text: String) {
        heartClearJob?.cancel()
        _hudState.update { it.copy(heartPulseText = text) }
        heartClearJob = viewModelScope.launch {
            delay(800)
            _hudState.update { it.copy(heartPulseText = null) }
        }
    }

    private fun triggerBossBattle(stage: Int) {
        val type = when (stage) {
            3 -> BossType.FROST_TITAN
            6 -> BossType.CYBER_MOTHERSHIP
            else -> BossType.VOID_DRAGON
        }
        val (w, h) = when (type) {
            BossType.FROST_TITAN -> 4.2f to 4.2f
            BossType.CYBER_MOTHERSHIP -> 4.8f to 3.2f
            BossType.VOID_DRAGON -> 4.8f to 4.2f
        }
        hazards.clear()
        bossProjectiles.clear()
        playerShots.clear()
        isMeteorStorm = false
        stormTimer = 0f
        bossSurvivalTimer = 0f
        cupcakeEnergy = max(cupcakeEnergy, 60f)

        activeBoss = WorldBoss(
            type = type,
            x = viewWidth / 2f + 4f,
            y = 1.5f,
            width = w,
            height = h,
            wHit = w * 0.78f,
            hHit = h * 0.78f,
            hp = type.maxHp,
            maxHp = type.maxHp
        )
        playSfx(SfxType.SIREN)
        triggerScreenShake(0.25f, 0.5f)
        vibrate(60)
        showBanner("BOSS WARNING! ${type.title}", "${type.subtitle} - TEKAN FIRE!", pulsing = true)
        syncHud()
    }

    private fun stepBossBattle(delta: Float, speedMultiplier: Float) {
        val boss = activeBoss ?: return
        bossSurvivalTimer += delta
        if (boss.hitFlashTimer > 0f) boss.hitFlashTimer = (boss.hitFlashTimer - delta).coerceAtLeast(0f)

        // Entry & Patrol movement
        val targetX = (viewWidth * 0.26f).coerceAtLeast(2.0f)
        if (!boss.enterComplete) {
            boss.x -= delta * 5.2f
            if (boss.x <= targetX) {
                boss.x = targetX
                boss.enterComplete = true
            }
        } else {
            boss.x = targetX + sin(totalTimeSec * 1.4f) * 0.55f
            val freq = if (boss.phase == 2) 2.2f else 1.4f
            boss.y = 1.2f + sin(totalTimeSec * freq) * 3.8f
        }

        // Boss Attack Pattern
        if (boss.enterComplete) {
            boss.attackTimer -= delta
            val interval = when {
                boss.phase == 2 -> 1.15f
                boss.type == BossType.VOID_DRAGON -> 1.35f
                else -> 1.65f
            }
            if (boss.attackTimer <= 0f) {
                boss.attackTimer = interval
                spawnBossAttack(boss)
            }
        }

        // Update Player Cupcake Shots
        val shotIter = playerShots.listIterator()
        while (shotIter.hasNext()) {
            val s = shotIter.next()
            s.x += s.vx * delta * 60f
            s.y += s.vy * delta * 60f
            if (aabbHit(s.x, s.y, 0.7f, 0.4f, boss.x, boss.y, boss.wHit, boss.hHit)) {
                shotIter.remove()
                boss.hp = (boss.hp - s.damage).coerceAtLeast(0)
                boss.hitFlashTimer = 0.09f
                score += 15
                playSfx(SfxType.SCORE)
                spawnExplosion(s.x, s.y, 0.65f)
                if (boss.hp > 0 && boss.phase == 1 && boss.hp <= boss.maxHp / 2) {
                    boss.phase = 2
                    playSfx(SfxType.SIREN)
                    showBanner("${boss.type.title} ENRAGED!", "SERANGAN FASE 2!", pulsing = true)
                }
                if (boss.hp <= 0) {
                    handleBossCleared(boss, defeated = true)
                    return
                }
                continue
            }
            if (s.x > viewWidth / 2f + 3f) shotIter.remove()
        }

        // Update Boss Projectiles
        val orbIter = bossProjectiles.listIterator()
        while (orbIter.hasNext()) {
            val orb = orbIter.next()
            val slowScale = if (slowMoTimer > 0f) 0.5f else 1.0f
            orb.x += orb.vx * slowScale * delta * 60f
            orb.y += orb.vy * slowScale * delta * 60f
            orb.rot += delta * 5f

            if (aabbHit(birdX, birdY, 0.85f, 0.85f, orb.x, orb.y, orb.size * 0.7f, orb.size * 0.7f)) {
                orbIter.remove()
                spawnExplosion(orb.x, orb.y, 0.8f)
                handleDamage()
                if (_hudState.value.screen != GameScreen.PLAYING) return
                continue
            }
            if (orb.x < -viewWidth / 2f - 3f || abs(orb.y) > viewHeight / 2f + 3f) {
                orbIter.remove()
            }
        }

        // Bird body collision with Boss
        if (aabbHit(birdX, birdY, 0.9f, 0.9f, boss.x, boss.y, boss.wHit, boss.hHit)) {
            handleDamage()
            if (_hudState.value.screen != GameScreen.PLAYING) return
        }

        // Survival fallback (70 seconds)
        if (bossSurvivalTimer >= 70f) {
            handleBossCleared(boss, defeated = false)
        }
    }

    private fun spawnBossAttack(boss: WorldBoss) {
        val baseAngle = atan2(birdY - boss.y, birdX - boss.x)
        val spd = when (boss.type) {
            BossType.FROST_TITAN -> 0.14f
            BossType.CYBER_MOTHERSHIP -> 0.17f
            BossType.VOID_DRAGON -> 0.19f
        } + (if (boss.phase == 2) 0.03f else 0f)

        val spreads = if (boss.phase == 2) listOf(-0.28f, 0f, 0.28f) else listOf(-0.14f, 0.14f)
        for (offset in spreads) {
            val ang = baseAngle + offset
            bossProjectiles += BossProjectile(
                x = boss.x - boss.width * 0.35f,
                y = boss.y,
                vx = cos(ang) * spd,
                vy = sin(ang) * spd,
                size = if (boss.type == BossType.VOID_DRAGON) 1.1f else 0.95f
            )
        }
        playSfx(SfxType.UFO_CHARGE)
    }

    private fun handleBossCleared(boss: WorldBoss, defeated: Boolean) {
        val stageCleared = currentStage
        bossDefeatedStages.add(stageCleared)
        activeBoss = null
        bossProjectiles.clear()
        playerShots.clear()

        val mult = if (defeated) 1f else 0.5f
        val bonusCoins = (boss.type.rewardCoins * mult).toInt().coerceAtLeast(10)
        val bonusScore = (boss.type.rewardScore * mult * selectedMode.scoreMultiplier).toInt()
        coinsCollectedRun += bonusCoins
        score += bonusScore

        spawnSpaceXDebris(boss.x, boss.y)
        playSfx(SfxType.ACHIEVEMENT)
        triggerScreenShake(0.45f, 0.65f)
        vibrate(80)
        addCoinPopup(boss.x, boss.y, "+$$bonusCoins", true)
        if (defeated) unlockAchievement("boss_slayer")

        if (stageCleared < 9) {
            triggerStageTransition(stageCleared + 1)
        } else {
            showBanner(
                title = if (defeated) "FINAL BOSS DIKALAHKAN!" else "BOSS MUNDUR!",
                sub = "+$bonusScore PTS & +$$bonusCoins KOIN | ENDLESS OVERDRIVE!",
                pulsing = true
            )
            syncHud()
        }
    }

    private fun syncHud() {
        val b = activeBoss
        _hudState.update {
            it.copy(
                score = score,
                distance = distanceFloat.toInt(),
                lives = lives,
                maxLives = maxLives,
                cupcakeEnergy = cupcakeEnergy,
                hasShield = hasShield,
                boostSec = kotlin.math.ceil(speedBoostTimer).toInt(),
                slowMoSec = kotlin.math.ceil(slowMoTimer).toInt(),
                magnetSec = kotlin.math.ceil(magnetTimer).toInt(),
                coinBankProgress = coinBankProgress,
                secondChanceUsed = secondChanceUsed,
                isMeteorStorm = isMeteorStorm,
                stormSec = kotlin.math.ceil(stormTimer).toInt(),
                dashCharges = dashCharges,
                dashCooldownSec = kotlin.math.ceil(dashCooldownTimer).toInt(),
                isDashActive = dashVisualTimer > 0f,
                currentStage = currentStage,
                activeWeatherLabel = activeWeather.label,
                isPaused = isPaused,
                bossActive = b != null,
                bossName = b?.type?.title ?: "",
                bossHp = b?.hp ?: 0,
                bossMaxHp = b?.maxHp ?: 1,
                bossPhase = b?.phase ?: 1
            )
        }
    }

    private fun clearWorldObjects() {
        hazards.clear()
        powerUps.clear()
        coins.clear()
        particles.clear()
        craters.clear()
        playerShots.clear()
        bossProjectiles.clear()
    }

    private fun playSfx(type: SfxType) = audio.playSfx(type)

    private fun vibrate(ms: Long) {
        if (!_settings.value.hapticsEnabled) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(ms)
            }
        } catch (_: Exception) {
        }
    }

    fun onAppPause() {
        if (_hudState.value.screen == GameScreen.PLAYING && !isPaused) {
            pauseGame()
        } else {
            audio.stopBgm()
        }
        audio.stopPreview()
    }

    fun onAppResume() {
        if (_settings.value.bgmEnabled &&
            ((_hudState.value.screen == GameScreen.PLAYING && !isPaused) ||
                _hudState.value.screen == GameScreen.INTRO_CINEMATIC)
        ) {
            audio.startBgm()
        }
    }

    override fun onCleared() {
        super.onCleared()
        gameLoopJob?.cancel()
        audio.release()
    }
}
