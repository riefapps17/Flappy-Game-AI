package com.example.model

enum class GameScreen {
    SPLASH,
    NARRATIVE,
    INTRO_CINEMATIC,
    PROFILES,
    MENU,
    PLAYING,
    DYING,
    GAMEOVER
}

enum class GameMode(val label: String, val baseSpeed: Float, val gravity: Float, val flapImpulse: Float, val scoreMultiplier: Int, val startLives: Int) {
    NORMAL("NORMAL", 0.85f, -0.013f, 0.30f, 1, 4),
    HARDCORE("HARDCORE", 1.35f, -0.019f, 0.35f, 2, 3),
    INSANE("INSANE", 1.85f, -0.024f, 0.38f, 3, 3)
}

enum class WeatherMode(val label: String, val multiplier: Float, val description: String) {
    CLEAR("CLEAR", 1.0f, "Cerah tanpa bonus skor"),
    RAIN("RAIN", 1.2f, "Hujan deras & petir berbahaya"),
    SNOW("SNOW", 1.3f, "Salju turun & jarak pandang menantang"),
    STORM("STORM", 2.0f, "Badai meteor terus-menerus! x2 Skor"),
    AUTO("AUTO", 1.0f, "Cuaca berubah dinamis sesuai medan")
}

enum class BiomeType(
    val id: String,
    val title: String,
    val terrainHex: Long,
    val skyHex: Long,
    val starHex: Long,
    val meteorMult: Float
) {
    GRASSLAND("GRASSLAND", "GRASSLAND", 0xFF0F380FL, 0xFF9BBC0FL, 0xFF306230L, 1.0f),
    DESERT("DESERT", "DESERT", 0xFF7A6030L, 0xFFE8D8A8L, 0xFFC5B078L, 1.0f),
    SNOW("SNOW", "SNOW", 0xFF2E5A8AL, 0xFFC8E6FFL, 0xFF8AC0F0L, 1.0f),
    VOLCANO("VOLCANO", "VOLCANO", 0xFF3A0A0AL, 0xFF5A1818L, 0xFFFF6633L, 1.6f),
    COSMOS("COSMOS", "COSMOS", 0xFF1A1A2EL, 0xFF251C4AL, 0xFFFFFFFFL, 1.15f)
}

enum class BirdSkin(val id: String, val title: String, val cost: Int) {
    CLASSIC("CLASSIC", "CLASSIC", 0),
    DUCK("DUCK", "BEBEK", 0),
    ROBO("ROBO", "ROBO", 0),
    EAGLE("EAGLE", "ELANG", 150),
    PENGU("PENGU", "PINGUIN", 250),
    BAT("BAT", "BAT", 350),
    GOLD("GOLD", "GOLD", 500),
    NINJA("NINJA", "NINJA", 1500),
    DRAGON("DRAGON", "NAGA", 2500)
}

enum class HazardType {
    ROCKET,
    METEOR,
    AIRPLANE,
    UFO,
    JET,
    HELICOPTER,
    SPACEX,
    FALLING_STAR
}

enum class PowerUpType(val label: String) {
    CUPCAKE("ROTI"),
    SHIELD("SHIELD"),
    SPEED("SPEED"),
    SLOWMO("SLOW"),
    MAGNET("MAGNET"),
    HEART("HATI")
}

enum class BossType(
    val title: String,
    val subtitle: String,
    val maxHp: Int,
    val rewardCoins: Int,
    val rewardScore: Int
) {
    FROST_TITAN("FROST TITAN", "PENJAGA KUTUB STAGE 3", 18, 80, 300),
    CYBER_MOTHERSHIP("CYBER MOTHERSHIP", "ARMADA COSMOS STAGE 6", 28, 150, 600),
    VOID_DRAGON("VOID DRAGON CORE", "PENGUASA SINGULARITAS STAGE 9", 40, 250, 1000)
}

data class PilotProfile(
    val id: String,
    val name: String,
    val registeredAt: String,
    val totalPlays: Int = 0,
    val bestScore: Int = 0,
    val bestDistance: Int = 0,
    val lastMode: String = "NORMAL"
)

