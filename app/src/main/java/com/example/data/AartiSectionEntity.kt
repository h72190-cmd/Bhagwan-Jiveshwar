package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "aarti_sections")
data class AartiSectionEntity(
    @PrimaryKey val id: Int,
    val displayOrder: Int,
    val menuTitle: String,
    val screenTitle: String,
    val subtitle: String,
    val lyrics: String,
    val isBookmarked: Boolean = false,
    val isEdited: Boolean = false,
    val hasPlaceholderNote: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
