
package hr.algebra.iamu.framework

import android.annotation.SuppressLint
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AnimationUtils
import androidx.core.content.getSystemService
import androidx.preference.PreferenceManager
import hr.algebra.iamu.HostActivity
import hr.algebra.iamu.SHOW_PROVIDER_CONTENT_URI
import hr.algebra.iamu.TvReceiver
import hr.algebra.iamu.dao.COL_GENRES
import hr.algebra.iamu.dao.COL_ID
import hr.algebra.iamu.dao.COL_IMAGE_URL
import hr.algebra.iamu.dao.COL_NAME
import hr.algebra.iamu.dao.COL_PREMIERED
import hr.algebra.iamu.dao.COL_RATING
import hr.algebra.iamu.dao.COL_SHOW_ID
import hr.algebra.iamu.dao.COL_SUMMARY
import hr.algebra.iamu.model.Show

fun View.applyAnimation(id: Int) {
    startAnimation(AnimationUtils.loadAnimation(context, id))
}

inline fun <reified T : Activity> Context.startActivity() {
    startActivity(
        Intent(this, T::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    )
}

inline fun <reified T : Activity> Context.startActivity(
    key: String,
    value: Int
) {
    startActivity(
        Intent(this, T::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra(key, value)
        }
    )
}

inline fun <reified T : BroadcastReceiver> Context.sendBroadcast() {
    sendBroadcast(Intent(this, T::class.java))
}

fun Context.setBooleanPreference(key: String, value: Boolean = true) {
    PreferenceManager.getDefaultSharedPreferences(this)
        .edit()
        .putBoolean(key, value)
        .apply()
}

fun Context.getBooleanPreference(key: String) =
    PreferenceManager.getDefaultSharedPreferences(this)
        .getBoolean(key, false)

fun Context.isOnline(): Boolean {
    val connectivityManager = getSystemService<ConnectivityManager>()
    connectivityManager?.activeNetwork?.let { network ->
        connectivityManager.getNetworkCapabilities(network)?.let { cap ->
            return cap.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                    || cap.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
        } }
    return false
}

fun callDelayed(delay: Long, work: Runnable) {
    Handler(Looper.getMainLooper()).postDelayed(work, delay)
}


@SuppressLint("Range")
fun Context.fetchShows(): MutableList<Show> {
    val items = mutableListOf<Show>()
    val cursor = contentResolver.query(
        SHOW_PROVIDER_CONTENT_URI,
        arrayOf(
            COL_ID,
            COL_SHOW_ID,
            COL_NAME,
            COL_IMAGE_URL,
            COL_SUMMARY,
            COL_GENRES,
            COL_RATING,
            COL_PREMIERED
        ),
        null, null, "$COL_NAME ASC"
    )
    cursor?.use { c ->
        val idxShowId = c.getColumnIndex(COL_SHOW_ID)
        val idxName = c.getColumnIndex(COL_NAME)
        val idxImg = c.getColumnIndex(COL_IMAGE_URL)
        val idxSummary = c.getColumnIndex(COL_SUMMARY)
        val idxGenres = c.getColumnIndex(COL_GENRES)
        val idxRating = c.getColumnIndex(COL_RATING)
        val idxPrem = c.getColumnIndex(COL_PREMIERED)

        while (c.moveToNext()) {
            val genresCsv = c.getString(idxGenres)
            items += Show(
                id = c.getInt(idxShowId),
                name = c.getString(idxName) ?: "",
                imageUrl = c.getString(idxImg),
                summary = c.getString(idxSummary),
                genres = genresCsv?.takeIf { it.isNotBlank() }?.split(",") ?: emptyList(),
                rating = if (c.isNull(idxRating)) null else c.getDouble(idxRating),
                premiered = c.getString(idxPrem)
            )
        }
    }
    return items
}
