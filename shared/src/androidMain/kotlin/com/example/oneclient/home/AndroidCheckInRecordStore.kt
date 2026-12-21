package com.example.oneclient.home

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val preferencesName = "chick_day_check_in"
private const val recordsKey = "records"
private const val recordSeparator = "\n"
private const val fieldSeparator = "|"

private class AndroidCheckInRecordStore(private val preferences: SharedPreferences) : CheckInRecordStore {
    override fun readRecords(): List<CheckInRecord> = preferences.getString(recordsKey, null)
        ?.split(recordSeparator)
        ?.mapNotNull { value ->
            val fields = value.split(fieldSeparator)
            fields.takeIf { it.size == 2 }?.let { CheckInRecord(it[0], it[1]) }
        }
        .orEmpty()

    override fun addRecord(record: CheckInRecord) {
        val values = (readRecords() + record).joinToString(recordSeparator) { "${it.date}$fieldSeparator${it.time}" }
        check(preferences.edit().putString(recordsKey, values).commit())
    }
}

@Composable
actual fun rememberCheckInRecordStore(): CheckInRecordStore {
    val context = LocalContext.current.applicationContext
    return remember(context) {
        AndroidCheckInRecordStore(context.getSharedPreferences(preferencesName, Context.MODE_PRIVATE))
    }
}

internal actual fun currentCheckInTime(): CheckInNow {
    val now = Date()
    return CheckInNow(
        date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(now),
        time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now),
    )
}
