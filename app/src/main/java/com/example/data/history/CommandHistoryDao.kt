package com.example.data.history

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CommandHistoryDao {
    @Query("SELECT * FROM command_history ORDER BY lastUsedAt DESC LIMIT 150")
    fun observeHistory(): Flow<List<CommandHistoryEntity>>

    @Query("SELECT * FROM command_history WHERE command = :command LIMIT 1")
    suspend fun findByCommand(command: String): CommandHistoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CommandHistoryEntity)

    @Query("UPDATE command_history SET lastUsedAt = :timestamp, useCount = useCount + 1 WHERE id = :id")
    suspend fun touchCommand(id: Long, timestamp: Long)

    @Query("DELETE FROM command_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM command_history")
    suspend fun clearAll()
}
