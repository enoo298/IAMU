package hr.algebra.iamu

import android.database.Cursor
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import hr.algebra.iamu.adapter.ShowPagerAdapter
import hr.algebra.iamu.dao.*
import hr.algebra.iamu.databinding.ActivityItemPagerBinding
import hr.algebra.iamu.model.Show

const val SHOW_POSITION = "hr.algebra.iamu.show_position"

class ShowPagerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityItemPagerBinding
    private lateinit var items: MutableList<Show>
    private var startPosition = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityItemPagerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        items = queryAllShows()
        startPosition = intent.getIntExtra(SHOW_POSITION, 0)

        binding.viewPager.adapter = ShowPagerAdapter(items)
        binding.viewPager.currentItem = startPosition

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return super.onSupportNavigateUp()
    }

    private fun queryAllShows(): MutableList<Show> {
        val list = mutableListOf<Show>()
        val repo = TvSqlHelper(this)
        val c: Cursor = repo.query(
            projection = arrayOf(
                COL_ID, COL_SHOW_ID, COL_NAME, COL_IMAGE_URL, COL_SUMMARY, COL_GENRES, COL_RATING, COL_PREMIERED
            ),
            selection = null,
            selectionArgs = null,
            sortOrder = "$COL_NAME ASC"
        )
        c.use {
            val idxShowId = c.getColumnIndexOrThrow(COL_SHOW_ID)
            val idxName = c.getColumnIndexOrThrow(COL_NAME)
            val idxImg = c.getColumnIndexOrThrow(COL_IMAGE_URL)
            val idxSum = c.getColumnIndexOrThrow(COL_SUMMARY)
            val idxGenres = c.getColumnIndexOrThrow(COL_GENRES)
            val idxRating = c.getColumnIndexOrThrow(COL_RATING)
            val idxPrem = c.getColumnIndexOrThrow(COL_PREMIERED)
            while (c.moveToNext()) {
                list += Show(
                    id = c.getInt(idxShowId),
                    name = c.getString(idxName),
                    imageUrl = c.getString(idxImg),
                    summary = c.getString(idxSum),
                    genres = c.getString(idxGenres)?.takeIf { it.isNotBlank() }?.split(",") ?: emptyList(),
                    rating = if (c.isNull(idxRating)) null else c.getDouble(idxRating),
                    premiered = c.getString(idxPrem)
                )
            }
        }
        return list
    }
}
