package com.example.adb

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.net.wifi.WifiManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicBoolean

enum class EndpointType {
    PAIRING,
    CONNECT
}

data class DiscoveredEndpoint(
    val serviceName: String,
    val host: String,
    val port: Int,
    val type: EndpointType
)

class AdbMdnsDiscovery(context: Context) {
    private val appContext = context.applicationContext
    private val nsdManager = appContext.getSystemService(Context.NSD_SERVICE) as NsdManager
    private val wifiManager = appContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    private var multicastLock: WifiManager.MulticastLock? = null

    private val _endpoints = MutableStateFlow<List<DiscoveredEndpoint>>(emptyList())
    val endpoints: StateFlow<List<DiscoveredEndpoint>> = _endpoints.asStateFlow()

    private val _isDiscovering = MutableStateFlow(false)
    val isDiscovering: StateFlow<Boolean> = _isDiscovering.asStateFlow()

    private var pairingListener: NsdManager.DiscoveryListener? = null
    private var connectListener: NsdManager.DiscoveryListener? = null

    private val resolveQueue = ConcurrentLinkedQueue<Pair<NsdServiceInfo, EndpointType>>()
    private val isResolving = AtomicBoolean(false)

    @Synchronized
    fun startDiscovery() {
        stopDiscovery()
        _endpoints.value = emptyList()
        acquireMulticastLock()

        pairingListener = createDiscoveryListener(EndpointType.PAIRING)
        connectListener = createDiscoveryListener(EndpointType.CONNECT)

        runCatching {
            nsdManager.discoverServices(
                SERVICE_TYPE_PAIRING,
                NsdManager.PROTOCOL_DNS_SD,
                pairingListener
            )
            nsdManager.discoverServices(
                SERVICE_TYPE_CONNECT,
                NsdManager.PROTOCOL_DNS_SD,
                connectListener
            )
            _isDiscovering.value = true
        }.onFailure {
            _isDiscovering.value = false
            releaseMulticastLock()
        }
    }

    @Synchronized
    fun stopDiscovery() {
        pairingListener?.let { listener ->
            runCatching { nsdManager.stopServiceDiscovery(listener) }
        }
        connectListener?.let { listener ->
            runCatching { nsdManager.stopServiceDiscovery(listener) }
        }
        pairingListener = null
        connectListener = null
        resolveQueue.clear()
        isResolving.set(false)
        _isDiscovering.value = false
        releaseMulticastLock()
    }

    private fun createDiscoveryListener(type: EndpointType): NsdManager.DiscoveryListener {
        return object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(regType: String) = Unit

            override fun onServiceFound(serviceInfo: NsdServiceInfo) {
                resolveQueue.offer(serviceInfo to type)
                processNextResolve()
            }

            override fun onServiceLost(serviceInfo: NsdServiceInfo) {
                _endpoints.update { list ->
                    list.filterNot { it.serviceName == serviceInfo.serviceName && it.type == type }
                }
            }

            override fun onDiscoveryStopped(regType: String) = Unit

            override fun onStartDiscoveryFailed(regType: String, errorCode: Int) {
                runCatching { nsdManager.stopServiceDiscovery(this) }
            }

            override fun onStopDiscoveryFailed(regType: String, errorCode: Int) {
                runCatching { nsdManager.stopServiceDiscovery(this) }
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun processNextResolve() {
        if (!isResolving.compareAndSet(false, true)) return
        val next = resolveQueue.poll()
        if (next == null) {
            isResolving.set(false)
            return
        }
        val (serviceInfo, type) = next
        runCatching {
            nsdManager.resolveService(serviceInfo, object : NsdManager.ResolveListener {
                override fun onResolveFailed(info: NsdServiceInfo, errorCode: Int) {
                    isResolving.set(false)
                    processNextResolve()
                }

                override fun onServiceResolved(resolved: NsdServiceInfo) {
                    val host = resolved.host?.hostAddress ?: "127.0.0.1"
                    val port = resolved.port
                    if (port > 0) {
                        val endpoint = DiscoveredEndpoint(
                            serviceName = resolved.serviceName,
                            host = host,
                            port = port,
                            type = type
                        )
                        _endpoints.update { current ->
                            val filtered = current.filterNot {
                                it.serviceName == endpoint.serviceName && it.type == endpoint.type
                            }
                            (filtered + endpoint).sortedBy { it.type.ordinal }
                        }
                    }
                    isResolving.set(false)
                    processNextResolve()
                }
            })
        }.onFailure {
            isResolving.set(false)
            processNextResolve()
        }
    }

    private fun acquireMulticastLock() {
        runCatching {
            if (multicastLock == null) {
                multicastLock = wifiManager?.createMulticastLock("DroidShellMdnsLock")?.apply {
                    setReferenceCounted(false)
                }
            }
            if (multicastLock?.isHeld == false) {
                multicastLock?.acquire()
            }
        }
    }

    private fun releaseMulticastLock() {
        runCatching {
            if (multicastLock?.isHeld == true) {
                multicastLock?.release()
            }
        }
    }

    companion object {
        const val SERVICE_TYPE_PAIRING = "_adb-tls-pairing._tcp."
        const val SERVICE_TYPE_CONNECT = "_adb-tls-connect._tcp."
    }
}
