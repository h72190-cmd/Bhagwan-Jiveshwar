package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AartiSectionEntity
import com.example.data.DefaultAartiData
import com.example.data.PreferencesRepository
import com.example.data.ReaderPreferences
import com.example.ui.components.AdBanner
import com.example.ui.components.DeityArtFrame
import com.example.ui.components.DevotionalPageFrame
import com.example.ui.components.OrnateMenuDivider
import com.example.ui.components.ShareHelper
import com.example.ui.components.SmallLotusDivider
import com.example.ui.theme.DevotionalPalette
import com.example.ui.theme.NotoSansDevanagari
import com.example.ui.theme.NotoSerifDevanagari
import com.example.ui.theme.TiroDevanagariMarathi
import kotlin.math.roundToInt

@Composable
fun ReadingScreen(
    section: AartiSectionEntity,
    sectionIndex: Int,
    totalSections: Int,
    preferences: ReaderPreferences,
    isFullscreen: Boolean,
    palette: DevotionalPalette,
    showBackButton: Boolean = true,
    onBack: () -> Unit,
    onGoHome: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenEditor: () -> Unit,
    onIncreaseFont: () -> Unit,
    onDecreaseFont: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onToggleFullscreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    // Scroll back to top smoothly when switching between sections
    LaunchedEffect(section.id) {
        scrollState.scrollTo(0)
    }

    BackHandler(enabled = showBackButton || isFullscreen) {
        if (isFullscreen) {
            onToggleFullscreen()
        } else {
            onBack()
        }
    }

    val styledLyrics = remember(section.lyrics, palette) {
        buildStyledMarathiLyrics(section.lyrics, palette)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.topBarBg)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar (hidden in fullscreen reading mode)
            AnimatedVisibility(
                visible = !isFullscreen,
                enter = slideInVertically { -it } + fadeIn(),
                exit = slideOutVertically { -it } + fadeOut()
            ) {
                Surface(
                    color = palette.topBarBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (showBackButton) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("reading_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back),
                                    tint = palette.topBarContent
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.width(12.dp))
                        }

                        Text(
                            text = section.menuTitle,
                            fontFamily = NotoSerifDevanagari,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = palette.topBarContent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = onToggleBookmark,
                            modifier = Modifier.testTag("reading_bookmark_button")
                        ) {
                            Icon(
                                imageVector = if (section.isBookmarked) {
                                    Icons.Rounded.Bookmark
                                } else {
                                    Icons.Rounded.BookmarkBorder
                                },
                                contentDescription = if (section.isBookmarked) {
                                    stringResource(R.string.cd_bookmark_remove)
                                } else {
                                    stringResource(R.string.cd_bookmark_add)
                                },
                                tint = palette.topBarContent
                            )
                        }

                        IconButton(
                            onClick = onOpenEditor,
                            modifier = Modifier.testTag("reading_edit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = stringResource(R.string.cd_edit_lyrics),
                                tint = palette.topBarContent
                            )
                        }

                        IconButton(
                            onClick = onToggleFullscreen,
                            modifier = Modifier.testTag("reading_fullscreen_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Fullscreen,
                                contentDescription = stringResource(R.string.cd_fullscreen_enter),
                                tint = palette.topBarContent
                            )
                        }
                    }
                }
            }

            // Golden-yellow devotional framed reading page
            val tapInteraction = remember { MutableInteractionSource() }
            DevotionalPageFrame(
                palette = palette,
                showOrnamentalBorder = true,
                contentPaddingHorizontal = if (isFullscreen) 18.dp else 18.dp,
                contentPaddingVertical = if (isFullscreen) 26.dp else 12.dp,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = tapInteraction,
                        indication = null,
                        onClick = {
                            if (isFullscreen) onToggleFullscreen()
                        }
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(modifier = Modifier.height(6.dp))

                        // Main Marathi devotional heading
                        Text(
                            text = section.screenTitle,
                            fontFamily = NotoSerifDevanagari,
                            fontWeight = FontWeight.Bold,
                            fontSize = (preferences.fontSizeSp + 3f).coerceAtMost(32f).sp,
                            lineHeight = ((preferences.fontSizeSp + 3f).coerceAtMost(32f) * 1.4f).sp,
                            color = palette.headingColor,
                            textAlign = TextAlign.Center
                        )

                        if (section.subtitle.isNotBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = section.subtitle,
                                fontFamily = NotoSansDevanagari,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = palette.subtitleColor,
                                textAlign = TextAlign.Center
                            )
                        }

                        if (section.isEdited) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                color = palette.headingColor.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.badge_edited),
                                    fontFamily = NotoSansDevanagari,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.headingColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        SmallLotusDivider(palette = palette)
                        Spacer(modifier = Modifier.height(14.dp))

                        // Devotional illustration framed harmoniously
                        val isJiveshwarPortrait = section.id == 3 || section.id == 6
                        DeityArtFrame(
                            sectionId = section.id,
                            palette = palette,
                            modifier = Modifier
                                .widthIn(max = if (isJiveshwarPortrait) 244.dp else 260.dp)
                                .fillMaxWidth(if (isJiveshwarPortrait) 0.74f else 0.72f)
                                .height(if (isJiveshwarPortrait) 304.dp else 190.dp)
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // Main Marathi Devanagari lyrics
                        Text(
                            text = styledLyrics,
                            fontFamily = TiroDevanagariMarathi,
                            fontSize = preferences.fontSizeSp.sp,
                            lineHeight = (preferences.fontSizeSp * 1.72f).sp,
                            color = palette.lyricsColor,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp)
                        )

                        // Honest editable placeholder notice when a photo word was obscured by glare
                        if (section.hasPlaceholderNote) {
                            Spacer(modifier = Modifier.height(20.dp))
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        width = 1.dp,
                                        color = palette.placeholderBorder.copy(alpha = 0.7f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(onClick = onOpenEditor)
                                    .testTag("placeholder_edit_banner"),
                                color = palette.placeholderBg,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Info,
                                        contentDescription = null,
                                        tint = palette.headingColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = stringResource(R.string.placeholder_note_banner),
                                        fontFamily = NotoSansDevanagari,
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp,
                                        color = palette.lyricsColor
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        OrnateMenuDivider(palette = palette)
                        Spacer(modifier = Modifier.height(28.dp))
                    }
                }
            }

            // Bottom reader utility + prev/next bar (hidden in fullscreen mode)
            AnimatedVisibility(
                visible = !isFullscreen,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut()
            ) {
                Surface(
                    color = palette.bottomBarBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                    ) {
                        // Reader utility strip: font size -, size label, font size +, dark mode, home
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "अ-",
                                    fontFamily = NotoSerifDevanagari,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = if (preferences.fontSizeSp > PreferencesRepository.MIN_FONT_SP) {
                                        palette.topBarContent
                                    } else {
                                        palette.topBarContent.copy(alpha = 0.4f)
                                    },
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(
                                            enabled = preferences.fontSizeSp > PreferencesRepository.MIN_FONT_SP,
                                            onClick = onDecreaseFont
                                        )
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                        .testTag("font_decrease_button")
                                )

                                Text(
                                    text = "${preferences.fontSizeSp.roundToInt()}",
                                    fontFamily = NotoSansDevanagari,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.topBarContent.copy(alpha = 0.9f),
                                    modifier = Modifier.padding(horizontal = 2.dp)
                                )

                                Text(
                                    text = "अ+",
                                    fontFamily = NotoSerifDevanagari,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = if (preferences.fontSizeSp < PreferencesRepository.MAX_FONT_SP) {
                                        palette.topBarContent
                                    } else {
                                        palette.topBarContent.copy(alpha = 0.4f)
                                    },
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(
                                            enabled = preferences.fontSizeSp < PreferencesRepository.MAX_FONT_SP,
                                            onClick = onIncreaseFont
                                        )
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                        .testTag("font_increase_button")
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { ShareHelper.shareAarti(context, section) },
                                    modifier = Modifier.testTag("reading_share_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = stringResource(R.string.cd_share_aarti),
                                        tint = palette.topBarContent,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }

                                IconButton(
                                    onClick = onToggleDarkMode,
                                    modifier = Modifier.testTag("reading_dark_mode_button")
                                ) {
                                    Icon(
                                        imageVector = if (preferences.isDarkMode) {
                                            Icons.Rounded.LightMode
                                        } else {
                                            Icons.Rounded.DarkMode
                                        },
                                        contentDescription = if (preferences.isDarkMode) {
                                            stringResource(R.string.cd_light_mode)
                                        } else {
                                            stringResource(R.string.cd_dark_mode)
                                        },
                                        tint = palette.topBarContent,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }

                                if (showBackButton) {
                                    IconButton(
                                        onClick = onGoHome,
                                        modifier = Modifier.testTag("reading_home_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Home,
                                            contentDescription = stringResource(R.string.cd_home),
                                            tint = palette.topBarContent,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = palette.topBarContent.copy(alpha = 0.16f))

                        // Previous / counter / Next navigation row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onPrevious)
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("reading_prev_button"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = null,
                                    tint = palette.topBarContent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.nav_previous),
                                    fontFamily = NotoSansDevanagari,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = palette.topBarContent
                                )
                            }

                            Text(
                                text = "${toDevanagariDigits(sectionIndex + 1)} / ${toDevanagariDigits(totalSections)}",
                                fontFamily = NotoSerifDevanagari,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = palette.topBarContent.copy(alpha = 0.92f)
                            )

                            Row(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(onClick = onNext)
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("reading_next_button"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.nav_next),
                                    fontFamily = NotoSansDevanagari,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = palette.topBarContent
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    tint = palette.topBarContent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        AdBanner(palette = palette)
                    }
                }
            }
        }

        // Subtle fullscreen exit pill when in fullscreen reading mode
        AnimatedVisibility(
            visible = isFullscreen,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 16.dp)
        ) {
            Surface(
                color = palette.topBarBg.copy(alpha = 0.85f),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .clickable(onClick = onToggleFullscreen)
                    .testTag("fullscreen_exit_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FullscreenExit,
                        contentDescription = stringResource(R.string.cd_fullscreen_exit),
                        tint = palette.topBarContent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.fullscreen_hint),
                        fontFamily = NotoSansDevanagari,
                        fontSize = 12.sp,
                        color = palette.topBarContent
                    )
                }
            }
        }
    }
}

