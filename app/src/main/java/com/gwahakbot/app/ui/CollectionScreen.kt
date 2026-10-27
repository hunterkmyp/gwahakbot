package com.gwahakbot.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gwahakbot.app.data.Character
import com.gwahakbot.app.data.DialogueHistory

// 도감 탭: 마스코트 10명. 카드를 누르면 위에 크게 나오고 인사 대사가, 큰 그림을 누를 때마다
// 표정이 바뀌며 touch 대사가 나온다(최근 10개 안에 같은 대사는 다시 나오지 않는다).
private val expressionOrder = listOf("default", "happy", "cheer", "surprised", "sad")

@Composable
fun CollectionScreen(
    characters: List<Character>,
    dialogue: Map<String, Map<String, List<String>>>,
    history: DialogueHistory
) {
    var showSpace by remember { mutableStateOf(false) }
    var selectedId by remember { mutableStateOf(characters.firstOrNull()?.id) }
    var expressionIndex by remember { mutableStateOf(0) }
    var line by remember { mutableStateOf<String?>(null) }
    val selected = characters.firstOrNull { it.id == selectedId }

    fun lines(id: String, category: String) = dialogue[id]?.get(category).orEmpty()

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 16.dp)) {
        Text("도감", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !showSpace, onClick = { showSpace = false }, label = { Text("🧸 친구들") })
            FilterChip(selected = showSpace, onClick = { showSpace = true }, label = { Text("🔭 우주") })
        }
        Spacer(Modifier.height(8.dp))
        if (showSpace) {
            com.gwahakbot.app.space.SpaceScreen()
            return@Column
        }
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
                        nameKo = selected.nameKo,
                        size = 120.dp,
                        expression = expressionOrder[expressionIndex]
                    )
                }
                Spacer(Modifier.height(4.dp))
                Text(selected.nameKo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(selected.field, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(6.dp))
                Text(
                    line ?: "나를 눌러 봐요!",
                    style = MaterialTheme.typography.bodyLarge,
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
                            selectedId = c.id
                            expressionIndex = 0
                            line = history.pick(c.id, "greeting", lines(c.id, "greeting"))
                        }
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    MascotAvatar(mascotId = c.id, nameKo = c.nameKo, size = 64.dp)
                    Spacer(Modifier.height(4.dp))
                    Text(c.nameKo, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(c.field, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
                }
            }
        }
    }
}
