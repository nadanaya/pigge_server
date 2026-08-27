package com.friends.pigge.ui.menu.community

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.friends.pigge.databinding.ItemCommentBinding
import com.friends.pigge.network.CommunityComment

class CommunityCommentAdapter : RecyclerView.Adapter<CommunityCommentAdapter.ViewHolder>() {

    private var items: List<CommunityComment> = emptyList()

    fun submitList(newItems: List<CommunityComment>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCommentBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(items[position])

    override fun getItemCount(): Int = items.size

    class ViewHolder(private val binding: ItemCommentBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(comment: CommunityComment) {
            val dateOnly = comment.createdAt?.take(10) ?: ""
            binding.tvAuthor.text = "${comment.userEmail} · $dateOnly"
            binding.tvContent.text = comment.content
        }
    }
}
