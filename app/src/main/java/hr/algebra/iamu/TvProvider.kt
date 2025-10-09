package hr.algebra.iamu

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.net.Uri
import hr.algebra.iamu.dao.*
import hr.algebra.iamu.factory.getTvRepository

private const val AUTHORITY = "hr.algebra.iamu.api.provider"
private const val PATH = "shows"
val SHOW_PROVIDER_CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/$PATH")

private const val SHOWS = 10
private const val SHOW_ID = 20

private val URI_MATCHER = with(UriMatcher(UriMatcher.NO_MATCH)) {
    addURI(AUTHORITY, PATH, SHOWS)
    addURI(AUTHORITY, "$PATH/#", SHOW_ID)
    this
}

class TvProvider : ContentProvider() {
    private lateinit var repository: TvRepository

    override fun onCreate(): Boolean {
        repository = getTvRepository(context)
        return true
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        val id = repository.insert(values)
        return ContentUris.withAppendedId(SHOW_PROVIDER_CONTENT_URI, id)
    }

    override fun query(
        uri: Uri, projection: Array<String>?, selection: String?,
        selectionArgs: Array<String>?, sortOrder: String?
    ): Cursor? = repository.query(projection, selection, selectionArgs, sortOrder)

    override fun update(
        uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<String>?
    ): Int = when (URI_MATCHER.match(uri)) {
        SHOWS -> repository.update(values, selection, selectionArgs)
        SHOW_ID -> uri.lastPathSegment?.let {
            repository.update(values, "$COL_ID=?", arrayOf(it))
        } ?: 0
        else -> throw IllegalArgumentException("wrong uri")
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?): Int =
        when (URI_MATCHER.match(uri)) {
            SHOWS -> repository.delete(selection, selectionArgs)
            SHOW_ID -> uri.lastPathSegment?.let {
                repository.delete("$COL_ID=?", arrayOf(it))
            } ?: 0
            else -> throw IllegalArgumentException("wrong uri")
        }

    override fun getType(uri: Uri): String? = null
}
