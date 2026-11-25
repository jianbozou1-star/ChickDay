package com.example.oneclient.core.ui.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 全局尺寸令牌：唯一定义处。页面里的间距/图标尺寸一律引用 Dimens，
 * 禁止在 UI 里写裸 dp 数值（含糊语义的 8.dp / 16.dp 满天飞是维护噩梦）。
 */
object Dimens {
    // 间距阶梯
    val spaceXs: Dp = 4.dp
    val spaceSm: Dp = 8.dp
    val spaceMd: Dp = 16.dp
    val spaceLg: Dp = 32.dp

    // 组件尺寸
    val logoSize: Dp = 96.dp
}
