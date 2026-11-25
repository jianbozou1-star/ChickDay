package com.example.oneclient.feature.home.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import com.example.oneclient.core.model.RemoteOrderDefaults
import com.example.oneclient.core.ui.res.*
import com.example.oneclient.core.ui.theme.Dimens
import kotlin.math.abs
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days
import kotlin.time.Instant
import kotlinx.coroutines.launch

internal data class PublishAppointment(val dateMillis: Long, val hour: Int, val minute: Int) {
    fun displayText(): String = "${dateText(dateMillis)} ${hour.timePartText()}:${minute.timePartText()}"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AppointmentPickerSheet(
    appointment: PublishAppointment?,
    onDismiss: () -> Unit,
    onSelect: (PublishAppointment?) -> Unit,
) {
    val initialDate = remember(appointment) {
        appointment?.dateMillis ?: Clock.System.now().toEpochMilliseconds()
    }
    val hours = RemoteOrderDefaults.appointmentHours
    val minutes = RemoteOrderDefaults.appointmentMinutes
    val dateWheel = rememberLazyListState(initialFirstVisibleItemIndex = AppointmentDates.indexOf(initialDate))
    val hourWheel = rememberLazyListState(initialFirstVisibleItemIndex = hours.indexOfValue(appointment?.hour))
    val minuteWheel = rememberLazyListState(initialFirstVisibleItemIndex = minutes.indexOfValue(appointment?.minute))

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(
                horizontal = Dimens.screenPadding,
                vertical = Dimens.spaceSm,
            ),
            verticalArrangement = Arrangement.spacedBy(Dimens.spaceSm),
        ) {
            Text(resString(Res.string.order_service_time), style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.spaceSm)) {
                AppointmentWheel(
                    label = resString(Res.string.selection_date),
                    itemCount = AppointmentDates.count,
                    state = dateWheel,
                    modifier = Modifier.weight(Dimens.appointmentDateWheelWeight),
                ) { dateText(AppointmentDates.at(it)) }
                AppointmentWheel(
                    label = resString(Res.string.selection_hour),
                    itemCount = hours.count(),
                    state = hourWheel,
                    modifier = Modifier.weight(1f),
                ) { hours.valueAt(it).timePartText() }
                AppointmentWheel(
                    label = resString(Res.string.selection_minute),
                    itemCount = minutes.count(),
                    state = minuteWheel,
                    modifier = Modifier.weight(1f),
                ) { minutes.valueAt(it).timePartText() }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = { onSelect(null) }) { Text(resString(Res.string.publish_immediate)) }
                Button(
                    enabled = !dateWheel.isScrollInProgress && !hourWheel.isScrollInProgress && !minuteWheel.isScrollInProgress,
                    onClick = {
                        onSelect(
                            PublishAppointment(
                                dateMillis = AppointmentDates.at(dateWheel.centeredIndex()),
                                hour = hours.valueAt(hourWheel.centeredIndex()),
                                minute = minutes.valueAt(minuteWheel.centeredIndex()),
                            ),
                        )
                    },
                ) { Text(resString(Res.string.selection_confirm)) }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppointmentWheel(
    label: String,
    itemCount: Int,
    state: LazyListState,
    modifier: Modifier,
    itemText: (Int) -> String,
) {
    val scope = rememberCoroutineScope()
    val selectedIndex by remember(state) { derivedStateOf { state.centeredIndex() } }
    val rowHeight = Dimens.appointmentWheelRowHeight
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Box(Modifier.fillMaxWidth().height(rowHeight * Dimens.appointmentWheelVisibleRows)) {
            Box(
                Modifier.align(Alignment.Center).fillMaxWidth().height(rowHeight)
                    .background(
                        MaterialTheme.colorScheme.secondaryContainer,
                        RoundedCornerShape(Dimens.appointmentWheelSelectionRadius),
                    ),
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = state,
                contentPadding = PaddingValues(vertical = rowHeight),
                flingBehavior = rememberSnapFlingBehavior(lazyListState = state, snapPosition = SnapPosition.Center),
            ) {
                items(itemCount) { index ->
                    val selected = index == selectedIndex
                    Box(
                        modifier = Modifier.fillMaxWidth().height(rowHeight)
                            .selectable(selected = selected, role = Role.RadioButton) {
                                scope.launch { state.animateScrollToItem(index) }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = itemText(index),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

private fun LazyListState.centeredIndex(): Int {
    val layout = layoutInfo
    val center = (layout.viewportStartOffset + layout.viewportEndOffset) / 2
    return layout.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2 - center) }?.index
        ?: firstVisibleItemIndex
}

private object AppointmentDates {
    private val years = RemoteOrderDefaults.appointmentYears
    private val dayMillis = 1.days.inWholeMilliseconds
    private val first = Instant.parse("${years.first}-01-01T00:00:00Z").toEpochMilliseconds()
    private val last = Instant.parse("${years.last}-12-31T00:00:00Z").toEpochMilliseconds()
    val count: Int = ((last - first) / dayMillis).toInt() + 1

    fun indexOf(millis: Long): Int = ((millis.coerceIn(first, last) - first) / dayMillis).toInt()
    fun at(index: Int): Long = first + index * dayMillis
}

private fun IntProgression.valueAt(index: Int): Int = first + index * step

private fun IntProgression.indexOfValue(value: Int?): Int =
    ((value ?: first).coerceIn(first, last) - first) / step

// 日期用 UTC 零点编码，小时和分钟保留用户选择的本地值。
private fun dateText(millis: Long): String = Instant.fromEpochMilliseconds(millis).toString().substringBefore('T')

private fun Int.timePartText(): String = toString().padStart(2, '0')
