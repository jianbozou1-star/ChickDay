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
 * 公共 SQLDelight 实现负责查询，平台层只负责创建数据库驱动。
 */
interface ExampleRepository {
    suspend fun readRecords(): List<ExampleRecord>
    suspend fun addRecord(value: String): List<ExampleRecord>
}

const val DEMO_IMAGE_URL = "https://picsum.photos/640/360"
const val DEMO_API_URL = "https://jsonplaceholder.typicode.com/posts?_limit=3"

/** 下拉刷新演示的模拟等待时长。 */
const val DEMO_REFRESH_DELAY_MILLIS = 2_000L

/** 下拉刷新重置后保留的卡片数量。 */
const val DEMO_REFRESH_RESET_COUNT = 1

/** 加载更多沿用刷新演示的模拟等待时长。 */
const val DEMO_LOAD_MORE_DELAY_MILLIS = DEMO_REFRESH_DELAY_MILLIS
