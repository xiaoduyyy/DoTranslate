package com.example.dotranslate.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.dotranslate.databinding.ItemCollectBinding
import com.example.dotranslate.model.response.CollectItem

class CollectAdapter(private var items: List<CollectItem>) :
    RecyclerView.Adapter<CollectAdapter.CollectViewHolder>() {

    private var lastPosition = -1

    inner class CollectViewHolder(val binding: ItemCollectBinding) :
        RecyclerView.ViewHolder(binding.root)

    interface OnItemClickListener {
        fun onItemClick(item: CollectItem, anchorView: View)
    }

    var listener: OnItemClickListener? = null

    fun setOnItemClickListener(listener: OnItemClickListener) {
        this.listener = listener
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CollectViewHolder {
        val binding = ItemCollectBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return CollectViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CollectViewHolder, position: Int) {
        val item = items[position]
        holder.binding.collect = item
        if (position == items.size - 1) {
            holder.binding.vCollectDivider.visibility = View.GONE
        } else {
            holder.binding.vCollectDivider.visibility = View.VISIBLE
        }
        holder.binding.ivCollectCover.setOnClickListener {
            listener?.onItemClick(item, it)
        }
        holder.binding.tvCollectTranslate.setOnClickListener {
            listener?.onItemClick(item, holder.binding.ivCollectCover)
        }
        holder.binding.tvCollectContent.setOnClickListener {
            listener?.onItemClick(item, it)
        }
    }

    override fun getItemCount() = items.size

    fun updateData(newList: List<CollectItem>) {
        val diffResult = DiffUtil.calculateDiff(object : DiffUtil.Callback() {
            override fun getOldListSize() = items.size
            override fun getNewListSize() = newList.size

            override fun areItemsTheSame(oldPos: Int, newPos: Int): Boolean {
                return items[oldPos].query == newList[newPos].query
            }

            override fun areContentsTheSame(oldPos: Int, newPos: Int): Boolean {
                return items[oldPos] == newList[newPos]
            }
        })
        items = newList
        diffResult.dispatchUpdatesTo(this)
    }

}
