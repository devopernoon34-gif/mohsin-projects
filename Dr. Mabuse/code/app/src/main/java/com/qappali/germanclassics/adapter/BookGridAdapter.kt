package com.qappali.germanclassics.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qappali.germanclassics.databinding.ItemGridBookRedesignBinding
import com.qappali.germanclassics.entity.Book
import com.qappali.germanclassics.utils.PrefManager

class BookGridAdapter(
    private val books: List<Book>,
    private val pref: PrefManager,
    private val onBookClick: (Book) -> Unit
) : RecyclerView.Adapter<BookGridAdapter.GridViewHolder>() {

    inner class GridViewHolder(val binding: ItemGridBookRedesignBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GridViewHolder {
        val binding = ItemGridBookRedesignBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return GridViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GridViewHolder, position: Int) {
        val book = books[position]
        holder.binding.imgBookCover.setImageResource(book.coverImage)
        
        // Show Done badge if book is fully read (progress >= 95%)
        val lastPage = pref.getLastPage(book.title)
        val totalPages = pref.getTotalPages(book.title)
        if (totalPages > 0 && lastPage >= totalPages - 1) {
            holder.binding.badgeDone.visibility = View.VISIBLE
        } else {
            holder.binding.badgeDone.visibility = View.GONE
        }

        holder.binding.root.setOnClickListener {
            holder.binding.cardCover.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction {
                holder.binding.cardCover.animate().scaleX(1f).scaleY(1f).setDuration(100).withEndAction {
                    onBookClick(book)
                }.start()
            }.start()
        }
    }

    override fun getItemCount(): Int = books.size
}
