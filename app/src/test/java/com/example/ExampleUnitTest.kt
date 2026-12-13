package com.example

import com.example.adb.AdbKeyStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files

class ExampleUnitTest {
    @Test
    fun adbKeyStore_generatesAndPersistsRsaKeyAndX509Certificate() {
        val tempDir = Files.createTempDirectory("droidshell-keys").toFile()
        try {
            val store = AdbKeyStore(tempDir)
            val (key1, cert1) = store.getOrCreateKeyPair()
            val (key2, cert2) = store.getOrCreateKeyPair()

            assertEquals("RSA", key1.algorithm)
            assertEquals("X.509", cert1.type)
            assertTrue(key1.encoded.contentEquals(key2.encoded))
            assertTrue(cert1.encoded.contentEquals(cert2.encoded))
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
