package com.example.oneclient.feature.home.ui.carUi

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.example.oneclient.core.model.RemoteDiagnosticsArgs
import com.example.oneclient.core.model.RemoteDiagnosticsDemo
import com.example.oneclient.core.ui.res.*
import com.example.oneclient.core.ui.theme.CarUiColors
import com.example.oneclient.core.ui.theme.CarUiDimens
import com.example.oneclient.core.ui.theme.Dimens
import org.jetbrains.compose.resources.DrawableResource

@Composable
internal fun CarConnectionPane(
    args: RemoteDiagnosticsArgs,
    showLogs: Boolean,
    listState: LazyListState,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = CarUiColors.panel,
        contentColor = CarUiColors.text,
        shape = RoundedCornerShape(CarUiDimens.panelRadius),
    ) {
        // 连接区独立滚动，不在外层增加 verticalScroll，避免无限高度约束。
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(CarUiDimens.panelPadding),
            verticalArrangement = Arrangement.spacedBy(Dimens.spaceMd),
        ) {
            item { ConnectionTopology() }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.spaceSm),
                ) {
                    VehicleInfo(
                        label = resString(Res.string.car_ui_voltage_label),
                        value = RemoteDiagnosticsDemo.voltage,
                        modifier = Modifier.weight(1f),
                    )
                    VehicleInfo(
                        label = resString(Res.string.publish_vehicle_info),
                        value = args.vehicleName,
                        modifier = Modifier.weight(1f),
                    )
                    VehicleInfo(
                        label = resString(Res.string.publish_vin),
                        value = resString(Res.string.car_ui_unavailable),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            if (showLogs) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth().heightIn(min = CarUiDimens.logMinHeight),
                        color = CarUiColors.panel,
                        shape = RoundedCornerShape(CarUiDimens.panelRadius),
                        border = BorderStroke(CarUiDimens.borderWidth, CarUiColors.border),
                    ) {
                        Column(
                            modifier = Modifier.padding(Dimens.spaceSm),
                            verticalArrangement = Arrangement.spacedBy(Dimens.spaceXs),
                        ) {
                            Text(
                                text = resString(Res.string.car_ui_logs_title),
                                color = CarUiColors.secondaryText,
                                style = MaterialTheme.typography.labelSmall,
                            )
                            Text(
                                text = resString(Res.string.car_ui_log_connected, RemoteDiagnosticsDemo.connectedAt),
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Text(
                                text = resString(Res.string.car_ui_log_vehicle, RemoteDiagnosticsDemo.vehicleReadAt),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
            item {
                Text(
                    text = resString(Res.string.car_ui_source_count, args.sourceCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = CarUiColors.secondaryText,
                )
            }
        }
    }
}

@Composable
private fun ConnectionTopology() {
    Column(
        modifier = Modifier.fillMaxWidth().heightIn(min = CarUiDimens.topologyMinHeight),
        verticalArrangement = Arrangement.spacedBy(Dimens.spaceXs, Alignment.CenterVertically),
    ) {
        Text(
            text = resString(Res.string.car_ui_latency_hint, RemoteDiagnosticsDemo.recommendedLatencyMillis),
            modifier = Modifier.fillMaxWidth(),
            color = CarUiColors.secondaryText,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.End,
        )
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            ConnectionNode(
                icon = Res.drawable.ic_car_ui_vehicle,
                label = resString(Res.string.car_ui_vehicle),
                modifier = Modifier.weight(1f),
            )
            ConnectionLine(modifier = Modifier.weight(CarUiDimens.connectorWeight))
            ConnectionNode(
                icon = Res.drawable.ic_car_ui_tablet,
                label = resString(Res.string.car_ui_client_device, RemoteDiagnosticsDemo.clientDevice),
                modifier = Modifier.weight(1f),
            )
            ConnectionLine(modifier = Modifier.weight(CarUiDimens.connectorWeight))
            ConnectionNode(
                icon = Res.drawable.ic_car_ui_rlink,
                label = resString(Res.string.car_ui_expert_device, RemoteDiagnosticsDemo.expertDevice),
                modifier = Modifier.weight(1f),
            )
        }
        Text(
            text = resString(Res.string.car_ui_latency, RemoteDiagnosticsDemo.latencyMillis),
            modifier = Modifier.fillMaxWidth(),
            color = CarUiColors.accent,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
        )
        Text(
            text = resString(Res.string.car_ui_connected),
            modifier = Modifier.fillMaxWidth(),
            color = CarUiColors.online,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ConnectionNode(icon: DrawableResource, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        CarUiIcon(icon, null, modifier = Modifier.size(CarUiDimens.topologyIcon))
        Text(text = label, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
    }
}

@Composable
private fun ConnectionLine(modifier: Modifier = Modifier) {
    Box(modifier = modifier.height(CarUiDimens.topologyLineHeight).background(CarUiColors.accent))
}

@Composable
private fun VehicleInfo(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Dimens.spaceXs)) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = CarUiColors.secondaryText)
        Text(text = value, style = MaterialTheme.typography.labelLarge)
    }
}
