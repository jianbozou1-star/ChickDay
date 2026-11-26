package com.example.oneclient.feature.home

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO

actual fun createDemoHttpClient(): HttpClient = HttpClient(CIO)
