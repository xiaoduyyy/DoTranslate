package com.example.dotranslate.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.dotranslate.adapter.TransHistoryRecyclerViewAdapter.OnItemClickListener
import com.example.dotranslate.databinding.ItemFindSuggestBinding

class SuggestionAdapter(
    private var suggestions: List<Pair<String, String>>,
) : RecyclerView.Adapter<SuggestionAdapter.SuggestionViewHolder>() {

    inner class SuggestionViewHolder(val binding: ItemFindSuggestBinding) :
        RecyclerView.ViewHolder(binding.root)

    interface OnItemClickListener {
        fun onItemClick(item: Pair<String, String>)
    }
    fun setOnItemClickListener(listener: OnItemClickListener) {
        this.listener = listener
    }

    private var listener: OnItemClickListener? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SuggestionViewHolder {
        val binding = ItemFindSuggestBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return SuggestionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SuggestionViewHolder, position: Int) {
        val (word, translation) = suggestions[position]
        holder.binding.tvSuggest.text = translation
        holder.binding.tvSuggestTranslate.text = word
        holder.itemView.setOnClickListener {
            listener?.onItemClick(suggestions[position])
        }
    }


    override fun getItemCount() = suggestions.size

    fun updateData(newList: List<Pair<String, String>>) {
        suggestions = newList
        notifyDataSetChanged()
    }
}
