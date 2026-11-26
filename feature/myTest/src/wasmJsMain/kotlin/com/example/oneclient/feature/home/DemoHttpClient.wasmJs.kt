package com.example.oneclient.feature.home

import io.ktor.client.HttpClient
import io.ktor.client.engine.js.Js

actual fun createDemoHttpClient(): HttpClient = HttpClient(Js)
