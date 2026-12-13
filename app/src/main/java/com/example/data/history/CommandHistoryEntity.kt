package com.example.data.history

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "command_history",
    indices = [Index(value = ["command"], unique = true)]
)
data class CommandHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val command: String,
    val lastUsedAt: Long = System.currentTimeMillis(),
    val useCount: Int = 1
)
