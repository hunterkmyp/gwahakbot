package com.gwahakbot.app.ask

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AskProtocolTest {
    @Test
    fun linesAreParsed() {
        assertEquals(AskEvent.Meta("a1", "luna"), AskProtocol.parseLine("""{"type":"meta","answerId":"a1","mascot":"luna"}"""))
        assertEquals(AskEvent.Delta("달은 "), AskProtocol.parseLine("""{"type":"delta","text":"달은 "}"""))
        assertEquals(AskEvent.Done("stop", 29), AskProtocol.parseLine("""{"type":"done","reason":"stop","remaining":29}"""))
        assertEquals(AskEvent.Failed("timeout", null), AskProtocol.parseLine("""{"type":"error","code":"timeout","message":"x"}"""))
        assertNull(AskProtocol.parseLine("깨진 줄"))
        assertNull(AskProtocol.parseLine("""{"type":"unknown"}"""))
    }

    @Test
    fun answerIsBuiltFromEvents() {
        var s = AnswerState(question = "달은 왜 바뀌어요?")
        assertTrue(s.waiting)
        listOf(
            AskEvent.Meta("a1", "luna"),
            AskEvent.Queued(2),
            AskEvent.Delta("달은 "),
            AskEvent.Delta("햇빛을 받아요."),
        ).forEach { s = AskProtocol.reduce(s, it) }
        assertEquals("달은 햇빛을 받아요.", s.text)
        assertNull(s.queuedPosition)
        s = AskProtocol.reduce(s, AskEvent.Replace("고친 답."))
        s = AskProtocol.reduce(s, AskEvent.Done("stop", 3))
        assertEquals("고친 답.", s.text)
        assertTrue(s.finished)
        assertEquals(3, s.remaining)
    }

    @Test
    fun errorBodiesBecomeCodes() {
        assertEquals("day_limit", AskProtocol.parseErrorBody(429, """{"type":"error","code":"day_limit","retryAfterSec":100}""").code)
        assertEquals("busy", AskProtocol.parseErrorBody(503, null).code)
        assertEquals("unauthorized", AskProtocol.parseErrorBody(401, "<html>").code)
        assertTrue(AskProtocol.friendly("day_limit").contains("내일"))
    }

    @Test
    fun questionIsCleanedAndLimited() {
        assertEquals("하늘은 왜 파래요?", AskProtocol.cleanQuestion("  하늘은\n왜   파래요? "))
        assertEquals(80, AskProtocol.maxChars("K"))
        assertEquals(120, AskProtocol.maxChars(null))
        assertEquals(300, AskProtocol.maxChars("AD"))
        assertEquals(10, AskProtocol.MASCOTS.size)
    }
}
