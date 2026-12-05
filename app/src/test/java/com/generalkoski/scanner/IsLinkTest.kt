package com.generalkoski.scanner

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IsLinkTest {
    @Test
    fun riconosceSoloLinkWeb() {
        assertTrue(isLink("https://example.com"))
        assertTrue(isLink(" HTTP://EXAMPLE.COM/A "))
        assertFalse(isLink("8001234567890"))
        assertFalse(isLink("javascript:alert(1)"))
        assertFalse(isLink("WIFI:S:casa;T:WPA;P:pw;;"))
    }
}
