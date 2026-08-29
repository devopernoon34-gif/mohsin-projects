package com.qappali.germanclassics.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qappali.germanclassics.databinding.ItemFeaturedBookBinding
import com.qappali.germanclassics.entity.Book

class FeaturedBookAdapter(
    private val books: List<Book>,
    private val onBookClick: (Book) -> Unit
) : RecyclerView.Adapter<FeaturedBookAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemFeaturedBookBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFeaturedBookBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val book = books[position]
        holder.binding.imgFeaturedCover.setImageResource(book.coverImage)
        holder.binding.tvFeaturedAuthor.text = book.author
        holder.binding.root.setOnClickListener { onBookClick(book) }
    }

    override fun getItemCount(): Int = books.size
}
