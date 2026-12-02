package com.example.carwithin.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * ColorOS 17 的纯色色槽。
 *
 * 与 Material 的 colorScheme 并行：Material 色槽给 Switch / Slider 这些现成控件用，
 * 这里给卡片、底栏、弹窗用。全部是不透明纯色，不再有渐变与光场。
 */
@Immutable
data class CouiColors(
    val dark: Boolean,
    val page: Color,
    val card: Color,
    val cardHigh: Color,
    val bar: Color,
    val border: Color,
    val divider: Color,
    val onSurface: Color,
    val onSurfaceSecondary: Color,
    val onSurfaceTertiary: Color,
    val onSurfaceDisabled: Color,
    val primary: Color,
    val onPrimary: Color,
    val shadow: Color,
    val dockSelected: Color,
    val dockUnselected: Color,
)

private val LightPalette = CouiColors(
    dark = false,
    page = CouiPageLight,
    card = CouiCardLight,
    cardHigh = CouiCardHighLight,
    bar = CouiBarLight,
    border = CouiBorderLight,
    divider = CouiDivider,
    onSurface = CouiLabelPrimary,
    onSurfaceSecondary = CouiLabelSecondary,
    onSurfaceTertiary = CouiLabelTertiary,
    onSurfaceDisabled = CouiLabelDisabled,
    primary = CouiBlue,
    onPrimary = Color.White,
    shadow = Color(0x1A000000),
    dockSelected = DockSelectedLight,
    dockUnselected = DockUnselectedLight,
)

private val DarkPalette = CouiColors(
    dark = true,
    page = CouiPageDark,
    card = CouiCardDark,
    cardHigh = CouiCardHighDark,
    bar = CouiBarDark,
    border = CouiBorderDark,
    divider = CouiDividerNight,
    onSurface = CouiLabelPrimaryNight,
    onSurfaceSecondary = CouiLabelSecondaryNight,
    onSurfaceTertiary = CouiLabelTertiaryNight,
    onSurfaceDisabled = CouiLabelDisabledNight,
    primary = CouiBlueNight,
    onPrimary = Color.White,
    shadow = Color(0xCC000000),
    dockSelected = DockSelectedDark,
    dockUnselected = DockUnselectedDark,
)

val LocalCouiColors = staticCompositionLocalOf { LightPalette }

/** 便捷读取：`CarWithin.colors.primary`。 */
object CarWithin {
    val colors: CouiColors
        @Composable get() = LocalCouiColors.current
}

private val LightScheme = lightColorScheme(
    primary = CouiBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9EBFF),
    onPrimaryContainer = Color(0xFF00325F),
    secondary = Color(0xFFE5E5E5),
    onSecondary = Color.White,
    background = CouiPageLight,
    onBackground = CouiLabelPrimary,
    surface = Color.White,
    onSurface = CouiLabelPrimary,
    surfaceVariant = Color(0xFFF0F1F3),
    onSurfaceVariant = CouiLabelSecondary,
    outline = Color(0xFFB9C0CC),
    outlineVariant = CouiDivider,
    error = CouiRed,
    onError = Color.White,
)

private val DarkScheme = darkColorScheme(
    primary = CouiBlueNight,
    onPrimary = Color(0xFF00264D),
    primaryContainer = Color(0xFF003E77),
    onPrimaryContainer = Color(0xFFD6E9FF),
    secondary = Color(0xFF3A3F4A),
    onSecondary = Color.White,
    background = CouiPageDark,
    onBackground = CouiLabelPrimaryNight,
    surface = CouiCardDark,
    onSurface = CouiLabelPrimaryNight,
    surfaceVariant = CouiCardHighDark,
    onSurfaceVariant = CouiLabelSecondaryNight,
    outline = Color(0xFF5A6270),
    outlineVariant = CouiDividerNight,
    error = CouiRedNight,
    onError = Color(0xFF3B0703),
)

/**
 * 主题入口。状态栏 / 导航栏图标跟随深浅色，与 ColorOS 的边缘融合一致。
 */
@Composable
fun CarWithinTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkPalette else LightPalette
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }
    CompositionLocalProvider(LocalCouiColors provides palette) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            typography = Typography,
            content = content,
        )
    }
}
