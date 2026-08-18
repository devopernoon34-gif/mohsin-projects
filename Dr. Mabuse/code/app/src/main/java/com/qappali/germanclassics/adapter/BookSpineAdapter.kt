package com.qappali.germanclassics.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.qappali.germanclassics.R
import com.qappali.germanclassics.databinding.ItemBookSpineBinding
import com.qappali.germanclassics.entity.Book

class BookSpineAdapter(
    private val books: List<Book>,
    private val onBookClick: (Book) -> Unit
) : RecyclerView.Adapter<BookSpineAdapter.SpineViewHolder>() {

    inner class SpineViewHolder(val binding: ItemBookSpineBinding) : RecyclerView.ViewHolder(binding.root)

    private val colors = listOf(
        R.color.spine_red,
        R.color.spine_green,
        R.color.spine_cream,
        R.color.spine_dark,
        R.color.spine_blue,
        R.color.spine_teal,
        R.color.spine_orange,
        R.color.spine_purple
    )

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SpineViewHolder {
        val binding = ItemBookSpineBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SpineViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SpineViewHolder, position: Int) {
        val book = books[position]
        val context = holder.itemView.context
        
        holder.binding.tvBookTitleVertical.text = book.title.uppercase()
        
        // Cycle colors
        val colorResId = colors[position % colors.size]
        holder.binding.spineBackground.setBackgroundColor(ContextCompat.getColor(context, colorResId))
        
        // Contrast check
        if (colorResId == R.color.spine_cream) {
            holder.binding.tvBookTitleVertical.setTextColor(ContextCompat.getColor(context, R.color.primary_navy))
        } else {
            holder.binding.tvBookTitleVertical.setTextColor(ContextCompat.getColor(context, R.color.white))
        }

        holder.binding.root.setOnClickListener {
            holder.binding.cardSpine.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction {
                holder.binding.cardSpine.animate().scaleX(1f).scaleY(1f).setDuration(100).withEndAction {
                    onBookClick(book)
                }.start()
            }.start()
        }
    }

    override fun getItemCount(): Int = books.size
}
