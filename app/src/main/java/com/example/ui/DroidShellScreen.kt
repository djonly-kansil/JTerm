package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.CommandHistorySheet
import com.example.ui.components.ConnectionPanel
import com.example.ui.components.TerminalConsole
import com.example.ui.model.ConnectionStatus
import com.example.ui.model.TerminalUiState
import com.example.ui.theme.AmberSignal
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PhosphorEmerald
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DroidShellScreen(
    viewModel: TerminalViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.consumeSnackbar()
        }
    }

    Scaffold(
        containerColor = ObsidianBg,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(ObsidianBg, SurfaceDark.copy(alpha = 0.45f), ObsidianBg)
                    )
                )
                .padding(innerPadding)
                .imePadding()
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                val isExpandedScreen = maxWidth >= 840.dp

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TopStatusHeader(
                        uiState = uiState,
                        showToggleButton = !isExpandedScreen,
                        onToggleConnectionPanel = viewModel::toggleConnectionPanel,
                        onOpenHistory = { viewModel.setHistorySheetVisible(true) }
                    )

                    if (isExpandedScreen) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ConnectionPanel(
                                uiState = uiState,
                                onSelectTab = viewModel::selectTab,
                                onRefreshDiscovery = viewModel::refreshDiscovery,
                                onSelectEndpoint = viewModel::selectDiscoveredEndpoint,
                                onPairHostChange = viewModel::onPairHostChange,
                                onPairPortChange = viewModel::onPairPortChange,
                                onPairCodeChange = viewModel::onPairCodeChange,
                                onConnectHostChange = viewModel::onConnectHostChange,
                                onConnectPortChange = viewModel::onConnectPortChange,
                                onPairClick = viewModel::pairDevice,
                                onConnectClick = viewModel::connectDevice,
                                onAutoConnectClick = viewModel::autoConnectDevice,
                                onDisconnectClick = viewModel::disconnectDevice,
                                onOpenDeveloperSettings = { openDeveloperSettings(context, viewModel) },
                                scrollable = true,
                                modifier = Modifier
                                    .width(380.dp)
                                    .fillMaxHeight()
                            )

                            TerminalConsole(
                                uiState = uiState,
                                onCommandInputChange = viewModel::onCommandInputChange,
                                onSendCommand = { viewModel.sendCommand() },
                                onSendInterrupt = viewModel::sendInterrupt,
                                onClearTerminal = viewModel::clearTerminal,
                                onCopyOutput = { copyTerminalToClipboard(context, viewModel) },
                                onToggleAutoScroll = viewModel::toggleAutoScroll,
                                onStepHistoryUp = viewModel::stepHistoryUp,
                                onStepHistoryDown = viewModel::stepHistoryDown,
                                onOpenHistorySheet = { viewModel.setHistorySheetVisible(true) },
                                onSelectRecentCommand = { viewModel.fillCommandFromHistory(it.command) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    } else {
                        AnimatedVisibility(visible = uiState.isConnectionPanelExpanded) {
                            ConnectionPanel(
                                uiState = uiState,
                                onSelectTab = viewModel::selectTab,
                                onRefreshDiscovery = viewModel::refreshDiscovery,
                                onSelectEndpoint = viewModel::selectDiscoveredEndpoint,
                                onPairHostChange = viewModel::onPairHostChange,
                                onPairPortChange = viewModel::onPairPortChange,
                                onPairCodeChange = viewModel::onPairCodeChange,
                                onConnectHostChange = viewModel::onConnectHostChange,
                                onConnectPortChange = viewModel::onConnectPortChange,
                                onPairClick = viewModel::pairDevice,
                                onConnectClick = viewModel::connectDevice,
                                onAutoConnectClick = viewModel::autoConnectDevice,
                                onDisconnectClick = viewModel::disconnectDevice,
                                onOpenDeveloperSettings = { openDeveloperSettings(context, viewModel) }
                            )
                        }

                        TerminalConsole(
                            uiState = uiState,
                            onCommandInputChange = viewModel::onCommandInputChange,
                            onSendCommand = { viewModel.sendCommand() },
                            onSendInterrupt = viewModel::sendInterrupt,
                            onClearTerminal = viewModel::clearTerminal,
                            onCopyOutput = { copyTerminalToClipboard(context, viewModel) },
                            onToggleAutoScroll = viewModel::toggleAutoScroll,
                            onStepHistoryUp = viewModel::stepHistoryUp,
                            onStepHistoryDown = viewModel::stepHistoryDown,
                            onOpenHistorySheet = { viewModel.setHistorySheetVisible(true) },
                            onSelectRecentCommand = { viewModel.fillCommandFromHistory(it.command) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        )
                    }
                }
            }
        }
    }

    if (uiState.showHistorySheet) {
        CommandHistorySheet(
            historyItems = uiState.historyItems,
            searchQuery = uiState.historySearchQuery,
            isConnected = uiState.connectionStatus is ConnectionStatus.Connected,
            onSearchQueryChange = viewModel::onHistorySearchQueryChange,
            onFillCommand = viewModel::fillCommandFromHistory,
            onRunCommand = viewModel::runCommandFromHistory,
            onDeleteItem = viewModel::deleteHistoryItem,
            onClearAll = viewModel::clearAllHistory,
            onDismiss = { viewModel.setHistorySheetVisible(false) }
        )
    }
}

@Composable
private fun TopStatusHeader(
    uiState: TerminalUiState,
    showToggleButton: Boolean,
    onToggleConnectionPanel: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val (statusLabel, targetColor) = when (val status = uiState.connectionStatus) {
        is ConnectionStatus.Connected -> "${status.host}:${status.port}" to PhosphorEmerald
        is ConnectionStatus.Pairing -> "PAIRING ${status.port}" to AmberSignal
        is ConnectionStatus.Connecting -> "CONNECTING..." to ElectricCyan
        is ConnectionStatus.Error -> "ERROR" to CoralError
        ConnectionStatus.Disconnected -> "TERPUTUS" to TextMuted
    }
    val statusColor by animateColorAsState(targetValue = targetColor, label = "statusColor")

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "DroidShell",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(enabled = showToggleButton, onClick = onToggleConnectionPanel)
                        .testTag("connection_status_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(statusColor)
                        )
                        Text(
                            text = statusLabel,
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = statusColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onOpenHistory,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("header_history_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = "Riwayat perintah",
                        tint = ElectricCyan
                    )
                }

                if (showToggleButton) {
                    IconButton(
                        onClick = onToggleConnectionPanel,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("toggle_connection_panel_button")
                    ) {
                        Icon(
                            imageVector = if (uiState.isConnectionPanelExpanded) {
                                Icons.Default.ExpandLess
                            } else {
                                Icons.Default.ExpandMore
                            },
                            contentDescription = if (uiState.isConnectionPanelExpanded) {
                                "Sembunyikan panel koneksi"
                            } else {
                                "Tampilkan panel koneksi"
                            },
                            tint = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

private fun openDeveloperSettings(context: Context, viewModel: TerminalViewModel) {
    val devIntent = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching {
        context.startActivity(devIntent)
    }.onFailure {
        val fallbackIntent = Intent(Settings.ACTION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(fallbackIntent)
        }.onFailure {
            viewModel.showSnackbar("Buka Pengaturan → Opsi Developer → Wireless Debugging secara manual.")
        }
    }
}

private fun copyTerminalToClipboard(context: Context, viewModel: TerminalViewModel) {
    val text = viewModel.getExportableTerminalText()
    if (text.isBlank()) return
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("DroidShell Output", text))
    viewModel.showSnackbar("Output terminal disalin ke clipboard.")
}
