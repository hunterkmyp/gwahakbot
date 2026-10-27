package com.gwahakbot.app.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class PrepItemsTest {
    private val json = """{"items":{"q1":[["성냥","어른이 준비해요"],["물",""],["없는물건",""]]},"info":{"성냥":["🔥","어른만 다뤄요."],"물":["💧","물이에요."]}}"""

    @Test
    fun parsesAndSkipsUnknownItems() {
        val items = PrepItems.forQuestion(PrepItems.parse(json), "q1")
        assertEquals(listOf("성냥", "물"), items.map { it.name })
        assertEquals("어른이 준비해요", items[0].tag)
        assertTrue(PrepItems.forQuestion(PrepItems.parse(json), "none").isEmpty())
    }

    @Test
    fun realAssetFileIsConsistent() {
        val f = File("src/main/assets/question_items.json")
        if (!f.exists()) return
        val file = PrepItems.parse(f.readText(Charsets.UTF_8))
        assertTrue(file.items.size > 400)
        for ((_, entries) in file.items) for (e in entries) assertTrue(e[0] in file.info)
    }
}