data class RankInfo(
    val level: Int,
    val title: String,
    val currentXp: Int,
    val nextLevelXp: Int,
    val prevLevelXp: Int,
    val percent: Int
)

object RankSystem {
    private val levels = listOf(
        1 to ("ROOKIE" to 0),
        2 to ("CADET" to 200),
        3 to ("PILOT" to 500),
        4 to ("WINGS" to 900),
        5 to ("AVIATOR" to 1500),
        6 to ("ACE" to 2500),
        7 to ("VETERAN" to 4000),
        8 to ("ELITE" to 7000),
        9 to ("LEGEND" to 12000),
        10 to ("SKY GOD" to 20000)
    )

    fun compute(xp: Int): RankInfo {
        for (i in levels.indices.reversed()) {
            val (lvl, pair) = levels[i]
            val (title, reqXp) = pair
            if (xp >= reqXp) {
                val nextXp = if (i < levels.lastIndex) levels[i + 1].second.second else levels.last().second.second
                val range = nextXp - reqXp
                val pct = if (range > 0) (((xp - reqXp).toFloat() / range) * 100f).toInt().coerceIn(0, 100) else 100
                return RankInfo(lvl, title, xp, nextXp, reqXp, pct)
            }
        }
        return RankInfo(1, "ROOKIE", xp, 200, 0, 0)
    }
}

data class LeaderboardEntry(
    val playerId: String,
    val name: String,
    val distance: Int,
    val score: Int,
    val date: String,
    val mode: String
)

data class ShopItem(
    val id: String,
    val name: String,
    val desc: String,
    val cost: Int,
    val max: Int,
    val type: String,
    val unlockId: String = ""
)

object ShopCatalog {
    val items = listOf(
        ShopItem("skin_eagle", "EAGLE BIRD", "Skin elang berjambul tajam", 150, 1, "skin", "EAGLE"),
        ShopItem("skin_pengu", "PENGU BIRD", "Skin pinguin tuxedo kutub", 250, 1, "skin", "PENGU"),
        ShopItem("skin_bat", "BAT BIRD", "Skin kelelawar malam", 350, 1, "skin", "BAT"),
        ShopItem("skin_gold", "GOLD BIRD", "Skin burung emas sultan", 500, 1, "skin", "GOLD"),
        ShopItem("skin_ninja", "NINJA BIRD", "Skin burung ninja stealth", 1500, 1, "skin", "NINJA"),
        ShopItem("skin_dragon", "ULAR NAGA", "Skin naga legendaris bertanduk", 2500, 1, "skin", "DRAGON"),
        ShopItem("biome_desert", "RINTANGAN ANGIN TOPAN", "Buka 2 angin topan gurun beriringan", 200, 1, "biome", "DESERT"),
        ShopItem("biome_snow", "RINTANGAN STALAKTIT ES", "Buka 3 klaster stalaktit es raksasa", 400, 1, "biome", "SNOW"),
        ShopItem("biome_volcano", "RINTANGAN BATU LAHAR", "Buka 3 hujan batu berapi beriringan", 700, 1, "biome", "VOLCANO"),
        ShopItem("biome_cosmos", "RINTANGAN PLANET RAKSASA", "Buka 2 planet kosmik beriringan", 1200, 1, "biome", "COSMOS"),
        ShopItem("extra_life", "REINFORCED HULL", "+1 Nyawa awal per level", 300, 3, "upgrade"),
        ShopItem("magnet_time", "STRONG MAGNET", "Durasi magnet +2 detik per level", 250, 5, "upgrade"),
        ShopItem("coin_multiplier", "COIN BONUS", "+10% koin per penerbangan", 400, 5, "upgrade"),
        ShopItem("boost_time", "JET FUEL", "Durasi boost +1 detik per level", 350, 5, "upgrade"),
        ShopItem("shield_start", "AUTO SHIELD", "Mulai terbang dengan shield aktif", 600, 1, "upgrade")
    )
}

data class AchievementBadge(
    val id: String,
    val title: String,
    val desc: String
)

