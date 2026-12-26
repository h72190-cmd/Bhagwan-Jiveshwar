package com.example

import android.app.Activity
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.AdMobManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.ui.AppScreen
import com.example.ui.NityasevaViewModel
import com.example.ui.components.BookmarksDialog
import com.example.ui.components.SettingsBottomSheet
import com.example.ui.screens.EditSectionScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ReadingScreen
import com.example.ui.theme.DeepSindoor
import com.example.ui.theme.JiveshwarNityasevaTheme
import com.example.ui.theme.LocalDevotionalPalette
import com.example.ui.theme.NightMaroonBar

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(DeepSindoor.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(DeepSindoor.toArgb())
        )
        lifecycleScope.launch(Dispatchers.IO) {
            AdMobManager.initialize(applicationContext)
        }
        setContent {
            val viewModel: NityasevaViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            JiveshwarNityasevaTheme(darkTheme = uiState.preferences.isDarkMode) {
                NityasevaApp(
                    viewModel = viewModel,
                    isDarkMode = uiState.preferences.isDarkMode
                )
            }
        }
    }
}

@Composable
private fun NityasevaApp(
    viewModel: NityasevaViewModel,
    isDarkMode: Boolean
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = LocalDevotionalPalette.current
    val snackbarHostState = remember { SnackbarHostState() }
    val view = LocalView.current

    // Keep system bar styling cohesive with light/dark devotional header and fullscreen mode
    DisposableEffect(view, uiState.isFullscreen, isDarkMode) {
        val window = (view.context as? Activity)?.window
        if (window != null) {
            val barColor = if (isDarkMode) NightMaroonBar.toArgb() else DeepSindoor.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = false
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (uiState.isFullscreen) {
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
            @Suppress("DEPRECATION")
            run {
                window.statusBarColor = barColor
                window.navigationBarColor = barColor
            }
        }
        onDispose { }
    }

    // Keep screen on during daily Aarti reading when enabled
    DisposableEffect(view, uiState.preferences.keepScreenOn, uiState.currentScreen) {
        val window = (view.context as? Activity)?.window
        val shouldKeepOn = uiState.preferences.keepScreenOn && uiState.currentScreen is AppScreen.Reading
        if (shouldKeepOn) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        containerColor = palette.topBarBg
    ) { _ ->
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpandedTablet = maxWidth >= 840.dp

            if (isExpandedTablet && uiState.currentScreen !is AppScreen.Editing && !uiState.isFullscreen) {
                // Adaptive tablet List-Detail layout: 6-item devotional book menu on left, active Aarti on right
                val activeSection = uiState.activeSection ?: uiState.sections.first()
                val activeIdx = uiState.sections.indexOfFirst { it.id == activeSection.id }.coerceAtLeast(0)
                Row(modifier = Modifier.fillMaxSize()) {
                    HomeScreen(
                        sections = uiState.sections,
                        preferences = uiState.preferences,
                        palette = palette,
                        selectedSectionId = activeSection.id,
                        onSectionClick = viewModel::openSection,
                        onToggleDarkMode = viewModel::toggleDarkMode,
                        onOpenSettings = { viewModel.setSettingsSheetVisible(true) },
                        onOpenBookmarks = { viewModel.setBookmarksDialogVisible(true) },
                        showBanner = false,
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(340.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(2.dp)
                            .background(palette.cornerScrollColor)
                    )
                    ReadingScreen(
                        section = activeSection,
                        sectionIndex = activeIdx,
                        totalSections = uiState.sections.size,
                        preferences = uiState.preferences,
                        isFullscreen = false,
                        palette = palette,
                        showBackButton = false,
                        onBack = viewModel::goHome,
                        onGoHome = viewModel::goHome,
                        onPrevious = viewModel::navigatePrevious,
                        onNext = viewModel::navigateNext,
                        onToggleBookmark = { viewModel.toggleBookmark(activeSection.id) },
                        onOpenEditor = { viewModel.openEditor(activeSection.id) },
                        onIncreaseFont = viewModel::increaseFontSize,
                        onDecreaseFont = viewModel::decreaseFontSize,
                        onToggleDarkMode = viewModel::toggleDarkMode,
                        onToggleFullscreen = viewModel::toggleFullscreen,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            } else {
                Crossfade(
                    targetState = uiState.currentScreen,
                    label = "screen_transition"
                ) { screen ->
                    when (screen) {
                        AppScreen.Home -> {
                            HomeScreen(
                                sections = uiState.sections,
                                preferences = uiState.preferences,
                                palette = palette,
                                selectedSectionId = if (uiState.preferences.hasOpenedAnySection) {
                                    uiState.preferences.lastOpenedSectionId
                                } else {
                                    null
                                },
                                onSectionClick = viewModel::openSection,
                                onToggleDarkMode = viewModel::toggleDarkMode,
                                onOpenSettings = { viewModel.setSettingsSheetVisible(true) },
                                onOpenBookmarks = { viewModel.setBookmarksDialogVisible(true) }
                            )
                        }

                        is AppScreen.Reading -> {
                            val section = uiState.sections.find { it.id == screen.sectionId }
                                ?: uiState.sections.first()
                            val idx = uiState.sections.indexOfFirst { it.id == section.id }.coerceAtLeast(0)
                            ReadingScreen(
                                section = section,
                                sectionIndex = idx,
                                totalSections = uiState.sections.size,
                                preferences = uiState.preferences,
                                isFullscreen = uiState.isFullscreen,
                                palette = palette,
                                showBackButton = true,
                                onBack = viewModel::goHome,
                                onGoHome = viewModel::goHome,
                                onPrevious = viewModel::navigatePrevious,
                                onNext = viewModel::navigateNext,
                                onToggleBookmark = { viewModel.toggleBookmark(section.id) },
                                onOpenEditor = { viewModel.openEditor(section.id) },
                                onIncreaseFont = viewModel::increaseFontSize,
                                onDecreaseFont = viewModel::decreaseFontSize,
                                onToggleDarkMode = viewModel::toggleDarkMode,
                                onToggleFullscreen = viewModel::toggleFullscreen
                            )
                        }

                        is AppScreen.Editing -> {
                            val section = uiState.sections.find { it.id == screen.sectionId }
                                ?: uiState.sections.first()
                            EditSectionScreen(
                                section = section,
                                palette = palette,
                                onCancel = { viewModel.closeEditor(section.id) },
                                onSave = { title, subtitle, lyrics ->
                                    viewModel.saveSection(section.id, title, subtitle, lyrics)
                                },
                                onResetToDefault = { viewModel.resetSection(section.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.showSettingsSheet) {
        SettingsBottomSheet(
            preferences = uiState.preferences,
            palette = palette,
            onDismiss = { viewModel.setSettingsSheetVisible(false) },
            onDarkModeChange = viewModel::setDarkMode,
            onFontSizeChange = viewModel::setFontSize,
            onKeepScreenOnChange = viewModel::setKeepScreenOn,
            onResetAll = viewModel::resetAllSections
        )
    }

    if (uiState.showBookmarksOnlyDialog) {
        BookmarksDialog(
            bookmarkedSections = uiState.bookmarkedSections,
            palette = palette,
            onSelectSection = viewModel::openSection,
            onDismiss = { viewModel.setBookmarksDialogVisible(false) }
        )
    }
}
