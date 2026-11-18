package com.gwahakbot.app.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// 데이터 파일(data/*.json)을 읽는 모델. 파일 형식은 docs/02_데이터_구조.md를 따른다.
// 모르는 칸은 무시하므로(ignoreUnknownKeys), 나중에 칸이 늘어도 앱이 깨지지 않는다.

@Serializable
data class Method(
    val materials: List<String> = emptyList(),
    val steps: List<String> = emptyList(),
    val safety: String = ""
)

@Serializable
data class Question(
    val id: String,
    val chapter: String,
    val subject: String,
    val unit: String,
    val format: String,
    @SerialName("hands_on") val handsOn: Boolean = false,
    @SerialName("adult_needed") val adultNeeded: Boolean = false,
    @SerialName("read_aloud") val readAloud: Boolean = false,
    val question: String,
    val choices: List<String>,
    val answer: Int,
    val explanation: String,
    val kind: String,
    val method: Method? = null,
    @SerialName("same_as") val sameAs: String? = null,
    @SerialName("review_note") val reviewNote: String? = null,
    // 단계별 힌트(미리 써 둔 것, 앞에서부터 하나씩 보여 준다). 없으면 기본 힌트와 '답 아닌 보기 지우기'만 쓴다.
    val hints: List<String> = emptyList()
)

@Serializable
data class Chapter(
    val id: String,
    val title: String,
    val area: String,
    val mascot: String,
    val stages: List<List<String>>,
    val practice: List<String>
)

@Serializable
data class GradeFile(
    val version: Int,
    val grade: String,
    @SerialName("grade_code") val gradeCode: String,
    @SerialName("stage_size") val stageSize: Int,
    val choices: Int,
    val chapters: List<Chapter>,
    val questions: Map<String, Question>
)

@Serializable
data class GradeInfo(
    val code: String,
    val name: String,
    val ages: String = "",   // 일부 학년(P12)에는 아직 없음. 화면 표시용이라 비워 둬도 된다.
    val file: String,
    @SerialName("stage_size") val stageSize: Int,
    val choices: Int,
    @SerialName("read_aloud") val readAloud: Boolean
)

@Serializable
data class Rewards(
    val earn: Map<String, Int> = emptyMap()
)

@Serializable
data class AppConfig(
    val version: Int,
    val grades: List<GradeInfo>,
    val rewards: Rewards,
    @SerialName("weekly_ranking") val weeklyRanking: WeeklyRankingConfig? = null
)

// 마스코트마다 다른 목소리 값(안드로이드 TTS의 setPitch/setSpeechRate, 1.0이 보통).
@Serializable
data class Voice(
    val pitch: Float = 1.0f,
    val speed: Float = 1.0f
)

@Serializable
data class Speech(
    val voice: Voice = Voice()
)

@Serializable
data class Character(
    val id: String,
    @SerialName("name_ko") val nameKo: String,
    @SerialName("name_en") val nameEn: String = "",
    val field: String,
    val expressions: Map<String, String>,
    val speech: Speech = Speech(),
    val personality: Personality? = null
) {
    val displayName: String
        get() = if (nameEn.isNotBlank() && java.util.Locale.getDefault().language != "ko") nameEn else nameKo
}

// 도감 친구들 설명에 쓰는 성격(키워드 몇 개와 한두 문장 소개).
@Serializable
data class Personality(
    val traits: List<String> = emptyList(),
    val summary: String = ""
)

@Serializable
data class CharacterFile(
    val version: Int,
    val characters: List<Character>
)

@Serializable
data class DialogueFile(
    val version: Int,
    val categories: Map<String, Int>,
    // 마스코트 id → (대사 종류 → 대사 목록)
    val characters: Map<String, Map<String, List<String>>>
)

/**
 * 데이터 파일을 읽는 창구. 읽는 방법(assets 또는 파일)만 바깥에서 받는다.
 * 앱에서는 assets를, 단위 시험에서는 폴더의 파일을 읽는다.
 *
 * @param readText "app_config.json"처럼 기준 경로를 받아 글자 내용을 돌려준다.
 */
class GameDataRepository(
    private val lang: String = java.util.Locale.getDefault().language,
    private val readText: (String, String) -> String
) {

    private val json = Json { ignoreUnknownKeys = true }

    fun config(): AppConfig = json.decodeFromString(readText(lang, "app_config.json").trimStart('\uFEFF'))

    fun grade(file: String): GradeFile = json.decodeFromString(readText(lang, file).trimStart('\uFEFF'))

    fun characters(): CharacterFile = json.decodeFromString(readText(lang, "characters.json").trimStart('\uFEFF'))

    fun dialogue(): DialogueFile = json.decodeFromString(readText(lang, "dialogue.json").trimStart('\uFEFF'))
}
