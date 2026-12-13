package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WifiFind
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.adb.DiscoveredEndpoint
import com.example.adb.EndpointType
import com.example.ui.model.ConnectionStatus
import com.example.ui.model.ConnectionTab
import com.example.ui.model.TerminalUiState
import com.example.ui.theme.AmberSignal
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CoralError
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PhosphorEmerald
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConnectionPanel(
    uiState: TerminalUiState,
    onSelectTab: (ConnectionTab) -> Unit,
    onRefreshDiscovery: () -> Unit,
    onSelectEndpoint: (DiscoveredEndpoint) -> Unit,
    onPairHostChange: (String) -> Unit,
    onPairPortChange: (String) -> Unit,
    onPairCodeChange: (String) -> Unit,
    onConnectHostChange: (String) -> Unit,
    onConnectPortChange: (String) -> Unit,
    onPairClick: () -> Unit,
    onConnectClick: () -> Unit,
    onAutoConnectClick: () -> Unit,
    onDisconnectClick: () -> Unit,
    onOpenDeveloperSettings: () -> Unit,
    modifier: Modifier = Modifier,
    scrollable: Boolean = false
) {
    val isBusy = uiState.connectionStatus is ConnectionStatus.Pairing ||
        uiState.connectionStatus is ConnectionStatus.Connecting
    val isConnected = uiState.connectionStatus is ConnectionStatus.Connected

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, BorderSubtle),
        tonalElevation = 2.dp
    ) {
        val columnModifier = if (scrollable) {
            Modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        } else {
            Modifier.padding(16.dp)
        }

        Column(
            modifier = columnModifier,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header + Shortcut Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Wireless Debugging",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Buka Split-Screen dengan Opsi Developer untuk melihat kode",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                IconButton(
                    onClick = onOpenDeveloperSettings,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("open_dev_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Buka Opsi Developer",
                        tint = ElectricCyan
                    )
                }
            }

            // mDNS Discovery Radar Card
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SurfaceElevated,
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.WifiFind,
                                contentDescription = "mDNS Radar",
                                tint = if (uiState.isDiscovering) ElectricCyan else TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (uiState.isDiscovering) {
                                    "mDNS Auto-Detect Aktif"
                                } else {
                                    "mDNS Auto-Detect Siaga"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                        }
                        IconButton(
                            onClick = onRefreshDiscovery,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("refresh_mdns_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Pindai ulang mDNS",
                                tint = ElectricCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    if (uiState.discoveredEndpoints.isEmpty()) {
                        Text(
                            text = "Belum ada port terdeteksi. Aktifkan Wireless Debugging atau ketuk 'Pasangkan perangkat dengan kode' di Setelan.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            uiState.discoveredEndpoints.forEach { endpoint ->
                                DiscoveredEndpointChip(
                                    endpoint = endpoint,
                                    onClick = { onSelectEndpoint(endpoint) }
                                )
                            }
                        }
                    }
                }
            }

            // Pair vs Connect Tabs
            TabRow(
                selectedTabIndex = uiState.selectedTab.ordinal,
                containerColor = SurfaceElevated,
                contentColor = PhosphorEmerald,
                indicator = { tabPositions ->
                    SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[uiState.selectedTab.ordinal]),
                        color = PhosphorEmerald
                    )
                },
                modifier = Modifier.clip(RoundedCornerShape(10.dp))
            ) {
                Tab(
                    selected = uiState.selectedTab == ConnectionTab.PAIR,
                    onClick = { onSelectTab(ConnectionTab.PAIR) },
                    modifier = Modifier.testTag("tab_pair"),
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Key,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Text("Pair (6-Digit)")
                        }
                    }
                )
                Tab(
                    selected = uiState.selectedTab == ConnectionTab.CONNECT,
                    onClick = { onSelectTab(ConnectionTab.CONNECT) },
                    modifier = Modifier.testTag("tab_connect"),
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Link,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Text("Connect")
                        }
                    }
                )
            }

            // Form Content
            when (uiState.selectedTab) {
                ConnectionTab.PAIR -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TerminalTextField(
                            value = uiState.pairHost,
                            onValueChange = onPairHostChange,
                            label = "IP Address",
                            placeholder = "127.0.0.1",
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("pair_host_input")
                        )
                        TerminalTextField(
                            value = uiState.pairPort,
                            onValueChange = onPairPortChange,
                            label = "Port Pair",
                            placeholder = "37123",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pair_port_input")
                        )
                    }
                    TerminalTextField(
                        value = uiState.pairCode,
                        onValueChange = onPairCodeChange,
                        label = "Kode Pairing (6 Digit)",
                        placeholder = "123456",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pair_code_input")
                    )

                    Button(
                        onClick = onPairClick,
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = SurfaceDark
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("pair_submit_button")
                    ) {
                        if (uiState.connectionStatus is ConnectionStatus.Pairing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = SurfaceDark
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Memasangkan TLS+SPAKE2...")
                        } else {
                            Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Pair Perangkat", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                ConnectionTab.CONNECT -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TerminalTextField(
                            value = uiState.connectHost,
                            onValueChange = onConnectHostChange,
                            label = "IP Address",
                            placeholder = "127.0.0.1",
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("connect_host_input")
                        )
                        TerminalTextField(
                            value = uiState.connectPort,
                            onValueChange = onConnectPortChange,
                            label = "Port ADB",
                            placeholder = "41234",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("connect_port_input")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isConnected) {
                            OutlinedButton(
                                onClick = onDisconnectClick,
                                border = BorderStroke(1.dp, CoralError),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralError),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("disconnect_button")
                            ) {
                                Icon(Icons.Default.LinkOff, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Disconnect")
                            }
                        } else {
                            Button(
                                onClick = onConnectClick,
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PhosphorEmerald,
                                    contentColor = SurfaceDark
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("connect_submit_button")
                            ) {
                                if (uiState.connectionStatus is ConnectionStatus.Connecting) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = SurfaceDark
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Menghubungkan...")
                                } else {
                                    Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Connect", fontWeight = FontWeight.SemiBold)
                                }
                            }

                            OutlinedButton(
                                onClick = onAutoConnectClick,
                                enabled = !isBusy,
                                border = BorderStroke(1.dp, ElectricCyan),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("auto_connect_button")
                            ) {
                                Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Auto")
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = uiState.connectionStatus is ConnectionStatus.Error) {
                val errorMessage = (uiState.connectionStatus as? ConnectionStatus.Error)?.message.orEmpty()
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CoralError,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DiscoveredEndpointChip(
    endpoint: DiscoveredEndpoint,
    onClick: () -> Unit
) {
    val isPairing = endpoint.type == EndpointType.PAIRING
    val accent = if (isPairing) AmberSignal else PhosphorEmerald
    val badgeText = if (isPairing) "PAIR" else "ADB"

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = SurfaceDark,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f)),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag("mdns_chip_${endpoint.type.name.lowercase()}_${endpoint.port}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${endpoint.host}:${endpoint.port}",
                fontFamily = JetBrainsMonoFontFamily,
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TerminalTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
        placeholder = {
            Text(
                text = placeholder,
                fontFamily = JetBrainsMonoFontFamily,
                color = TextMuted
            )
        },
        singleLine = true,
        textStyle = MaterialTheme.typography.labelMedium.copy(color = TextPrimary),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PhosphorEmerald,
            unfocusedBorderColor = BorderSubtle,
            focusedLabelColor = PhosphorEmerald,
            unfocusedLabelColor = TextSecondary,
            cursorColor = PhosphorEmerald,
            focusedContainerColor = SurfaceElevated,
            unfocusedContainerColor = SurfaceElevated
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    )
}
