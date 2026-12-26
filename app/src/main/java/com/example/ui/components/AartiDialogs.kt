package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AartiSectionEntity
import com.example.data.PreferencesRepository
import com.example.data.ReaderPreferences
import com.example.ui.theme.DevotionalPalette
import com.example.ui.theme.NotoSansDevanagari
import com.example.ui.theme.NotoSerifDevanagari
import com.example.ui.theme.TiroDevanagariMarathi
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    preferences: ReaderPreferences,
    palette: DevotionalPalette,
    onDismiss: () -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onResetAll: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showResetAllConfirm by remember { mutableStateOf(false) }
    var isSharingApk by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (palette.isDark) palette.buttonSurface else palette.pageCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.settings_title),
                    fontFamily = NotoSerifDevanagari,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = palette.headingColor
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("settings_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.close),
                        tint = palette.headingColor
                    )
                }
            }

            HorizontalDivider(color = palette.borderColor.copy(alpha = 0.25f))
            Spacer(modifier = Modifier.height(14.dp))

            // Dark mode switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (preferences.isDarkMode) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                        contentDescription = null,
                        tint = palette.headingColor
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.settings_dark_mode),
                            fontFamily = NotoSansDevanagari,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = palette.lyricsColor
                        )
                        Text(
                            text = stringResource(R.string.settings_dark_mode_desc),
                            fontFamily = NotoSansDevanagari,
                            fontSize = 12.sp,
                            color = palette.subtitleColor
                        )
                    }
                }
                Switch(
                    checked = preferences.isDarkMode,
                    onCheckedChange = onDarkModeChange,
                    modifier = Modifier.testTag("settings_dark_mode_switch")
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Font size slider with live Marathi sample
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.FormatSize,
                        contentDescription = null,
                        tint = palette.headingColor
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.settings_font_size),
                        fontFamily = NotoSansDevanagari,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = palette.lyricsColor
                    )
                }
                Text(
                    text = "${preferences.fontSizeSp.roundToInt()} sp",
                    fontFamily = NotoSansDevanagari,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = palette.headingColor
                )
            }

            Slider(
                value = preferences.fontSizeSp,
                onValueChange = onFontSizeChange,
                valueRange = PreferencesRepository.MIN_FONT_SP..PreferencesRepository.MAX_FONT_SP,
                colors = SliderDefaults.colors(
                    thumbColor = palette.headingColor,
                    activeTrackColor = palette.headingColor,
                    inactiveTrackColor = palette.borderColor.copy(alpha = 0.25f)
                ),
                modifier = Modifier.testTag("settings_font_slider")
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = palette.outerFrameTop.copy(alpha = if (palette.isDark) 0.35f else 0.18f)
            ) {
                Text(
                    text = stringResource(R.string.settings_font_sample),
                    fontFamily = TiroDevanagariMarathi,
                    fontSize = preferences.fontSizeSp.sp,
                    color = palette.lyricsColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Keep screen on switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WbSunny,
                        contentDescription = null,
                        tint = palette.headingColor
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.settings_keep_screen_on),
                        fontFamily = NotoSansDevanagari,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = palette.lyricsColor
                    )
                }
                Switch(
                    checked = preferences.keepScreenOn,
                    onCheckedChange = onKeepScreenOnChange,
                    modifier = Modifier.testTag("settings_keep_screen_switch")
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = {
                    if (!isSharingApk) {
                        isSharingApk = true
                        scope.launch {
                            try {
                                ShareHelper.shareAppApk(context)
                            } finally {
                                isSharingApk = false
                            }
                        }
                    }
                },
                enabled = !isSharingApk,
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.headingColor,
                    contentColor = if (palette.isDark) palette.pageTop else palette.buttonSurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_share_app_button")
            ) {
                if (isSharingApk) {
                    CircularProgressIndicator(
                        color = if (palette.isDark) palette.pageTop else palette.buttonSurface,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isSharingApk) {
                        stringResource(R.string.settings_share_preparing)
                    } else {
                        stringResource(R.string.settings_share_app)
                    },
                    fontFamily = NotoSansDevanagari,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stringResource(R.string.settings_share_apk_note),
                fontFamily = NotoSansDevanagari,
                fontSize = 11.sp,
                color = palette.subtitleColor,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = { showResetAllConfirm = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_reset_all_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = null,
                    tint = palette.headingColor
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.settings_reset_all),
                    fontFamily = NotoSansDevanagari,
                    color = palette.headingColor
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.borderColor.copy(alpha = 0.08f))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.OfflinePin,
                    contentDescription = null,
                    tint = palette.headingColor
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.settings_about),
                    fontFamily = NotoSansDevanagari,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = palette.subtitleColor
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showResetAllConfirm) {
        AlertDialog(
            onDismissRequest = { showResetAllConfirm = false },
            containerColor = if (palette.isDark) palette.buttonSurface else palette.pageCenter,
            title = {
                Text(
                    text = stringResource(R.string.reset_confirm_title),
                    fontFamily = NotoSerifDevanagari,
                    fontWeight = FontWeight.Bold,
                    color = palette.headingColor
                )
            },
            text = {
                Text(
                    text = "सर्व सहा विभागांमधील संपादन रद्द होऊन मूळ मजकूर पुनर्स्थापित होईल.",
                    fontFamily = NotoSansDevanagari,
                    color = palette.lyricsColor
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetAllConfirm = false
                        onResetAll()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.headingColor,
                        contentColor = if (palette.isDark) palette.pageTop else palette.buttonSurface
                    )
                ) {
                    Text(stringResource(R.string.confirm), fontFamily = NotoSansDevanagari)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetAllConfirm = false }) {
                    Text(stringResource(R.string.action_cancel), fontFamily = NotoSansDevanagari, color = palette.headingColor)
                }
            }
        )
    }
}

@Composable
fun BookmarksDialog(
    bookmarkedSections: List<AartiSectionEntity>,
    palette: DevotionalPalette,
    onSelectSection: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (palette.isDark) palette.buttonSurface else palette.pageCenter,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Bookmark,
                    contentDescription = null,
                    tint = palette.headingColor
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.home_favorites_title),
                    fontFamily = NotoSerifDevanagari,
                    fontWeight = FontWeight.Bold,
                    color = palette.headingColor
                )
            }
        },
        text = {
            if (bookmarkedSections.isEmpty()) {
                Text(
                    text = stringResource(R.string.favorites_empty),
                    fontFamily = NotoSansDevanagari,
                    color = palette.subtitleColor,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    bookmarkedSections.forEach { section ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectSection(section.id) }
                                .testTag("bookmark_item_${section.id}"),
                            color = palette.outerFrameTop.copy(alpha = if (palette.isDark) 0.25f else 0.16f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bookmark,
                                    contentDescription = null,
                                    tint = palette.headingColor
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = section.menuTitle,
                                        fontFamily = NotoSerifDevanagari,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp,
                                        color = palette.headingColor
                                    )
                                    Text(
                                        text = section.subtitle,
                                        fontFamily = NotoSansDevanagari,
                                        fontSize = 12.sp,
                                        color = palette.subtitleColor
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.close),
                    fontFamily = NotoSansDevanagari,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.headingColor
                )
            }
        }
    )
}
