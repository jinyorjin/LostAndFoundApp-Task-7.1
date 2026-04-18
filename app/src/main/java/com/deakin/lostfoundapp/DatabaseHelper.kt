package com.deakin.lostfoundapp

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_ITEMS (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_POST_TYPE TEXT NOT NULL,
                $COLUMN_NAME TEXT NOT NULL,
                $COLUMN_PHONE TEXT NOT NULL,
                $COLUMN_DESCRIPTION TEXT NOT NULL,
                $COLUMN_CATEGORY TEXT NOT NULL,
                $COLUMN_LOCATION TEXT NOT NULL,
                $COLUMN_DATE_TIME TEXT NOT NULL,
                $COLUMN_IMAGE_URI TEXT NOT NULL
            )
        """.trimIndent()

        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ITEMS")
        onCreate(db)
    }

    fun insertItem(item: LostFoundItem): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_POST_TYPE, item.postType)
            put(COLUMN_NAME, item.name)
            put(COLUMN_PHONE, item.phone)
            put(COLUMN_DESCRIPTION, item.description)
            put(COLUMN_CATEGORY, item.category)
            put(COLUMN_LOCATION, item.location)
            put(COLUMN_DATE_TIME, item.dateTime)
            put(COLUMN_IMAGE_URI, item.imageUri)
        }

        return db.insert(TABLE_ITEMS, null, values)
    }

    fun getAllItems(): List<LostFoundItem> {
        val itemList = mutableListOf<LostFoundItem>()
        val db = readableDatabase

        val cursor = db.rawQuery("SELECT * FROM $TABLE_ITEMS", null)

        if (cursor.moveToFirst()) {
            do {
                val item = LostFoundItem(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    postType = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_POST_TYPE)),
                    name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                    phone = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE)),
                    description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                    category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)),
                    location = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)),
                    dateTime = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE_TIME)),
                    imageUri = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_URI))
                )
                itemList.add(item)
            } while (cursor.moveToNext())
        }

        cursor.close()
        return itemList
    }

    fun deleteItem(id: Int): Boolean {
        val db = writableDatabase
        val rowsDeleted = db.delete(TABLE_ITEMS, "$COLUMN_ID = ?", arrayOf(id.toString()))
        return rowsDeleted > 0
    }

    // Returns only the items that match the given category string.
    // Uses a parameterised query so SQLite handles quoting safely.
    fun getItemsByCategory(category: String): List<LostFoundItem> {
        val itemList = mutableListOf<LostFoundItem>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_ITEMS WHERE $COLUMN_CATEGORY = ?",
            arrayOf(category)
        )

        if (cursor.moveToFirst()) {
            do {
                val item = LostFoundItem(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)),
                    postType = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_POST_TYPE)),
                    name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)),
                    phone = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE)),
                    description = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)),
                    category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY)),
                    location = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION)),
                    dateTime = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE_TIME)),
                    imageUri = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_URI))
                )
                itemList.add(item)
            } while (cursor.moveToNext())
        }

        cursor.close()
        return itemList
    }

    companion object {
        private const val DATABASE_NAME = "lost_found.db"
        private const val DATABASE_VERSION = 2

        const val TABLE_ITEMS = "items"

        const val COLUMN_ID = "id"
        const val COLUMN_POST_TYPE = "postType"
        const val COLUMN_NAME = "name"
        const val COLUMN_PHONE = "phone"
        const val COLUMN_DESCRIPTION = "description"
        const val COLUMN_CATEGORY = "category"
        const val COLUMN_LOCATION = "location"
        const val COLUMN_DATE_TIME = "dateTime"
        const val COLUMN_IMAGE_URI = "imageUri"
    }
}