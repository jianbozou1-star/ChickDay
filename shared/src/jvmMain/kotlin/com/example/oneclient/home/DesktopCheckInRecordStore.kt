package com.example.oneclient.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.prefs.Preferences

private const val preferencesName = "chick_day_check_in"
private const val recordsKey = "records"
private const val recordSeparator = "\n"
private const val fieldSeparator = "|"

private class DesktopCheckInRecordStore : CheckInRecordStore {
    private fun preferences(): Preferences = Preferences.userRoot().node(preferencesName)

    override fun readRecords(): List<CheckInRecord> = preferences().get(recordsKey, null)
        ?.split(recordSeparator)
        ?.mapNotNull { value ->
            val fields = value.split(fieldSeparator)
            fields.takeIf { it.size == 2 }?.let { CheckInRecord(it[0], it[1]) }
        }
        .orEmpty()

    override fun addRecord(record: CheckInRecord) {
        preferences().apply {
            put(recordsKey, (readRecords() + record).joinToString(recordSeparator) { "${it.date}$fieldSeparator${it.time}" })
            flush()
        }
    }
}

@Composable
actual fun rememberCheckInRecordStore(): CheckInRecordStore = remember { DesktopCheckInRecordStore() }

internal actual fun currentCheckInTime(): CheckInNow {
    val now = Date()
    return CheckInNow(
        date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(now),
        time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now),
    )
}
