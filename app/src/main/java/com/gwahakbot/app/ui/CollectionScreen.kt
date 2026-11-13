package com.gwahakbot.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import com.gwahakbot.app.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gwahakbot.app.data.Character
import com.gwahakbot.app.data.DialogueHistory

// 도감 탭: 먼저 큰 분류(친구들·실사·우주)를 고르고, 분류를 고르면 그 안의 목록이 나온다.
// 친구들: 마스코트 10명. 카드를 누르면 위에 크게 나오고 인사 대사가, 큰 그림을 누를 때마다
// 표정이 바뀌며 touch 대사가 나온다(최근 10개 안에 같은 대사는 다시 나오지 않는다).
private val expressionOrder = listOf("default", "happy", "cheer", "surprised", "sad")

// 분류 번호: 0 친구들, 1 실사, 2 우주. null이면 분류 고르기 화면.
// icon이 있으면 그림 아이콘을, 없으면 제목 앞 이모지를 쓴다.
private data class CollectionCategory(
    val index: Int, val titleRes: Int, val descRes: Int, val color: Color, val icon: Int? = null
)

private val COLLECTION_CATEGORIES = listOf(
    CollectionCategory(0, com.gwahakbot.app.R.string.dex_cat_friends, com.gwahakbot.app.R.string.dex_cat_friends_desc, Color(0xFFD9558B), com.gwahakbot.app.R.drawable.ic_dex_friends),
    CollectionCategory(4, com.gwahakbot.app.R.string.dex_cat_animal, com.gwahakbot.app.R.string.dex_cat_animal_desc, Color(0xFFB8641E), com.gwahakbot.app.R.drawable.ic_dex_animal),
    CollectionCategory(3, com.gwahakbot.app.R.string.dex_cat_insect, com.gwahakbot.app.R.string.dex_cat_insect_desc, Color(0xFF2E8B57), com.gwahakbot.app.R.drawable.ic_dex_insect),
    CollectionCategory(5, com.gwahakbot.app.R.string.dex_cat_plant, com.gwahakbot.app.R.string.dex_cat_plant_desc, Color(0xFF3C9A3C), com.gwahakbot.app.R.drawable.ic_dex_plant),
    CollectionCategory(6, com.gwahakbot.app.R.string.dex_cat_mineral, com.gwahakbot.app.R.string.dex_cat_mineral_desc, Color(0xFF7A6A58), com.gwahakbot.app.R.drawable.ic_dex_mineral),
    CollectionCategory(2, com.gwahakbot.app.R.string.dex_cat_space, com.gwahakbot.app.R.string.dex_cat_space_desc, Color(0xFF3B3F9E), com.gwahakbot.app.R.drawable.ic_subject_space),
    CollectionCategory(7, com.gwahakbot.app.R.string.dex_cat_nature, com.gwahakbot.app.R.string.dex_cat_nature_desc, Color(0xFF1E63C6), com.gwahakbot.app.R.drawable.ic_dex_nature),
)

