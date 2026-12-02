package com.example.oneclient.core.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** 原版 Virtual C 首页使用固定浅色背景。 */
object VirtualCHomeColors {
    val background = Color(0xFFF4F4F4)
    val panel = Color.White
    val text = Color(0xFF01132E)
    val secondaryText = Color(0xFF666666)
    val connectionCode = Color(0xFF0080FF)
    val link = Color(0xFF0164E6)
    val publish = Color(0xFF005FFC)
    val onPublish = Color.White
    val divider = Color(0xFFF5F5F5)
}

/** 图片参考页采用固定浅色，不跟随系统切换聊天气泡及设备状态色。 */
object CarUiColors {
    val background = Color(0xFFEAF0F5)
    val panel = VirtualCHomeColors.panel
    val text = VirtualCHomeColors.text
    val secondaryText = Color(0xFF89929D)
    val accent = VirtualCHomeColors.publish
    val onAccent = Color.White
    val online = Color(0xFF26B873)
    val border = Color(0xFFDCE2E8)
    val incomingBubble = Color(0xFFF1F4F7)
    val input = Color(0xFFF5F6F8)
}

/**
 * 品牌色板：唯一定义处。页面取色一律走 MaterialTheme.colorScheme，
 * 不允许在 UI 里写 Color(0xFF...)。
 */
object Palette {
    // 品牌主色（靛蓝）
    val BrandIndigo600 = Color(0xFF4F46E5)
    val BrandIndigo200 = Color(0xFFA5B4FC)
    val BrandIndigo100 = Color(0xFFE0E7FF)
    val BrandIndigo900 = Color(0xFF1E1B4B)
    val BrandIndigo800 = Color(0xFF3730A3)

    // 辅助色
    val Sky500 = Color(0xFF0EA5E9)
    val Sky200 = Color(0xFFBAE6FD)
    val Sky900 = Color(0xFF0C4A6E)
    val Sky800 = Color(0xFF075985)

    // 中性色
    val Slate900 = Color(0xFF0F172A)
    val Slate100 = Color(0xFFF1F5F9)
    val White = Color(0xFFFFFFFF)
}

/** 浅色主题色板 */
val LightColors = lightColorScheme(
    primary = Palette.BrandIndigo600,
    onPrimary = Palette.White,
    primaryContainer = Palette.BrandIndigo100,
    onPrimaryContainer = Palette.BrandIndigo900,
    secondary = Palette.Sky500,
    onSecondary = Palette.White,
    secondaryContainer = Palette.Sky200,
    onSecondaryContainer = Palette.Sky900,
    background = Palette.Slate100,
    onBackground = Palette.Slate900,
    surface = Palette.White,
    onSurface = Palette.Slate900,
)

/** 深色主题色板 */
val DarkColors = darkColorScheme(
    primary = Palette.BrandIndigo200,
    onPrimary = Palette.BrandIndigo900,
    primaryContainer = Palette.BrandIndigo800,
    onPrimaryContainer = Palette.BrandIndigo100,
    secondary = Palette.Sky200,
    onSecondary = Palette.Sky900,
    secondaryContainer = Palette.Sky800,
    onSecondaryContainer = Palette.Sky200,
    background = Palette.Slate900,
    onBackground = Palette.Slate100,
    surface = Palette.Slate900,
    onSurface = Palette.Slate100,
)
