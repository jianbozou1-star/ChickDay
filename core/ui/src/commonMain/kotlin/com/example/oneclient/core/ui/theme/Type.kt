package com.example.oneclient.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp

/** 首页标题栏字体样式。 */
val HomeTitleBarTextStyle = TextStyle(
    fontSize = 16.sp,
)

/** 统一详情描述字体样式。 */
val DetailTextStyle = TextStyle(
    fontSize = 12.sp,
)

/** Tab 字体样式。 */
val TabTextStyle = Typography().labelLarge.copy(fontSize = 14.sp)

/** 正文字体样式。 */
val BodyTextStyle = Typography().bodyLarge.copy(fontSize = 14.sp)

/** 按钮字体样式。 */
val ButtonTextStyle = Typography().labelLarge.copy(fontSize = 14.sp)

interface VirtualCHomeTypographySpec {
    val title: TextStyle
    val heading: TextStyle
    val publish: TextStyle
    val label: TextStyle
    val detail: TextStyle
    val emphasis: TextStyle
}

object VirtualCHomeTypography : VirtualCHomeTypographySpec {
    override val title = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold)
    override val heading = TextStyle(fontSize = 28.sp)
    override val publish = TextStyle(fontSize = 26.sp)
    override val label = TextStyle(fontSize = 24.sp)
    override val detail = TextStyle(fontSize = 22.sp)
    override val emphasis = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.Bold)
}

/** 8 寸设备首页字号：title 20sp、heading 18.67sp、publish 17.33sp。 */
object VirtualCHomeTypography8Inch : VirtualCHomeTypographySpec {
    override val title = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold)
    override val heading = TextStyle(fontSize = 18.67.sp)
    override val publish = TextStyle(fontSize = 17.33.sp)
    override val label = TextStyle(fontSize = 16.sp)
    override val detail = TextStyle(fontSize = 14.67.sp)
    override val emphasis = TextStyle(fontSize = 21.33.sp, fontWeight = FontWeight.Bold)
}

/** 6 寸设备首页字号：title 10sp、heading 9.33sp、publish 8.67sp。 */
object VirtualCHomeTypography6Inch : VirtualCHomeTypographySpec {
    override val title = TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold)
    override val heading = TextStyle(fontSize = 9.33.sp)
    override val publish = TextStyle(fontSize = 8.67.sp)
    override val label = TextStyle(fontSize = 8.sp)
    override val detail = TextStyle(fontSize = 7.33.sp)
    override val emphasis = TextStyle(fontSize = 10.67.sp, fontWeight = FontWeight.Bold)
}

/**
 * 全局字体样式：唯一定义处。页面排版一律走 MaterialTheme.typography，
 * 需要调整字号/字重/对齐时改这里，不在页面上散落 TextStyle。
 */
val AppTypography = Typography(
    // 大标题（首页 App 名等）
    headlineMedium = Typography().headlineMedium.copy(fontWeight = FontWeight.Bold),
    // 数字/强调
    titleLarge = Typography().titleLarge.copy(fontWeight = FontWeight.SemiBold),
    // 标题
    titleMedium = Typography().titleMedium.copy(fontSize = 16.sp),
    // Tab 与按钮
    labelLarge = ButtonTextStyle,
    // 正文
    bodyLarge = BodyTextStyle,
    bodyMedium = Typography().bodyMedium.copy(fontSize = 14.sp),
    // 辅助说明
    labelSmall = Typography().labelSmall.copy(textAlign = TextAlign.Center),
)
