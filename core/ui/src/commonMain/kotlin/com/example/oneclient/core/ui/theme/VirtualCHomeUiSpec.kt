package com.example.oneclient.core.ui.theme

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Dp
import com.example.oneclient.core.ui.res.*
import org.jetbrains.compose.resources.painterResource

enum class VirtualCHomeSize {
    SIX_INCH,
    TEN_INCH,
    TWELVE_INCH,
    FIFTEEN_INCH,
}

data class VirtualCHomeAssetSet(
    val homeBackground: Painter,
    val connectionDiagram: Painter,
    val connectionReload: Painter,
    val orderEmpty: Painter,
    val orderMore: Painter,
)

data class VirtualCHomeUiSpec(
    val size: VirtualCHomeSize,
    val typography: VirtualCHomeTypographySpec,
    val dimens: VirtualCHomeDimensSpec,
    val assets: VirtualCHomeAssetSet,
)

@Composable
fun virtualCHomeUiSpec(smallestWidth: Dp): VirtualCHomeUiSpec {
    val size = when {
        smallestWidth < DimensBreakpoints.mdMinSmallestWidth ->
            VirtualCHomeSize.SIX_INCH
        smallestWidth < DimensBreakpoints.xlMinSmallestWidth ->
            VirtualCHomeSize.TEN_INCH
        smallestWidth < DimensBreakpoints.xxlMinSmallestWidth ->
            VirtualCHomeSize.TWELVE_INCH
        else -> VirtualCHomeSize.FIFTEEN_INCH
    }
    val typography = when (size) {
        VirtualCHomeSize.SIX_INCH -> VirtualCHomeTypography6Inch
        VirtualCHomeSize.TEN_INCH -> VirtualCHomeTypography8Inch
        VirtualCHomeSize.TWELVE_INCH -> VirtualCHomeTypography
        VirtualCHomeSize.FIFTEEN_INCH -> VirtualCHomeTypography
    }
    return VirtualCHomeUiSpec(
        size = size,
        typography = typography,
        dimens = VirtualCHomeDimens,
        assets = rememberVirtualCHomeAssetSet(size),
    )
}

val LocalVirtualCHomeUiSpec = staticCompositionLocalOf<VirtualCHomeUiSpec> {
    error("VirtualCHomeUiSpecProvider must wrap TopRemote UI content")
}

@Composable
expect fun rememberVirtualCHomeAssetSet(size: VirtualCHomeSize): VirtualCHomeAssetSet

@Composable
internal fun commonVirtualCHomeAssetSet(size: VirtualCHomeSize): VirtualCHomeAssetSet {
    val largeAssetSet = size == VirtualCHomeSize.TWELVE_INCH || size == VirtualCHomeSize.FIFTEEN_INCH
    return VirtualCHomeAssetSet(
        homeBackground = painterResource(
            if (largeAssetSet) Res.drawable.topremote_home_background_12
            else Res.drawable.topremote_home_background,
        ),
        connectionDiagram = painterResource(
            if (largeAssetSet) Res.drawable.topremote_connection_diagram_12
            else Res.drawable.topremote_connection_diagram,
        ),
        connectionReload = painterResource(
            if (largeAssetSet) Res.drawable.topremote_connection_reload_12
            else Res.drawable.topremote_connection_reload,
        ),
        orderEmpty = painterResource(
            if (largeAssetSet) Res.drawable.topremote_order_empty_12
            else Res.drawable.topremote_order_empty,
        ),
        orderMore = painterResource(
            if (largeAssetSet) Res.drawable.topremote_order_more_12
            else Res.drawable.topremote_order_more,
        ),
    )
}

@Composable
fun VirtualCHomeUiSpecProvider(content: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val smallestWidth = minOf(maxWidth, maxHeight)
        CompositionLocalProvider(
            LocalDimens provides dimensForSmallestWidth(smallestWidth),
            LocalVirtualCHomeUiSpec provides virtualCHomeUiSpec(smallestWidth),
            content = content,
        )
    }
}
