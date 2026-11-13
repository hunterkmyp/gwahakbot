package com.gwahakbot.app.room

import com.gwahakbot.app.ui.IconText

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import com.gwahakbot.app.ui.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

// 아이템을 누르면 뜨는 자세한 설명 팝업: 큰 그림, 이름, 등급, 설명, 가격, 사기/고르기 버튼.
@Composable
fun ItemDetailPopup(
    title: String,
    imageId: String,
    imageFolder: String,
    lines: List<String>,
    priceText: String?,
    statusText: String?,
    actionLabel: String?,
    actionEnabled: Boolean,
    onAction: () -> Unit,
    onClose: () -> Unit,
) {
    Dialog(onDismissRequest = onClose) {
        Surface(shape = RoundedCornerShape(24.dp), tonalElevation = 6.dp) {
            Column(
                modifier = Modifier.padding(20.dp).verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                DecorImage(id = imageId, folder = imageFolder, size = 200.dp)
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                lines.forEach { Text(it, style = MaterialTheme.typography.bodyMedium, textAlign = if (it.length > 60) TextAlign.Start else TextAlign.Center) }
                if (priceText != null) IconText(priceText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                if (statusText != null) IconText(statusText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (actionLabel != null) {
                        Button(onClick = onAction, enabled = actionEnabled) { Text(actionLabel) }
                    }
                    OutlinedButton(onClick = onClose) { Text("닫기") }
                }
            }
        }
    }
}
