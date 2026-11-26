package com.example.oneclient.core.data

/** 网络、数据库和键值存储示例共用的数据模型。 */
data class ExampleItem(
    val id: Long,
    val title: String,
    val body: String,
)

data class ExampleRecord(
    val id: Long,
    val value: String,
)

/**
 * 业务层只依赖这个接口，平台层负责网络和数据库实现。
 * 网络请求由 feature 层的 Ktor Client 负责；这里仅抽象本地记录存储。
 */
interface ExampleRepository {
    fun readRecords(): List<ExampleRecord>
    fun addRecord(value: String): List<ExampleRecord>
}

const val DEMO_IMAGE_URL = "https://picsum.photos/640/360"
const val DEMO_API_URL = "https://jsonplaceholder.typicode.com/posts?_limit=3"
