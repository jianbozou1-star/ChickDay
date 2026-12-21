package com.example.oneclient.home

internal data class CheckInNow(val date: String, val time: String)

internal expect fun currentCheckInTime(): CheckInNow
