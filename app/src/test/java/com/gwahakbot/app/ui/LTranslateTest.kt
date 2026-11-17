package com.gwahakbot.app.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class LTranslateTest {
    private fun dict() = L.loadAll(listOf("""{"전지 {0}개": "{0} batteries", "서식지: ": "Habitat: ", "일본 산악 지대": "Mountain regions of Japan", "쿠키 {0}개": "{0} cookies"}"""))

    @Test fun singularWhenOne() {
        dict()
        assertEquals("1 battery", L.t("전지 1개"))
        assertEquals("2 batteries", L.t("전지 2개"))
        assertEquals("11 batteries", L.t("전지 11개"))
        assertEquals("1 cookie", L.t("쿠키 1개"))
    }

    @Test fun colonSplit() {
        dict()
        assertEquals("Habitat: Mountain regions of Japan", L.t("서식지: 일본 산악 지대"))
    }

    @Test fun koreanModeUnchanged() {
        L.loadAll(emptyList())
        assertEquals("전지 1개", L.t("전지 1개"))
    }
}
