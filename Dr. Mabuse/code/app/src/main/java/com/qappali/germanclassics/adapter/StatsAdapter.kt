package com.qappali.germanclassics.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.qappali.germanclassics.databinding.ItemReadingStatsBinding
import org.json.JSONObject

class StatsAdapter(private val list: List<JSONObject>) :
    RecyclerView.Adapter<StatsAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemReadingStatsBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {

        val binding = ItemReadingStatsBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {

        val item = list[position]

        holder.binding.date.text = item.getString("date")
        holder.binding.pages.text = "Pages: ${item.getInt("pages")}"
        holder.binding.duration.text = "Time: ${item.getString("duration")}"
    }

    override fun getItemCount() = list.size
}