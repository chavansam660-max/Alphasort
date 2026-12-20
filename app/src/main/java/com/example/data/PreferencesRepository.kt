package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.alphaSortDataStore: DataStore<Preferences> by preferencesDataStore(name = "alphasort_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANG = stringPreferencesKey("lang")
        val PLAYER_NAME = stringPreferencesKey("player_name")
        val SKIP_INTRO = booleanPreferencesKey("skip_intro")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val GAMES_PLAYED = intPreferencesKey("games_played")
        val TOTAL_ANSWERED = intPreferencesKey("total_answered")
        val TOTAL_CORRECT = intPreferencesKey("total_correct")
        val BEST_EASY = intPreferencesKey("best_easy")
        val BEST_MEDIUM = intPreferencesKey("best_medium")
        val BEST_HARD = intPreferencesKey("best_hard")
        val BEST_MIX = intPreferencesKey("best_mix")
    }

    val preferencesFlow: Flow<UserPreferences> = context.alphaSortDataStore.data.map { p ->
        UserPreferences(
            language = AppLang.fromCode(p[Keys.LANG] ?: AppLang.MR.code),
            playerName = p[Keys.PLAYER_NAME] ?: "",
            skipIntro = p[Keys.SKIP_INTRO] ?: false,
            soundEnabled = p[Keys.SOUND_ENABLED] ?: true,
            stats = UserStats(
                gamesPlayed = p[Keys.GAMES_PLAYED] ?: 0,
                totalAnswered = p[Keys.TOTAL_ANSWERED] ?: 0,
                totalCorrect = p[Keys.TOTAL_CORRECT] ?: 0,
                bestEasy = p[Keys.BEST_EASY] ?: -1,
                bestMedium = p[Keys.BEST_MEDIUM] ?: -1,
                bestHard = p[Keys.BEST_HARD] ?: -1,
                bestMix = p[Keys.BEST_MIX] ?: -1,
            ),
        )
    }

    suspend fun setLanguage(lang: AppLang) {
        context.alphaSortDataStore.edit { it[Keys.LANG] = lang.code }
    }

    suspend fun setPlayerName(name: String) {
        context.alphaSortDataStore.edit { it[Keys.PLAYER_NAME] = name.trim().take(24) }
    }

    suspend fun setSkipIntro(skip: Boolean) {
        context.alphaSortDataStore.edit { it[Keys.SKIP_INTRO] = skip }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.alphaSortDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun recordSessionResult(
        difficulty: Difficulty,
        score: Int,
        totalQuestions: Int,
    ): Boolean {
        val pct = if (totalQuestions == 0) 0 else ((score * 100.0) / totalQuestions).toInt()
        var isNewBest = false
        context.alphaSortDataStore.edit { p ->
            p[Keys.GAMES_PLAYED] = (p[Keys.GAMES_PLAYED] ?: 0) + 1
            p[Keys.TOTAL_ANSWERED] = (p[Keys.TOTAL_ANSWERED] ?: 0) + totalQuestions
            p[Keys.TOTAL_CORRECT] = (p[Keys.TOTAL_CORRECT] ?: 0) + score
            val key = when (difficulty) {
                Difficulty.EASY -> Keys.BEST_EASY
                Difficulty.MEDIUM -> Keys.BEST_MEDIUM
                Difficulty.HARD -> Keys.BEST_HARD
                Difficulty.MIX -> Keys.BEST_MIX
            }
            val currentBest = p[key] ?: -1
            if (pct > currentBest) {
                p[key] = pct
                isNewBest = true
            }
        }
        return isNewBest
    }
}
