package com.example.oneclient

import com.example.oneclient.core.data.ExampleItem
import com.example.oneclient.core.data.ExampleRecord
import com.example.oneclient.core.data.ExampleRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private class JvmExampleRepository : ExampleRepository {
    private val records = mutableListOf<ExampleRecord>()
    private var nextId = 1L

    override suspend fun fetchItems(): Result<List<ExampleItem>> = withContext(Dispatchers.IO) {
        Result.failure(UnsupportedOperationException("Desktop 示例请替换为项目自己的 HTTP 客户端"))
    }

    override fun readRecords(): List<ExampleRecord> = records.toList()

    override fun addRecord(value: String): List<ExampleRecord> {
        records += ExampleRecord(nextId++, value)
        return records.toList()
    }
}

actual fun createExampleRepository(): ExampleRepository = JvmExampleRepository()
