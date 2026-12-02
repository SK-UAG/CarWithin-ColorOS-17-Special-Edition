package com.example.carwithin.ui.design

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.carwithin.ui.theme.CarWithin

/** 图标色块的强调色：纯色，不带渐变。 */
enum class Accent(val color: Color) {
    Blue(Color(0xFF0080FF)),
    Indigo(Color(0xFF7E5BEF)),
    Teal(Color(0xFF2EB872)),
    Orange(Color(0xFFFF8A00)),
    Red(Color(0xFFE5463D)),
    Slate(Color(0xFF8A8A8E)),
}

/**
 * 卡片：纯色面 + 1dp 描边 + 24dp 圆角，没有渐变也没有玻璃高光。
 * 阴影只在需要「浮起来」的地方给（首页主卡、弹窗、底栏）。
 */
@Composable
fun CouiCard(
    modifier: Modifier = Modifier,
    radius: Dp = Radii.card,
    color: Color? = null,
    elevation: Dp = 0.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = CarWithin.colors
    val shape = RoundedCornerShape(radius)
    Box(
        modifier
            .then(
                if (elevation > 0.dp) {
                    Modifier.shadow(
                        elevation = elevation,
                        shape = shape,
                        clip = false,
                        ambientColor = colors.shadow,
                        spotColor = colors.shadow,
                    )
                } else {
                    Modifier
                },
            )
            .clip(shape)
            .background(color ?: colors.card)
            .border(1.dp, colors.border, shape),
    ) {
        // 卡片自带纯色底，必须显式给内容色，否则深色模式下 Text 会沿用 Material 默认的黑色
        androidx.compose.runtime.CompositionLocalProvider(LocalContentColor provides colors.onSurface) {
            content()
        }
    }
}

@Composable
private fun pressScale(interaction: MutableInteractionSource): Float {
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.975f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow),
        label = "press",
    )
    return scale
}

/** 主操作：COUI 的实心主色胶囊。 */
@Composable
fun CouiPrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val colors = CarWithin.colors
    val shape = RoundedCornerShape(percent = 50)
    val interaction = remember { MutableInteractionSource() }
    val tap = rememberTapHaptic()
    val scale = pressScale(interaction)
    Box(
        modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(if (enabled) colors.primary else colors.primary.copy(alpha = 0.38f))
            .then(
                Modifier.drawBehind {
                    // 白色内圈 + 外描边：做出液态玻璃的「边」
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.16f),
                        topLeft = androidx.compose.ui.geometry.Offset(1.5.dp.toPx(), 1.5.dp.toPx()),
                        size = androidx.compose.ui.geometry.Size(size.width - 3.dp.toPx(), size.height - 3.dp.toPx()),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2f),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()),
                    )
                },
            )
            .border(1.dp, Color.White.copy(alpha = if (colors.dark) 0.42f else 0.55f), shape)
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = null,
                onClick = {
                    tap()
                    onClick()
                },
            )
            .heightIn(min = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            Modifier.padding(horizontal = 22.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = colors.onPrimary.copy(alpha = if (enabled) 1f else 0.7f),
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(
                text,
                color = colors.onPrimary.copy(alpha = if (enabled) 1f else 0.7f),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** 次操作：浅灰实心胶囊（深色下是 2C2C2E）。 */
@Composable
fun CouiSecondaryButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val colors = CarWithin.colors
    val shape = RoundedCornerShape(percent = 50)
    val interaction = remember { MutableInteractionSource() }
    val tap = rememberTapHaptic()
    val scale = pressScale(interaction)
    Box(
        modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(colors.cardHigh)
            .border(1.dp, if (colors.dark) Color.White.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.9f), shape)
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = null,
                onClick = {
                    tap()
                    onClick()
                },
            )
            .heightIn(min = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            Modifier.padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(
                text,
                color = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** 可切换胶囊：开启时主色淡底 + 主色文字（纯色叠加，不是渐变）。 */
@Composable
fun CouiToggle(
    text: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onClick: () -> Unit,
) {
    val colors = CarWithin.colors
    val shape = RoundedCornerShape(percent = 50)
    val interaction = remember { MutableInteractionSource() }
    val tap = rememberTapHaptic()
    val scale = pressScale(interaction)
    val fill = if (active) colors.primary.copy(alpha = if (colors.dark) 0.24f else 0.13f) else colors.cardHigh
    val content = if (active) colors.primary else colors.onSurface
    Box(
        modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(fill)
            .clickable(interactionSource = interaction, indication = null) {
                tap()
                onClick()
            }
            .heightIn(min = 48.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(20.dp))
            }
            Text(
                text,
                color = content,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** 小胶囊标签。 */
@Composable
fun CouiTag(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    tint: Color? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = CarWithin.colors
    val shape = RoundedCornerShape(percent = 50)
    val fill = tint?.copy(alpha = if (colors.dark) 0.22f else 0.12f) ?: colors.cardHigh
    val content = tint ?: colors.onSurfaceSecondary
    Row(
        modifier
            .clip(shape)
            .background(fill)
            .then(if (onClick != null) Modifier.clickable(enabled = true, onClick = onClick) else Modifier)
            .heightIn(min = 32.dp)
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(15.dp))
        Text(text, color = content, style = MaterialTheme.typography.labelMedium, maxLines = 1)
    }
}

/** 状态点，[pulsing] 时缓慢呼吸。 */
@Composable
fun StatusDot(color: Color, pulsing: Boolean = false, size: Dp = 8.dp) {
    if (pulsing) {
        val transition = rememberInfiniteTransition(label = "dotPulse")
        val alpha by transition.animateFloat(
            initialValue = 1f,
            targetValue = 0.3f,
            animationSpec = infiniteRepeatable(animation = tween(1150), repeatMode = RepeatMode.Reverse),
            label = "dotAlpha",
        )
        Dot(color.copy(alpha = alpha), size)
    } else {
        Dot(color, size)
    }
}

@Composable
private fun Dot(color: Color, size: Dp) {
    Box(Modifier.size(size).clip(RoundedCornerShape(percent = 50)).background(color))
}

/** 弹窗：实心面板 + 24dp 圆角 + 两颗胶囊按钮。 */
@Composable
fun CouiDialog(
    title: String,
    onDismiss: () -> Unit,
    confirmText: String = "完成",
    dismissText: String? = null,
    onConfirm: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = CarWithin.colors
    Dialog(onDismissRequest = onDismiss) {
        CouiCard(
            modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
            radius = Radii.card,
            elevation = 24.dp,
        ) {
            Column(
                Modifier.padding(start = 24.dp, end = 24.dp, top = 22.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
                content()
                Spacer(Modifier.size(2.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (dismissText != null) {
                        CouiSecondaryButton(dismissText, Modifier.weight(1f), onClick = { onDismiss() })
                    }
                    CouiPrimaryButton(
                        confirmText,
                        Modifier.weight(1f),
                        onClick = { onConfirm?.invoke() ?: onDismiss() },
                    )
                }
            }
        }
    }
}

/** 行内文字按钮。 */
@Composable
fun InlineAction(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = CarWithin.colors
    Text(
        text,
        modifier
            .clip(RoundedCornerShape(percent = 50))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        style = MaterialTheme.typography.labelLarge,
        color = colors.primary,
    )
}
