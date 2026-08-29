package com.qappali.germanclassics.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qappali.germanclassics.databinding.ItemTrendingBookBinding
import com.qappali.germanclassics.entity.Book

class TrendingBookAdapter(
    private val books: List<Book>,
    private val onBookClick: (Book) -> Unit
) : RecyclerView.Adapter<TrendingBookAdapter.TrendingViewHolder>() {

    inner class TrendingViewHolder(val binding: ItemTrendingBookBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrendingViewHolder {
        val binding = ItemTrendingBookBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TrendingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TrendingViewHolder, position: Int) {
        val book = books[position]
        holder.binding.imgBookCover.setImageResource(book.coverImage)
        holder.binding.tvAuthorName.text = "by ${book.author}"
        holder.binding.tvBookTitle.text = book.title
        
        holder.binding.root.setOnClickListener {
            holder.binding.cardCover.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction {
                holder.binding.cardCover.animate().scaleX(1f).scaleY(1f).setDuration(100).withEndAction {
                    onBookClick(book)
                }.start()
            }.start()
        }
    }

    override fun getItemCount() = books.size
}
