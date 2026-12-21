package com.example.oneclient.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

private const val recordSeparator = "\n"
private const val fieldSeparator = "|"

private fun readBrowserRecords(): String = js("window.chickDayRecords || ''")

private fun saveBrowserRecords(text: String): Boolean = js("(window.chickDaySaveRecords(text), true)")

private fun currentCheckInText(): String = js(
    """(() => {
        const now = new Date();
        const twoDigits = value => String(value).padStart(2, '0');
        return now.getFullYear() + '-' + twoDigits(now.getMonth() + 1) + '-' + twoDigits(now.getDate()) + '|' + twoDigits(now.getHours()) + ':' + twoDigits(now.getMinutes());
    })()""",
)

private class BrowserCheckInRecordStore : CheckInRecordStore {
    override fun readRecords(): List<CheckInRecord> = readBrowserRecords()
        .split(recordSeparator)
        .mapNotNull { value ->
            val fields = value.split(fieldSeparator)
            fields.takeIf { it.size == 2 }?.let { CheckInRecord(it[0], it[1]) }
        }
        .filter { it.date.isNotBlank() }

    override fun addRecord(record: CheckInRecord) {
        val text = (readRecords() + record).joinToString(recordSeparator) { "${it.date}$fieldSeparator${it.time}" }
        saveBrowserRecords(text)
    }
}

@Composable
actual fun rememberCheckInRecordStore(): CheckInRecordStore = remember { BrowserCheckInRecordStore() }

internal actual fun currentCheckInTime(): CheckInNow {
    val (date, time) = currentCheckInText().split(fieldSeparator)
    return CheckInNow(
        date = date,
        time = time,
    )
}
