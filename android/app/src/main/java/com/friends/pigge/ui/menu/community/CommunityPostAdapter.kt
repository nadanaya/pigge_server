package com.friends.pigge.ui.menu.community

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.friends.pigge.databinding.ItemCommunityPostBinding
import com.friends.pigge.network.CommunityPost

class CommunityPostAdapter(
    private val onClick: (CommunityPost) -> Unit
) : RecyclerView.Adapter<CommunityPostAdapter.ViewHolder>() {

    private var items: List<CommunityPost> = emptyList()

    fun submitList(newItems: List<CommunityPost>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCommunityPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(items[position])

    override fun getItemCount(): Int = items.size

    inner class ViewHolder(private val binding: ItemCommunityPostBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(post: CommunityPost) {
            val dateOnly = post.createdAt?.take(10) ?: ""
            binding.tvAuthor.text = "${post.userEmail} · $dateOnly"
            binding.tvContent.text = post.content
            binding.tvCommentCount.text = "💬 댓글 보기"
            binding.root.setOnClickListener { onClick(post) }
        }
    }
}
