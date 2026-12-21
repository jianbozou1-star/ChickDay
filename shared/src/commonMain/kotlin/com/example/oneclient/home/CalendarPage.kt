package com.example.oneclient.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.example.oneclient.core.model.CheckInMonth
import com.example.oneclient.core.ui.res.*
import com.example.oneclient.core.ui.theme.CheckInCalendarColors
import com.example.oneclient.core.ui.theme.CheckInCalendarDimens
import com.example.oneclient.core.ui.theme.Dimens
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CalendarPage(paddingValues: PaddingValues, store: CheckInRecordStore) {
    val today = currentCheckInTime().date
    val currentMonth = CheckInMonth.fromDate(today)
    var year by rememberSaveable { mutableIntStateOf(currentMonth.year) }
    var monthNumber by rememberSaveable { mutableIntStateOf(currentMonth.month) }
    val month = CheckInMonth(year, monthNumber)
    var recordsResult by remember(store) { mutableStateOf(runCatching { store.readRecords() }) }
    LaunchedEffect(Unit) {
        recordsResult = runCatching { store.readRecords() }
    }
    val recordsByDate = recordsResult.getOrDefault(emptyList()).associateBy { it.date }
    val checkedCount = (1..month.daysInMonth).count { month.dateForDay(it) in recordsByDate }

    Column(
        modifier = Modifier.fillMaxSize().background(CheckInCalendarColors.background)
            .padding(paddingValues).verticalScroll(rememberScrollState()).padding(Dimens.screenPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = CheckInCalendarDimens.contentMaxWidth).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Dimens.spaceMd),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimens.spaceMd, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MonthButton(
                    arrow = Res.string.chick_day_calendar_previous_arrow,
                    description = Res.string.chick_day_calendar_previous,
                    enabled = month.previous != null,
                    onClick = {
                        month.previous?.let {
                            year = it.year
                            monthNumber = it.month
                        }
                    },
                )
                Text(
                    text = stringResource(Res.string.chick_day_calendar_month, year, monthNumber),
                    color = CheckInCalendarColors.text,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                MonthButton(
                    arrow = Res.string.chick_day_calendar_next_arrow,
                    description = Res.string.chick_day_calendar_next,
                    enabled = month.next != null,
                    onClick = {
                        month.next?.let {
                            year = it.year
                            monthNumber = it.month
                        }
                    },
                )
            }

            if (recordsResult.isSuccess) {
                CalendarSummary(checkedCount, month.daysInMonth)
                CalendarGrid(month, today, recordsByDate)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = Dimens.spaceSm),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CalendarLegend(Res.string.chick_day_calendar_checked, CheckInCalendarColors.checkedIn)
                    CalendarLegend(Res.string.chick_day_calendar_unchecked, CheckInCalendarColors.unchecked)
                    CalendarLegend(Res.string.chick_day_calendar_today, CheckInCalendarColors.panel, outlined = true)
                }
            } else {
                Text(
                    text = stringResource(Res.string.chick_day_calendar_read_error),
                    color = MaterialTheme.colorScheme.error,
                )
                TextButton(onClick = { recordsResult = runCatching { store.readRecords() } }) {
                    Text(stringResource(Res.string.chick_day_calendar_retry))
                }
            }
        }
    }
}

@Composable
private fun MonthButton(arrow: StringResource, description: StringResource, enabled: Boolean, onClick: () -> Unit) {
    val label = stringResource(description)
    Surface(shape = CircleShape, color = CheckInCalendarColors.panel, shadowElevation = Dimens.cardElevation) {
        TextButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.size(CheckInCalendarDimens.monthButtonSize).semantics { contentDescription = label },
            contentPadding = PaddingValues(CheckInCalendarDimens.cellPadding),
        ) {
            Text(stringResource(arrow), color = CheckInCalendarColors.primary, style = MaterialTheme.typography.headlineSmall)
        }
    }
}

@Composable
private fun CalendarSummary(checkedCount: Int, totalDays: Int) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(CheckInCalendarDimens.panelRadius))
            .background(Brush.horizontalGradient(listOf(CheckInCalendarColors.primary, CheckInCalendarColors.primaryEnd)))
            .padding(vertical = CheckInCalendarDimens.statsVerticalPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CalendarSummaryItem(
            checkedCount,
            Res.string.chick_day_calendar_checked,
            Modifier.weight(CheckInCalendarDimens.columnWeight),
        )
        CalendarSummaryItem(
            totalDays - checkedCount,
            Res.string.chick_day_calendar_unchecked,
            Modifier.weight(CheckInCalendarDimens.columnWeight),
        )
        CalendarSummaryItem(
            totalDays,
            Res.string.chick_day_calendar_total,
            Modifier.weight(CheckInCalendarDimens.columnWeight),
        )
    }
}

