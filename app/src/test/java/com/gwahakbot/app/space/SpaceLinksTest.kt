package com.gwahakbot.app.space

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SpaceLinksTest {
    @Test
    fun everyLinkPointsToExistingCard() {
        val keys = SPACE_CARDS.map { it.key }.toSet() + CONSTELLATIONS.map { it.key }.toSet()
        assertTrue(SPACE_LINKS.isNotEmpty())
        SPACE_LINKS.forEach { (id, key) -> assertTrue("$id -> $key", key in keys) }
    }

    @Test
    fun lookups() {
        assertEquals("mercury", spaceCardKeyFor("fact_e_ear_0024"))
        assertEquals("saturn", spaceCardKeyFor("kid_l_ear_0020"))
        assertEquals("orion", spaceCardKeyFor("kid_l_ear_0098"))
        assertNull(spaceCardKeyFor("kid_e_che_0003"))
    }

    @Test
    fun cardKeysAreUnique() {
        assertEquals(SPACE_CARDS.size, SPACE_CARDS.map { it.key }.toSet().size)
    }
}
