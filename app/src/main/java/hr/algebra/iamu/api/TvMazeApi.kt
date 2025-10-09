package hr.algebra.iamu.api

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Query

const val TVMAZE_API_URL = "https://api.tvmaze.com/"


interface TvMazeApi {
    // GET https://api.tvmaze.com/shows?page=0
    @GET("shows")
    fun fetchShows(@Query("page") page: Int = 0): Call<List<TvShowDto>>
}
