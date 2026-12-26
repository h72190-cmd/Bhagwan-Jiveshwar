package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AartiSectionEntity
import com.example.data.ReaderPreferences
import com.example.ui.components.AdBanner
import com.example.ui.components.DevotionalPageFrame
import com.example.ui.components.OrnateMenuDivider
import com.example.ui.components.SmallLotusDivider
import com.example.ui.theme.DevotionalPalette
import com.example.ui.theme.NotoSansDevanagari
import com.example.ui.theme.NotoSerifDevanagari

@Composable
fun HomeScreen(
    sections: List<AartiSectionEntity>,
    preferences: ReaderPreferences,
    palette: DevotionalPalette,
    selectedSectionId: Int?,
    onSectionClick: (Int) -> Unit,
    onToggleDarkMode: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenBookmarks: () -> Unit,
    showBanner: Boolean = true,
    modifier: Modifier = Modifier
) {
    val lastOpened = remember(sections, preferences.lastOpenedSectionId) {
        sections.find { it.id == preferences.lastOpenedSectionId }
    }
    val bookmarkCount = remember(sections) {
        sections.count { it.isBookmarked }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.topBarBg)
    ) {
        // Slim traditional deep-sindoor top trim bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.topBarBg)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onOpenBookmarks,
                modifier = Modifier.testTag("home_bookmarks_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Bookmark,
                        contentDescription = stringResource(R.string.home_favorites_title),
                        tint = palette.topBarContent,
                        modifier = Modifier.size(22.dp)
                    )
                    if (bookmarkCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(palette.pageCenter)
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.home_footer_invocation),
                fontFamily = NotoSerifDevanagari,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = palette.topBarContent.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f)
            )

            IconButton(
                onClick = onToggleDarkMode,
                modifier = Modifier.testTag("home_dark_mode_button")
            ) {
                Icon(
                    imageVector = if (preferences.isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = if (preferences.isDarkMode) {
                        stringResource(R.string.cd_light_mode)
                    } else {
                        stringResource(R.string.cd_dark_mode)
                    },
                    tint = palette.topBarContent,
                    modifier = Modifier.size(22.dp)
                )
            }

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.testTag("home_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                    tint = palette.topBarContent,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // Golden-yellow damask traditional pooja-book page
        DevotionalPageFrame(
            palette = palette,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            showOrnamentalBorder = true,
            contentPaddingHorizontal = 18.dp,
            contentPaddingVertical = 14.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(6.dp))

                    // Sacred circular medallion of Shri Jivheshwar Bhagwan
                    Box(
                        modifier = Modifier
                            .size(94.dp)
                            .border(
                                width = 2.5.dp,
                                color = palette.cornerScrollColor,
                                shape = CircleShape
                            )
                            .padding(3.dp)
                            .border(
                                width = 1.dp,
                                color = palette.dividerRed.copy(alpha = 0.7f),
                                shape = CircleShape
                            )
                            .clip(CircleShape)
                            .background(palette.pageCenter)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_jiveshwar_official),
                            contentDescription = stringResource(R.string.home_main_deity_heading),
                            contentScale = ContentScale.Crop,
                            alignment = androidx.compose.ui.BiasAlignment(0f, -0.35f),
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Required top heading
                    Text(
                        text = stringResource(R.string.home_main_deity_heading),
                        fontFamily = NotoSerifDevanagari,
                        fontWeight = FontWeight.Bold,
                        fontSize = 25.sp,
                        lineHeight = 34.sp,
                        color = palette.headingColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    // Required subtitle
                    Text(
                        text = stringResource(R.string.home_subtitle),
                        fontFamily = NotoSerifDevanagari,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp,
                        color = palette.subtitleColor,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    SmallLotusDivider(palette = palette)
                    Spacer(modifier = Modifier.height(10.dp))

                    // EXACTLY SIX large decorative menu buttons stacked vertically,
                    // separated by the signature ornate diamond-tipped horizontal dividers.
                    sections.take(6).forEachIndexed { index, section ->
                        OrnateMenuItemButton(
                            section = section,
                            isSelected = selectedSectionId == section.id,
                            palette = palette,
                            onClick = { onSectionClick(section.id) }
                        )
                        if (index < 5) {
                            OrnateMenuDivider(
                                palette = palette,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }

        // Compact traditional bottom bar: resume last read / offline indicator + respectful banner
        Surface(
            color = palette.bottomBarBg,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (lastOpened != null && preferences.hasOpenedAnySection) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSectionClick(lastOpened.id) }
                                .padding(horizontal = 8.dp, vertical = 8.dp)
                                .testTag("home_continue_button"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = null,
                                tint = palette.topBarContent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${stringResource(R.string.home_continue_reading)} ${lastOpened.menuTitle}",
                                fontFamily = NotoSansDevanagari,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.topBarContent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WifiOff,
                                contentDescription = null,
                                tint = palette.topBarContent.copy(alpha = 0.85f),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.home_offline_badge),
                                fontFamily = NotoSansDevanagari,
                                fontSize = 12.sp,
                                color = palette.topBarContent.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
                if (showBanner) {
                    AdBanner(palette = palette)
                }
            }
        }
    }
}

@Composable
private fun OrnateMenuItemButton(
    section: AartiSectionEntity,
    isSelected: Boolean,
    palette: DevotionalPalette,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(shape)
            .then(
                if (isSelected) {
                    Modifier
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    palette.dividerRed.copy(alpha = 0.0f),
                                    palette.dividerRed.copy(alpha = if (palette.isDark) 0.30f else 0.14f),
                                    palette.dividerRed.copy(alpha = 0.0f)
                                )
                            )
                        )
                } else {
                    Modifier
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = palette.headingColor.copy(alpha = 0.25f)),
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("menu_section_${section.id}"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = section.menuTitle,
            fontFamily = NotoSerifDevanagari,
            fontWeight = FontWeight.Bold,
            fontSize = 21.sp,
            lineHeight = 28.sp,
            color = palette.headingColor,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        if (section.isBookmarked) {
            Icon(
                imageVector = Icons.Rounded.Bookmark,
                contentDescription = stringResource(R.string.home_favorites_title),
                tint = palette.dividerRed,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(18.dp)
            )
        }
    }
}
