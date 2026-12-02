package com.example.oneclient.feature.home.ui.carUi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.example.oneclient.core.ui.res.*
import com.example.oneclient.core.ui.theme.CarUiColors
import com.example.oneclient.core.ui.theme.CarUiDimens
import com.example.oneclient.core.ui.theme.Dimens
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** 状态与事件入口；横竖屏共享 ViewModel、聊天滚动位置和连接区滚动位置。 */
@Composable
fun CarUiScreen(
    viewModel: CarUiViewModel,
    onBack: () -> Unit,
    onBrowserTitleChanged: (String) -> Unit = {},
) {
    val state by viewModel.state.collectAsState()
    val connectionListState = rememberLazyListState()
    val chatListState = rememberLazyListState()
    val title = resString(Res.string.virtual_c_home_title)

    LaunchedEffect(title, onBrowserTitleChanged) {
        onBrowserTitleChanged(title)
    }
    LaunchedEffect(state.messages.size) {
        if (state.messages.isNotEmpty()) chatListState.animateScrollToItem(state.messages.lastIndex)
    }

    Surface(color = CarUiColors.background, contentColor = CarUiColors.text) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isLandscape = maxWidth > maxHeight
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(CarUiDimens.headerHeight),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        CarUiIcon(Res.drawable.ic_back, resString(Res.string.remote_back), CarUiColors.text)
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (isLandscape) {
                    Row(
                        modifier = Modifier.weight(1f).fillMaxWidth()
                            .padding(horizontal = CarUiDimens.panelGap),
                        horizontalArrangement = Arrangement.spacedBy(CarUiDimens.panelGap),
                    ) {
                        CarConnectionPane(
                            args = viewModel.args,
                            showLogs = state.showConnectionLogs,
                            listState = connectionListState,
                            modifier = Modifier.weight(CarUiDimens.vehiclePaneWeight).fillMaxHeight(),
                        )
                        CarChatPane(
                            deviceId = viewModel.args.deviceId,
                            state = state,
                            listState = chatListState,
                            onDraftChange = viewModel::updateDraft,
                            onSend = viewModel::sendMessage,
                            modifier = Modifier.weight(CarUiDimens.chatPaneWeight).fillMaxHeight(),
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.weight(1f).fillMaxWidth()
                            .padding(horizontal = CarUiDimens.panelGap),
                        verticalArrangement = Arrangement.spacedBy(CarUiDimens.panelGap),
                    ) {
                        CarConnectionPane(
                            args = viewModel.args,
                            showLogs = state.showConnectionLogs,
                            listState = connectionListState,
                            modifier = Modifier.weight(CarUiDimens.portraitVehicleWeight).fillMaxWidth(),
                        )
                        CarChatPane(
                            deviceId = viewModel.args.deviceId,
                            state = state,
                            listState = chatListState,
                            onDraftChange = viewModel::updateDraft,
                            onSend = viewModel::sendMessage,
                            modifier = Modifier.weight(CarUiDimens.portraitChatWeight).fillMaxWidth(),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().height(CarUiDimens.toolbarHeight),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = viewModel::toggleConnectionLogs) {
                        CarUiIcon(
                            resource = Res.drawable.ic_car_ui_logs,
                            description = resString(
                                if (state.showConnectionLogs) Res.string.car_ui_hide_logs
                                else Res.string.car_ui_show_logs,
                            ),
                            tint = if (state.showConnectionLogs) CarUiColors.accent else CarUiColors.secondaryText,
                        )
                    }
                    Text(
                        text = resString(Res.string.car_ui_demo_notice),
                        modifier = Modifier.weight(1f).padding(horizontal = Dimens.spaceSm),
                        color = CarUiColors.secondaryText,
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    IconButton(onClick = onBack) {
                        CarUiIcon(Res.drawable.ic_car_ui_close, resString(Res.string.car_ui_exit), CarUiColors.text)
                    }
                }
            }
        }
    }
}

@Composable
internal fun CarUiIcon(
    resource: DrawableResource,
    description: String?,
    tint: Color = CarUiColors.accent,
    modifier: Modifier = Modifier.size(Dimens.titleBarIconSize),
) {
    Icon(painter = painterResource(resource), contentDescription = description, modifier = modifier, tint = tint)
}
