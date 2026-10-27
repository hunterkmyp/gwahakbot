package com.gwahakbot.app.sim

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.sp

// 전도체 시험: 회로 가운데 틈에 물건을 끼워서 전구가 켜지는지 본다.
@Composable
fun ConductorSim(preselect: String?) {
    val start = CONDUCTOR_ITEMS.firstOrNull { it.key == preselect }
    var chosen by remember(preselect) { mutableStateOf<ConductorItem?>(start) }
    val lit = chosen?.conducts == true

    Text(
        "물건을 골라 회로 가운데 틈에 끼워 봐요. 전구가 켜질까요?",
        style = MaterialTheme.typography.bodyLarge
    )
    Spacer(Modifier.height(16.dp))

    // [건전지] ──[물건]── (전구)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("🔋", fontSize = 34.sp)
        Box(
            Modifier
                .weight(1f)
                .height(6.dp)
                .background(if (lit) Color(0xFFE8A317) else Color(0xFF555B66))
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFF1F5F9))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = chosen?.let { it.icon + "\n" + it.label } ?: "물건을\n골라요",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
        }
        Box(
            Modifier
                .weight(1f)
                .height(6.dp)
                .background(if (lit) Color(0xFFE8A317) else Color(0xFF555B66))
        )
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(if (lit) Color(0xFFFFF176) else Color(0xFFE5E7EB)),
            contentAlignment = Alignment.Center
        ) {
            Text(if (lit) "💡" else "○", fontSize = 28.sp)
        }
    }
    Spacer(Modifier.height(12.dp))
    val c = chosen
    Text(
        when {
            c == null -> "아직 아무것도 끼우지 않았어요."
            c.conducts -> "${c.label}은(는) 전기가 통해서 전구가 켜져요!"
            else -> "${c.label}은(는) 전기가 통하지 않아서 전구가 꺼져 있어요."
        },
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
    Spacer(Modifier.height(16.dp))

    CONDUCTOR_ITEMS.chunked(3).forEach { rowItems ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            rowItems.forEach { item ->
                val selected = chosen == item
                OutlinedButton(
                    onClick = { chosen = item },
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(
                        if (selected) 3.dp else 1.dp,
                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    ),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 6.dp)
                ) {
                    Text(
                        item.icon + " " + item.label,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
            // 줄을 맞추기 위한 빈칸
            repeat(3 - rowItems.size) { Spacer(Modifier.weight(1f)) }
        }
        Spacer(Modifier.height(6.dp))
    }
}
