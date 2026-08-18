package com.qappali.germanclassics.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qappali.germanclassics.databinding.ItemFavoriteAuthorBinding

class FavoriteAuthorAdapter(
    private val authors: List<Pair<String, Int>>,
    private val onAuthorClick: (String) -> Unit
) : RecyclerView.Adapter<FavoriteAuthorAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemFavoriteAuthorBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFavoriteAuthorBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val (name, portrait) = authors[position]
        holder.binding.tvAuthorName.text = name
        holder.binding.imgAuthor.setImageResource(portrait)
        holder.binding.root.setOnClickListener { onAuthorClick(name) }
    }

    override fun getItemCount() = authors.size
}
