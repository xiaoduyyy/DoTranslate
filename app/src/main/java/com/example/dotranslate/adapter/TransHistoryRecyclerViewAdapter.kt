package com.example.dotranslate.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.dotranslate.databinding.ItemTransHistoryBinding
import com.example.dotranslate.translate.model.HistoryEntity

class TransHistoryRecyclerViewAdapter(private var historyList: List<HistoryEntity>) :
    RecyclerView.Adapter<TransHistoryRecyclerViewAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemTransHistoryBinding) :
        RecyclerView.ViewHolder(binding.root)

    interface OnItemClickListener {
        fun onItemClick(item: HistoryEntity)
        fun onItemLongClick(item: HistoryEntity, anchorView: View)
    }

    private var listener: OnItemClickListener? = null
    fun setOnItemClickListener(listener: OnItemClickListener) {
        this.listener = listener
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTransHistoryBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.binding.history = historyList[position]
        holder.binding.root.setOnClickListener {
            listener?.onItemClick(historyList[position])
        }
        holder.binding.root.setOnLongClickListener {
            listener?.onItemLongClick(historyList[position], it)
            true
        }
    }

    override fun getItemCount(): Int = historyList.size

    fun updateData(newList: List<HistoryEntity>) {
        historyList = newList
        notifyDataSetChanged()
    }
}
