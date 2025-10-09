package hr.algebra.iamu.dao

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper


private const val DB_NAME = "shows.db"
private const val DB_VERSION = 1
const val TABLE_SHOWS = "shows"

const val COL_ID = "_id"
const val COL_SHOW_ID = "showId"
const val COL_NAME = "name"
const val COL_IMAGE_URL = "imageUrl"
const val COL_SUMMARY = "summary"
const val COL_GENRES = "genres"
const val COL_RATING = "rating"
const val COL_PREMIERED = "premiered"

private val CREATE_TABLE = """
    CREATE TABLE $TABLE_SHOWS (
        $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
        $COL_SHOW_ID INTEGER UNIQUE,
        $COL_NAME TEXT NOT NULL,
        $COL_IMAGE_URL TEXT,
        $COL_SUMMARY TEXT,
        $COL_GENRES TEXT,
        $COL_RATING REAL,
        $COL_PREMIERED TEXT
    )
""".trimIndent()

private const val DROP_TABLE = "DROP TABLE IF EXISTS $TABLE_SHOWS"

class TvSqlHelper(context: Context?) : SQLiteOpenHelper(
    context, DB_NAME, null, DB_VERSION
), TvRepository {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(CREATE_TABLE)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL(DROP_TABLE)
        onCreate(db)
    }

    override fun delete(selection: String?, selectionArgs: Array<String>?) =
        writableDatabase.delete(TABLE_SHOWS, selection, selectionArgs)

    override fun insert(values: ContentValues?) =
        writableDatabase.insert(TABLE_SHOWS, null, values)

    override fun query(
        projection: Array<String>?, selection: String?,
        selectionArgs: Array<String>?, sortOrder: String?,
    ): Cursor = readableDatabase.query(
        TABLE_SHOWS, projection, selection, selectionArgs, null, null, sortOrder
    )

    override fun update(
        values: ContentValues?, selection: String?,
        selectionArgs: Array<String>?,
    ) = writableDatabase.update(TABLE_SHOWS, values, selection, selectionArgs)
}
