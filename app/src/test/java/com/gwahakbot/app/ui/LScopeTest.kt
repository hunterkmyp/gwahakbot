package com.gwahakbot.app.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class LScopeTest {
    @Test fun scopedSetWins() {
        L.loadAll(listOf("""{"5개": "5 stars", "염소": "Goat"}"""))
        L.addSet("q_K", """{"5개": "5"}""")
        L.addSet("q_H1", """{"염소": "Chlorine"}""")
        L.scopes = emptyList()
        assertEquals("5 stars", L.t("5개"))
        L.scopes = listOf("q_K")
        assertEquals("5", L.t("5개"))
        L.scopes = listOf("q_H1")
        assertEquals("Chlorine", L.t("염소"))
        L.scopes = emptyList()
        assertEquals("Goat", L.t("염소"))
    }
}
