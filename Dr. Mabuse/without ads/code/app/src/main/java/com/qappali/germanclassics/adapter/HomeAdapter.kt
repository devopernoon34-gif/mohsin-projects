package com.qappali.germanclassics.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qappali.germanclassics.databinding.AdapterHomeBinding
import com.qappali.germanclassics.entity.HomeItem

class HomeAdapter(
    private val list: List<HomeItem>,
    private val onClick: (HomeItem) -> Unit
) : RecyclerView.Adapter<HomeAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: AdapterHomeBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = AdapterHomeBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val item = list[position]

        holder.binding.tvTitle.text = item.title
        holder.binding.imgHome.setImageResource(item.icon)

        holder.binding.root.setOnClickListener {
            onClick(item)
        }
    }
}