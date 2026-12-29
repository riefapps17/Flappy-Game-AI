package com.example.data

import android.content.Context
import com.example.model.AppSettings
import com.example.model.PilotProfile
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

class GameStorage(context: Context) {
    private val prefs = context.getSharedPreferences("burung_flappy_prefs", Context.MODE_PRIVATE)

    fun getHighScore(): Int = prefs.getInt("high_score", 0)
    fun saveHighScore(score: Int) {
        prefs.edit().putInt("high_score", score).apply()
    }

    fun getCoins(): Int = prefs.getInt("coins", 0)
    fun saveCoins(coins: Int) {
        prefs.edit().putInt("coins", coins.coerceAtLeast(0)).apply()
    }

    fun getMaxStage(): Int = prefs.getInt("max_stage", 1).coerceIn(1, 9)
    fun saveMaxStage(stage: Int) {
        prefs.edit().putInt("max_stage", stage.coerceIn(1, 9)).apply()
    }

    fun getSelectedWeather(): String = prefs.getString("selected_weather", "AUTO") ?: "AUTO"
    fun saveSelectedWeather(weather: String) {
        prefs.edit().putString("selected_weather", weather).apply()
    }

    fun getSelectedHazardMode(): String = prefs.getString("selected_hazard_mode", "AUTO") ?: "AUTO"
    fun saveSelectedHazardMode(mode: String) {
        prefs.edit().putString("selected_hazard_mode", mode).apply()
    }

    fun getUnlockedAchievements(): Set<String> {
        return prefs.getStringSet("achievements", emptySet())?.toSet() ?: emptySet()
    }

    fun saveUnlockedAchievements(ids: Set<String>) {
        prefs.edit().putStringSet("achievements", ids).apply()
    }

    fun getShopInventory(): Map<String, Int> {
        val raw = prefs.getString("shop_inventory", "{}") ?: "{}"
        return try {
            val json = JSONObject(raw)
            buildMap {
                val keys = json.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    put(k, json.optInt(k, 0))
                }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun saveShopInventory(inv: Map<String, Int>) {
        val json = JSONObject()
        inv.forEach { (k, v) -> json.put(k, v) }
        prefs.edit().putString("shop_inventory", json.toString()).apply()
    }

    fun getSettings(): AppSettings {
        val raw = prefs.getString("app_settings", null) ?: return AppSettings()
        return try {
            val j = JSONObject(raw)
            AppSettings(
                sfxEnabled = j.optBoolean("sfxEnabled", true),
                bgmEnabled = j.optBoolean("bgmEnabled", true),
                masterVolume = j.optDouble("masterVolume", 0.8).toFloat().coerceIn(0f, 1f),
                hapticsEnabled = j.optBoolean("hapticsEnabled", true),
                shadowsEnabled = j.optBoolean("shadowsEnabled", true),
                glowEnabled = j.optBoolean("glowEnabled", true),
                crtScanlines = j.optBoolean("crtScanlines", false),
                particleQualityHigh = j.optBoolean("particleQualityHigh", true),
                fpsCap = j.optInt("fpsCap", 60),
                birdSkin = j.optString("birdSkin", "CLASSIC"),
                paletteId = j.optString("paletteId", "ORIGINAL"),
                retroUltimate = j.optBoolean("retroUltimate", false),
                melodyPresetId = j.optString("melodyPresetId", "mario_overworld")
            )
        } catch (_: Exception) {
            AppSettings()
        }
    }

    fun saveSettings(s: AppSettings) {
        val j = JSONObject().apply {
            put("sfxEnabled", s.sfxEnabled)
            put("bgmEnabled", s.bgmEnabled)
            put("masterVolume", s.masterVolume.toDouble())
            put("hapticsEnabled", s.hapticsEnabled)
            put("shadowsEnabled", s.shadowsEnabled)
            put("glowEnabled", s.glowEnabled)
            put("crtScanlines", s.crtScanlines)
            put("particleQualityHigh", s.particleQualityHigh)
            put("fpsCap", s.fpsCap)
            put("birdSkin", s.birdSkin)
            put("paletteId", s.paletteId)
            put("retroUltimate", s.retroUltimate)
            put("melodyPresetId", s.melodyPresetId)
        }
        prefs.edit().putString("app_settings", j.toString()).apply()
    }

    fun generatePlayerId(): String {
        val rand = UUID.randomUUID().toString().replace("-", "").take(6).uppercase()
        val time = System.currentTimeMillis().toString(36).uppercase()
        return "PILOT_${rand}_$time"
    }

    fun getProfiles(): List<PilotProfile> {
        val raw = prefs.getString("pilot_profiles", null)
        if (raw.isNullOrBlank()) {
            val defaultProfile = PilotProfile(
                id = generatePlayerId(),
                name = "PILOT",
                registeredAt = java.time.Instant.now().toString()
            )
            saveProfiles(listOf(defaultProfile))
            setActiveProfileIndex(0)
            return listOf(defaultProfile)
        }
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        PilotProfile(
                            id = o.optString("id", generatePlayerId()),
                            name = o.optString("name", "PILOT"),
                            registeredAt = o.optString("registeredAt", ""),
                            totalPlays = o.optInt("totalPlays", 0),
                            bestScore = o.optInt("bestScore", 0),
                            bestDistance = o.optInt("bestDistance", 0),
                            lastMode = o.optString("lastMode", "NORMAL")
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveProfiles(profiles: List<PilotProfile>) {
        val arr = JSONArray()
        profiles.forEach { p ->
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("name", p.name)
                    put("registeredAt", p.registeredAt)
                    put("totalPlays", p.totalPlays)
                    put("bestScore", p.bestScore)
                    put("bestDistance", p.bestDistance)
                    put("lastMode", p.lastMode)
                }
            )
        }
        prefs.edit().putString("pilot_profiles", arr.toString()).apply()
    }

    fun getActiveProfileIndex(): Int = prefs.getInt("active_profile_idx", 0).coerceAtLeast(0)
    fun setActiveProfileIndex(idx: Int) {
        prefs.edit().putInt("active_profile_idx", idx.coerceAtLeast(0)).apply()
    }

    fun getLocalXp(pilotId: String): Int = prefs.getInt("xp_$pilotId", 0)
    fun saveLocalXp(pilotId: String, xp: Int) {
        prefs.edit().putInt("xp_$pilotId", xp.coerceAtLeast(0)).apply()
    }
}
