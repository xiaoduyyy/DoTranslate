package com.example.dotranslate.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.dotranslate.databinding.ItemVideoBinding
import com.example.dotranslate.model.response.CollectItem
import com.example.dotranslate.model.response.VideoItem

class VideoAdapter(
    private var videoList: List<VideoItem>,
) : RecyclerView.Adapter<VideoAdapter.VideoViewHolder>() {

    inner class VideoViewHolder(val binding: ItemVideoBinding) :
        RecyclerView.ViewHolder(binding.root) {
    }

    interface OnItemClickListener {
        fun onItemClick(item: VideoItem)
    }

    var listener: OnItemClickListener? = null

    fun setOnItemClickListener(listener: OnItemClickListener) {
        this.listener = listener
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoViewHolder {
        val binding = ItemVideoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VideoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: VideoViewHolder, position: Int) {
        val item = videoList[position]
        holder.binding.video = item
        holder.itemView.setOnClickListener {
            listener?.onItemClick(item)
        }
        holder.binding.ivStudyVideoCover.setImageResource(item.coverResId)
    }

    override fun getItemCount(): Int = videoList.size

    fun updateData(newList: List<VideoItem>) {
        videoList = newList
        notifyDataSetChanged()
    }
}