package com.example.oneclient

actual fun getPlatformName(): String = "Desktop (Java ${System.getProperty("java.version")})"
