package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("DroidShell", appName)
  }

  @Test
  fun `adb key store generates and persists rsa keypair`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val store = com.example.adb.AdbKeyStore(context)
    val (key1, cert1) = store.getOrCreateKeyPair()
    val (key2, cert2) = store.getOrCreateKeyPair()
    assertEquals("RSA", key1.algorithm)
    assertEquals("X.509", cert1.type)
    assertEquals(key1.encoded.toList(), key2.encoded.toList())
    assertEquals(cert1.encoded.toList(), cert2.encoded.toList())
  }
}
