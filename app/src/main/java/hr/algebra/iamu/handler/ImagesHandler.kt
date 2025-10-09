package hr.algebra.iamu.handler

import android.content.Context
import android.net.Uri
import android.util.Log
import hr.algebra.iamu.factory.createGetHttpUrlConnection
import java.io.File
import java.nio.file.Files

private const val TAG = "IMAGES_HANDLER"


fun downloadImage(context: Context, url: String): String? {
    val filename = safeFileName(url)
    val file: File = createFile(context, filename)
    return try {
        val con = createGetHttpUrlConnection(url)
        con.inputStream.use { input ->
            file.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        file.absolutePath
    } catch (e: Exception) {
        Log.e(TAG, e.message, e)
        null
    }
}


fun createFile(context: Context, filename: String): File {
    val dir = context.applicationContext.getExternalFilesDir("images")
    val file = File(dir, filename)
    if (file.exists()) file.delete()
    return file
}

private fun safeFileName(url: String): String {
    val last = Uri.parse(url).lastPathSegment
    return if (!last.isNullOrBlank()) last else url.hashCode().toString()
}
