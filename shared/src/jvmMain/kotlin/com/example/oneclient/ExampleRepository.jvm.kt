package com.example.oneclient

import app.cash.sqldelight.async.coroutines.synchronous
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.example.oneclient.core.data.ExampleDatabaseConfig
import com.example.oneclient.core.data.ExampleRepository
import com.example.oneclient.core.data.SqlDelightExampleRepository
import com.example.oneclient.core.data.database.ExampleDatabase
import java.io.File
import java.util.Properties
import kotlinx.coroutines.Dispatchers

actual fun createExampleRepository(): ExampleRepository = SqlDelightExampleRepository(
    driverFactory = {
        val directory = File(System.getProperty("user.home"), ExampleDatabaseConfig.desktopDirectory)
        check(directory.isDirectory || directory.mkdirs()) { "Cannot create database directory" }
        val file = File(directory, ExampleDatabaseConfig.fileName)
        JdbcSqliteDriver(
            url = "jdbc:sqlite:${file.absolutePath}",
            properties = Properties(),
            schema = ExampleDatabase.Schema.synchronous(),
        )
    },
    dispatcher = Dispatchers.IO,
)
