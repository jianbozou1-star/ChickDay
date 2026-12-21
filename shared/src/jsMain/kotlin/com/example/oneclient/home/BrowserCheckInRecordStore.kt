package com.example.oneclient.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.browser.window

private const val recordsKey = "chick_day_check_in_records"
private const val recordSeparator = "\n"
private const val fieldSeparator = "|"

private class BrowserCheckInRecordStore : CheckInRecordStore {
    override fun readRecords(): List<CheckInRecord> = window.localStorage.getItem(recordsKey)
        ?.split(recordSeparator)
        ?.mapNotNull { value ->
            val fields = value.split(fieldSeparator)
            fields.takeIf { it.size == 2 }?.let { CheckInRecord(it[0], it[1]) }
        }
        .orEmpty()

    override fun addRecord(record: CheckInRecord) {
        window.localStorage.setItem(
            recordsKey,
            (readRecords() + record).joinToString(recordSeparator) { "${it.date}$fieldSeparator${it.time}" },
        )
    }
}

@Composable
actual fun rememberCheckInRecordStore(): CheckInRecordStore = remember { BrowserCheckInRecordStore() }

internal actual fun currentCheckInTime(): CheckInNow {
    val now = js("new Date()")
    fun twoDigits(value: Int): String = value.toString().padStart(2, '0')
    return CheckInNow(
        date = "${now.getFullYear()}-${twoDigits(now.getMonth() + 1)}-${twoDigits(now.getDate())}",
        time = "${twoDigits(now.getHours())}:${twoDigits(now.getMinutes())}",
    )
}
