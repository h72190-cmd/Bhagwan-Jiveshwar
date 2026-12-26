package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AartiDao {
    @Query("SELECT * FROM aarti_sections ORDER BY displayOrder ASC")
    fun observeAllSections(): Flow<List<AartiSectionEntity>>

    @Query("SELECT * FROM aarti_sections WHERE id = :id")
    fun observeSectionById(id: Int): Flow<AartiSectionEntity?>

    @Query("SELECT COUNT(*) FROM aarti_sections")
    suspend fun countSections(): Int

    @Query("SELECT * FROM aarti_sections WHERE id = :id")
    suspend fun getSectionById(id: Int): AartiSectionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sections: List<AartiSectionEntity>)

    @Update
    suspend fun updateSection(section: AartiSectionEntity)

    @Query("UPDATE aarti_sections SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmarked(id: Int, bookmarked: Boolean)
}