private fun buildStyledMarathiLyrics(lyrics: String, palette: DevotionalPalette): AnnotatedString {
    val verseMarkerRegex = Regex("""॥\s*(?:धृ|[०-९0-9]+)\s*॥""")
    val placeholder = DefaultAartiData.PLACEHOLDER_MARKER

    return buildAnnotatedString {
        val lines = lyrics.split("\n")
        lines.forEachIndexed { idx, line ->
            val start = length
            append(line)

            // Highlight refrain lines ending with "..."
            if (line.trimEnd().endsWith("...") || line.trim().startsWith("जय देव जय देव")) {
                addStyle(
                    style = SpanStyle(
                        color = palette.verseMarkerColor,
                        fontWeight = FontWeight.Medium
                    ),
                    start = start,
                    end = length
                )
            }

            // Bold verse markers (॥ धृ ॥, ॥ १ ॥, etc.)
            verseMarkerRegex.findAll(line).forEach { match ->
                addStyle(
                    style = SpanStyle(
                        color = palette.verseMarkerColor,
                        fontWeight = FontWeight.Bold
                    ),
                    start = start + match.range.first,
                    end = start + match.range.last + 1
                )
            }

            // Highlight editable placeholder if still present
            val phIdx = line.indexOf(placeholder)
            if (phIdx >= 0) {
                addStyle(
                    style = SpanStyle(
                        color = palette.placeholderBorder,
                        background = palette.placeholderBg,
                        fontWeight = FontWeight.Bold
                    ),
                    start = start + phIdx,
                    end = start + phIdx + placeholder.length
                )
            }

            if (idx < lines.lastIndex) {
                append("\n")
            }
        }
    }
}

private fun toDevanagariDigits(value: Int): String {
    val digits = charArrayOf('०', '१', '२', '३', '४', '५', '६', '७', '८', '९')
    return value.toString().map { ch ->
        if (ch in '0'..'9') digits[ch - '0'] else ch
    }.joinToString("")
}
