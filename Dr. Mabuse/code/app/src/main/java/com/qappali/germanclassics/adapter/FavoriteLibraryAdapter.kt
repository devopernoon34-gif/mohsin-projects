package com.qappali.germanclassics.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qappali.germanclassics.databinding.ItemFavoriteLibraryBinding

class FavoriteLibraryAdapter(
    private val libraryImages: List<Int>
) : RecyclerView.Adapter<FavoriteLibraryAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemFavoriteLibraryBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFavoriteLibraryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.imgLibrary.setImageResource(libraryImages[position])
    }

    override fun getItemCount() = libraryImages.size
}
