package com.example.oneclient.feature.home.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.example.oneclient.core.model.RemoteOrder
import com.example.oneclient.core.model.RemoteOrderStatus
import com.example.oneclient.core.ui.res.*
import com.example.oneclient.core.ui.theme.Dimens
import com.example.oneclient.core.ui.theme.VirtualCHomeColors as Colors
import com.example.oneclient.core.ui.theme.LocalVirtualCHomeUiSpec

private val connectionSteps = listOf(
    Res.string.virtual_c_step_one,
    Res.string.virtual_c_step_two,
    Res.string.virtual_c_step_three,
    Res.string.virtual_c_step_four,
    Res.string.virtual_c_step_five,
)

/** 对应 activity_main_virtual_c 加载的 main_content_pg_virtual_c。 */
@Composable
internal fun VirtualCHomeScreen(
    orders: List<RemoteOrder>,
    onPublish: () -> Unit,
    onOrders: () -> Unit,
    onReloadConnection: (() -> Unit)? = null,
) {
    val uiSpec = LocalVirtualCHomeUiSpec.current
    val layout = uiSpec.dimens
    val openOrders = orders.filter {
        it.status != RemoteOrderStatus.COMPLETED && it.status != RemoteOrderStatus.CANCELED
    }
    Box(Modifier.fillMaxSize().background(Colors.background)) {
        Image(
            painter = uiSpec.assets.homeBackground,
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.FillBounds,
        )
        BoxWithConstraints(Modifier.fillMaxSize().platformSafeDrawingPadding()) {
            val meetsSplitWidth = maxWidth >= layout.splitMinWidth
            val wide = maxWidth > maxHeight && meetsSplitWidth
            val horizontalMargin = if (meetsSplitWidth) Dimens.spaceLg else Dimens.spaceMd
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = horizontalMargin),
                verticalArrangement = Arrangement.spacedBy(Dimens.spaceSm),
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().heightIn(min = layout.titleHeight),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        resString(Res.string.virtual_c_home_title),
                        style = uiSpec.typography.title,
                        color = Colors.text,
                    )
                }
                if (wide) {
                    Row(
                        modifier = Modifier.fillMaxWidth().weight(1f).padding(bottom = Dimens.spaceMd),
                        horizontalArrangement = Arrangement.spacedBy(Dimens.spaceSm),
                    ) {
                        HomePanel(Modifier.weight(1f).fillMaxHeight()) {
                            Column(Modifier.fillMaxSize().padding(layout.panePadding)) {
                                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                                    ConnectionContent(onReloadConnection)
                                }
                                PublishButton(onPublish, Modifier.padding(top = Dimens.spaceMd))
                            }
                        }
                        HomePanel(Modifier.weight(1f).fillMaxHeight()) {
                            OrderPanel(openOrders, layout.panePadding, scrollInside = true, onOrders = onOrders)
                        }
                    }
                } else {
                    val panePadding = if (meetsSplitWidth) layout.panePadding else layout.compactPanePadding
                    Column(
                        modifier = Modifier.fillMaxWidth().weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(bottom = Dimens.spaceMd),
                        verticalArrangement = Arrangement.spacedBy(Dimens.spaceMd),
                    ) {
                        HomePanel(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(panePadding)) {
                                ConnectionContent(onReloadConnection)
                                PublishButton(onPublish, Modifier.padding(top = panePadding))
                            }
                        }
                        HomePanel(Modifier.fillMaxWidth()) {
                            OrderPanel(openOrders, panePadding, scrollInside = false, onOrders = onOrders)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomePanel(modifier: Modifier, content: @Composable () -> Unit) {
    val layout = LocalVirtualCHomeUiSpec.current.dimens
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(layout.paneRadius),
        color = Colors.panel,
        contentColor = Colors.text,
        content = content,
    )
}

@Composable
private fun ConnectionContent(
    onReload: (() -> Unit)?,
) {
    val uiSpec = LocalVirtualCHomeUiSpec.current
    val typography = uiSpec.typography
    val layout = uiSpec.dimens
    Column(Modifier.fillMaxWidth()) {
        Text(resString(Res.string.home_connection_hint), style = typography.heading)
        Text(
            text = resString(Res.string.home_connection_title),
            modifier = Modifier.padding(top = Dimens.spaceMd),
            style = typography.label,
            color = Colors.secondaryText,
        )
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = layout.connectionRowHeight),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.spaceSm),
        ) {
            Text(
                text = resString(Res.string.home_connection_unavailable),
                modifier = Modifier.weight(1f, fill = false),
                style = typography.emphasis,
                color = Colors.connectionCode,
            )
            IconButton(onClick = { onReload?.invoke() }, enabled = onReload != null) {
                Image(
                    painter = uiSpec.assets.connectionReload,
                    contentDescription = resString(Res.string.virtual_c_reload_connection),
                    modifier = Modifier.size(layout.reloadSize),
                )
            }
        }
        Image(
            painter = uiSpec.assets.connectionDiagram,
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().padding(top = Dimens.spaceMd)
                .heightIn(max = layout.diagramHeight)
                .aspectRatio(layout.diagramAspectRatio),
            contentScale = ContentScale.Fit,
        )
        connectionSteps.forEach { step ->
            Text(
                text = resString(step),
                modifier = Modifier.padding(top = Dimens.fieldSpacing),
                style = typography.detail,
                color = Colors.secondaryText,
            )
        }
    }
}

