package com.qappali.germanclassics.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.qappali.germanclassics.R
import com.qappali.germanclassics.entity.Book

class FeaturedSliderAdapter(
    private val books: List<Book>,
    private val onBookClick: (Book) -> Unit
) : RecyclerView.Adapter<FeaturedSliderAdapter.SliderViewHolder>() {

    inner class SliderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvSliderTitle)
        val tvAuthor: TextView = view.findViewById(R.id.tvSliderAuthor)
        val tvDesc: TextView = view.findViewById(R.id.tvSliderDesc)
        val tvBadge: TextView = view.findViewById(R.id.tvSliderBadge)
        val imgCover: ImageView = view.findViewById(R.id.imgSliderCover)

        fun bind(book: Book) {
            tvTitle.text = book.title
            tvAuthor.text = "by ${book.author}"
            tvDesc.text = book.description
            tvBadge.text = book.category.uppercase()
            imgCover.setImageResource(book.coverImage)

            itemView.setOnClickListener {
                onBookClick(book)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SliderViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_featured_slider, parent, false)
        return SliderViewHolder(view)
    }

    override fun onBindViewHolder(holder: SliderViewHolder, position: Int) {
        holder.bind(books[position])
    }

    override fun getItemCount(): Int = books.size
}
