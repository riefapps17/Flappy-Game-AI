package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.game.GameModels
import com.google.gson.*

object GameStorage {
    private const val PREFS_NAME = "com.example.game.preferences"
    private const val KEY_SCORE = "high_score"
    private const val KEY_LEVEL = "current_level"

    private fun getPrefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveHighScore(context: Context, score: Int) {
        val editor = getPrefs(context).edit()
        editor.putInt(KEY_SCORE, score).apply()
    }

    fun loadHighScore(context: Context): Int =
        getPrefs(context).getInt(KEY_SCORE, 0)

    fun saveCurrentLevel(context: Context, level: Int) {
        val editor = getPrefs(context).edit()
        editor.putInt(KEY_LEVEL, level).apply()
    }

    fun loadCurrentLevel(context: Context): Int =
        getPrefs(context).getInt(KEY_LEVEL, 1)
}