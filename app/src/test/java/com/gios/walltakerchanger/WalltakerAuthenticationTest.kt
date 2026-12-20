package com.gios.walltakerchanger

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WalltakerAuthenticationTest {
    private val cableUrl = "wss://example.com/cable"

    @Test
    fun publicConnectionsOmitAuthenticationWhenKeyIsMissingOrBlank() {
        for (key in listOf(null, "", " \t\n")) {
            val request = walltakerSocketRequest(cableUrl, "4.0.0", key)
            assertNull(request.header("Authorization"))
            assertNull(request.url.query)
            assertEquals("Walltaker-Changer/4.0.0", request.header("User-Agent"))
        }
    }

    @Test
    fun protectedConnectionsSendTrimmedKeyInHandshakeHeaderOnly() {
        val request = walltakerSocketRequest(cableUrl, "4.0.0", "  test-key  ")
        assertEquals("Bearer test-key", request.header("Authorization"))
        assertNull(request.url.query)
        assertEquals("/cable", request.url.encodedPath)
        assertEquals("example.com", request.url.host)
    }

    @Test
    fun changingOrClearingKeyDoesNotReusePreviousCredentials() {
        val first = walltakerSocketRequest(cableUrl, "4.0.0", "first-key")
        val changed = walltakerSocketRequest(cableUrl, "4.0.0", "second-key")
        val cleared = walltakerSocketRequest(cableUrl, "4.0.0", "")
        assertEquals("Bearer first-key", first.header("Authorization"))
        assertEquals("Bearer second-key", changed.header("Authorization"))
        assertNull(cleared.header("Authorization"))
    }
}
