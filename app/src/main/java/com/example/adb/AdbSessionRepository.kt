package com.example.adb

import android.content.Context
import io.github.muntashirakon.adb.AdbStream
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.OutputStream

sealed interface ShellEvent {
    data class Output(val line: String) : ShellEvent
    data class Error(val message: String) : ShellEvent
    data object Disconnected : ShellEvent
}

class AdbSessionRepository(context: Context) {
    private val appContext = context.applicationContext
    private val adbManager: DroidAdbConnectionManager by lazy {
        DroidAdbConnectionManager.getInstance(appContext)
    }

    private var activeStream: AdbStream? = null
    private var outputStream: OutputStream? = null
    private var readerJob: Job? = null

    private val _shellEvents = MutableSharedFlow<ShellEvent>(extraBufferCapacity = 128)
    val shellEvents: SharedFlow<ShellEvent> = _shellEvents.asSharedFlow()

    suspend fun pair(host: String, port: Int, pairingCode: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val success = adbManager.pair(host.trim(), port, pairingCode.trim())
                if (!success) {
                    error("Pairing ditolak oleh perangkat. Periksa kembali port dan kode 6 digit.")
                }
            }
        }

    suspend fun connect(host: String, port: Int): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                disconnectInternal()
                val connected = adbManager.connect(host.trim(), port)
                if (!connected) {
                    error("Gagal terhubung ke $host:$port. Pastikan Wireless Debugging aktif dan sudah paired.")
                }
            }
        }

    suspend fun autoConnect(timeoutMs: Long = 5_000L): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                disconnectInternal()
                val connected = adbManager.autoConnect(appContext, timeoutMs)
                if (!connected) {
                    error("Auto-connect timeout. Pastikan Wireless Debugging aktif dan perangkat sudah paired.")
                }
            }
        }

    suspend fun startShellSession(scope: CoroutineScope): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                closeStreamInternal()
                val stream = adbManager.openStream("shell:")
                activeStream = stream
                outputStream = stream.openOutputStream()

                readerJob = scope.launch(Dispatchers.IO) {
                    runCatching {
                        val inputStream = stream.openInputStream()
                        val buffer = ByteArray(4096)
                        val pending = StringBuilder()
                        while (isActive && !stream.isClosed) {
                            val bytesRead = inputStream.read(buffer)
                            if (bytesRead == -1) break
                            if (bytesRead > 0) {
                                val chunk = String(buffer, 0, bytesRead, Charsets.UTF_8)
                                    .replace("\r\n", "\n")
                                    .replace("\r", "\n")
                                    .replace(ANSI_ESCAPE_REGEX, "")
                                pending.append(chunk)
                                var newlineIndex = pending.indexOf('\n')
                                while (newlineIndex >= 0) {
                                    val line = pending.substring(0, newlineIndex)
                                    pending.delete(0, newlineIndex + 1)
                                    _shellEvents.emit(ShellEvent.Output(line))
                                    newlineIndex = pending.indexOf('\n')
                                }
                                if (pending.isNotEmpty() && inputStream.available() == 0) {
                                    _shellEvents.emit(ShellEvent.Output(pending.toString()))
                                    pending.clear()
                                }
                            }
                        }
                        if (pending.isNotEmpty()) {
                            _shellEvents.emit(ShellEvent.Output(pending.toString()))
                        }
                    }.onFailure { throwable ->
                        if (isActive) {
                            _shellEvents.emit(
                                ShellEvent.Error(throwable.message ?: "Aliran shell terputus")
                            )
                        }
                    }
                    _shellEvents.emit(ShellEvent.Disconnected)
                }
            }
        }

    suspend fun sendCommand(command: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val stream = outputStream ?: error("Sesi shell belum aktif.")
                val payload = if (command.endsWith("\n")) command else "$command\n"
                stream.write(payload.toByteArray(Charsets.UTF_8))
                stream.flush()
            }
        }

    suspend fun sendInterrupt(): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val stream = outputStream ?: error("Sesi shell belum aktif.")
                stream.write(byteArrayOf(0x03)) // ASCII ETX (Ctrl+C)
                stream.flush()
            }
        }

    suspend fun disconnect() {
        withContext(Dispatchers.IO) {
            disconnectInternal()
        }
    }

    private fun closeStreamInternal() {
        readerJob?.cancel()
        readerJob = null
        runCatching { outputStream?.close() }
        outputStream = null
        runCatching { activeStream?.close() }
        activeStream = null
    }

    private fun disconnectInternal() {
        closeStreamInternal()
        runCatching { adbManager.disconnect() }
    }

    companion object {
        private val ANSI_ESCAPE_REGEX = Regex("\\u001B\\[[;\\d]*[ -/]*[@-~]")
    }
}
