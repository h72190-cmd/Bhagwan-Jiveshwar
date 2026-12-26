package com.example.data

import kotlinx.coroutines.flow.Flow

class AartiRepository(private val dao: AartiDao) {
    val allSections: Flow<List<AartiSectionEntity>> = dao.observeAllSections()

    suspend fun ensureSeeded() {
        if (dao.countSections() == 0) {
            dao.insertAll(DefaultAartiData.sections)
        } else {
            listOf(3, 6).forEach { id ->
                val item = dao.getSectionById(id) ?: return@forEach
                val newMenuTitle = item.menuTitle.replace("जिवेश्वर", "जिव्हेश्वर")
                val newScreenTitle = item.screenTitle.replace("जिवेश्वर", "जिव्हेश्वर")
                var newLyrics = item.lyrics.replace("जिवेश्वर", "जिव्हेश्वर")
                var newPlaceholderFlag = item.hasPlaceholderNote
                if (id == 3 && !item.isEdited && newLyrics.contains(DefaultAartiData.PLACEHOLDER_MARKER)) {
                    newLyrics = newLyrics.replace(DefaultAartiData.PLACEHOLDER_MARKER, "विसरती")
                    newPlaceholderFlag = false
                }
                if (newMenuTitle != item.menuTitle ||
                    newScreenTitle != item.screenTitle ||
                    newLyrics != item.lyrics ||
                    newPlaceholderFlag != item.hasPlaceholderNote
                ) {
                    dao.updateSection(
                        item.copy(
                            menuTitle = newMenuTitle,
                            screenTitle = newScreenTitle,
                            lyrics = newLyrics,
                            hasPlaceholderNote = newPlaceholderFlag,
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                }
            }
        }
    }

    suspend fun toggleBookmark(id: Int) {
        val current = dao.getSectionById(id) ?: return
        dao.setBookmarked(id, !current.isBookmarked)
    }

    suspend fun updateSection(id: Int, title: String, subtitle: String, lyrics: String) {
        val current = dao.getSectionById(id) ?: return
        val stillHasPlaceholder = lyrics.contains(DefaultAartiData.PLACEHOLDER_MARKER)
        dao.updateSection(
            current.copy(
                screenTitle = title.trim().ifEmpty { current.screenTitle },
                subtitle = subtitle.trim(),
                lyrics = lyrics.trim(),
                isEdited = true,
                hasPlaceholderNote = stillHasPlaceholder,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun resetSectionToDefault(id: Int) {
        val defaultSection = DefaultAartiData.defaultById(id) ?: return
        val current = dao.getSectionById(id)
        dao.updateSection(
            defaultSection.copy(
                isBookmarked = current?.isBookmarked ?: false,
                isEdited = false,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun resetAllToDefault() {
        val updated = DefaultAartiData.sections.map { defaultItem ->
            val current = dao.getSectionById(defaultItem.id)
            defaultItem.copy(
                isBookmarked = current?.isBookmarked ?: false,
                isEdited = false,
                updatedAt = System.currentTimeMillis()
            )
        }
        dao.insertAll(updated)
    }
}
