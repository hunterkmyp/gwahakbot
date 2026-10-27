package com.gwahakbot.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Random

// 단위 시험 11: 연습 문제 고르기.
class PracticePickTest {

    private val pool = (1..20).map { "q$it" }

    @Test
    fun picks_five_distinct_questions_from_the_pool() {
        val picked = pickPractice(pool, emptySet(), 5, Random(1))
        assertEquals(5, picked.size)
        assertEquals(5, picked.toSet().size)
        assertTrue(picked.all { it in pool })
    }

    @Test
    fun unseen_questions_come_first() {
        val seen = pool.take(17).toSet()           // 안 푼 문제는 q18, q19, q20뿐
        val picked = pickPractice(pool, seen, 5, Random(2))
        assertTrue(picked.take(3).toSet() == setOf("q18", "q19", "q20"))
        assertEquals(5, picked.size)
        assertTrue(picked.drop(3).all { it in seen })
    }

    @Test
    fun small_pools_give_everything_and_empty_gives_nothing() {
        assertEquals(3, pickPractice(listOf("a", "b", "c"), emptySet(), 5, Random(3)).size)
        assertTrue(pickPractice(emptyList(), emptySet(), 5, Random(3)).isEmpty())
    }

    @Test
    fun duplicates_in_the_pool_are_ignored() {
        val picked = pickPractice(listOf("a", "a", "b"), emptySet(), 5, Random(4))
        assertEquals(setOf("a", "b"), picked.toSet())
        assertEquals(2, picked.size)
    }

    @Test
    fun different_seeds_give_different_orders() {
        val a = pickPractice(pool, emptySet(), 5, Random(10))
        val b = pickPractice(pool, emptySet(), 5, Random(11))
        val c = pickPractice(pool, emptySet(), 5, Random(12))
        assertTrue(a != b || b != c)
    }
}
