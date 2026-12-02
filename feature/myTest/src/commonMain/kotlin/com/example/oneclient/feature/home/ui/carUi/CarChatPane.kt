package com.example.oneclient.feature.home.ui.carUi

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.example.oneclient.core.model.DiagnosticsMessage
import com.example.oneclient.core.model.DiagnosticsSampleMessage
import com.example.oneclient.core.model.RemoteDiagnosticsDemo
import com.example.oneclient.core.ui.res.*
import com.example.oneclient.core.ui.theme.CarUiColors
import com.example.oneclient.core.ui.theme.CarUiDimens
import com.example.oneclient.core.ui.theme.Dimens

@Composable
internal fun CarChatPane(
    deviceId: String,
    state: CarUiState,
    listState: LazyListState,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val quickMessage = resString(Res.string.car_ui_message_confirmed)
    Surface(
        modifier = modifier,
        color = CarUiColors.panel,
        contentColor = CarUiColors.text,
        shape = RoundedCornerShape(CarUiDimens.panelRadius),
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(Dimens.spaceSm)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = Dimens.spaceSm),
                horizontalArrangement = Arrangement.spacedBy(Dimens.spaceSm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier.size(CarUiDimens.avatarSize),
                    color = CarUiColors.accent,
                    contentColor = CarUiColors.onAccent,
                    shape = CircleShape,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(resString(Res.string.car_ui_avatar), style = MaterialTheme.typography.titleMedium)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = deviceId,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(Dimens.spaceXs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.size(CarUiDimens.statusDot).background(CarUiColors.online, CircleShape))
                        Text(
                            text = resString(Res.string.car_ui_demo_online),
                            color = CarUiColors.online,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
            HorizontalDivider(color = CarUiColors.border)
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(vertical = Dimens.spaceMd),
                verticalArrangement = Arrangement.spacedBy(Dimens.spaceMd),
            ) {
                items(state.messages, key = { it.id }) { message -> ChatBubble(message) }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BasicTextField(
                    value = state.draft,
                    onValueChange = onDraftChange,
                    modifier = Modifier.weight(1f)
                        .background(CarUiColors.input, RoundedCornerShape(CarUiDimens.panelRadius))
                        .heightIn(min = CarUiDimens.composerMinHeight)
                        .padding(Dimens.spaceSm),
                    textStyle = MaterialTheme.typography.bodySmall.copy(color = CarUiColors.text),
                    cursorBrush = SolidColor(CarUiColors.accent),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { onSend() }),
                    decorationBox = { innerTextField ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (state.draft.isEmpty()) {
                                Text(
                                    text = resString(Res.string.car_ui_message_hint),
                                    color = CarUiColors.secondaryText,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            innerTextField()
                        }
                    },
                )
                IconButton(onClick = { onDraftChange(quickMessage) }) {
                    CarUiIcon(Res.drawable.ic_car_ui_plus, resString(Res.string.car_ui_quick_message), CarUiColors.secondaryText)
                }
                IconButton(onClick = onSend, enabled = state.draft.isNotBlank()) {
                    CarUiIcon(
                        resource = Res.drawable.ic_car_ui_send,
                        description = resString(Res.string.car_ui_send),
                        tint = if (state.draft.isBlank()) CarUiColors.secondaryText else CarUiColors.accent,
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(message: DiagnosticsMessage) {
    val text = when (message.sample) {
        DiagnosticsSampleMessage.VEHICLE_READY -> resString(Res.string.car_ui_message_ready)
        DiagnosticsSampleMessage.KEEP_IGNITION_ON -> resString(Res.string.car_ui_message_ignition)
        DiagnosticsSampleMessage.CONFIRMED -> resString(Res.string.car_ui_message_confirmed)
        null -> message.text
    }
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Dimens.spaceSm),
        horizontalAlignment = if (message.outgoing) Alignment.End else Alignment.Start,
    ) {
        Text(
            text = if (message.sample == null) resString(Res.string.car_ui_now) else RemoteDiagnosticsDemo.messageTime,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelSmall,
            color = CarUiColors.secondaryText,
        )
        Box(
            modifier = Modifier.fillMaxWidth(CarUiDimens.bubbleMaxWidthFraction),
            contentAlignment = if (message.outgoing) Alignment.CenterEnd else Alignment.CenterStart,
        ) {
            Surface(
                color = if (message.outgoing) CarUiColors.accent else CarUiColors.incomingBubble,
                contentColor = if (message.outgoing) CarUiColors.onAccent else CarUiColors.text,
                shape = RoundedCornerShape(CarUiDimens.panelRadius),
            ) {
                Text(text = text, modifier = Modifier.padding(Dimens.spaceSm), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
