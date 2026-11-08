package com.gwahakbot.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 액티비티 창의 실제 내비게이션 바 높이(dp). 전체화면 팝업(Dialog)의 아래 버튼이 내비 바와 겹치지 않게 쓴다. */
@Composable
fun rememberNavBottom(): Dp {
    val context = LocalContext.current
    val density = LocalDensity.current
    return remember(context) {
        val activity = context as? android.app.Activity
        val px = activity?.window?.decorView?.let { decor ->
            androidx.core.view.ViewCompat.getRootWindowInsets(decor)
                ?.getInsets(androidx.core.view.WindowInsetsCompat.Type.navigationBars())?.bottom
        } ?: 0
        if (px > 0) (px / density.density).dp else 48.dp
    }
}