package com.example.oneclient

import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.example.oneclient.core.data.ExampleDatabaseConfig
import com.example.oneclient.core.data.ExampleRepository
import com.example.oneclient.core.data.SqlDelightExampleRepository
import com.example.oneclient.core.data.database.ExampleDatabase
import kotlinx.coroutines.Dispatchers

actual fun createExampleRepository(): ExampleRepository = SqlDelightExampleRepository(
    driverFactory = {
        AndroidSqliteDriver(
            schema = ExampleDatabase.Schema.synchronous(),
            context = AndroidPlatformContext.appContext,
            name = ExampleDatabaseConfig.fileName,
        )
    },
    dispatcher = Dispatchers.IO,
)
