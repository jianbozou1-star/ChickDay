package com.example.oneclient.core.data

import app.cash.sqldelight.async.coroutines.awaitAsList
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import com.example.oneclient.core.data.database.ExampleDatabase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** 沿用 Android 示例的文件名、表名及版本，已写入的记录无需搬迁。 */
object ExampleDatabaseConfig {
    const val fileName = "one_client_examples.db"
    const val desktopDirectory = ".oneclient"
    const val workerUrl = "database-worker.js?database=$fileName"
    private const val readVersionSql = "PRAGMA user_version"

    /** Web 数据库由 Worker 恢复后，按文件内版本创建或升级 Schema。 */
    suspend fun initializeWebDriver(driver: SqlDriver) {
        val version = driver.executeQuery(
            identifier = null,
            sql = readVersionSql,
            mapper = { cursor ->
                QueryResult.AsyncValue {
                    if (cursor.next().await()) cursor.getLong(0) ?: 0L else 0L
                }
            },
            parameters = 0,
        ).await()
        val schema = ExampleDatabase.Schema
        check(version <= schema.version) { "Database version is newer than this application" }
        if (version == schema.version) return

        driver.execute(null, "BEGIN TRANSACTION", 0).await()
        try {
            if (version == 0L) {
                schema.create(driver).await()
            } else {
                schema.migrate(driver, version, schema.version).await()
            }
            driver.execute(null, "PRAGMA user_version = ${schema.version}", 0).await()
            driver.execute(null, "COMMIT", 0).await()
        } catch (error: Throwable) {
            driver.execute(null, "ROLLBACK", 0).await()
            throw error
        }
    }
}

/** 四端复用同一份生成的类型安全查询；同步驱动在 IO dispatcher 上执行。 */
class SqlDelightExampleRepository(
    private val driverFactory: suspend () -> SqlDriver,
    private val dispatcher: CoroutineDispatcher,
) : ExampleRepository {
    private val mutex = Mutex()
    private var database: ExampleDatabase? = null

    private suspend fun database(): ExampleDatabase {
        database?.let { return it }
        return ExampleDatabase(driverFactory()).also { database = it }
    }

    override suspend fun readRecords(): List<ExampleRecord> = withContext(dispatcher) {
        mutex.withLock {
            database().exampleRecordQueries.selectAll(::ExampleRecord).awaitAsList()
        }
    }

    override suspend fun addRecord(value: String): List<ExampleRecord> = withContext(dispatcher) {
        mutex.withLock {
            val queries = database().exampleRecordQueries
            if (value.isNotBlank()) queries.insertRecord(value.trim())
            queries.selectAll(::ExampleRecord).awaitAsList()
        }
    }
}
