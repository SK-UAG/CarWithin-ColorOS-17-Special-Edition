package com.example.carwithin.ui.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import android.view.HapticFeedbackConstants

/**
 * 轻量触感反馈。
 *
 * 用 View 的 CONTEXT_CLICK（各家 ROM 都会映射成自己的短震），比 HapticFeedbackType.LongPress
 * 更轻、更像 ColorOS 设置页按钮按下去的那一下；不需要 VIBRATE 权限。
 */
@Composable
fun rememberTapHaptic(): () -> Unit {
    val view = LocalView.current
    return remember(view) {
        {
            runCatching { view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK) }
            Unit
        }
    }
}

/** 选中 / 切换时更明显一档的反馈。 */
@Composable
fun rememberConfirmHaptic(): () -> Unit {
    val haptic = LocalHapticFeedback.current
    return remember(haptic) {
        {
            runCatching { haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
            Unit
        }
    }
}
