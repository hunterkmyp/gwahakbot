package com.gwahakbot.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Random

// 단위 시험 2: 가상 친구 seed 형식 확인.
class FriendSeedTest {

    @Test
    fun seed_is_eight_hex_characters() {
        repeat(100) {
            val seed = newFriendSeed()
            assertEquals(8, seed.length)
            assertTrue("16진수가 아님: $seed", seed.all { it in '0'..'9' || it in 'a'..'f' })
        }
    }

    @Test
    fun same_random_source_gives_same_seed() {
        assertEquals(newFriendSeed(Random(42)), newFriendSeed(Random(42)))
    }
}
