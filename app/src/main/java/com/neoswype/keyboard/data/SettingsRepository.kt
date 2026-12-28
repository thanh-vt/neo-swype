package com.neoswype.keyboard.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class KeyboardLanguage(val code: String, val shortLabel: String, val displayName: String) {
    VIETNAMESE("vi", "VI", "Tiếng Việt"),
    ENGLISH("en", "EN", "English (US)");

    fun toggle(): KeyboardLanguage = when (this) {
        VIETNAMESE -> ENGLISH
        ENGLISH -> VIETNAMESE
    }

    companion object {
        fun fromCode(code: String?): KeyboardLanguage =
            entries.firstOrNull { it.code == code } ?: VIETNAMESE
    }
}

enum class KeyboardThemeMode(val id: String, val displayName: String) {
    SWYPE_DARK("swype_dark", "Swype Cổ điển (Tối)"),
    MODERN_DARK("modern_dark", "Hiện đại (Tối)"),
    LIGHT("light", "Sáng");

    companion object {
        fun fromId(id: String?): KeyboardThemeMode =
            entries.firstOrNull { it.id == id } ?: SWYPE_DARK
    }
}

data class KeyboardSettings(
    val language: KeyboardLanguage = KeyboardLanguage.VIETNAMESE,
    val swipeTypingEnabled: Boolean = true,
    val autoSpaceEnabled: Boolean = true,
    val autoCapsEnabled: Boolean = true,
    val wordSuggestionsEnabled: Boolean = true,
    val showSwipeTrail: Boolean = true,
    val hapticFeedbackEnabled: Boolean = true,
    val soundEffectsEnabled: Boolean = false,
    val keyboardHeightScale: Float = 1.0f,
    val themeMode: KeyboardThemeMode = KeyboardThemeMode.SWYPE_DARK
)

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "neoswype_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val SWIPE_TYPING = booleanPreferencesKey("swipe_typing")
        val AUTO_SPACE = booleanPreferencesKey("auto_space")
        val AUTO_CAPS = booleanPreferencesKey("auto_caps")
        val WORD_SUGGESTIONS = booleanPreferencesKey("word_suggestions")
        val SHOW_SWIPE_TRAIL = booleanPreferencesKey("show_swipe_trail")
        val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
        val SOUND_EFFECTS = booleanPreferencesKey("sound_effects")
        val KEYBOARD_HEIGHT_SCALE = floatPreferencesKey("keyboard_height_scale")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val settingsFlow: Flow<KeyboardSettings> = context.settingsDataStore.data.map { prefs ->
        KeyboardSettings(
            language = KeyboardLanguage.fromCode(prefs[Keys.LANGUAGE]),
            swipeTypingEnabled = prefs[Keys.SWIPE_TYPING] ?: true,
            autoSpaceEnabled = prefs[Keys.AUTO_SPACE] ?: true,
            autoCapsEnabled = prefs[Keys.AUTO_CAPS] ?: true,
            wordSuggestionsEnabled = prefs[Keys.WORD_SUGGESTIONS] ?: true,
            showSwipeTrail = prefs[Keys.SHOW_SWIPE_TRAIL] ?: true,
            hapticFeedbackEnabled = prefs[Keys.HAPTIC_FEEDBACK] ?: true,
            soundEffectsEnabled = prefs[Keys.SOUND_EFFECTS] ?: false,
            keyboardHeightScale = (prefs[Keys.KEYBOARD_HEIGHT_SCALE] ?: 1.0f).coerceIn(0.8f, 1.3f),
            themeMode = KeyboardThemeMode.fromId(prefs[Keys.THEME_MODE])
        )
    }

    suspend fun setLanguage(language: KeyboardLanguage) {
        context.settingsDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setSwipeTypingEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SWIPE_TYPING] = enabled }
    }

    suspend fun setAutoSpaceEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.AUTO_SPACE] = enabled }
    }

    suspend fun setAutoCapsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.AUTO_CAPS] = enabled }
    }

    suspend fun setWordSuggestionsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.WORD_SUGGESTIONS] = enabled }
    }

    suspend fun setShowSwipeTrail(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SHOW_SWIPE_TRAIL] = enabled }
    }

    suspend fun setHapticFeedbackEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.HAPTIC_FEEDBACK] = enabled }
    }

    suspend fun setSoundEffectsEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[Keys.SOUND_EFFECTS] = enabled }
    }

    suspend fun setKeyboardHeightScale(scale: Float) {
        context.settingsDataStore.edit { it[Keys.KEYBOARD_HEIGHT_SCALE] = scale.coerceIn(0.8f, 1.3f) }
    }

    suspend fun setThemeMode(themeMode: KeyboardThemeMode) {
        context.settingsDataStore.edit { it[Keys.THEME_MODE] = themeMode.id }
    }
}
