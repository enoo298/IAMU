package hr.algebra.iamu.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import hr.algebra.iamu.R
import hr.algebra.iamu.model.Show
import jp.wasabeef.picasso.transformations.RoundedCornersTransformation
import java.io.File

class ShowPagerAdapter(
    private val items: MutableList<Show>
) : RecyclerView.Adapter<ShowPagerAdapter.VH>() {

    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val iv = itemView.findViewById<ImageView>(R.id.ivItem)
        private val tvTitle = itemView.findViewById<TextView>(R.id.tvItem)
        private val tvDate = itemView.findViewById<TextView>(R.id.tvDate)
        private val tvExplanation = itemView.findViewById<TextView>(R.id.tvExplanation)

        fun bind(item: Show) {
            tvTitle.text = item.name
            tvDate.text = item.premiered ?: ""
            tvExplanation.text = buildString {
                item.summary?.let { append(stripHtml(it)) }
                if (item.rating != null) append("\n\nRating: ${item.rating}")
                if (item.genres.isNotEmpty()) append("\nGenres: ${item.genres.joinToString()}")
            }
            val src = item.imageUrl
            if (src.isNullOrBlank()) {
                iv.setImageResource(R.drawable.no_image_available)
            } else {
                Picasso.get()
                    .load(File(src))
                    .error(R.drawable.no_image_available)
                    .transform(RoundedCornersTransformation(24, 5))
                    .into(iv)
            }
        }

        private fun stripHtml(html: String): String =
            android.text.Html.fromHtml(html, android.text.Html.FROM_HTML_MODE_LEGACY).toString()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_pager, parent, false))

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) =
        holder.bind(items[position])
}
