package com.example.adb

import android.content.Context
import android.os.Build
import io.github.muntashirakon.adb.AbsAdbConnectionManager
import java.security.PrivateKey
import java.security.cert.Certificate

class DroidAdbConnectionManager private constructor(context: Context) : AbsAdbConnectionManager() {
    private val keyStore = AdbKeyStore(context.applicationContext)
    private val privateKeyInternal: PrivateKey
    private val certificateInternal: Certificate

    init {
        api = Build.VERSION.SDK_INT
        val (key, cert) = keyStore.getOrCreateKeyPair()
        privateKeyInternal = key
        certificateInternal = cert
    }

    override fun getPrivateKey(): PrivateKey = privateKeyInternal

    override fun getCertificate(): Certificate = certificateInternal

    override fun getDeviceName(): String = "DroidShell"

    companion object {
        @Volatile
        private var INSTANCE: DroidAdbConnectionManager? = null

        fun getInstance(context: Context): DroidAdbConnectionManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: DroidAdbConnectionManager(context.applicationContext).also {
                    INSTANCE = it
                }
            }
        }
    }
}
