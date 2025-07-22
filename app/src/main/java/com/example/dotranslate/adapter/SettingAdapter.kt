package com.example.dotranslate.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.dotranslate.databinding.ItemPersonSettingsBinding
import com.example.dotranslate.databinding.ItemSettingDetailBinding

class SettingAdapter(
    private var items: List<String>
) : RecyclerView.Adapter<SettingAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemSettingDetailBinding) :
        RecyclerView.ViewHolder(binding.root)

    interface OnItemClickListener {
        fun onClick(item: String)
    }

    private var listener: OnItemClickListener? = null

    fun setOnItemClickListener(listener: OnItemClickListener) {
        this.listener = listener
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSettingDetailBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.tvSettingGender.text = item
        holder.itemView.setOnClickListener {
            listener?.onClick(item)
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<String>) {
        this.items = newItems
        notifyDataSetChanged()
    }
}
