package com.example.dotranslate.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.dotranslate.databinding.ItemPersonSettingsBinding
import com.example.dotranslate.personal.model.SettingItem

class SettingsAdapter(
    private var settings: List<SettingItem>
) : RecyclerView.Adapter<SettingsAdapter.SettingsViewHolder>() {

    inner class SettingsViewHolder(val binding: ItemPersonSettingsBinding) :
        RecyclerView.ViewHolder(binding.root)

    interface OnItemClickListener {
        fun onItemClick(item: SettingItem)
    }

    private var listener: OnItemClickListener? = null

    fun setOnItemClickListener(listener: OnItemClickListener) {
        this.listener = listener
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SettingsViewHolder {
        val binding = ItemPersonSettingsBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return SettingsViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SettingsViewHolder, position: Int) {
        val item = settings[position]
        holder.binding.ivSettingsLeft.setImageResource(item.drawable)
        holder.binding.tvSettingsText.text = item.text
        holder.itemView.setOnClickListener {
            listener?.onItemClick(item)
        }
    }

    override fun getItemCount() = settings.size

    fun updateData(newList: List<SettingItem>) {
        settings = newList
        notifyDataSetChanged()
    }
}
