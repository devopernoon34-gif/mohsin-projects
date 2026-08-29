package com.qappali.germanclassics.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qappali.germanclassics.databinding.ItemVerticalBookBinding
import com.qappali.germanclassics.entity.Book

class VerticalBookAdapter(
    private var books: List<Book>,
    private val onItemClick: (Book) -> Unit
) : RecyclerView.Adapter<VerticalBookAdapter.ViewHolder>() {

    fun updateList(newList: List<Book>) {
        books = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemVerticalBookBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val book = books[position]
        holder.binding.bookTitle.text = book.title
        holder.binding.bookAuthor.text = book.author
        holder.binding.bookCover.setImageResource(book.coverImage)
        
        holder.binding.categoryTag.text = book.category.uppercase()
        
        holder.itemView.setOnClickListener { onItemClick(book) }
    }

    override fun getItemCount() = books.size

    class ViewHolder(val binding: ItemVerticalBookBinding) : RecyclerView.ViewHolder(binding.root)
}
