package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.VerticalAlignBottom
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.history.CommandHistoryEntity
import com.example.ui.model.ConnectionStatus
import com.example.ui.model.TerminalLine
import com.example.ui.model.TerminalLineType
import com.example.ui.model.TerminalUiState
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PhosphorEmerald
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TerminalDeepBg
import com.example.ui.theme.TerminalOutputTextStyle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun TerminalConsole(
    uiState: TerminalUiState,
    onCommandInputChange: (String) -> Unit,
    onSendCommand: () -> Unit,
    onSendInterrupt: () -> Unit,
    onClearTerminal: () -> Unit,
    onCopyOutput: () -> Unit,
    onToggleAutoScroll: () -> Unit,
    onStepHistoryUp: () -> Unit,
    onStepHistoryDown: () -> Unit,
    onOpenHistorySheet: () -> Unit,
    onSelectRecentCommand: (CommandHistoryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val isConnected = uiState.connectionStatus is ConnectionStatus.Connected

    LaunchedEffect(uiState.terminalLines.size, uiState.isAutoScrollEnabled) {
        if (uiState.isAutoScrollEnabled && uiState.terminalLines.isNotEmpty()) {
            listState.animateScrollToItem(uiState.terminalLines.lastIndex)
        }
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        shape = RoundedCornerShape(16.dp),
        color = TerminalDeepBg,
        border = BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Terminal Utility Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceDark)
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Terminal,
                        contentDescription = null,
                        tint = if (isConnected) PhosphorEmerald else TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isConnected) "adb-shell://" else "shell (offline)",
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isConnected) PhosphorEmerald else TextSecondary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onSendInterrupt,
                        enabled = isConnected,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("terminal_ctrl_c_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.StopCircle,
                            contentDescription = "Kirim Ctrl+C",
                            tint = if (isConnected) CoralError else TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleAutoScroll,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("terminal_autoscroll_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerticalAlignBottom,
                            contentDescription = "Auto Scroll",
                            tint = if (uiState.isAutoScrollEnabled) ElectricCyan else TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onCopyOutput,
                        enabled = uiState.terminalLines.isNotEmpty(),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("terminal_copy_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Salin output terminal",
                            tint = if (uiState.terminalLines.isNotEmpty()) TextSecondary else TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onClearTerminal,
                        enabled = uiState.terminalLines.isNotEmpty(),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("terminal_clear_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Bersihkan terminal",
                            tint = if (uiState.terminalLines.isNotEmpty()) TextSecondary else TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Output Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (uiState.terminalLines.isEmpty()) {
                    TerminalEmptyState(
                        isConnected = isConnected,
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    SelectionContainer {
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("terminal_output_list")
                        ) {
                            items(
                                items = uiState.terminalLines,
                                key = { it.id }
                            ) { line ->
                                TerminalLineRow(line = line)
                            }
                        }
                    }
                }
            }

            // Recent History Ribbon
            if (uiState.historyItems.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceDark.copy(alpha = 0.7f))
                ) {
                    items(
                        items = uiState.historyItems.take(10),
                        key = { it.id }
                    ) { item ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SurfaceElevated,
                            border = BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSelectRecentCommand(item) }
                                .testTag("recent_history_chip_${item.id}")
                        ) {
                            Text(
                                text = item.command,
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Command Input Bar
            Surface(
                color = SurfaceDark,
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onOpenHistorySheet,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("open_history_sheet_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "Buka riwayat perintah",
                            tint = ElectricCyan
                        )
                    }

                    Text(
                        text = "$",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = if (isConnected) PhosphorEmerald else TextMuted,
                        modifier = Modifier.padding(end = 8.dp)
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (uiState.commandInput.isEmpty()) {
                            Text(
                                text = if (isConnected) "ketik perintah shell..." else "hubungkan ADB dahulu...",
                                style = TerminalOutputTextStyle,
                                color = TextMuted
                            )
                        }
                        BasicTextField(
                            value = uiState.commandInput,
                            onValueChange = onCommandInputChange,
                            singleLine = true,
                            textStyle = TerminalOutputTextStyle.copy(color = TextPrimary),
                            cursorBrush = SolidColor(PhosphorEmerald),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { onSendCommand() }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("terminal_command_input")
                        )
                    }

                    IconButton(
                        onClick = onStepHistoryUp,
                        enabled = uiState.historyItems.isNotEmpty(),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("history_up_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowUp,
                            contentDescription = "Perintah sebelumnya",
                            tint = if (uiState.historyItems.isNotEmpty()) TextSecondary else TextMuted
                        )
                    }

                    IconButton(
                        onClick = onStepHistoryDown,
                        enabled = uiState.historyItems.isNotEmpty(),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("history_down_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = "Perintah berikutnya",
                            tint = if (uiState.historyItems.isNotEmpty()) TextSecondary else TextMuted
                        )
                    }

                    IconButton(
                        onClick = onSendCommand,
                        enabled = isConnected && uiState.commandInput.isNotBlank(),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("send_command_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Jalankan perintah",
                            tint = if (isConnected && uiState.commandInput.isNotBlank()) {
                                PhosphorEmerald
                            } else {
                                TextMuted
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TerminalLineRow(line: TerminalLine) {
    val color = when (line.type) {
        TerminalLineType.COMMAND -> PhosphorEmerald
        TerminalLineType.OUTPUT -> TextPrimary
        TerminalLineType.ERROR -> CoralError
        TerminalLineType.SYSTEM -> ElectricCyan
    }
    Text(
        text = line.text,
        style = TerminalOutputTextStyle,
        color = color,
        fontWeight = if (line.type == TerminalLineType.COMMAND) FontWeight.SemiBold else FontWeight.Normal,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun TerminalEmptyState(
    isConnected: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Terminal,
            contentDescription = null,
            tint = if (isConnected) PhosphorEmerald else TextMuted,
            modifier = Modifier.size(36.dp)
        )
        Text(
            text = if (isConnected) "Sesi Shell Siap" else "Terminal Menunggu Koneksi",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
        Text(
            text = if (isConnected) {
                "Contoh: pm list packages, getprop ro.build.version.release, atau logcat -d"
            } else {
                "Lakukan Pair sekali dengan kode 6 digit lalu tekan Connect."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}
