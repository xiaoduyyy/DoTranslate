package com.example.dotranslate.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.dotranslate.model.TransHistory
import com.example.dotranslate.databinding.ItemTransHistoryBinding

class TransHistoryRecyclerViewAdapter(private var historyList: List<TransHistory>) :
    RecyclerView.Adapter<TransHistoryRecyclerViewAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemTransHistoryBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTransHistoryBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.history = historyList[position]
    }

    override fun getItemCount(): Int = historyList.size

    fun updateData(newList: List<TransHistory>) {
        historyList = newList
        notifyDataSetChanged()
    }
}
