package com.example.data.history

import kotlinx.coroutines.flow.Flow

class CommandHistoryRepository(private val dao: CommandHistoryDao) {
    val history: Flow<List<CommandHistoryEntity>> = dao.observeHistory()

    suspend fun recordCommand(rawCommand: String) {
        val trimmed = rawCommand.trim()
        if (trimmed.isEmpty()) return
        val now = System.currentTimeMillis()
        val existing = dao.findByCommand(trimmed)
        if (existing != null) {
            dao.touchCommand(existing.id, now)
        } else {
            dao.insert(
                CommandHistoryEntity(
                    command = trimmed,
                    lastUsedAt = now,
                    useCount = 1
                )
            )
        }
    }

    suspend fun deleteCommand(id: Long) {
        dao.deleteById(id)
    }

    suspend fun clearHistory() {
        dao.clearAll()
    }
}
