package com.gwahakbot.app.update

import android.content.pm.ApplicationInfo
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gwahakbot.app.R
import com.gwahakbot.app.ui.Text
import kotlinx.coroutines.launch

// 앱을 켰을 때 새 버전이 있는지 한 번 확인하고, 있으면 물어본다. "나중에"를 누르면 다음에 앱을 켤 때 다시 물어본다.
// show가 false인 동안(문제 풀이 중)에는 창을 띄우지 않는다.
// 개발용(디버그) 빌드는 패키지 이름이 달라 배포용 APK로 업데이트되지 않으므로 확인하지 않는다.
@Composable
fun UpdatePrompt(show: Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isDev = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    var release by remember { mutableStateOf<AppUpdater.Release?>(null) }
    var downloading by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) { if (!isDev) release = AppUpdater.check(context) }

    val r = release ?: return
    if (!show && !downloading) return
    AlertDialog(
        onDismissRequest = { if (!downloading) release = null },
        title = { Text(stringResource(R.string.update_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.update_body, AppUpdater.currentVersion(context), r.version))
                if (downloading) LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                if (failed) Text(stringResource(R.string.update_failed))
            }
        },
        confirmButton = {
            TextButton(
                enabled = !downloading,
                onClick = {
                    downloading = true; failed = false; progress = 0f
                    scope.launch {
                        val apk = AppUpdater.download(context, r) { progress = it }
                        downloading = false
                        if (apk == null) failed = true
                        else try { AppUpdater.install(context, apk); release = null } catch (e: Exception) { failed = true }
                    }
                },
            ) { Text(stringResource(if (downloading) R.string.update_downloading else R.string.update_now)) }
        },
        dismissButton = {
            TextButton(enabled = !downloading, onClick = { release = null }) { Text(stringResource(R.string.update_later)) }
        },
    )
}