@Composable
private fun PublishButton(
    onPublish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val typography = LocalVirtualCHomeUiSpec.current.typography
    val layout = LocalVirtualCHomeUiSpec.current.dimens
    Button(
        onClick = onPublish,
        modifier = modifier.fillMaxWidth().heightIn(min = layout.publishHeight),
        shape = RoundedCornerShape(layout.publishRadius),
        colors = ButtonDefaults.buttonColors(containerColor = Colors.publish, contentColor = Colors.onPublish),
    ) {
        Text(resString(Res.string.home_publish_order), style = typography.publish, textAlign = TextAlign.Center)
    }
}

@Composable
private fun OrderPanel(
    orders: List<RemoteOrder>,
    padding: Dp,
    scrollInside: Boolean,
    onOrders: () -> Unit,
) {
    val uiSpec = LocalVirtualCHomeUiSpec.current
    val typography = uiSpec.typography
    val layout = uiSpec.dimens
    Column(Modifier.fillMaxWidth().padding(start = padding, top = padding, end = padding)) {
        Row(
            modifier = Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onOrders)
                .padding(bottom = Dimens.screenPadding),
            horizontalArrangement = Arrangement.spacedBy(Dimens.spaceSm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(resString(Res.string.home_latest_order), Modifier.weight(1f), style = typography.heading)
            Text(resString(Res.string.order_all), style = typography.label, color = Colors.link)
            Image(
                painter = uiSpec.assets.orderMore,
                contentDescription = null,
                modifier = Modifier.size(layout.moreIconSize),
            )
        }
        OrderDivider()
        when {
            orders.isEmpty() -> Box(
                modifier = if (scrollInside) Modifier.fillMaxWidth().weight(1f) else Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                OrderEmptyState()
            }
            scrollInside -> LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
                items(orders, key = { it.orderNo }) { order -> OpenOrderRow(order) }
            }
            else -> orders.forEach { order -> OpenOrderRow(order) }
        }
    }
}

@Composable
private fun OrderEmptyState() {
    val uiSpec = LocalVirtualCHomeUiSpec.current
    Column(
        modifier = Modifier.padding(vertical = Dimens.spaceLg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.spaceSm),
    ) {
        Image(
            painter = uiSpec.assets.orderEmpty,
            contentDescription = null,
            modifier = Modifier.size(uiSpec.dimens.emptyImageSize),
        )
        Text(
            resString(Res.string.home_empty_order),
            style = uiSpec.typography.detail,
            color = Colors.secondaryText,
        )
    }
}

@Composable
private fun OpenOrderRow(order: RemoteOrder) {
    val uiSpec = LocalVirtualCHomeUiSpec.current
    val layout = uiSpec.dimens
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = layout.orderRowPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.spaceXs),
    ) {
        Text(
            text = vehicleName(order.vehicleBrand, order.vehicleModel, order.vehicleYear),
            style = uiSpec.typography.emphasis,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            orderStatusText(order.status),
            style = uiSpec.typography.detail,
            color = Colors.secondaryText,
        )
    }
    OrderDivider()
}

@Composable
private fun OrderDivider() =
    HorizontalDivider(
        thickness = LocalVirtualCHomeUiSpec.current.dimens.dividerHeight,
        color = Colors.divider,
    )
