package com.example.ui.model

import com.example.adb.DiscoveredEndpoint
import com.example.data.history.CommandHistoryEntity

sealed interface ConnectionStatus {
    data object Disconnected : ConnectionStatus
    data class Pairing(val host: String, val port: Int) : ConnectionStatus
    data class Connecting(val host: String, val port: Int) : ConnectionStatus
    data class Connected(val host: String, val port: Int) : ConnectionStatus
    data class Error(val message: String) : ConnectionStatus
}

enum class ConnectionTab {
    PAIR,
    CONNECT
}

enum class TerminalLineType {
    COMMAND,
    OUTPUT,
    ERROR,
    SYSTEM
}

data class TerminalLine(
    val id: Long,
    val text: String,
    val type: TerminalLineType,
    val timestamp: Long = System.currentTimeMillis()
)

data class TerminalUiState(
    val connectionStatus: ConnectionStatus = ConnectionStatus.Disconnected,
    val selectedTab: ConnectionTab = ConnectionTab.PAIR,
    val isConnectionPanelExpanded: Boolean = true,
    val isDiscovering: Boolean = false,
    val discoveredEndpoints: List<DiscoveredEndpoint> = emptyList(),
    val pairHost: String = "127.0.0.1",
    val pairPort: String = "",
    val pairCode: String = "",
    val connectHost: String = "127.0.0.1",
    val connectPort: String = "",
    val terminalLines: List<TerminalLine> = emptyList(),
    val commandInput: String = "",
    val historyItems: List<CommandHistoryEntity> = emptyList(),
    val historySearchQuery: String = "",
    val isAutoScrollEnabled: Boolean = true,
    val showHistorySheet: Boolean = false,
    val snackbarMessage: String? = null
)
