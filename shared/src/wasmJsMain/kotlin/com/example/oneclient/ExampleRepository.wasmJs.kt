package com.example.oneclient

import com.example.oneclient.core.data.ExampleRecord
import com.example.oneclient.core.data.ExampleRepository

private class WasmExampleRepository : ExampleRepository {
    private val records = mutableListOf<ExampleRecord>()
    private var nextId = 1L

    override fun readRecords(): List<ExampleRecord> = records.toList()

    override fun addRecord(value: String): List<ExampleRecord> {
        records += ExampleRecord(nextId++, value)
        return records.toList()
    }
}

actual fun createExampleRepository(): ExampleRepository = WasmExampleRepository()
