package hr.algebra.iamu.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import hr.algebra.iamu.R
import hr.algebra.iamu.SHOW_POSITION
import hr.algebra.iamu.SHOW_PROVIDER_CONTENT_URI
import hr.algebra.iamu.ShowPagerActivity
import hr.algebra.iamu.framework.startActivity
import hr.algebra.iamu.model.Show
import jp.wasabeef.picasso.transformations.RoundedCornersTransformation
import java.io.File

class ShowAdapter(
    private val context: Context,
    private val items: MutableList<Show>
) : RecyclerView.Adapter<ShowAdapter.VH>() {

    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val iv = itemView.findViewById<ImageView>(R.id.ivItem)
        private val tv = itemView.findViewById<TextView>(R.id.tvItem)

        fun bind(item: Show) {
            tv.text = item.name

            val src = item.imageUrl
            if (src.isNullOrBlank()) {
                iv.setImageResource(android.R.drawable.stat_notify_error)
                return
            }

            val file = File(src)
            val req = if (file.exists()) Picasso.get().load(file) else Picasso.get().load(src)
            req.error(android.R.drawable.stat_notify_error)
                .transform(RoundedCornersTransformation(24, 5))
                .into(iv)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_grid, parent, false)
        return VH(v)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]

        holder.itemView.setOnClickListener {
            context.startActivity<ShowPagerActivity>(SHOW_POSITION, position)
        }

        holder.itemView.setOnLongClickListener {
            AlertDialog.Builder(context).apply {
                setTitle(context.getString(R.string.delete))
                setMessage(context.getString(R.string.sure_to_delete))
                setIcon(android.R.drawable.ic_menu_delete)
                setPositiveButton(android.R.string.ok) { _, _ -> deleteItem(position) }
                setNegativeButton(R.string.cancel, null)
                show()
            }
            true
        }

        holder.bind(item)
    }

    private fun deleteItem(position: Int) {
        val item = items[position]


        context.contentResolver.delete(
            SHOW_PROVIDER_CONTENT_URI,
            "showId=?",
            arrayOf(item.id.toString())
        )


        item.imageUrl?.let { path ->
            val f = File(path)
            if (f.exists()) runCatching { f.delete() }
        }

        items.removeAt(position)
        notifyItemRemoved(position)
    }
}
