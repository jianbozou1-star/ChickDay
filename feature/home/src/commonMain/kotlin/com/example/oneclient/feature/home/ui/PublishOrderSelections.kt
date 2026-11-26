package com.example.oneclient.feature.home.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.oneclient.core.model.PublishOrderDraft
import com.example.oneclient.core.model.RemoteServiceType
import com.example.oneclient.core.ui.res.*
import com.example.oneclient.core.ui.theme.Dimens
import com.example.oneclient.core.ui.theme.LocalVirtualCHomeUiSpec

@Composable
internal fun PublishOrderSelections(
    draft: PublishOrderDraft,
    appointment: PublishAppointment?,
    picker: RemoteOverlay.PublishPicker?,
    onOpenPicker: (RemoteOverlay.PublishPicker) -> Unit,
    onDismissPicker: () -> Unit,
    onChange: (PublishOrderDraft) -> Unit,
    onAppointmentChange: (PublishAppointment?) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val open: (RemoteOverlay.PublishPicker) -> Unit = {
        focusManager.clearFocus()
        onOpenPicker(it)
    }

    SelectionField(
        resString(Res.string.publish_service_type),
        draft.serviceType?.let { serviceTypeText(it) } ?: resString(Res.string.publish_select_service),
    ) { open(RemoteOverlay.PublishPicker.SERVICE) }
    SelectionField(
        resString(Res.string.publish_expert),
        serviceExpertText(draft.expertName),
    ) { open(RemoteOverlay.PublishPicker.EXPERT) }
    SelectionField(
        resString(Res.string.order_service_time),
        serviceTimeText(draft.expectedServiceTime),
    ) { open(RemoteOverlay.PublishPicker.TIME) }

    when (picker) {
        RemoteOverlay.PublishPicker.SERVICE -> SelectionPanel(resString(Res.string.publish_service_type), onDismissPicker) {
            RemoteServiceType.entries.forEach { service ->
                SelectionOption(serviceTypeText(service), draft.serviceType == service) {
                    onChange(draft.copy(serviceType = service))
                    onDismissPicker()
                }
            }
        }
        RemoteOverlay.PublishPicker.EXPERT -> SelectionPanel(resString(Res.string.publish_expert), onDismissPicker) {
            SelectionOption(resString(Res.string.publish_unassigned_expert), draft.expertName.isBlank()) {
                onChange(draft.copy(expertName = ""))
                onDismissPicker()
            }
            val demoExperts = listOf(
                resString(Res.string.publish_demo_expert_a),
                resString(Res.string.publish_demo_expert_b),
            )
            demoExperts.forEach { expert ->
                SelectionOption(expert, draft.expertName == expert) {
                    onChange(draft.copy(expertName = expert))
                    onDismissPicker()
                }
            }
        }
        RemoteOverlay.PublishPicker.TIME -> {
            AppointmentPickerSheet(appointment, onDismissPicker) { chosen ->
                onAppointmentChange(chosen)
                onChange(draft.copy(expectedServiceTime = chosen?.displayText().orEmpty()))
                onDismissPicker()
            }
        }
        null -> Unit
    }
}

@Composable
private fun SelectionField(label: String, value: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = Dimens.spaceXs),
            horizontalArrangement = Arrangement.spacedBy(Dimens.spaceMd),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Dimens.spaceXs)) {
                Text(label, style = MaterialTheme.typography.labelMedium)
                Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            }
            Image(
                painter = LocalVirtualCHomeUiSpec.current.assets.orderMore,
                contentDescription = null,
                modifier = Modifier.size(Dimens.selectionArrowSize),
            )
        }
    }
}

@Composable
private fun SelectionPanel(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize()) {
            Box(Modifier.matchParentSize().clickable(onClick = onDismiss).clearAndSetSemantics {})
            Surface(
                modifier = Modifier.align(Alignment.CenterEnd).widthIn(max = Dimens.selectionPanelWidth)
                    .fillMaxWidth(Dimens.selectionPanelWidthFraction).fillMaxHeight(),
                tonalElevation = Dimens.cardElevation,
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens.spaceMd),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                        TextButton(onClick = onDismiss) { Text(resString(Res.string.selection_close)) }
                    }
                    HorizontalDivider()
                    Column(
                        modifier = Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState())
                            .padding(vertical = Dimens.spaceMd),
                        verticalArrangement = Arrangement.spacedBy(Dimens.spaceSm),
                    ) {
                        content()
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectionOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().selectable(selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = Dimens.spaceMd, vertical = Dimens.fieldSpacing),
        horizontalArrangement = Arrangement.spacedBy(Dimens.fieldSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}
