package com.example.oneclient.core.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** 打卡日历使用固定浅色，保证绿色与灰色状态在所有平台一致。 */
object CheckInCalendarColors {
    val background = Color(0xFFF6F7FB)
    val panel = Palette.White
    val primary = Color(0xFF2996DB)
    val primaryEnd = Color(0xFF087FBD)
    val onPrimary = Palette.White
    val text = Color(0xFF303236)
    val secondaryText = Color(0xFF96999C)
    val checkedIn = Color(0xFF10C600)
    val unchecked = Color(0xFFE8E8E8)
    val uncheckedText = Color(0xFF5B5B5B)
    val today = Color(0xFFF47B40)
    val border = Color(0xFFDDDEE0)
}

object CheckInCalendarDimens {
    val contentMaxWidth = ChickDayDimens.contentMaxWidth
    val monthButtonSize = 40.dp
    val panelRadius = 12.dp
    val statsVerticalPadding = 16.dp
    val weekHeaderHeight = 38.dp
    val cellPadding = 2.dp
    val gridBorderWidth = 0.5.dp
    val todayBorderWidth = 1.5.dp
    val legendMarkerSize = 12.dp
    val legendMarkerRadius = 2.dp
    const val cellAspectRatio = 1f
    const val columnWeight = 1f
}
