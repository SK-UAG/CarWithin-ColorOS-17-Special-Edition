package com.example.carwithin.ui.design

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.itos.coui.backdrop.CouiBackdrop
import com.itos.coui.backdrop.drawCouiBackdrop
import com.example.carwithin.R
import com.example.carwithin.ui.theme.CarWithin

/** 底栏的一项：图标 + 10sp 标签，与 COUI17 FloatingNavigationBarItem 一致。 */
data class DockItem(val label: String, val icon: Int)

/** 默认四项：首页 / 投屏 / 设置 / 关于。 */
fun defaultDockItems(): List<DockItem> = listOf(
    DockItem("首页", R.drawable.ic_dock_home),
    DockItem("投屏", R.drawable.ic_dock_cast),
    DockItem("设置", R.drawable.ic_dock_tune),
    DockItem("关于", R.drawable.ic_dock_info),
)

/**
 * 悬浮底栏，COUI17 尺寸 + 真实背景模糊：
 *
 * - 56dp 胶囊居中在 80dp 容器里，左右各 16dp；
 * - 内部 12dp 内边距、8dp 间距、每项最宽 70dp、高 46dp，图标 22dp + 10sp 标签；
 * - 胶囊不是实心色块：用 COUI-Kit 的 [drawCouiBackdrop] 采样**底栏后面的页面内容**做模糊，
 *   再压一层半透明底栏色，所以列表滑到底栏下面时能透出模糊的内容；
 * - 选中项只换字色（COUI17 没有 indicator），选中/滑动切换时给一次轻震动。
 */
@Composable
fun FloatingDock(
    items: List<DockItem>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    backdrop: CouiBackdrop? = null,
) {
    val colors = CarWithin.colors
    val density = LocalDensity.current
    val confirm = rememberConfirmHaptic()
    var pressed by remember { mutableStateOf(false) }
    var fingerIndex by remember { mutableStateOf(-1) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.975f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow),
        label = "dockPress",
    )
    val shape = RoundedCornerShape(Radii.dock)

    Box(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .height(DockDimens.containerHeight),
        contentAlignment = Alignment.Center,
    ) {
        BoxWithConstraints(contentAlignment = Alignment.Center) {
            val spacing = DockDimens.itemSpacing
            val available = maxWidth - DockDimens.outsidePadding * 2
            val itemWidth = ((available - DockDimens.horizontalPadding * 2 - spacing * (items.size - 1)) / items.size)
                .coerceAtMost(DockDimens.itemMaxWidth)
            val capsuleWidth = itemWidth * items.size + spacing * (items.size - 1) + DockDimens.horizontalPadding * 2
            val itemPx = with(density) { itemWidth.toPx() }
            val spacingPx = with(density) { spacing.toPx() }

            Box(
                Modifier
                    .width(capsuleWidth)
                    .height(DockDimens.capsuleHeight)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .shadow(
                        elevation = DockDimens.shadowElevation,
                        shape = shape,
                        clip = true,
                        ambientColor = colors.shadow,
                        spotColor = colors.shadow,
                    )
                    .then(
                        if (backdrop != null) {
                            Modifier.drawCouiBackdrop(
                                backdrop = backdrop,
                                shape = { shape },
                                effects = { blur(26.dp.toPx()) },
                            )
                        } else {
                            Modifier
                        },
                    )
                    .clip(shape)
                    .background(colors.bar.copy(alpha = if (colors.dark) 0.16f else 0.18f))
                    .border(1.dp, colors.border, shape),
            ) {
                Row(
                    Modifier
                        .fillMaxSize()
                        .padding(horizontal = DockDimens.horizontalPadding)
                        .pointerInput(items.size, itemPx, spacingPx) {
                            fun indexAt(x: Float): Int {
                                val slot = itemPx + spacingPx
                                if (slot <= 0f) return -1
                                val index = (x / slot).toInt()
                                if (index !in items.indices) return -1
                                return if (x - index * slot <= itemPx) index else -1
                            }

                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                pressed = true
                                var index = indexAt(down.position.x)
                                fingerIndex = index
                                down.consume()
                                var lifted = false
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!change.pressed) {
                                        lifted = true
                                        break
                                    }
                                    val next = indexAt(change.position.x)
                                    if (next != index) {
                                        index = next
                                        fingerIndex = next
                                    }
                                    change.consume()
                                }
                                pressed = false
                                fingerIndex = -1
                                if (lifted && index in items.indices) {
                                    confirm()
                                    onSelect(index)
                                }
                            }
                        },
                    horizontalArrangement = Arrangement.spacedBy(spacing),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items.forEachIndexed { index, item ->
                        val active = (if (fingerIndex >= 0) fingerIndex else selected) == index
                        DockItemView(
                            item = item,
                            active = active,
                            selected = selected == index,
                            modifier = Modifier.width(itemWidth),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DockItemView(
    item: DockItem,
    active: Boolean,
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = CarWithin.colors
    val color = if (active) colors.dockSelected else colors.dockUnselected
    Column(
        modifier.height(DockDimens.itemHeight),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painterResource(item.icon),
            contentDescription = item.label,
            tint = color,
            modifier = Modifier.size(DockDimens.iconSize),
        )
        Text(
            item.label,
            color = color,
            fontSize = 10.sp,
            lineHeight = 12.sp,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Clip,
            modifier = Modifier.padding(top = DockDimens.labelSpacing),
        )
    }
}
