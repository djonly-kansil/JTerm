package com.example

import android.app.Application
import org.conscrypt.Conscrypt
import java.security.Security

class DroidShellApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Prioritize Conscrypt for TLS 1.3 and key-exporter support required by ADB Wireless Debugging
        if (Security.getProvider("Conscrypt") == null) {
            Security.insertProviderAt(Conscrypt.newProvider(), 1)
        }
    }
}
