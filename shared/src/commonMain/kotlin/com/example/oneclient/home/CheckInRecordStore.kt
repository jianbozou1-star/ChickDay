package com.example.oneclient.home

import androidx.compose.runtime.Composable

data class CheckInRecord(val date: String, val time: String)

interface CheckInRecordStore {
    fun readRecords(): List<CheckInRecord>
    fun addRecord(record: CheckInRecord)
}

@Composable
expect fun rememberCheckInRecordStore(): CheckInRecordStore
