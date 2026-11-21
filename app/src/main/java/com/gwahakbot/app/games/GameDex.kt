package com.gwahakbot.app.games

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// 놀이터 게임에서 쓰는 생물 목록. 이름·사진은 도감 데이터(assets/data/dex/*.json)에서 그대로 가져온다.
// 그래서 영어 모드 번역도 도감 사전(dex_animal 등)을 그대로 쓴다.

data class Creature(val id: String, val name: String, val file: String)

enum class Habitat(val label: String, val emoji: String) {
    // 점토 아이콘 이름: clay_hab_sea 등
    SEA("바다", "🌊"),
    WATER("강·연못", "💧"),
    FOREST("숲", "🌲"),
    SAVANNA("초원", "🌾"),
}

object GameDex {
    // 어디에 사는지 아이들이 헷갈리지 않는 동물만 고른다.
    val habitatOf: Map<String, Habitat> = buildMap {
        listOf("sp_whale", "sp_shark", "sp_dolphin", "sp_seal", "sp_mackerel").forEach { put(it, Habitat.SEA) }
        listOf("sp_frog", "sp_duck", "sp_crucian", "sp_carp", "sp_medaka", "sp_hippo", "sp_crocodile").forEach { put(it, Habitat.WATER) }
        listOf("sp_bear", "sp_fox", "sp_deer", "sp_squirrel", "sp_owl", "sp_wolf", "sp_monkey", "sp_panda", "sp_tiger").forEach { put(it, Habitat.FOREST) }
        listOf("sp_lion", "sp_giraffe", "sp_zebra", "sp_elephant", "sp_kangaroo", "sp_ostrich").forEach { put(it, Habitat.SAVANNA) }
    }

    // 먹이사슬: 먹히는 쪽 → 먹는 쪽 순서.
    val chains: List<List<String>> = listOf(
        listOf("sp_plant", "sp_rabbit", "sp_fox", "sp_eagle"),
        listOf("sp_leaf", "sp_grasshopper", "sp_frog", "sp_snake"),
        listOf("sp_flower", "sp_butterfly", "sp_spider", "sp_sparrow"),
        listOf("sp_seed", "sp_squirrel", "sp_owl"),
        listOf("sp_plant", "sp_zebra", "sp_lion"),
        listOf("sp_plant", "sp_deer", "sp_tiger"),
        listOf("sp_leaf", "sp_grasshopper", "sp_sparrow", "sp_eagle"),
    )

    private val MEMORY_EXTRA = setOf(
        "sp_butterfly", "sp_dragonfly", "sp_grasshopper", "sp_ant", "sp_bee", "sp_beetle",
        "sp_rabbit", "sp_cat", "sp_dog", "sp_penguin", "sp_camel", "sp_chicken",
    )

    @Serializable private data class Entry(val id: String, val name: String, val file: String, val g1: String = "")
    @Serializable private data class Book(val entries: List<Entry>)

    @Volatile private var cache: Map<String, Creature>? = null
    @Volatile private var entries: List<Entry>? = null
    private val json = Json { ignoreUnknownKeys = true }

    private fun loadEntries(context: Context): List<Entry> = entries ?: synchronized(this) {
        entries ?: buildList {
            for (cat in listOf("animal", "insect", "plant")) {
                val text = try {
                    context.assets.open("data/dex/$cat.json").use { it.readBytes().decodeToString().removePrefix("﻿") }
                } catch (e: Exception) { null } ?: continue
                addAll(json.decodeFromString<Book>(text).entries)
            }
        }.also { entries = it }
    }

    fun all(context: Context): Map<String, Creature> = cache ?: synchronized(this) {
        cache ?: loadEntries(context)
            .filter { it.id.startsWith("sp_") }
            .associate { it.id to Creature(it.id, it.name, it.file) }
            .also { cache = it }
    }

    /** 동물 블록의 한 종류: 대표 사진(첫 번째) + 같은 무리(개·고양이…)의 다른 품종 사진들. */
    data class BlockKind(val creature: Creature, val photos: List<String>)

    private val BLOCK_SPECIES = listOf("sp_dog", "sp_cat", "sp_rabbit", "sp_horse", "sp_squirrel")

    fun blockKinds(context: Context): List<BlockKind> {
        val groups = photoGroups(context).associateBy { it.creature.id }
        return BLOCK_SPECIES.mapNotNull { groups[it] }
    }

    @Volatile private var groupsCache: List<BlockKind>? = null

    /** 대표 종(sp_)마다 같은 무리의 품종 사진을 모은다. 사진 파일이 실제로 있는 품종만. */
    fun photoGroups(context: Context): List<BlockKind> = groupsCache ?: synchronized(this) {
        groupsCache ?: run {
            val list = loadEntries(context)
            val have = try { context.assets.list("real_photos/species/variants")?.toSet() } catch (e: Exception) { null } ?: emptySet()
            list.filter { it.id.startsWith("sp_") }.map { main ->
                val variants = list.filter { it.id.startsWith("v_") && it.g1 == main.g1 }
                    .map { it.file }.filter { it.substringAfterLast('/') in have }
                BlockKind(Creature(main.id, main.name, main.file), listOf(main.file) + variants)
            }
        }.also { groupsCache = it }
    }

    /** 품종 사진이 2장 이상 있는 동물(짝 맞추기 고급용). */
    fun breedGroups(context: Context): List<BlockKind> =
        photoGroups(context).filter { it.photos.size >= 3 && (it.creature.id in habitatOf.keys || it.creature.id in MEMORY_EXTRA || it.creature.id in BLOCK_SPECIES) }

    fun habitatAnimals(context: Context): List<Pair<Creature, Habitat>> {
        val a = all(context)
        return habitatOf.mapNotNull { (id, h) -> a[id]?.let { it to h } }
    }

    fun foodChains(context: Context): List<List<Creature>> {
        val a = all(context)
        return chains.mapNotNull { ids -> ids.map { a[it] ?: return@mapNotNull null } }
    }

    /** 짝 맞추기용: 사진이 있는 동물·곤충. */
    fun memoryPool(context: Context): List<Creature> =
        all(context).values.filter { it.id in habitatOf.keys || it.id in MEMORY_EXTRA }
}
