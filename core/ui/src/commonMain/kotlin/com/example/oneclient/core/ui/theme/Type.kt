package com.example.oneclient.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp

object VirtualCHomeTypography {
    val title = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold)
    val heading = TextStyle(fontSize = 28.sp)
    val publish = TextStyle(fontSize = 26.sp)
    val label = TextStyle(fontSize = 24.sp)
    val detail = TextStyle(fontSize = 22.sp)
    val emphasis = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.Bold)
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
    // 正文
    bodyMedium = Typography().bodyMedium,
    // 辅助说明
    labelSmall = Typography().labelSmall.copy(textAlign = TextAlign.Center),
)
