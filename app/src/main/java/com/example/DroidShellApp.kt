package com.example

import android.app.Application
import android.os.Build
import org.conscrypt.Conscrypt
import java.security.Security

class DroidShellApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Prioritize Conscrypt on Android devices for TLS 1.3 and key-exporter support;
        // skip under Robolectric host JVM where Android native JNI (.so) libraries are not loaded.
        if (!"robolectric".equals(Build.FINGERPRINT, ignoreCase = true) &&
            Security.getProvider("Conscrypt") == null
        ) {
            runCatching {
                Security.insertProviderAt(Conscrypt.newProvider(), 1)
            }
        }
    }
}
