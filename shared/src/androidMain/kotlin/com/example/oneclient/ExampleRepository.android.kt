package com.example.oneclient

import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.oneclient.core.data.ExampleItem
import com.example.oneclient.core.data.ExampleRecord
import com.example.oneclient.core.data.ExampleRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

/** Android 示例：网络使用 HttpURLConnection，本地记录使用 SQLiteOpenHelper。 */
private class ExampleDatabase : SQLiteOpenHelper(
    AndroidPlatformContext.appContext,
    DATABASE_NAME,
    null,
    DATABASE_VERSION,
) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE records (id INTEGER PRIMARY KEY AUTOINCREMENT, value TEXT NOT NULL)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    fun readRecords(): List<ExampleRecord> = readableDatabase.rawQuery(
        "SELECT id, value FROM records ORDER BY id DESC",
        null,
    ).use { cursor ->
        buildList {
            while (cursor.moveToNext()) {
                add(ExampleRecord(cursor.getLong(0), cursor.getString(1)))
            }
        }
    }

    fun addRecord(value: String): List<ExampleRecord> {
        writableDatabase.execSQL("INSERT INTO records(value) VALUES (?)", arrayOf(value))
        return readRecords()
    }

    private companion object {
        const val DATABASE_NAME = "one_client_examples.db"
        const val DATABASE_VERSION = 1
    }
}

private class AndroidExampleRepository : ExampleRepository {
    private val database by lazy { ExampleDatabase() }

    override suspend fun fetchItems(): Result<List<ExampleItem>> = withContext(Dispatchers.IO) {
        runCatching {
            val connection = URL("https://jsonplaceholder.typicode.com/posts?_limit=3")
                .openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = NETWORK_TIMEOUT_MILLIS
                connection.readTimeout = NETWORK_TIMEOUT_MILLIS
                connection.requestMethod = "GET"
                if (connection.responseCode !in HTTP_SUCCESS_RANGE) {
                    error("HTTP ${connection.responseCode}")
                }
                val items = JSONArray(connection.inputStream.bufferedReader().use { it.readText() })
                    .let { json ->
                        List(json.length()) { index ->
                            val item = json.getJSONObject(index)
                            ExampleItem(item.getLong("id"), item.getString("title"), item.getString("body"))
                        }
                    }
                items
            } finally {
                connection.disconnect()
            }
        }
    }

    override fun readRecords(): List<ExampleRecord> = database.readRecords()

    override fun addRecord(value: String): List<ExampleRecord> = database.addRecord(value)

    private companion object {
        const val NETWORK_TIMEOUT_MILLIS = 10_000
        val HTTP_SUCCESS_RANGE = 200..299
    }
}

actual fun createExampleRepository(): ExampleRepository = AndroidExampleRepository()
