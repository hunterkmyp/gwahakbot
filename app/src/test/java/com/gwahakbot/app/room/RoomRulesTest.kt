package com.gwahakbot.app.room

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class RoomRulesTest {

    @Test
    fun ownerMatchesTopic() {
        assertEquals("photy", ownerOf(RoomTopic.LIGHT_SPACE).id)
        assertEquals("elec", ownerOf(RoomTopic.ELECTRIC_SOUND).id)
        assertEquals("boyle", ownerOf(RoomTopic.HEAT_MATTER).id)
        assertEquals("celly", ownerOf(RoomTopic.LIFE_EARTH).id)
    }

    @Test
    fun visitorIsOwnerWhenDifferentFromLastVisitor() {
        val v = pickVisitor(RoomTopic.HEAT_MATTER, lastVisitorId = "photy") { it.first() }
        assertEquals("boyle", v.id)
    }

    @Test
    fun sameVisitorTwiceIsReplacedByAnotherMascot() {
        val v = pickVisitor(RoomTopic.HEAT_MATTER, lastVisitorId = "boyle") { it.first() }
        assertTrue(v.id != "boyle")
        assertEquals("photy", v.id)
    }

    @Test
    fun everyFurnitureHasTwoSkins() {
        Furniture.values().forEach { f ->
            assertEquals(2, ROOM_SKINS.count { it.furniture == f })
        }
    }

    @Test
    fun subjectParticleFollowsLastLetter() {
        assertEquals("보일이", subjectOf("보일"))   // 받침 있음
        assertEquals("포티가", subjectOf("포티"))   // 받침 없음
        assertEquals("일렉이", subjectOf("일렉"))
    }

    @Test
    fun greetingDiffersForSubstituteVisitor() {
        val owner = ROOM_MASCOTS.first { it.id == "boyle" }
        val photy = ROOM_MASCOTS.first { it.id == "photy" }
        assertEquals("보일이 놀러 왔어요!", greetingOf(RoomTopic.HEAT_MATTER, owner))
        assertEquals("보일이 바빠서 포티가 대신 구경 왔어!", greetingOf(RoomTopic.HEAT_MATTER, photy))
    }

    @Test
    fun everyMascotHasTwoVisitLines() {
        ROOM_MASCOTS.forEach { m -> assertEquals(2, VISIT_LINES[m.id]?.size) }
    }

    @Test
    fun experimentTopicMapping() {
        assertEquals(RoomTopic.LIGHT_SPACE, roomTopicOf(com.gwahakbot.app.sim.SimSpec.Moon))
        assertEquals(RoomTopic.HEAT_MATTER, roomTopicOf(com.gwahakbot.app.sim.SimSpec.Dew))
        assertEquals(RoomTopic.LIFE_EARTH, roomTopicOf(com.gwahakbot.app.sim.SimSpec.Volcano))
        assertEquals(RoomTopic.ELECTRIC_SOUND, roomTopicOf(com.gwahakbot.app.sim.SimSpec.Electromagnet))
    }

    @Test
    fun decorIdsAreUnique() {
        assertEquals(DECOR_ITEMS.size, DECOR_ITEMS.map { it.id }.toSet().size)
    }

    @Test
    fun firstStageHasThreeRoomAndThreeMascotItems() {
        assertEquals(3, DECOR_ITEMS.count { it.firstStage && it.kind == DecorKind.ROOM })
        assertEquals(3, DECOR_ITEMS.count { it.firstStage && it.kind == DecorKind.MASCOT })
    }

    @Test
    fun pricesFollowRarityAndFirstStageIsCommon() {
        assertEquals(30, Rarity.COMMON.price)   // 2일치 학습 보상
        assertEquals(100, Rarity.RARE.price)    // 7일치 학습 보상
        assertEquals(500, Rarity.UNIQUE.price)  // 한정(유니크)
        DECOR_ITEMS.forEach { assertEquals(it.rarity.price, it.price) }
        DECOR_ITEMS.filter { it.firstStage }.forEach { assertEquals(Rarity.COMMON, it.rarity) }
    }

    @Test
    fun uniqueItemsAreAllLimited() {
        // 유니크는 전부 한정 판매이고, 한정 판매는 전부 유니크다.
        DECOR_ITEMS.forEach { d ->
            assertEquals(d.rarity == Rarity.UNIQUE, d.sale != Sale.Always)
        }
    }

    @Test
    fun limitedItemCounts() {
        val monthly = DECOR_ITEMS.count { it.sale is Sale.Month }
        val special = DECOR_ITEMS.count { it.sale is Sale.Day }
        assertEquals(12, monthly)
        assertEquals(3, special)
    }

    @Test
    fun everyMonthHasOneLimitedItem() {
        val months = DECOR_ITEMS.mapNotNull { (it.sale as? Sale.Month)?.month }.toSet()
        assertEquals((1..12).toSet(), months)
    }

    @Test
    fun limitedItemsOnlySellOnTheirMonthOrDay() {
        val oct1 = DECOR_ITEMS.first { it.id == "day_1001" }
        assertTrue(isOnSale(oct1.sale, LocalDate.of(2026, 10, 1)))
        assertFalse(isOnSale(oct1.sale, LocalDate.of(2026, 10, 2)))
        assertFalse(isOnSale(oct1.sale, LocalDate.of(2026, 9, 1)))

        val march = DECOR_ITEMS.first { it.id == "lim_03" }
        assertTrue(isOnSale(march.sale, LocalDate.of(2026, 3, 1)))
        assertTrue(isOnSale(march.sale, LocalDate.of(2026, 3, 31)))
        assertFalse(isOnSale(march.sale, LocalDate.of(2026, 4, 1)))
    }

    @Test
    fun alwaysItemsAreOnSaleEveryDay() {
        assertTrue(isOnSale(Sale.Always, LocalDate.of(2026, 1, 1)))
        assertEquals("언제나", saleText(Sale.Always))
        assertEquals("10월 한 달 동안만", saleText(Sale.Month(10)))
        assertEquals("10월 31일 하루만", saleText(Sale.Day(10, 31)))
    }

    @Test
    fun specialDayItemsCoverGwangbokGunGukAndHalloween() {
        val days = DECOR_ITEMS.mapNotNull { (it.sale as? Sale.Day)?.let { d -> d.month to d.day } }.toSet()
        assertEquals(setOf(8 to 15, 10 to 1, 10 to 31), days)
    }

    @Test
    fun flagDaysShowFlagAndOtherDaysDoNot() {
        assertTrue(isFlagDay(LocalDate.of(2026, 3, 1)))
        assertTrue(isFlagDay(LocalDate.of(2026, 6, 6)))
        assertTrue(isFlagDay(LocalDate.of(2026, 10, 1)))
        assertTrue(isFlagDay(LocalDate.of(2026, 10, 9)))
        assertFalse(isFlagDay(LocalDate.of(2026, 10, 31)))   // 할로윈은 태극기 날이 아님
        assertFalse(isFlagDay(LocalDate.of(2026, 10, 27)))
        assertNull(flagMessage(LocalDate.of(2026, 10, 27)))
        assertTrue(flagMessage(LocalDate.of(2026, 10, 1))!!.contains("국군장병"))
        assertTrue(flagMessage(LocalDate.of(2026, 6, 6))!!.contains("반쯤"))
    }

    @Test
    fun placementNamesAndSlotLimit() {
        assertEquals("책상", placeName(Furniture.DESK))
        assertEquals("배경", placeName(null))
        assertEquals(3, MAX_PER_SLOT)
    }

    @Test
    fun shopBuyRulesForDecor() {
        assertEquals(BuyResult.NotEnoughCookies, buyItem("room_moon_lamp", 30, emptySet(), 29))
        assertEquals(BuyResult.Bought, buyItem("room_moon_lamp", 30, emptySet(), 30))
        assertEquals(BuyResult.AlreadyOwned, buyItem("room_moon_lamp", 30, setOf("room_moon_lamp"), 500))
    }

    @Test
    fun manyItemsForEachKind() {
        assertTrue(DECOR_ITEMS.count { it.kind == DecorKind.ROOM } >= 30)
        assertTrue(DECOR_ITEMS.count { it.kind == DecorKind.MASCOT } >= 30)
    }

    @Test
    fun mascotItemsOnlyUseHeadNeckOrFace() {
        val places = setOf("머리", "목", "얼굴")
        DECOR_ITEMS.filter { it.kind == DecorKind.MASCOT }.forEach { assertTrue(it.place in places) }
    }

    @Test
    fun buyRules() {
        val skin = ROOM_SKINS[0] // 나무 책상, 10쿠키
        assertEquals(BuyResult.NotEnoughCookies, buySkin(skin, emptySet(), 9))
        assertEquals(BuyResult.Bought, buySkin(skin, emptySet(), 10))
        assertEquals(BuyResult.AlreadyOwned, buySkin(skin, setOf(skin.id), 100))
    }
}
