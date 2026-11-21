package com.gwahakbot.app.games

import android.content.Context

// 놀이터 게임에서 쓰는 생물 묶음(도감 id). 사진·이름은 GameDex가 도감에서 가져온다.
object GameSets {
    val MAMMALS = listOf(
        "sp_dog", "sp_cat", "sp_rabbit", "sp_horse", "sp_cow", "sp_pig", "sp_sheep", "sp_bear", "sp_fox", "sp_deer",
        "sp_lion", "sp_tiger", "sp_elephant", "sp_giraffe", "sp_zebra", "sp_monkey", "sp_panda", "sp_squirrel", "sp_wolf",
        "sp_camel", "sp_kangaroo", "sp_hippo",
    )
    /** 헷갈리기 쉬운 포유류: 물에 살거나 나는데도 포유류. */
    val TRICKY_MAMMALS = listOf("sp_whale", "sp_dolphin", "sp_bat", "sp_seal")
    val BIRDS = listOf("sp_duck", "sp_eagle", "sp_chicken", "sp_ostrich", "sp_swan", "sp_parrot", "sp_pigeon", "sp_owl", "sp_sparrow", "sp_magpie", "sp_swallow", "sp_gull", "sp_penguin")
    val REPTILES_AMPHIBIANS = listOf("sp_turtle", "sp_snake", "sp_lizard", "sp_crocodile", "sp_chameleon", "sp_frog", "sp_salamander")
    val FISH = listOf("sp_goldfish", "sp_crucian", "sp_carp", "sp_mackerel", "sp_medaka", "sp_salmon", "sp_shark")
    val INSECTS = listOf("sp_butterfly", "sp_dragonfly", "sp_grasshopper", "sp_ant", "sp_bee", "sp_beetle")
    /** 곤충처럼 보이지만 곤충이 아닌 작은 동물. */
    val NOT_INSECT_BUGS = listOf("sp_spider", "sp_earthworm")
    val PLANTS_FOOD = listOf("sp_leaf", "sp_flower", "sp_seed", "sp_carrot", "sp_apple", "sp_spinach", "sp_strawberry", "sp_grape", "sp_tomato", "sp_bean")
    /** 위장 게임 배경(풀·잎이 가득한 사진). */
    val CAMO_BACKGROUNDS = listOf("sp_leaf", "sp_plant", "sp_pine", "sp_rice", "sp_spinach", "sp_dandelion")
    /** 위장 게임에서 숨는 생물. */
    val CAMO_HIDERS = listOf("sp_grasshopper", "sp_beetle", "sp_butterfly", "sp_ant", "sp_frog", "sp_chameleon", "sp_lizard", "sp_snake", "sp_dragonfly", "sp_bee")

    fun creatures(context: Context, ids: List<String>): List<Creature> {
        val all = GameDex.all(context)
        return ids.mapNotNull { all[it] }
    }
}