@Composable
private fun CalendarSummaryItem(value: Int, label: StringResource, modifier: Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value.toString(),
            color = CheckInCalendarColors.onPrimary,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Text(stringResource(label), color = CheckInCalendarColors.onPrimary, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun CalendarGrid(month: CheckInMonth, today: String, recordsByDate: Map<String, CheckInRecord>) {
    val weekdays = listOf(
        Res.string.chick_day_calendar_monday,
        Res.string.chick_day_calendar_tuesday,
        Res.string.chick_day_calendar_wednesday,
        Res.string.chick_day_calendar_thursday,
        Res.string.chick_day_calendar_friday,
        Res.string.chick_day_calendar_saturday,
        Res.string.chick_day_calendar_sunday,
    )
    val gridShape = RoundedCornerShape(CheckInCalendarDimens.panelRadius)
    Column(
        modifier = Modifier.fillMaxWidth().clip(gridShape)
            .border(CheckInCalendarDimens.gridBorderWidth, CheckInCalendarColors.border, gridShape),
    ) {
        Row(modifier = Modifier.fillMaxWidth().background(CheckInCalendarColors.primary)) {
            weekdays.forEach { weekday ->
                Box(
                    modifier = Modifier.weight(CheckInCalendarDimens.columnWeight)
                        .height(CheckInCalendarDimens.weekHeaderHeight),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(stringResource(weekday), color = CheckInCalendarColors.onPrimary, fontWeight = FontWeight.Bold)
                }
            }
        }
        repeat(CheckInMonth.calendarRows) { row ->
            Row(modifier = Modifier.fillMaxWidth()) {
                repeat(CheckInMonth.daysPerWeek) { column ->
                    val day = row * CheckInMonth.daysPerWeek + column - month.firstWeekday + 1
                    val date = if (day in 1..month.daysInMonth) month.dateForDay(day) else null
                    CalendarDay(
                        day = day,
                        date = date,
                        record = date?.let { recordsByDate[it] },
                        isToday = date == today,
                        modifier = Modifier.weight(CheckInCalendarDimens.columnWeight),
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarDay(day: Int, date: String?, record: CheckInRecord?, isToday: Boolean, modifier: Modifier) {
    val background = when {
        record != null -> CheckInCalendarColors.checkedIn
        date != null -> CheckInCalendarColors.unchecked
        else -> CheckInCalendarColors.panel
    }
    val textColor = if (record == null) CheckInCalendarColors.uncheckedText else CheckInCalendarColors.onPrimary
    val description = when {
        date == null -> null
        record != null -> stringResource(Res.string.chick_day_calendar_record_description, date, record.time)
        else -> stringResource(
            Res.string.chick_day_calendar_day_description,
            date,
            stringResource(Res.string.chick_day_calendar_unchecked),
        )
    }
    val todayBorder = if (isToday) {
        Modifier.border(CheckInCalendarDimens.todayBorderWidth, CheckInCalendarColors.today)
    } else {
        Modifier
    }
    Column(
        modifier = modifier.aspectRatio(CheckInCalendarDimens.cellAspectRatio).background(background)
            .border(CheckInCalendarDimens.gridBorderWidth, CheckInCalendarColors.border).then(todayBorder)
            .semantics(mergeDescendants = true) { description?.let { contentDescription = it } }
            .padding(CheckInCalendarDimens.cellPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (date != null) {
            Text(
                day.toString(),
                color = textColor,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (record != null) FontWeight.Bold else FontWeight.Normal,
            )
            if (record != null) {
                Text(
                    text = stringResource(Res.string.chick_day_calendar_check_time, record.time),
                    color = textColor,
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun CalendarLegend(label: StringResource, color: Color, outlined: Boolean = false) {
    val markerShape = RoundedCornerShape(CheckInCalendarDimens.legendMarkerRadius)
    Row(horizontalArrangement = Arrangement.spacedBy(Dimens.spaceXs), verticalAlignment = Alignment.CenterVertically) {
        val border = if (outlined) {
            Modifier.border(CheckInCalendarDimens.todayBorderWidth, CheckInCalendarColors.today, markerShape)
        } else {
            Modifier
        }
        Box(Modifier.size(CheckInCalendarDimens.legendMarkerSize).background(color, markerShape).then(border))
        Text(stringResource(label), color = CheckInCalendarColors.secondaryText, style = MaterialTheme.typography.labelLarge)
    }
}
