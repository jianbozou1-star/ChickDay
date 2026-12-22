package com.example.oneclient.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.example.oneclient.core.ui.res.*
import com.example.oneclient.core.ui.theme.CheckInCalendarColors
import com.example.oneclient.core.ui.theme.Dimens
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CheckInPage(
    paddingValues: PaddingValues,
    store: CheckInRecordStore,
    isLoggedIn: Boolean,
    onRequireLogin: () -> Unit,
) {
    var records by remember { mutableStateOf(store.readRecords()) }
    val now = currentCheckInTime()
    val checkedInToday = records.any { it.date == now.date }
    HomePageContent(paddingValues) {
        Text(stringResource(Res.string.chick_day_check_in_greeting), style = MaterialTheme.typography.headlineSmall)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
            Text(
                stringResource(Res.string.chick_day_check_in_message),
                modifier = Modifier.fillMaxWidth().padding(Dimens.spaceLg),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
        }
        Button(
            onClick = {
                if (!isLoggedIn) {
                    onRequireLogin()
                } else if (!checkedInToday) {
                    val current = currentCheckInTime()
                    val record = CheckInRecord(current.date, current.time)
                    store.addRecord(record)
                    records = store.readRecords()
                }
            },
            enabled = !checkedInToday,
            modifier = Modifier.fillMaxWidth()
                .wrapContentWidth(Alignment.CenterHorizontally)
                .size(Dimens.logoSize * 3),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = CheckInCalendarColors.checkedIn,
                contentColor = CheckInCalendarColors.onPrimary,
                disabledContainerColor = CheckInCalendarColors.checkedIn,
                disabledContentColor = CheckInCalendarColors.onPrimary,
            ),
        ) {
            Text(
                stringResource(if (checkedInToday) Res.string.chick_day_checked_in else Res.string.chick_day_check_in_now),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Dimens.spaceMd),
        ) {
            CheckInStatCard(Res.string.chick_day_streak_count, calculateStreak(records), Modifier.weight(1f))
            CheckInStatCard(Res.string.chick_day_total_count, records.size, Modifier.weight(1f))
        }
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = Dimens.cardElevation,
        ) {
            Text(
                stringResource(Res.string.chick_day_check_in_reminder),
                modifier = Modifier.padding(Dimens.spaceLg),
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
private fun CheckInStatCard(label: org.jetbrains.compose.resources.StringResource, value: Int, modifier: Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Text(value.toString(), modifier = Modifier.fillMaxWidth().padding(top = Dimens.spaceMd), textAlign = TextAlign.Center, style = MaterialTheme.typography.headlineLarge)
        Text(stringResource(label), modifier = Modifier.fillMaxWidth().padding(Dimens.spaceMd), textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun calculateStreak(records: List<CheckInRecord>): Int {
    return if (records.any { it.date == currentCheckInTime().date }) 1 else 0
}

