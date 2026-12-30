package com.example.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.mutableStateOf
import androidx.lifecycle.viewModelScope
import com.example.data.GameStorage
import com.example.network.GasApiClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// ⚠️ GameViewModel saat ini mengelola terlalu banyak tanggung jawab.
// Rekomendasi: Pisah menjadi ViewModel khusus per fitur (misal: GamePlayViewModel, MenuViewModel).

class GameViewModel : ViewModel() {
    private val _gameState = mutableStateOf(GameState())
    val gameState = _gameState.asStateFlow()

    private val storage = GameStorage()
    private val apiClient = GasApiClient()
    private val scope = viewModelScope

    init {
        scope.launch {
            repeatOnDelay(
                delay = 1000L,
                timeUnit = java.util.concurrent.TimeUnit.MILLISECONDS
            ) {
                // Contoh: sync data harian atau cek update
                apiClient.checkUpdates().catch { /* handle error silently */ }
            }.collect()
        }
    }

    fun startNewGame() {
        _gameState.value = GameState().apply {
            // reset level, score, dsb
        }
    }

    fun pauseGame() { /* ... */ }
    fun resumeGame() { /* ... */ }
    fun onLevelCompleted() { /* ... */ }
}