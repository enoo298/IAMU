package hr.algebra.iamu.api

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

class TvWorker(
    private val ctx: Context,
    params: WorkerParameters
) : Worker(ctx, params) {

    override fun doWork(): Result {
        val max = inputData.getInt("MAX_ITEMS", 20)
        TvFetcher(ctx).fetchShows(page = 0, maxItems = max)
        return Result.success()
    }
}
