package com.example.oneclient

import app.cash.sqldelight.driver.worker.WebWorkerDriver
import com.example.oneclient.core.data.ExampleDatabaseConfig
import com.example.oneclient.core.data.ExampleRepository
import com.example.oneclient.core.data.SqlDelightExampleRepository
import kotlinx.coroutines.Dispatchers
import org.w3c.dom.Worker

actual fun createExampleRepository(): ExampleRepository = SqlDelightExampleRepository(
    driverFactory = {
        val driver = WebWorkerDriver(Worker(ExampleDatabaseConfig.workerUrl))
        try {
            ExampleDatabaseConfig.initializeWebDriver(driver)
            driver
        } catch (error: Throwable) {
            driver.close()
            throw error
        }
    },
    dispatcher = Dispatchers.Default,
)
