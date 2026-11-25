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
    val screenPadding: Dp = 20.dp
    val fieldSpacing: Dp = 12.dp

    // 组件尺寸
    val logoSize: Dp = 96.dp
    val cardRadius: Dp = 12.dp
    val primaryButtonHeight: Dp = 52.dp
    val yearFieldWidth: Dp = 112.dp
    val cardElevation: Dp = 2.dp
    val selectionPanelWidth: Dp = 460.dp
    val selectionArrowSize: Dp = 15.dp
    val appointmentWheelRowHeight: Dp = 48.dp
    val appointmentWheelSelectionRadius: Dp = 8.dp
    const val appointmentWheelVisibleRows: Int = 3
    const val appointmentDateWheelWeight: Float = 2f
    const val selectionPanelWidthFraction: Float = 0.94f
    const val descriptionMinLines: Int = 4
}

/** Virtual C 首页布局尺寸。 */
object VirtualCHomeDimens {
    val splitMinWidth = 600.dp
    val panePadding = 40.dp
    val compactPanePadding = 20.dp
    val paneRadius = 5.dp
    val publishRadius = 6.dp
    val publishHeight = 72.dp
    val titleHeight = 56.dp
    val connectionRowHeight = 66.dp
    val diagramHeight = 376.dp
    val reloadSize = 40.dp
    val emptyImageSize = 128.dp
    val moreIconSize = 15.dp
    val orderRowPadding = 18.dp
    val dividerHeight = 1.dp
    const val diagramAspectRatio = 1360f / 752f
}
