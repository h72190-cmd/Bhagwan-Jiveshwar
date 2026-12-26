package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AartiDatabase
import com.example.data.AartiRepository
import com.example.data.AartiSectionEntity
import com.example.data.DefaultAartiData
import com.example.data.PreferencesRepository
import com.example.data.ReaderPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AppScreen {
    data object Home : AppScreen
    data class Reading(val sectionId: Int) : AppScreen
    data class Editing(val sectionId: Int) : AppScreen
}

data class NityasevaUiState(
    val sections: List<AartiSectionEntity> = DefaultAartiData.sections,
    val currentScreen: AppScreen = AppScreen.Home,
    val preferences: ReaderPreferences = ReaderPreferences(),
    val isFullscreen: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val showBookmarksOnlyDialog: Boolean = false,
    val snackbarMessage: String? = null
) {
    val activeSection: AartiSectionEntity?
        get() = when (val s = currentScreen) {
            is AppScreen.Reading -> sections.find { it.id == s.sectionId }
            is AppScreen.Editing -> sections.find { it.id == s.sectionId }
            AppScreen.Home -> sections.find { it.id == preferences.lastOpenedSectionId } ?: sections.firstOrNull()
        }

    val bookmarkedSections: List<AartiSectionEntity>
        get() = sections.filter { it.isBookmarked }
}

class NityasevaViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AartiDatabase.getInstance(application)
    private val aartiRepository = AartiRepository(database.aartiDao())
    private val prefsRepository = PreferencesRepository(application)

    private val currentScreen = MutableStateFlow<AppScreen>(AppScreen.Home)
    private val isFullscreen = MutableStateFlow(false)
    private val showSettingsSheet = MutableStateFlow(false)
    private val showBookmarksDialog = MutableStateFlow(false)
    private val snackbarMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<NityasevaUiState> = combine(
        aartiRepository.allSections,
        currentScreen,
        prefsRepository.preferences,
        combine(isFullscreen, showSettingsSheet, showBookmarksDialog, snackbarMessage) { fs, settings, bookmarks, msg ->
            TransientUiFlags(fs, settings, bookmarks, msg)
        }
    ) { sections, screen, prefs, flags ->
        NityasevaUiState(
            sections = sections.ifEmpty { DefaultAartiData.sections },
            currentScreen = screen,
            preferences = prefs,
            isFullscreen = flags.isFullscreen,
            showSettingsSheet = flags.showSettingsSheet,
            showBookmarksOnlyDialog = flags.showBookmarksDialog,
            snackbarMessage = flags.snackbarMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = NityasevaUiState()
    )

    init {
        viewModelScope.launch {
            aartiRepository.ensureSeeded()
        }
    }

    fun openSection(sectionId: Int) {
        prefsRepository.setLastOpenedSection(sectionId)
        isFullscreen.value = false
        showBookmarksDialog.value = false
        currentScreen.value = AppScreen.Reading(sectionId)
    }

    fun goHome() {
        isFullscreen.value = false
        currentScreen.value = AppScreen.Home
    }

    fun navigatePrevious() {
        val currentId = (currentScreen.value as? AppScreen.Reading)?.sectionId ?: return
        val list = uiState.value.sections
        val idx = list.indexOfFirst { it.id == currentId }
        if (idx > 0) {
            openSection(list[idx - 1].id)
        } else if (list.isNotEmpty()) {
            openSection(list.last().id)
        }
    }

    fun navigateNext() {
        val currentId = (currentScreen.value as? AppScreen.Reading)?.sectionId ?: return
        val list = uiState.value.sections
        val idx = list.indexOfFirst { it.id == currentId }
        if (idx >= 0 && idx < list.lastIndex) {
            openSection(list[idx + 1].id)
        } else if (list.isNotEmpty()) {
            openSection(list.first().id)
        }
    }

    fun openEditor(sectionId: Int) {
        isFullscreen.value = false
        currentScreen.value = AppScreen.Editing(sectionId)
    }

    fun closeEditor(sectionId: Int) {
        currentScreen.value = AppScreen.Reading(sectionId)
    }

    fun saveSection(sectionId: Int, title: String, subtitle: String, lyrics: String) {
        viewModelScope.launch {
            aartiRepository.updateSection(sectionId, title, subtitle, lyrics)
            snackbarMessage.value = "मजकूर जतन केला गेला"
            currentScreen.value = AppScreen.Reading(sectionId)
        }
    }

    fun resetSection(sectionId: Int) {
        viewModelScope.launch {
            aartiRepository.resetSectionToDefault(sectionId)
            snackbarMessage.value = "मूळ मजकूर पुनर्स्थापित केला"
            currentScreen.value = AppScreen.Reading(sectionId)
        }
    }

    fun resetAllSections() {
        viewModelScope.launch {
            aartiRepository.resetAllToDefault()
            showSettingsSheet.value = false
            snackbarMessage.value = "सर्व ६ विभाग मूळ स्वरूपात आले"
        }
    }

    fun toggleBookmark(sectionId: Int) {
        viewModelScope.launch {
            aartiRepository.toggleBookmark(sectionId)
        }
    }

    fun increaseFontSize() = prefsRepository.adjustFontSize(2f)
    fun decreaseFontSize() = prefsRepository.adjustFontSize(-2f)
    fun setFontSize(sizeSp: Float) = prefsRepository.setFontSize(sizeSp)
    fun toggleDarkMode() = prefsRepository.toggleDarkMode()
    fun setDarkMode(enabled: Boolean) = prefsRepository.setDarkMode(enabled)
    fun setKeepScreenOn(enabled: Boolean) = prefsRepository.setKeepScreenOn(enabled)

    fun toggleFullscreen() {
        isFullscreen.value = !isFullscreen.value
    }

    fun exitFullscreen() {
        isFullscreen.value = false
    }

    fun setSettingsSheetVisible(visible: Boolean) {
        showSettingsSheet.value = visible
    }

    fun setBookmarksDialogVisible(visible: Boolean) {
        showBookmarksDialog.value = visible
    }

    fun clearSnackbar() {
        snackbarMessage.value = null
    }

    private data class TransientUiFlags(
        val isFullscreen: Boolean,
        val showSettingsSheet: Boolean,
        val showBookmarksDialog: Boolean,
        val snackbarMessage: String?
    )
}
