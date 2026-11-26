package com.example.oneclient.feature.home

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp

actual fun createDemoHttpClient(): HttpClient = HttpClient(OkHttp)
