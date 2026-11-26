package com.example.oneclient

import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.oneclient.core.data.ExampleRecord
import com.example.oneclient.core.data.ExampleRepository

/** Android 示例：本地记录使用 SQLiteOpenHelper，网络由 feature 层 Ktor Client 负责。 */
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

    override fun readRecords(): List<ExampleRecord> = database.readRecords()

    override fun addRecord(value: String): List<ExampleRecord> = database.addRecord(value)

}

actual fun createExampleRepository(): ExampleRepository = AndroidExampleRepository()
