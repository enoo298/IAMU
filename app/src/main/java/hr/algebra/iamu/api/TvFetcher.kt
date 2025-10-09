package hr.algebra.iamu.api

import android.content.ContentValues
import android.content.Context
import android.util.Log
import hr.algebra.iamu.TvReceiver
import hr.algebra.iamu.dao.*
import hr.algebra.iamu.factory.getTvRepository
import hr.algebra.iamu.handler.downloadImage
import hr.algebra.iamu.framework.sendBroadcast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory

class TvFetcher(private val context: Context) {

    private val tvApi: TvMazeApi = Retrofit.Builder()
        .baseUrl(TVMAZE_API_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(TvMazeApi::class.java)


    fun fetchShows(page: Int = 0, maxItems: Int = 20) {
        tvApi.fetchShows(page).enqueue(object : Callback<List<TvShowDto>> {
            override fun onResponse(
                call: Call<List<TvShowDto>>,
                response: Response<List<TvShowDto>>
            ) {
                val list = response.body().orEmpty().take(maxItems)
                if (list.isNotEmpty()) populateShows(list) else {

                    context.sendBroadcast<TvReceiver>()
                }
            }

            override fun onFailure(call: Call<List<TvShowDto>>, t: Throwable) {
                Log.e(javaClass.simpleName, t.message, t)

                context.sendBroadcast<TvReceiver>()
            }
        })
    }

    private fun populateShows(items: List<TvShowDto>) {
        val repo = getTvRepository(context)

        CoroutineScope(Dispatchers.IO).launch {


            items.forEach { dto ->
                val imageUrl = dto.image?.medium ?: dto.image?.original
                val localPath = imageUrl?.let { downloadImage(context, it) } ?: ""

                val values = ContentValues().apply {
                    put(COL_SHOW_ID, dto.id)
                    put(COL_NAME, dto.name)
                    put(COL_IMAGE_URL, localPath)
                    put(COL_SUMMARY, dto.summary ?: "")
                    put(COL_GENRES, (dto.genres ?: emptyList()).joinToString(","))
                    put(COL_RATING, dto.rating?.average)
                    put(COL_PREMIERED, dto.premiered)
                }

                val updated = repo.update(values, "$COL_SHOW_ID=?", arrayOf(dto.id.toString()))
                if (updated == 0) repo.insert(values)
            }


            withContext(Dispatchers.Main) { context.sendBroadcast<TvReceiver>() }
        }
    }
}
