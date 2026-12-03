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
    val demoImageHeight: Dp = 180.dp
    val demoCardPadding: Dp = 12.dp
    val demoCardElevation: Dp = 8.dp
    val demoActionPadding: Dp = 24.dp
    val demoLoadMoreFooterMinHeight: Dp = 128.dp
    val demoRefreshIndicatorHeight: Dp = 64.dp
    val refreshHeaderIconSize: Dp = 12.dp
    const val demoPortraitColumnCount: Int = 1
    const val demoLandscapeColumnCount: Int = 2
    val demoLandscapeActionsWidth: Dp = 200.dp

    // 组件尺寸
    val titleBarIconSize: Dp = 24.dp
    val logoSize: Dp = 96.dp
    val cardRadius: Dp = 12.dp
    val shadowCardMinHeight: Dp = 150.dp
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

/** 下拉刷新头的图标方向和旋转周期。 */
object RefreshHeaderMotion {
    const val upRotation: Float = 0f
    const val downRotation: Float = 180f
    const val fullRotation: Float = 360f
    const val spinnerDurationMillis: Int = 1000
}

/** 远程诊断页：横屏连接区 / 聊天区比例与紧凑控件尺寸。 */
object CarUiDimens {
    val headerHeight = 48.dp
    val toolbarHeight = 48.dp
    val panelGap = 6.dp
    val panelPadding = 12.dp
    val panelRadius = 4.dp
    val borderWidth = 1.dp
    val topologyIcon = 32.dp
    val topologyLineHeight = 2.dp
    val topologyMinHeight = 120.dp
    val statusDot = 6.dp
    val avatarSize = 32.dp
    val composerMinHeight = 40.dp
    val logMinHeight = 120.dp
    const val vehiclePaneWeight = 3f
    const val chatPaneWeight = 2f
    const val connectorWeight = 0.6f
    const val portraitVehicleWeight = 1f
    const val portraitChatWeight = 1f
    const val bubbleMaxWidthFraction = 0.85f
}

interface VirtualCHomeDimensSpec {
    val splitMinWidth: Dp
    val panePadding: Dp
    val compactPanePadding: Dp
    val paneRadius: Dp
    val publishRadius: Dp
    val publishHeight: Dp
    val titleHeight: Dp
    val connectionRowHeight: Dp
    val diagramHeight: Dp
    val reloadSize: Dp
    val emptyImageSize: Dp
    val moreIconSize: Dp
    val orderRowPadding: Dp
    val dividerHeight: Dp
    val diagramAspectRatio: Float
}

/** Virtual C 首页布局尺寸。 */
object VirtualCHomeDimens : VirtualCHomeDimensSpec {
    override val splitMinWidth = 600.dp
    /** 最小宽度不超过该值时使用 6 寸首页字号。 */
    val sixInchTypographyMaxSmallestWidth = 600.dp
    /** 最小宽度不超过该值时使用 8 寸首页字号，对应 Android 的 sw<N>dp 思路。 */
    val eightInchTypographyMaxSmallestWidth = 800.dp
    override val panePadding = 40.dp
    override val compactPanePadding = 20.dp
    override val paneRadius = 5.dp
    override val publishRadius = 6.dp
    override val publishHeight = 72.dp
    override val titleHeight = 56.dp
    override val connectionRowHeight = 66.dp
    override val diagramHeight = 376.dp
    override val reloadSize = 40.dp
    override val emptyImageSize = 128.dp
    override val moreIconSize = 15.dp
    override val orderRowPadding = 18.dp
    override val dividerHeight = 1.dp
    override val diagramAspectRatio = 1360f / 752f
}
