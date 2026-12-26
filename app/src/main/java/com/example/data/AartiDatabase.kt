package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [AartiSectionEntity::class], version = 1, exportSchema = false)
abstract class AartiDatabase : RoomDatabase() {
    abstract fun aartiDao(): AartiDao

    companion object {
        @Volatile
        private var INSTANCE: AartiDatabase? = null

        fun getInstance(context: Context): AartiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AartiDatabase::class.java,
                    "jiveshwar_nityaseva.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
