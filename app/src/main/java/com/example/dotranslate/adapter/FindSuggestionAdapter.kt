package com.example.dotranslate.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.dotranslate.databinding.ItemFindDetailSuggestBinding

class FindSuggestionAdapter(
    private var suggestions: List<Pair<String, String>>
) : RecyclerView.Adapter<FindSuggestionAdapter.SuggestionViewHolder>() {

    inner class SuggestionViewHolder(val binding: ItemFindDetailSuggestBinding) :
        RecyclerView.ViewHolder(binding.root)

    interface OnItemClickListener {
        fun onItemClick(item: Pair<String, String>)
    }

    private var listener: OnItemClickListener? = null

    fun setOnItemClickListener(listener: OnItemClickListener) {
        this.listener = listener
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SuggestionViewHolder {
        val binding = ItemFindDetailSuggestBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return SuggestionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SuggestionViewHolder, position: Int) {
        val (word, translation) = suggestions[position]
        holder.binding.tvFindContent.text = translation
        holder.binding.tvFindTranslate.text = word
    }

    override fun getItemCount(): Int = suggestions.size

    fun updateData(newList: List<Pair<String, String>>) {
        suggestions = newList
        notifyDataSetChanged()
    }
}
