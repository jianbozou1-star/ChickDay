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
import com.example.oneclient.core.ui.theme.VirtualCHomeDimens as Layout
import com.example.oneclient.core.ui.theme.VirtualCHomeTypography as Type
import org.jetbrains.compose.resources.painterResource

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
    val openOrders = orders.filter {
        it.status != RemoteOrderStatus.COMPLETED && it.status != RemoteOrderStatus.CANCELED
    }
    Box(Modifier.fillMaxSize().background(Colors.background)) {
        Image(
            painter = painterResource(Res.drawable.topremote_home_background),
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.FillBounds,
        )
        BoxWithConstraints(Modifier.fillMaxSize().platformSafeDrawingPadding()) {
            val meetsSplitWidth = maxWidth >= Layout.splitMinWidth
            val wide = maxWidth > maxHeight && meetsSplitWidth
            val horizontalMargin = if (meetsSplitWidth) Dimens.spaceLg else Dimens.spaceMd
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = horizontalMargin),
                verticalArrangement = Arrangement.spacedBy(Dimens.spaceSm),
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().heightIn(min = Layout.titleHeight),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(resString(Res.string.virtual_c_home_title), style = Type.title, color = Colors.text)
                }
                if (wide) {
                    Row(
                        modifier = Modifier.fillMaxWidth().weight(1f).padding(bottom = Dimens.spaceMd),
                        horizontalArrangement = Arrangement.spacedBy(Dimens.spaceSm),
                    ) {
                        HomePanel(Modifier.weight(1f).fillMaxHeight()) {
                            Column(Modifier.fillMaxSize().padding(Layout.panePadding)) {
                                Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                                    ConnectionContent(onReloadConnection)
                                }
                                PublishButton(onPublish, Modifier.padding(top = Dimens.spaceMd))
                            }
                        }
                        HomePanel(Modifier.weight(1f).fillMaxHeight()) {
                            OrderPanel(openOrders, Layout.panePadding, scrollInside = true, onOrders = onOrders)
                        }
                    }
                } else {
                    val panePadding = if (meetsSplitWidth) Layout.panePadding else Layout.compactPanePadding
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
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(Layout.paneRadius),
        color = Colors.panel,
        contentColor = Colors.text,
        content = content,
    )
}

@Composable
private fun ConnectionContent(onReload: (() -> Unit)?) {
    Column(Modifier.fillMaxWidth()) {
        Text(resString(Res.string.home_connection_hint), style = Type.heading)
        Text(
            text = resString(Res.string.home_connection_title),
            modifier = Modifier.padding(top = Dimens.spaceMd),
            style = Type.label,
            color = Colors.secondaryText,
        )
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = Layout.connectionRowHeight),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.spaceSm),
        ) {
            Text(
                text = resString(Res.string.home_connection_unavailable),
                modifier = Modifier.weight(1f, fill = false),
                style = Type.emphasis,
                color = Colors.connectionCode,
            )
            IconButton(onClick = { onReload?.invoke() }, enabled = onReload != null) {
                Image(
                    painter = painterResource(Res.drawable.topremote_connection_reload),
                    contentDescription = resString(Res.string.virtual_c_reload_connection),
                    modifier = Modifier.size(Layout.reloadSize),
                )
            }
        }
        Image(
            painter = painterResource(Res.drawable.topremote_connection_diagram),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().padding(top = Dimens.spaceMd)
                .heightIn(max = Layout.diagramHeight)
                .aspectRatio(Layout.diagramAspectRatio),
            contentScale = ContentScale.Fit,
        )
        connectionSteps.forEach { step ->
            Text(
                text = resString(step),
                modifier = Modifier.padding(top = Dimens.fieldSpacing),
                style = Type.detail,
                color = Colors.secondaryText,
            )
        }
    }
}

@Composable
private fun PublishButton(onPublish: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onPublish,
        modifier = modifier.fillMaxWidth().heightIn(min = Layout.publishHeight),
        shape = RoundedCornerShape(Layout.publishRadius),
        colors = ButtonDefaults.buttonColors(containerColor = Colors.publish, contentColor = Colors.onPublish),
    ) {
        Text(resString(Res.string.home_publish_order), style = Type.publish, textAlign = TextAlign.Center)
    }
}

@Composable
private fun OrderPanel(orders: List<RemoteOrder>, padding: Dp, scrollInside: Boolean, onOrders: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(start = padding, top = padding, end = padding)) {
        Row(
            modifier = Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onOrders)
                .padding(bottom = Dimens.screenPadding),
            horizontalArrangement = Arrangement.spacedBy(Dimens.spaceSm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(resString(Res.string.home_latest_order), Modifier.weight(1f), style = Type.heading)
            Text(resString(Res.string.order_all), style = Type.label, color = Colors.link)
            Image(
                painter = painterResource(Res.drawable.topremote_order_more),
                contentDescription = null,
                modifier = Modifier.size(Layout.moreIconSize),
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
    Column(
        modifier = Modifier.padding(vertical = Dimens.spaceLg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.spaceSm),
    ) {
        Image(
            painter = painterResource(Res.drawable.topremote_order_empty),
            contentDescription = null,
            modifier = Modifier.size(Layout.emptyImageSize),
        )
        Text(resString(Res.string.home_empty_order), style = Type.detail, color = Colors.secondaryText)
    }
}

@Composable
private fun OpenOrderRow(order: RemoteOrder) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = Layout.orderRowPadding),
        verticalArrangement = Arrangement.spacedBy(Dimens.spaceXs),
    ) {
        Text(
            text = vehicleName(order.vehicleBrand, order.vehicleModel, order.vehicleYear),
            style = Type.emphasis,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(orderStatusText(order.status), style = Type.detail, color = Colors.secondaryText)
    }
    OrderDivider()
}

@Composable
private fun OrderDivider() = HorizontalDivider(thickness = Layout.dividerHeight, color = Colors.divider)
