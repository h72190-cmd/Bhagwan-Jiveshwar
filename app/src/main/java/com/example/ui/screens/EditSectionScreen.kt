package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AartiSectionEntity
import com.example.ui.theme.DevotionalPalette
import com.example.ui.theme.NotoSansDevanagari
import com.example.ui.theme.NotoSerifDevanagari
import com.example.ui.theme.TiroDevanagariMarathi

@Composable
fun EditSectionScreen(
    section: AartiSectionEntity,
    palette: DevotionalPalette,
    onCancel: () -> Unit,
    onSave: (title: String, subtitle: String, lyrics: String) -> Unit,
    onResetToDefault: () -> Unit,
    modifier: Modifier = Modifier
) {
    var title by rememberSaveable(section.id) { mutableStateOf(section.screenTitle) }
    var subtitle by rememberSaveable(section.id) { mutableStateOf(section.subtitle) }
    var lyrics by rememberSaveable(section.id) { mutableStateOf(section.lyrics) }
    var showResetDialog by rememberSaveable { mutableStateOf(false) }

    BackHandler(onBack = onCancel)

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = palette.buttonSurface,
        unfocusedContainerColor = palette.buttonSurface,
        focusedBorderColor = palette.headingColor,
        unfocusedBorderColor = palette.borderColor.copy(alpha = 0.45f),
        focusedTextColor = palette.lyricsColor,
        unfocusedTextColor = palette.lyricsColor,
        focusedLabelColor = palette.headingColor,
        unfocusedLabelColor = palette.subtitleColor,
        cursorColor = palette.headingColor
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.pageCenter)
    ) {
        Surface(color = palette.topBarBg, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onCancel,
                    modifier = Modifier.testTag("edit_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = palette.topBarContent
                    )
                }

                Text(
                    text = stringResource(R.string.edit_screen_title),
                    fontFamily = NotoSerifDevanagari,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = palette.topBarContent,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = { onSave(title, subtitle, lyrics) },
                    modifier = Modifier.testTag("edit_save_top_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = stringResource(R.string.action_save),
                        tint = palette.topBarContent
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
            ) {
                Surface(
                    color = palette.placeholderBg,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = palette.headingColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.edit_placeholder_notice),
                            fontFamily = NotoSansDevanagari,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = palette.lyricsColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = {
                        Text(stringResource(R.string.edit_hint_title), fontFamily = NotoSansDevanagari)
                    },
                    textStyle = TextStyle(
                        fontFamily = NotoSerifDevanagari,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    ),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_title_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = {
                        Text(stringResource(R.string.edit_hint_subtitle), fontFamily = NotoSansDevanagari)
                    },
                    textStyle = TextStyle(
                        fontFamily = NotoSansDevanagari,
                        fontSize = 15.sp
                    ),
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_subtitle_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = lyrics,
                    onValueChange = { lyrics = it },
                    label = {
                        Text(stringResource(R.string.edit_hint_lyrics), fontFamily = NotoSansDevanagari)
                    },
                    textStyle = TextStyle(
                        fontFamily = TiroDevanagariMarathi,
                        fontSize = 18.sp,
                        lineHeight = 30.sp
                    ),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 320.dp)
                        .testTag("edit_lyrics_input")
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("edit_cancel_button")
                    ) {
                        Text(
                            text = stringResource(R.string.action_cancel),
                            fontFamily = NotoSansDevanagari,
                            color = palette.headingColor
                        )
                    }
                    Button(
                        onClick = { onSave(title, subtitle, lyrics) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.headingColor,
                            contentColor = if (palette.isDark) palette.pageTop else palette.buttonSurface
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("edit_save_button")
                    ) {
                        Text(
                            text = stringResource(R.string.action_save),
                            fontFamily = NotoSansDevanagari,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = { showResetDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .testTag("edit_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        tint = palette.headingColor
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_reset_default),
                        fontFamily = NotoSansDevanagari,
                        color = palette.headingColor
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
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
                    text = stringResource(R.string.reset_confirm_message),
                    fontFamily = NotoSansDevanagari,
                    color = palette.lyricsColor
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetDialog = false
                        onResetToDefault()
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
                TextButton(onClick = { showResetDialog = false }) {
                    Text(
                        text = stringResource(R.string.action_cancel),
                        fontFamily = NotoSansDevanagari,
                        color = palette.headingColor
                    )
                }
            }
        )
    }
}