object AchievementCatalog {
    val badges = listOf(
        AchievementBadge("first_flight", "ROOKIE PILOT", "Selesaikan penerbangan pertamamu"),
        AchievementBadge("shield_up", "DEFLECTOR ON", "Ambil powerup Shield"),
        AchievementBadge("speed_boost", "HYPERDRIVE", "Aktifkan Speed Boost"),
        AchievementBadge("dist_100", "100 METERS", "Terbang sejauh 100 meter"),
        AchievementBadge("dist_500", "MILE HIGH", "Terbang sejauh 500 meter"),
        AchievementBadge("score_50", "ACE FLIER", "Capai skor 50 poin"),
        AchievementBadge("score_100", "LEGENDARY", "Capai skor 100 poin"),
        AchievementBadge("hardcore_win", "HARDCORE VET", "Skor 30+ di Mode Hardcore"),
        AchievementBadge("insane_win", "INSANE AVIATOR", "Skor 30+ di Mode Insane"),
        AchievementBadge("boss_slayer", "BOSS SLAYER", "Kalahkan Boss Akhir Bioma")
    )
}

data class AppSettings(
    val sfxEnabled: Boolean = true,
    val bgmEnabled: Boolean = true,
    val masterVolume: Float = 0.8f,
    val hapticsEnabled: Boolean = true,
    val shadowsEnabled: Boolean = true,
    val glowEnabled: Boolean = true,
    val crtScanlines: Boolean = false,
    val particleQualityHigh: Boolean = true,
    val fpsCap: Int = 60,
    val birdSkin: String = "CLASSIC",
    val paletteId: String = "ORIGINAL",
    val retroUltimate: Boolean = false,
    val melodyPresetId: String = "mario_overworld"
)

data class CoinPopup(
    val id: Long,
    val worldX: Float,
    val worldY: Float,
    val text: String,
    val isBig: Boolean,
    val age: Float = 0f
)

data class BannerAlert(
    val title: String,
    val subtitle: String,
    val isPulsing: Boolean = false
)

data class HudState(
    val screen: GameScreen = GameScreen.SPLASH,
    val score: Int = 0,
    val distance: Int = 0,
    val cumulativeDistance: Int = 0,
    val highScore: Int = 0,
    val lives: Int = 4,
    val maxLives: Int = 5,
    val cupcakeEnergy: Float = 100f,
    val hasShield: Boolean = false,
    val boostSec: Int = 0,
    val slowMoSec: Int = 0,
    val magnetSec: Int = 0,
    val coinBankProgress: Int = 0,
    val secondChanceUsed: Boolean = false,
    val isMeteorStorm: Boolean = false,
    val stormSec: Int = 0,
    val dashCharges: Int = 3,
    val maxDashCharges: Int = 3,
    val dashCooldownSec: Int = 0,
    val isDashActive: Boolean = false,
    val currentStage: Int = 1,
    val isStageTransitioning: Boolean = false,
    val stageTransitionDoubleTapHint: Boolean = false,
    val activeWeatherLabel: String = "CLEAR",
    val activeWeatherMult: Float = 1.0f,
    val selectedMode: GameMode = GameMode.NORMAL,
    val selectedWeather: WeatherMode = WeatherMode.AUTO,
    val selectedHazardMode: String = "AUTO",
    val startingStage: Int = 1,
    val maxStageUnlocked: Int = 1,
    val playerCoins: Int = 0,
    val runCoinsEarned: Int = 0,
    val runXpGained: Int = 0,
    val activePilotName: String = "PILOT",
    val activePilotId: String = "",
    val rankInfo: RankInfo = RankSystem.compute(0),
    val bannerAlert: BannerAlert? = null,
    val achievementToast: AchievementBadge? = null,
    val heartPulseText: String? = null,
    val isPaused: Boolean = false,
    val bossActive: Boolean = false,
    val bossName: String = "",
    val bossHp: Int = 0,
    val bossMaxHp: Int = 1,
    val bossPhase: Int = 1,
    val bootFlashActive: Boolean = false,
    val splashProgress: Float = 0f,
    val splashStatus: String = "BOOTING SYSTEM...",
    val narrativeText: String = "",
    val introShowGameOver: Boolean = false
)
