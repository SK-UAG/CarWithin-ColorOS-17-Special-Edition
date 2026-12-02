package com.example.carwithin.ui.design

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** ColorOS 17 的圆角档位。 */
object Radii {
    /** 卡片（coui_round_corner_xl_radius_normal_16_1）。 */
    val card: Dp = 24.dp
    /** 弹窗 / 菜单面板。 */
    val panel: Dp = 22.dp
    /** 胶囊按钮 = 44/2（coui_btn_drawable_radius_large）。 */
    val button: Dp = 22.dp
    /** 图标色块。 */
    val tile: Dp = 11.dp
    /** 悬浮底栏整颗胶囊。 */
    val dock: Dp = 72.dp
    /** 输入框。 */
    val field: Dp = 12.dp
}

/** COUI17 悬浮底栏（FloatingNavigationBar）尺寸。 */
object DockDimens {
    val containerHeight: Dp = 80.dp
    val capsuleHeight: Dp = 56.dp
    val outsidePadding: Dp = 16.dp
    val horizontalPadding: Dp = 12.dp
    val itemSpacing: Dp = 8.dp
    val itemMaxWidth: Dp = 70.dp
    val itemHeight: Dp = 46.dp
    val iconSize: Dp = 22.dp
    val labelSpacing: Dp = 2.dp
    val shadowElevation: Dp = 24.dp
}
