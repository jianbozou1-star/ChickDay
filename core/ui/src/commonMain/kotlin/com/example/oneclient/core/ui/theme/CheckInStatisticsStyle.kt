package com.example.oneclient.core.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** 统计页复用日历色板，仅补充统计卡片所需的设计令牌。 */
object CheckInStatisticsColors {
    val headerPanel = Color(0x33FFFFFF)
    val checkBadge = Color(0xFFECF9E7)
    val trendStart = Color(0xFF2996DB)
    val trendEnd = Color(0xFF65B8DC)
}

object CheckInStatisticsDimens {
    val contentMaxWidth = ChickDayDimens.contentMaxWidth
    val weeklyMarkerSize = 32.dp
    val recordMarkerSize = 28.dp
    val markerBorderWidth = 1.dp
    val progressHeight = 5.dp
    val chartHeight = 180.dp
    val chartBarMaxHeight = 120.dp
    val chartBarMinHeight = 2.dp
    val chartBarWidth = 22.dp
    val squareCornerRadius = 0.dp
    const val columnWeight = 1f
}
