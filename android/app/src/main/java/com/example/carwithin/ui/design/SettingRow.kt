package com.example.carwithin.ui.design

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.itos.coui.menu.CouiMenuItem
import com.itos.coui.menu.couiMenuAnchor
import com.itos.coui.menu.rememberCouiMenuAnchor
import com.itos.coui.menu.Menu
import com.example.carwithin.R
import com.example.carwithin.ui.theme.CarWithin

/** 分组小标题，对应 COUI 的 preference category。 */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier.padding(start = 12.dp, bottom = 2.dp),
        style = MaterialTheme.typography.bodySmall,
        color = CarWithin.colors.onSurfaceSecondary,
    )
}

/** 一张分组卡：可选小标题 + 白（黑）色卡片。 */
@Composable
fun GroupCard(
    title: String? = null,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (title != null) SectionLabel(title)
        CouiCard(modifier = Modifier.fillMaxWidth(), radius = Radii.card) {
            Column(Modifier.fillMaxWidth(), content = content)
        }
    }
}

/**
 * 设置行：纯色图标块 + 主标题 + 说明 + 尾部箭头。
 *
 * [menuItems] 不为空时，点击会拉起 COUI-Kit 的 [Menu]（ColorOS 17 原生的覆盖式菜单：
 * 整页压暗、锚点行高亮、面板就地长出、选项逐个上浮），选中值通过 [onMenuSelect] 回传。
 */
@Composable
fun SettingRow(
    icon: ImageVector,
    accent: Accent,
    label: String,
    detail: String? = null,
    enabled: Boolean = true,
    external: Boolean = false,
    menuItems: List<CouiMenuItem<Int>>? = null,
    onMenuSelect: ((Int) -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = CarWithin.colors
    val tap = rememberTapHaptic()
    var expanded by remember { mutableStateOf(false) }
    val anchor = rememberCouiMenuAnchor()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val clickable = enabled && (onClick != null || menuItems != null)
    val longDetail = detail != null && detail.length > 10

    Box {
        Row(
            Modifier
                .fillMaxWidth()
                .then(if (menuItems != null) Modifier.couiMenuAnchor(anchor) else Modifier)
                .background(if (pressed && clickable) colors.onSurface.copy(alpha = 0.05f) else Color.Transparent)
                .then(
                    if (clickable) {
                        Modifier.clickable(interactionSource = interaction, indication = null) {
                            tap()
                            if (menuItems != null) {
                                anchor.open { expanded = true }
                            } else {
                                onClick?.invoke()
                            }
                        }
                    } else {
                        Modifier
                    },
                )
                .heightIn(min = 56.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconTile(icon, accent, enabled)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    label,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (enabled) colors.onSurface else colors.onSurfaceDisabled,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                if (longDetail) {
                    Text(
                        detail.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceSecondary,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (detail != null && !longDetail) {
                Text(
                    detail,
                    modifier = Modifier.widthIn(max = 172.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceSecondary,
                    textAlign = TextAlign.End,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (trailing != null) {
                trailing()
            } else if (clickable) {
                Icon(
                    if (external) ImageVector.vectorResource(R.drawable.ic_external_link)
                    else Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    contentDescription = null,
                    tint = if (external) colors.primary else colors.onSurfaceTertiary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }

        if (menuItems != null) {
            Menu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                items = menuItems,
                onItemClick = { item ->
                    expanded = false
                    onMenuSelect?.invoke(item.value)
                },
                showSelectionCheckmark = true,
                anchor = anchor,
            )
        }
    }
}

/** 纯色图标块：COUI 设置页那种彩色方块，不带渐变。 */
@Composable
fun IconTile(icon: ImageVector, accent: Accent, enabled: Boolean = true) {
    Box(
        Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(accent.color.copy(alpha = if (enabled) 1f else 0.4f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
    }
}

/** 组内分隔线：左侧让开图标块。 */
@Composable
fun DividerRow() {
    HorizontalDivider(
        Modifier.padding(start = 66.dp, end = 16.dp),
        color = CarWithin.colors.divider,
    )
}

/** 页面大标题：COUI17 设置页那套大标题（32sp）+ 一行状态说明。 */
@Composable
fun PageHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    val colors = CarWithin.colors
    Row(
        Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 4.dp, bottom = 2.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.headlineLarge,
                color = colors.onSurface,
            )
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceSecondary,
                )
            }
        }
        trailing?.invoke(this)
    }
}

/** 说明文字块，用于卡片底部的灰色备注。 */
@Composable
fun Footnote(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        style = MaterialTheme.typography.bodySmall,
        color = CarWithin.colors.onSurfaceSecondary,
    )
}
