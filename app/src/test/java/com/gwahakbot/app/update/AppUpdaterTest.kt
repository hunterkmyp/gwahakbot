package com.gwahakbot.app.update

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdaterTest {
    @Test
    fun newerVersionIsDetected() {
        assertTrue(AppUpdater.isNewer("v0.1.3", "0.1.2"))
        assertTrue(AppUpdater.isNewer("v0.1.10", "0.1.9"))
        assertTrue(AppUpdater.isNewer("1.0", "0.9.9"))
        assertTrue(AppUpdater.isNewer("0.1.2.1", "0.1.2"))
    }

    @Test
    fun sameOrOlderIsNotNewer() {
        assertFalse(AppUpdater.isNewer("v0.1.2", "0.1.2"))
        assertFalse(AppUpdater.isNewer("v0.1.1", "0.1.2"))
        assertFalse(AppUpdater.isNewer("v0.1", "0.1.0"))
        assertFalse(AppUpdater.isNewer("latest", "0.1.2"))
    }
}
