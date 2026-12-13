package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.adb.AdbMdnsDiscovery
import com.example.adb.AdbSessionRepository
import com.example.adb.DiscoveredEndpoint
import com.example.adb.EndpointType
import com.example.adb.ShellEvent
import com.example.data.history.CommandHistoryEntity
import com.example.data.history.CommandHistoryRepository
import com.example.data.history.DroidShellDatabase
import com.example.ui.model.ConnectionStatus
import com.example.ui.model.ConnectionTab
import com.example.ui.model.TerminalLine
import com.example.ui.model.TerminalLineType
import com.example.ui.model.TerminalUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong

class TerminalViewModel(
    private val adbRepository: AdbSessionRepository,
    private val mdnsDiscovery: AdbMdnsDiscovery,
    private val historyRepository: CommandHistoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TerminalUiState())
    val uiState: StateFlow<TerminalUiState> = _uiState.asStateFlow()

    private val lineIdGenerator = AtomicLong(1L)
    private var historyCursor = -1

    init {
        appendSystemLine("DroidShell siap. Aktifkan Wireless Debugging untuk pairing atau koneksi otomatis.")
        observeMdns()
        observeHistory()
        observeShellEvents()
        mdnsDiscovery.startDiscovery()
    }

    private fun observeMdns() {
        viewModelScope.launch {
            mdnsDiscovery.isDiscovering.collect { discovering ->
                _uiState.update { it.copy(isDiscovering = discovering) }
            }
        }
        viewModelScope.launch {
            mdnsDiscovery.endpoints.collect { endpoints ->
                _uiState.update { state ->
                    var nextPairHost = state.pairHost
                    var nextPairPort = state.pairPort
                    var nextConnectHost = state.connectHost
                    var nextConnectPort = state.connectPort

                    val pairingEndpoint = endpoints.firstOrNull { it.type == EndpointType.PAIRING }
                    if (pairingEndpoint != null && nextPairPort.isBlank()) {
                        nextPairHost = pairingEndpoint.host
                        nextPairPort = pairingEndpoint.port.toString()
                    }

                    val connectEndpoint = endpoints.firstOrNull { it.type == EndpointType.CONNECT }
                    if (connectEndpoint != null && nextConnectPort.isBlank()) {
                        nextConnectHost = connectEndpoint.host
                        nextConnectPort = connectEndpoint.port.toString()
                    }

                    state.copy(
                        discoveredEndpoints = endpoints,
                        pairHost = nextPairHost,
                        pairPort = nextPairPort,
                        connectHost = nextConnectHost,
                        connectPort = nextConnectPort
                    )
                }
            }
        }
    }

    private fun observeHistory() {
        viewModelScope.launch {
            historyRepository.history.collect { items ->
                _uiState.update { it.copy(historyItems = items) }
            }
        }
    }

    private fun observeShellEvents() {
        viewModelScope.launch {
            adbRepository.shellEvents.collect { event ->
                when (event) {
                    is ShellEvent.Output -> appendLine(event.line, TerminalLineType.OUTPUT)
                    is ShellEvent.Error -> {
                        appendLine("[ERROR] ${event.message}", TerminalLineType.ERROR)
                    }
                    ShellEvent.Disconnected -> {
                        _uiState.update { state ->
                            if (state.connectionStatus is ConnectionStatus.Connected) {
                                state.copy(
                                    connectionStatus = ConnectionStatus.Disconnected,
                                    isConnectionPanelExpanded = true
                                )
                            } else {
                                state
                            }
                        }
                        appendSystemLine("Sesi shell ditutup.")
                    }
                }
            }
        }
    }

    fun refreshDiscovery() {
        mdnsDiscovery.startDiscovery()
        showSnackbar("Memindai layanan Wireless Debugging via mDNS...")
    }

    fun selectTab(tab: ConnectionTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun toggleConnectionPanel() {
        _uiState.update { it.copy(isConnectionPanelExpanded = !it.isConnectionPanelExpanded) }
    }

    fun setConnectionPanelExpanded(expanded: Boolean) {
        _uiState.update { it.copy(isConnectionPanelExpanded = expanded) }
    }

    fun selectDiscoveredEndpoint(endpoint: DiscoveredEndpoint) {
        _uiState.update { state ->
            when (endpoint.type) {
                EndpointType.PAIRING -> state.copy(
                    selectedTab = ConnectionTab.PAIR,
                    pairHost = endpoint.host,
                    pairPort = endpoint.port.toString(),
                    snackbarMessage = "Endpoint pairing dipilih: ${endpoint.host}:${endpoint.port}"
                )
                EndpointType.CONNECT -> state.copy(
                    selectedTab = ConnectionTab.CONNECT,
                    connectHost = endpoint.host,
                    connectPort = endpoint.port.toString(),
                    snackbarMessage = "Endpoint koneksi dipilih: ${endpoint.host}:${endpoint.port}"
                )
            }
        }
    }

    fun onPairHostChange(value: String) {
        _uiState.update { it.copy(pairHost = value) }
    }

    fun onPairPortChange(value: String) {
        if (value.all { it.isDigit() } && value.length <= 5) {
            _uiState.update { it.copy(pairPort = value) }
        }
    }

    fun onPairCodeChange(value: String) {
        if (value.all { it.isDigit() } && value.length <= 6) {
            _uiState.update { it.copy(pairCode = value) }
        }
    }

    fun onConnectHostChange(value: String) {
        _uiState.update { it.copy(connectHost = value) }
    }

    fun onConnectPortChange(value: String) {
        if (value.all { it.isDigit() } && value.length <= 5) {
            _uiState.update { it.copy(connectPort = value) }
        }
    }

    fun pairDevice() {
        val state = _uiState.value
        val host = state.pairHost.trim().ifEmpty { "127.0.0.1" }
        val port = state.pairPort.toIntOrNull()
        val code = state.pairCode.trim()

        if (port == null || port !in 1..65535) {
            showError("Port pairing tidak valid (1–65535).")
            return
        }
        if (code.length != 6) {
            showError("Masukkan 6 digit kode pairing dari Wireless Debugging.")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(connectionStatus = ConnectionStatus.Pairing(host, port)) }
            appendSystemLine("Melakukan pairing TLS+SPAKE2 ke $host:$port...")

            val result = adbRepository.pair(host, port, code)
            result.onSuccess {
                appendSystemLine("Pairing berhasil! Perangkat mempercayai kunci DroidShell.")
                _uiState.update {
                    it.copy(
                        connectionStatus = ConnectionStatus.Disconnected,
                        selectedTab = ConnectionTab.CONNECT,
                        pairCode = "",
                        snackbarMessage = "Pairing berhasil! Silakan tekan Connect atau Auto-Connect."
                    )
                }
                mdnsDiscovery.startDiscovery()
            }.onFailure { err ->
                val message = err.message ?: "Pairing gagal."
                appendLine("[PAIR ERROR] $message", TerminalLineType.ERROR)
                _uiState.update {
                    it.copy(
                        connectionStatus = ConnectionStatus.Error(message),
                        snackbarMessage = message
                    )
                }
            }
        }
    }

    fun connectDevice() {
        val state = _uiState.value
        val host = state.connectHost.trim().ifEmpty { "127.0.0.1" }
        val port = state.connectPort.toIntOrNull()

        if (port == null || port !in 1..65535) {
            showError("Port koneksi tidak valid (1–65535).")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(connectionStatus = ConnectionStatus.Connecting(host, port)) }
            appendSystemLine("Menghubungkan ke ADB daemon $host:$port...")

            val connectResult = adbRepository.connect(host, port)
            connectResult.onSuccess {
                startShellAfterConnect(host, port)
            }.onFailure { err ->
                val message = err.message ?: "Koneksi gagal."
                appendLine("[CONNECT ERROR] $message", TerminalLineType.ERROR)
                _uiState.update {
                    it.copy(
                        connectionStatus = ConnectionStatus.Error(message),
                        snackbarMessage = message
                    )
                }
            }
        }
    }

    fun autoConnectDevice() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(connectionStatus = ConnectionStatus.Connecting("auto-mDNS", 0))
            }
            appendSystemLine("Mencoba auto-connect ke Wireless Debugging lokal...")

            val result = adbRepository.autoConnect()
            result.onSuccess {
                val state = _uiState.value
                val host = state.connectHost.ifBlank { "127.0.0.1" }
                val port = state.connectPort.toIntOrNull() ?: 5555
                startShellAfterConnect(host, port)
            }.onFailure { err ->
                val message = err.message ?: "Auto-connect gagal."
                appendLine("[AUTO-CONNECT ERROR] $message", TerminalLineType.ERROR)
                _uiState.update {
                    it.copy(
                        connectionStatus = ConnectionStatus.Error(message),
                        snackbarMessage = message
                    )
                }
            }
        }
    }

    private suspend fun startShellAfterConnect(host: String, port: Int) {
        val shellResult = adbRepository.startShellSession(viewModelScope)
        shellResult.onSuccess {
            appendSystemLine("Terhubung ke shell ($host:$port). Ketik perintah di bawah.")
            _uiState.update {
                it.copy(
                    connectionStatus = ConnectionStatus.Connected(host, port),
                    isConnectionPanelExpanded = false,
                    snackbarMessage = "Terhubung ke $host:$port"
                )
            }
        }.onFailure { err ->
            val message = err.message ?: "Gagal membuka stream shell:"
            appendLine("[SHELL ERROR] $message", TerminalLineType.ERROR)
            _uiState.update {
                it.copy(
                    connectionStatus = ConnectionStatus.Error(message),
                    snackbarMessage = message
                )
            }
        }
    }

    fun disconnectDevice() {
        viewModelScope.launch {
            adbRepository.disconnect()
            _uiState.update {
                it.copy(
                    connectionStatus = ConnectionStatus.Disconnected,
                    isConnectionPanelExpanded = true,
                    snackbarMessage = "Koneksi ADB diputuskan."
                )
            }
            appendSystemLine("Koneksi ADB diputuskan.")
        }
    }

    fun onCommandInputChange(value: String) {
        historyCursor = -1
        _uiState.update { it.copy(commandInput = value) }
    }

    fun sendCommand(overrideCommand: String? = null) {
        val commandToRun = (overrideCommand ?: _uiState.value.commandInput).trim()
        if (commandToRun.isEmpty()) return

        if (_uiState.value.connectionStatus !is ConnectionStatus.Connected) {
            showError("Hubungkan ke ADB terlebih dahulu sebelum menjalankan perintah.")
            return
        }

        if (commandToRun == "clear") {
            clearTerminal()
            _uiState.update { it.copy(commandInput = "") }
            return
        }

        viewModelScope.launch {
            appendLine("$ $commandToRun", TerminalLineType.COMMAND)
            if (overrideCommand == null) {
                _uiState.update { it.copy(commandInput = "") }
            }
            historyCursor = -1
            historyRepository.recordCommand(commandToRun)

            adbRepository.sendCommand(commandToRun).onFailure { err ->
                appendLine("[SEND ERROR] ${err.message ?: "Gagal mengirim perintah"}", TerminalLineType.ERROR)
            }
        }
    }

    fun sendInterrupt() {
        if (_uiState.value.connectionStatus !is ConnectionStatus.Connected) return
        viewModelScope.launch {
            adbRepository.sendInterrupt().onSuccess {
                appendSystemLine("^C (Interrupt dikirim)")
            }.onFailure { err ->
                appendLine("[ERROR] ${err.message ?: "Gagal mengirim Ctrl+C"}", TerminalLineType.ERROR)
            }
        }
    }

    fun stepHistoryUp() {
        val items = _uiState.value.historyItems
        if (items.isEmpty()) return
        val nextIndex = (historyCursor + 1).coerceAtMost(items.lastIndex)
        historyCursor = nextIndex
        _uiState.update { it.copy(commandInput = items[nextIndex].command) }
    }

    fun stepHistoryDown() {
        val items = _uiState.value.historyItems
        if (items.isEmpty() || historyCursor < 0) return
        val nextIndex = historyCursor - 1
        historyCursor = nextIndex
        val nextText = if (nextIndex >= 0) items[nextIndex].command else ""
        _uiState.update { it.copy(commandInput = nextText) }
    }

    fun fillCommandFromHistory(command: String) {
        _uiState.update {
            it.copy(
                commandInput = command,
                showHistorySheet = false
            )
        }
    }

    fun runCommandFromHistory(command: String) {
        _uiState.update { it.copy(showHistorySheet = false) }
        sendCommand(overrideCommand = command)
    }

    fun deleteHistoryItem(item: CommandHistoryEntity) {
        viewModelScope.launch {
            historyRepository.deleteCommand(item.id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            historyRepository.clearHistory()
            showSnackbar("Riwayat perintah dibersihkan.")
        }
    }

    fun setHistorySheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showHistorySheet = visible) }
    }

    fun onHistorySearchQueryChange(query: String) {
        _uiState.update { it.copy(historySearchQuery = query) }
    }

    fun toggleAutoScroll() {
        _uiState.update { it.copy(isAutoScrollEnabled = !it.isAutoScrollEnabled) }
    }

    fun clearTerminal() {
        _uiState.update { it.copy(terminalLines = emptyList()) }
    }

    fun getExportableTerminalText(): String {
        return _uiState.value.terminalLines.joinToString("\n") { it.text }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun showSnackbar(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    private fun showError(message: String) {
        _uiState.update {
            it.copy(
                connectionStatus = if (it.connectionStatus is ConnectionStatus.Connected) {
                    it.connectionStatus
                } else {
                    ConnectionStatus.Error(message)
                },
                snackbarMessage = message
            )
        }
    }

    private fun appendSystemLine(message: String) {
        appendLine("• $message", TerminalLineType.SYSTEM)
    }

    private fun appendLine(text: String, type: TerminalLineType) {
        val entry = TerminalLine(
            id = lineIdGenerator.getAndIncrement(),
            text = text,
            type = type
        )
        _uiState.update { state ->
            val updated = (state.terminalLines + entry).takeLast(MAX_TERMINAL_LINES)
            state.copy(terminalLines = updated)
        }
    }

    override fun onCleared() {
        mdnsDiscovery.stopDiscovery()
        super.onCleared()
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val appContext = context.applicationContext
            val db = DroidShellDatabase.getInstance(appContext)
            return TerminalViewModel(
                adbRepository = AdbSessionRepository(appContext),
                mdnsDiscovery = AdbMdnsDiscovery(appContext),
                historyRepository = CommandHistoryRepository(db.commandHistoryDao())
            ) as T
        }
    }

    companion object {
        private const val MAX_TERMINAL_LINES = 1200
    }
}
