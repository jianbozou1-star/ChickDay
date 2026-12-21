package com.example.oneclient.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.browser.window

private const val recordSeparator = "\n"
private const val fieldSeparator = "|"

private class BrowserCheckInRecordStore : CheckInRecordStore {
    private val browserWindow = window.asDynamic()

    override fun readRecords(): List<CheckInRecord> = (browserWindow.chickDayRecords as? String).orEmpty()
        .split(recordSeparator)
        .mapNotNull { value ->
            val fields = value.split(fieldSeparator)
            fields.takeIf { it.size == 2 }?.let { CheckInRecord(it[0], it[1]) }
        }
        .filter { it.date.isNotBlank() }

    override fun addRecord(record: CheckInRecord) {
        val text = (readRecords() + record).joinToString(recordSeparator) { "${it.date}$fieldSeparator${it.time}" }
        browserWindow.chickDaySaveRecords(text)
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
