package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ProjectEntity::class, CodeFileEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CodeForgeDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun codeFileDao(): CodeFileDao

    companion object {
        @Volatile
        private var INSTANCE: CodeForgeDatabase? = null

        fun getInstance(context: Context): CodeForgeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CodeForgeDatabase::class.java,
                    "codeforge.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
