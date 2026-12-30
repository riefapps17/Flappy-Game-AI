package com.example.network

import kotlinx.coroutines.*
import com.example.game.GameModels

object GasApiClient {
    private const val BASE_URL = "https://api.example.com/"

    suspend fun checkUpdates(): GameModels.UpdateCheckResult {
        return withContext(Dispatchers.IO) {
            // Mock atau real API call
            // Pastikan tidak melakukan operasi berat di sini
            GameModels.UpdateCheckResult(isUpdateAvailable = false, latestVersion = "1.0")
        }
    }

    suspend fun submitScore(score: Int, playerName: String) {
        // Jika hanya untuk analytics, lakukan di background
        viewModelScope.launch {
            // Contoh: Retrofit call atau logging
        }
    }
}