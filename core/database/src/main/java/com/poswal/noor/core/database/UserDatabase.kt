package com.poswal.noor.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * The user's own data (`user.db`). It is the only database that is backed up (see backup_rules.xml).
 * Only notes for now; bookmarks and reading position are still in DataStore.
 */
@Database(entities = [NoteEntity::class], version = 1, exportSchema = true)
abstract class UserDatabase : RoomDatabase() {
    abstract fun notes(): NoteDao

    companion object {
        const val FILE_NAME = "user.db"

        @Volatile
        private var instance: UserDatabase? = null

        fun get(context: Context): UserDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, UserDatabase::class.java, FILE_NAME).build().also { instance = it }
        }
    }
}
