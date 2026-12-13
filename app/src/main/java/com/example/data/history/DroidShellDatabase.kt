package com.example.data.history

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [CommandHistoryEntity::class], version = 1, exportSchema = false)
abstract class DroidShellDatabase : RoomDatabase() {
    abstract fun commandHistoryDao(): CommandHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: DroidShellDatabase? = null

        fun getInstance(context: Context): DroidShellDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DroidShellDatabase::class.java,
                    "droidshell.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
