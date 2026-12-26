package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ReaderPreferences(
    val fontSizeSp: Float = 22f,
    val isDarkMode: Boolean = false,
    val lastOpenedSectionId: Int = 3, // Default highlight: main deity Shri Jiveshwar
    val hasOpenedAnySection: Boolean = false,
    val keepScreenOn: Boolean = true
)

class PreferencesRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _preferences = MutableStateFlow(loadPreferences())
    val preferences: StateFlow<ReaderPreferences> = _preferences.asStateFlow()

    private fun loadPreferences(): ReaderPreferences {
        return ReaderPreferences(
            fontSizeSp = prefs.getFloat(KEY_FONT_SIZE, 22f).coerceIn(MIN_FONT_SP, MAX_FONT_SP),
            isDarkMode = prefs.getBoolean(KEY_DARK_MODE, false),
            lastOpenedSectionId = prefs.getInt(KEY_LAST_SECTION_ID, 3),
            hasOpenedAnySection = prefs.getBoolean(KEY_HAS_OPENED, false),
            keepScreenOn = prefs.getBoolean(KEY_KEEP_SCREEN_ON, true)
        )
    }

    fun setFontSize(sizeSp: Float) {
        val clamped = sizeSp.coerceIn(MIN_FONT_SP, MAX_FONT_SP)
        prefs.edit().putFloat(KEY_FONT_SIZE, clamped).apply()
        _preferences.value = _preferences.value.copy(fontSizeSp = clamped)
    }

    fun adjustFontSize(delta: Float) {
        setFontSize(_preferences.value.fontSizeSp + delta)
    }

    fun toggleDarkMode() {
        val next = !_preferences.value.isDarkMode
        prefs.edit().putBoolean(KEY_DARK_MODE, next).apply()
        _preferences.value = _preferences.value.copy(isDarkMode = next)
    }

    fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()
        _preferences.value = _preferences.value.copy(isDarkMode = enabled)
    }

    fun setLastOpenedSection(sectionId: Int) {
        prefs.edit()
            .putInt(KEY_LAST_SECTION_ID, sectionId)
            .putBoolean(KEY_HAS_OPENED, true)
            .apply()
        _preferences.value = _preferences.value.copy(
            lastOpenedSectionId = sectionId,
            hasOpenedAnySection = true
        )
    }

    fun setKeepScreenOn(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_KEEP_SCREEN_ON, enabled).apply()
        _preferences.value = _preferences.value.copy(keepScreenOn = enabled)
    }

    companion object {
        private const val PREFS_NAME = "jiveshwar_reader_prefs"
        private const val KEY_FONT_SIZE = "font_size_sp"
        private const val KEY_DARK_MODE = "dark_mode"
        private const val KEY_LAST_SECTION_ID = "last_section_id"
        private const val KEY_HAS_OPENED = "has_opened_any"
        private const val KEY_KEEP_SCREEN_ON = "keep_screen_on"

        const val MIN_FONT_SP = 16f
        const val MAX_FONT_SP = 34f
    }
}
