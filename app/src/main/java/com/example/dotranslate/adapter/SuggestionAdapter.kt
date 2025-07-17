package com.example.dotranslate.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.dotranslate.databinding.ItemFindSuggestBinding

class SuggestionAdapter(
    private var suggestions: List<String>,
) : RecyclerView.Adapter<SuggestionAdapter.SuggestionViewHolder>() {

    inner class SuggestionViewHolder(val binding: ItemFindSuggestBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SuggestionViewHolder {
        val binding = ItemFindSuggestBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return SuggestionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SuggestionViewHolder, position: Int) {
        val word = suggestions[position]
        holder.binding.tvSuggest.text = word
    }

    override fun getItemCount() = suggestions.size

    fun updateData(newList: List<String>) {
        suggestions = newList
        notifyDataSetChanged()
    }
}
