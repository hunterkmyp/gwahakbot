package com.gwahakbot.app.data

import java.util.Random

// 연습 문제 고르기(작업 11): 단원의 연습 문제 중 count개를 무작위로 낸다.
// 아직 한 번도 안 푼 문제를 먼저 내고, 모자라면 푼 적 있는 문제로 채운다. 순수 코드라서 JVM 단위 시험으로 확인한다.
fun pickPractice(pool: List<String>, seen: Set<String>, count: Int = 5, random: Random = Random()): List<String> {
    val unique = pool.distinct()
    val fresh = unique.filter { it !in seen }.shuffled(random)
    val old = unique.filter { it in seen }.shuffled(random)
    return (fresh + old).take(count)
}