@Composable
fun CollectionScreen(
    characters: List<Character>,
    dialogue: Map<String, Map<String, List<String>>>,
    history: DialogueHistory
) {
    // null: 분류 고르기 화면. 분류를 고르면 그 분류의 목록을 보여 준다.
    var tab by remember { mutableStateOf<Int?>(null) }
    var selectedId by remember { mutableStateOf(characters.firstOrNull()?.id) }
    var expressionIndex by remember { mutableStateOf(0) }
    var line by remember { mutableStateOf<String?>(null) }
    val selected = characters.firstOrNull { it.id == selectedId }

    // 분류 안에서 뒤로가기를 누르면 분류 고르기 화면으로 돌아간다(학습 탭으로 가지 않는다).
    BackHandler(enabled = tab != null) { tab = null }

    fun lines(id: String, category: String) = dialogue[id]?.get(category).orEmpty()

    val pickerScroll = androidx.compose.foundation.rememberScrollState()
    Column(modifier = Modifier.fillMaxSize().then(if (tab == null) Modifier.verticalScroll(pickerScroll) else Modifier).padding(horizontal = 16.dp, vertical = 16.dp)) {
        Text(androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.dex_title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))

        val current = tab
        if (current == null) {
            // 1단계: 큰 분류 고르기
            Text(androidx.compose.ui.res.stringResource(com.gwahakbot.app.R.string.dex_subtitle), style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(4.dp))
            COLLECTION_CATEGORIES.forEach { c ->
                Button(
                    onClick = { tab = c.index },
                    modifier = Modifier.fillMaxWidth().height(84.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = c.color, contentColor = Color.White),
                ) {
                    androidx.compose.foundation.layout.Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        c.icon?.let {
                            IconChip(it, 68.dp)
                            Spacer(Modifier.width(16.dp))
                        }
                        Column(horizontalAlignment = Alignment.Start, modifier = Modifier.weight(1f)) {
                            Text(androidx.compose.ui.res.stringResource(c.titleRes), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text(androidx.compose.ui.res.stringResource(c.descRes), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
            return@Column
        }

        // 2단계: 고른 분류의 목록
        androidx.compose.material3.TextButton(onClick = { tab = null }) {
            IconChip(com.gwahakbot.app.R.drawable.ic_nav_back, 24.dp)
            Spacer(Modifier.width(6.dp))
            Text("분류 다시 고르기", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
        when (current) {
            1 -> {
                RealPhotoScreen()
                return@Column
            }
            2 -> {
                com.gwahakbot.app.space.SpaceScreen()
                return@Column
            }
            3 -> { DexScreen("insect"); return@Column }
            4 -> { DexScreen("animal"); return@Column }
            5 -> { DexScreen("plant"); return@Column }
            6 -> { DexScreen("mineral"); return@Column }
            7 -> { DexScreen("nature"); return@Column }
        }

        // 친구들 목록
        if (selected != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.clickable {
                        expressionIndex = (expressionIndex + 1) % expressionOrder.size
                        line = history.pick(selected.id, "touch", lines(selected.id, "touch"))
                    }
                ) {
                    MascotAvatar(
                        mascotId = selected.id,
                        nameKo = selected.displayName,
                        size = 120.dp,
                        expression = expressionOrder[expressionIndex]
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(selected.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(selected.field, style = MaterialTheme.typography.bodySmall)
                selected.personality?.let { p ->
                    Spacer(Modifier.height(8.dp))
                    if (p.traits.isNotEmpty()) {
                        Text(
                            p.traits.joinToString("  ·  "),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                    }
                    if (p.summary.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(p.summary, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                    }
                }
                Spacer(Modifier.height(6.dp))
                // 대사는 설명 글자(흰색)와 구분되도록 따뜻한 강조색 + 굵게 보여 준다.
                val speechColor = if (androidx.compose.foundation.isSystemInDarkTheme()) Color(0xFFFFD54F) else Color(0xFF9A4A00)
                Text(
                    line ?: "나를 눌러 봐요!",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = speechColor,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(12.dp))
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(characters, key = { it.id }) { c ->
                val isSelected = c.id == selectedId
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                        .clickable {
                            if (c.id == selectedId) {
                                // 이미 고른 친구를 다시 누르면 위쪽 큰 마스코트처럼 포즈가 바뀐다.
                                expressionIndex = (expressionIndex + 1) % expressionOrder.size
                                line = history.pick(c.id, "touch", lines(c.id, "touch"))
                            } else {
                                // 다른 친구를 고르면 기본 포즈가 아니라 반가운 포즈로 인사한다.
                                selectedId = c.id
                                expressionIndex = 1
                                line = history.pick(c.id, "greeting", lines(c.id, "greeting"))
                            }
                        }
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    MascotAvatar(mascotId = c.id, nameKo = c.displayName, size = 64.dp)
                    Spacer(Modifier.height(4.dp))
                    Text(c.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(c.field, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                }
            }
        }
    }
}
