package com.poswal.noor.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * The search index (`content.db`). It is built from the Quran cache files and can be deleted at any time;
 * it is NOT backed up (backup_rules.xml lists `user.db` only). A version change drops it and the app builds it again.
 */
@Database(
    entities = [SearchAyahEntity::class, SearchAyahFts::class, SearchIndexedEntity::class],
    version = 1,
    exportSchema = true
)
abstract class ContentDatabase : RoomDatabase() {
    abstract fun search(): SearchDao

    companion object {
        const val FILE_NAME = "content.db"

        @Volatile
        private var instance: ContentDatabase? = null

        fun get(context: Context): ContentDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, ContentDatabase::class.java, FILE_NAME)
                .fallbackToDestructiveMigration(true)
                .build()
                .also { instance = it }
        }
    }
}
