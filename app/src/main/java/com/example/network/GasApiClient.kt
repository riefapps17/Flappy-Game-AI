package com.example.network

import com.example.model.LeaderboardEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class RegisteredPlayerData(
    val playerId: String,
    val playerName: String,
    val maxStage: Int,
    val coins: Int
)

data class PilotXpData(
    val playerId: String,
    val xp: Int,
    val totalFlights: Int,
    val bestRunScore: Int,
    val bestRunDistance: Int
)

class GasApiClient {
    companion object {
        const val SCRIPT_URL =
            "https://script.google.com/macros/s/AKfycbzg8kg0QPRC29rmS2Vj2oOpZgiDUAli_S-_46wY7fmEbF8FV5_9bk_st4qUWsto4QmU/exec"
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private val mediaType = "text/plain;charset=utf-8".toMediaType()

    private suspend fun postAction(action: String, payload: List<Any>): Result<JSONObject> =
        withContext(Dispatchers.IO) {
            try {
                val jsonPayload = JSONArray()
                for (item in payload) {
                    jsonPayload.put(item)
                }
                val bodyJson = JSONObject().apply {
                    put("action", action)
                    put("payload", jsonPayload)
                }
                val req = Request.Builder()
                    .url(SCRIPT_URL)
                    .post(bodyJson.toString().toRequestBody(mediaType))
                    .build()

                client.newCall(req).execute().use { resp ->
                    val raw = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful || raw.isBlank()) {
                        return@withContext Result.failure(IllegalStateException("HTTP ${resp.code}"))
                    }
                    val parsed = JSONObject(raw)
                    Result.success(parsed)
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun registerPlayer(playerId: String, playerName: String): Result<RegisteredPlayerData> {
        return postAction("registerPlayer", listOf(playerId, playerName)).mapCatching { json ->
            if (!json.optBoolean("ok", false)) error(json.optString("message", "Register failed"))
            val data = json.getJSONObject("data")
            RegisteredPlayerData(
                playerId = data.optString("playerId", playerId),
                playerName = data.optString("playerName", playerName),
                maxStage = data.optInt("maxStage", 1).coerceAtLeast(1),
                coins = data.optInt("coins", 0).coerceAtLeast(0)
            )
        }
    }

    suspend fun getLeaderboard(): Result<List<LeaderboardEntry>> {
        return postAction("getLeaderboard", emptyList()).mapCatching { json ->
            if (!json.optBoolean("ok", false)) error(json.optString("message", "Leaderboard failed"))
            val arr = json.optJSONArray("data") ?: JSONArray()
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        LeaderboardEntry(
                            playerId = obj.optString("playerId", ""),
                            name = obj.optString("name", "PILOT"),
                            distance = obj.optInt("distance", 0),
                            score = obj.optInt("score", 0),
                            date = obj.optString("date", ""),
                            mode = obj.optString("mode", "NORMAL")
                        )
                    )
                }
            }
        }
    }

    suspend fun saveScore(
        playerId: String,
        playerName: String,
        distance: Int,
        score: Int,
        mode: String,
        coins: Int
    ): Result<Unit> {
        return postAction("saveScore", listOf(playerId, playerName, distance, score, mode, coins)).mapCatching { json ->
            if (!json.optBoolean("ok", false)) error(json.optString("message", "Save score failed"))
        }
    }

    suspend fun getPilotXP(playerId: String): Result<PilotXpData> {
        return postAction("getPilotXP", listOf(playerId)).mapCatching { json ->
            if (!json.optBoolean("ok", false)) error(json.optString("message", "Get XP failed"))
            val data = json.getJSONObject("data")
            PilotXpData(
                playerId = data.optString("playerId", playerId),
                xp = data.optInt("xp", 0),
                totalFlights = data.optInt("totalFlights", 0),
                bestRunScore = data.optInt("bestRunScore", 0),
                bestRunDistance = data.optInt("bestRunDistance", 0)
            )
        }
    }

    suspend fun addXP(playerId: String, gainedXp: Int, score: Int, distance: Int): Result<PilotXpData> {
        return postAction("addXP", listOf(playerId, gainedXp, score, distance)).mapCatching { json ->
            if (!json.optBoolean("ok", false)) error(json.optString("message", "Add XP failed"))
            val data = json.getJSONObject("data")
            PilotXpData(
                playerId = data.optString("playerId", playerId),
                xp = data.optInt("xp", 0),
                totalFlights = data.optInt("totalFlights", 0),
                bestRunScore = data.optInt("bestRunScore", 0),
                bestRunDistance = data.optInt("bestRunDistance", 0)
            )
        }
    }

    suspend fun saveMaxStage(playerId: String, stage: Int): Result<Int> {
        return postAction("saveMaxStage", listOf(playerId, stage)).mapCatching { json ->
            if (!json.optBoolean("ok", false)) error(json.optString("message", "Save max stage failed"))
            json.optInt("maxStage", stage)
        }
    }

    suspend fun saveCoins(playerId: String, coins: Int): Result<Int> {
        return postAction("saveCoins", listOf(playerId, coins)).mapCatching { json ->
            if (!json.optBoolean("ok", false)) error(json.optString("message", "Save coins failed"))
            json.optInt("coins", coins)
        }
    }
}
