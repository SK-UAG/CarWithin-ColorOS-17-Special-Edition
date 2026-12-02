package com.example.carwithin.ui.theme

import androidx.compose.ui.graphics.Color

/*
 * ColorOS 17（COUI17）色板。
 *
 * 这一版刻意只用纯色：页面底是白 / 黑，卡片是白 / 灰黑，没有光场渐变、没有色带。
 * 数值取自 ColorOS 系统应用的资源取证结论（coui_color_*）：
 *  - 浅色页面底 F0F1F2 一档灰，卡片纯白；深色页面纯黑，卡片 1C1C1E；
 *  - 文字四档 alpha：E6 主文 / 8A 次文 / 66 三档 / 42 禁用；
 *  - 分隔线 1F 黑 / 33 白；描边 14 黑 / 1F 白；
 *  - 主色 17 蓝：浅色 #0080FF、深色 #1A8CFF。
 */

// primary
val CouiBlue = Color(0xFF0080FF)
val CouiBlueNight = Color(0xFF1A8CFF)

// 页面 / 卡片 / 底栏
val CouiPageLight = Color(0xFFF2F3F5)
val CouiPageDark = Color(0xFF000000)
val CouiCardLight = Color(0xFFFFFFFF)
val CouiCardDark = Color(0xFF1C1C1E)
val CouiCardHighLight = Color(0xFFECEDEF)
val CouiCardHighDark = Color(0xFF2C2C2E)
val CouiBarLight = Color(0xFFFFFEFE)
val CouiBarDark = Color(0xFF1C1C1E)

// 文字
val CouiLabelPrimary = Color(0xE6000000)
val CouiLabelPrimaryNight = Color(0xE6FFFFFF)
val CouiLabelSecondary = Color(0x8A000000)
val CouiLabelSecondaryNight = Color(0x8AFFFFFF)
val CouiLabelTertiary = Color(0x66000000)
val CouiLabelTertiaryNight = Color(0x66FFFFFF)
val CouiLabelDisabled = Color(0x42000000)
val CouiLabelDisabledNight = Color(0x4DFFFFFF)

// 描边 / 分隔线
val CouiBorderLight = Color(0x14000000)
val CouiBorderDark = Color(0x1FFFFFFF)
val CouiDivider = Color(0x1F000000)
val CouiDividerNight = Color(0x33FFFFFF)

// 语义色
val CouiRed = Color(0xFFE5463D)
val CouiRedNight = Color(0xFFFF6C61)
val CouiOrange = Color(0xFFFF8A00)
val CouiGreen = Color(0xFF2EB872)

// 悬浮底栏选中 / 未选中项（COUI17 FloatingNavigationBar 取值）
val DockSelectedLight = Color(0xE6000000)
val DockUnselectedLight = Color(0xB8000000)
val DockSelectedDark = Color(0xE6FFFFFF)
val DockUnselectedDark = Color(0xB8FFFFFF)
