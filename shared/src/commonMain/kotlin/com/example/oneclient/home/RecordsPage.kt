package com.example.oneclient.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.example.oneclient.core.model.CheckInMonth
import com.example.oneclient.core.model.CheckInMonthTotal
import com.example.oneclient.core.model.CheckInStatistics
import com.example.oneclient.core.ui.res.*
import com.example.oneclient.core.ui.theme.CheckInCalendarColors
import com.example.oneclient.core.ui.theme.CheckInCalendarDimens
import com.example.oneclient.core.ui.theme.CheckInStatisticsColors
import com.example.oneclient.core.ui.theme.CheckInStatisticsDimens
import com.example.oneclient.core.ui.theme.Dimens
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun RecordsPage(paddingValues: PaddingValues, store: CheckInRecordStore) {
    var readResult by remember(store) { mutableStateOf(runCatching { store.readRecords() }) }
    val records = remember(readResult) {
        readResult.getOrDefault(emptyList()).sortedWith(
            compareByDescending<CheckInRecord> { it.date }.thenByDescending { it.time },
        )
    }
    val today = currentCheckInTime().date
    val statistics = remember(records, today) { CheckInStatistics(records.map { it.date }, today) }
    val weekdays = listOf(
        Res.string.chick_day_calendar_monday,
        Res.string.chick_day_calendar_tuesday,
        Res.string.chick_day_calendar_wednesday,
        Res.string.chick_day_calendar_thursday,
        Res.string.chick_day_calendar_friday,
        Res.string.chick_day_calendar_saturday,
        Res.string.chick_day_calendar_sunday,
    )

    Box(
        modifier = Modifier.fillMaxSize().background(CheckInCalendarColors.background).padding(paddingValues),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier.widthIn(max = CheckInStatisticsDimens.contentMaxWidth).fillMaxSize(),
            contentPadding = PaddingValues(Dimens.screenPadding),
        ) {
            if (readResult.isFailure) {
                item {
                    StatisticsCard {
                        Text(stringResource(Res.string.chick_day_calendar_read_error), color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = { readResult = runCatching { store.readRecords() } }) {
                            Text(stringResource(Res.string.chick_day_calendar_retry))
                        }
                    }
                }
            } else {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(Dimens.spaceMd)) {
                        StatisticsHeader(statistics)
                        WeeklyCheckIn(statistics, weekdays)
                        MonthlyTrend(statistics.monthlyTrend)
                        Surface(
                            color = CheckInCalendarColors.panel,
                            shape = RoundedCornerShape(
                                topStart = CheckInCalendarDimens.panelRadius,
                                topEnd = CheckInCalendarDimens.panelRadius,
                            ),
                        ) {
                            Text(
                                stringResource(Res.string.chick_day_statistics_recent),
                                modifier = Modifier.fillMaxWidth().padding(Dimens.spaceLg),
                                color = CheckInCalendarColors.text,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
                if (records.isEmpty()) {
                    item {
                        Text(
                            stringResource(Res.string.chick_day_statistics_empty),
                            modifier = Modifier.fillMaxWidth().background(CheckInCalendarColors.panel)
                                .padding(Dimens.spaceLg),
                            color = CheckInCalendarColors.secondaryText,
                        )
                    }
                } else {
                    // 每条记录独立参与惰性布局，不截断历史记录，也不按日期合并明细。
                    itemsIndexed(records) { index, record ->
                        RecordRow(record, weekdays, isLast = index == records.lastIndex)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatisticsHeader(statistics: CheckInStatistics) {
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(CheckInCalendarDimens.panelRadius))
            .background(Brush.horizontalGradient(listOf(CheckInCalendarColors.primary, CheckInCalendarColors.primaryEnd)))
            .padding(Dimens.spaceLg),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(Dimens.spaceXs),
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                statistics.currentStreak.toString(),
                color = CheckInCalendarColors.onPrimary,
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                stringResource(Res.string.chick_day_statistics_days),
                modifier = Modifier.padding(bottom = Dimens.spaceSm),
                color = CheckInCalendarColors.onPrimary,
                style = MaterialTheme.typography.titleLarge,
            )
        }
        Text(
            stringResource(Res.string.chick_day_statistics_current_streak),
            color = CheckInCalendarColors.onPrimary,
            style = MaterialTheme.typography.titleMedium,
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = Dimens.spaceLg)
                .background(CheckInStatisticsColors.headerPanel, RoundedCornerShape(CheckInCalendarDimens.panelRadius))
                .padding(vertical = Dimens.spaceMd),
        ) {
            StatisticValue(
                statistics.longestStreak,
                Res.string.chick_day_statistics_longest_streak,
                Modifier.weight(CheckInStatisticsDimens.columnWeight),
            )
            StatisticValue(
                statistics.totalDays,
                Res.string.chick_day_statistics_total,
                Modifier.weight(CheckInStatisticsDimens.columnWeight),
            )
            StatisticValue(
                statistics.currentMonthDays,
                Res.string.chick_day_statistics_current_month,
                Modifier.weight(CheckInStatisticsDimens.columnWeight),
            )
        }
    }
}

@Composable
private fun StatisticValue(value: Int, label: StringResource, modifier: Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            value.toString(),
            color = CheckInCalendarColors.onPrimary,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Text(
            stringResource(label),
            color = CheckInCalendarColors.onPrimary,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
private fun WeeklyCheckIn(statistics: CheckInStatistics, weekdays: List<StringResource>) {
    val checkedCount = statistics.weekChecked.count { it }
    StatisticsCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(Res.string.chick_day_statistics_week),
                color = CheckInCalendarColors.text,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                stringResource(Res.string.chick_day_statistics_week_progress, checkedCount, CheckInMonth.daysPerWeek),
                color = CheckInCalendarColors.primary,
                style = MaterialTheme.typography.titleMedium,
            )
        }
        Row(modifier = Modifier.fillMaxWidth().padding(top = Dimens.spaceMd)) {
            statistics.weekChecked.forEachIndexed { index, checked ->
                Column(
                    modifier = Modifier.weight(CheckInStatisticsDimens.columnWeight),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Dimens.spaceXs),
                ) {
                    val background = if (checked) CheckInCalendarColors.checkedIn else CheckInCalendarColors.panel
                    Box(
                        modifier = Modifier.size(CheckInStatisticsDimens.weeklyMarkerSize)
                            .background(background, CircleShape)
                            .border(
                                CheckInStatisticsDimens.markerBorderWidth,
                                if (checked) CheckInCalendarColors.checkedIn else CheckInCalendarColors.border,
                                CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (checked) {
                            Text(
                                stringResource(Res.string.chick_day_statistics_checked_mark),
                                color = CheckInCalendarColors.onPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    Text(
                        stringResource(weekdays[index]),
                        color = if (index == statistics.currentWeekday) {
                            CheckInCalendarColors.primary
                        } else {
                            CheckInCalendarColors.secondaryText
                        },
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
        Box(
            modifier = Modifier.fillMaxWidth().padding(top = Dimens.spaceMd)
                .height(CheckInStatisticsDimens.progressHeight).clip(CircleShape)
                .background(CheckInCalendarColors.background),
        ) {
            if (checkedCount > 0) {
                Box(
                    modifier = Modifier.fillMaxWidth(checkedCount.toFloat() / CheckInMonth.daysPerWeek)
                        .fillMaxHeight().clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(CheckInCalendarColors.primary, CheckInCalendarColors.checkedIn),
                            ),
                        ),
                )
            }
        }
    }
}

@Composable
private fun MonthlyTrend(monthlyTrend: List<CheckInMonthTotal>) {
    val maximumDays = monthlyTrend.maxOfOrNull { it.days }?.coerceAtLeast(1) ?: 1
    StatisticsCard {
        Text(
            stringResource(Res.string.chick_day_statistics_month_trend),
            color = CheckInCalendarColors.text,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
        )
        Row(
            modifier = Modifier.fillMaxWidth().height(CheckInStatisticsDimens.chartHeight),
            verticalAlignment = Alignment.Bottom,
        ) {
            monthlyTrend.forEach { monthTotal ->
                Column(
                    modifier = Modifier.weight(CheckInStatisticsDimens.columnWeight),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Dimens.spaceXs),
                ) {
                    Text(
                        monthTotal.days.toString(),
                        color = CheckInCalendarColors.primary,
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Box(
                        modifier = Modifier.width(CheckInStatisticsDimens.chartBarWidth)
                            .height(
                                (CheckInStatisticsDimens.chartBarMaxHeight * (monthTotal.days.toFloat() / maximumDays))
                                    .coerceAtLeast(CheckInStatisticsDimens.chartBarMinHeight),
                            )
                            .background(
                                Brush.verticalGradient(
                                    listOf(CheckInStatisticsColors.trendStart, CheckInStatisticsColors.trendEnd),
                                ),
                                RoundedCornerShape(Dimens.spaceXs),
                            ),
                    )
                    Text(
                        stringResource(Res.string.chick_day_statistics_month_label, monthTotal.month.month),
                        color = CheckInCalendarColors.secondaryText,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun RecordRow(record: CheckInRecord, weekdays: List<StringResource>, isLast: Boolean) {
    val weekday = CheckInStatistics.weekdayOf(record.date)
    val shape = if (isLast) {
        RoundedCornerShape(
            bottomStart = CheckInCalendarDimens.panelRadius,
            bottomEnd = CheckInCalendarDimens.panelRadius,
        )
    } else {
        RoundedCornerShape(CheckInStatisticsDimens.squareCornerRadius)
    }
    Surface(color = CheckInCalendarColors.panel, shape = shape) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens.spaceLg)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = Dimens.spaceMd),
                horizontalArrangement = Arrangement.spacedBy(Dimens.spaceMd),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(CheckInStatisticsDimens.recordMarkerSize)
                        .background(CheckInStatisticsColors.checkBadge, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        stringResource(Res.string.chick_day_statistics_checked_mark),
                        color = CheckInCalendarColors.checkedIn,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Column(modifier = Modifier.weight(CheckInStatisticsDimens.columnWeight)) {
                    Text(
                        record.date,
                        color = CheckInCalendarColors.text,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    if (weekday != null) {
                        Text(
                            stringResource(Res.string.chick_day_statistics_weekday, stringResource(weekdays[weekday])),
                            color = CheckInCalendarColors.secondaryText,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
                Text(
                    record.time,
                    color = CheckInCalendarColors.secondaryText,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            if (!isLast) {
                Spacer(
                    Modifier.fillMaxWidth().height(CheckInCalendarDimens.gridBorderWidth)
                        .background(CheckInCalendarColors.background),
                )
            }
        }
    }
}

@Composable
private fun StatisticsCard(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = CheckInCalendarColors.panel,
        shape = RoundedCornerShape(CheckInCalendarDimens.panelRadius),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(Dimens.spaceMd)) {
            content()
        }
    }
}


