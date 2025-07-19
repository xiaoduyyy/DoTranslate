package com.example.dotranslate.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.dotranslate.databinding.ItemArticleBinding
import com.example.dotranslate.model.response.ArticleItem

class ArticleAdapter(private var items: List<ArticleItem>) :
    RecyclerView.Adapter<ArticleAdapter.ArticleViewHolder>() {

    inner class ArticleViewHolder(val binding: ItemArticleBinding) :
        RecyclerView.ViewHolder(binding.root)

    interface OnItemClickListener {
        fun onItemClick(item: ArticleItem, view: View)
    }

    var listener: OnItemClickListener? = null

    fun setOnItemClickListener(listener: OnItemClickListener) {
        this.listener = listener
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ArticleViewHolder {
        val binding = ItemArticleBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ArticleViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ArticleViewHolder, position: Int) {
        val item = items[position]
        holder.binding.article = item
        holder.binding. root.setOnClickListener {
            listener?.onItemClick(item, it)
        }
        holder.binding.ivArticleCover.setImageResource(item.coverResId)
    }

    override fun getItemCount() = items.size

    fun updateData(newList: List<ArticleItem>) {
        items = newList
        notifyDataSetChanged()
    }
}
