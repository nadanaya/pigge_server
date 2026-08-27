package com.friends.pigge.ui.menu.review

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.friends.pigge.databinding.ItemReviewBinding
import com.friends.pigge.network.Review

class ReviewAdapter : RecyclerView.Adapter<ReviewAdapter.ViewHolder>() {

    private var items: List<Review> = emptyList()

    fun submitList(newItems: List<Review>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemReviewBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(items[position])

    override fun getItemCount(): Int = items.size

    class ViewHolder(private val binding: ItemReviewBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(review: Review) {
            binding.tvStars.text = "⭐".repeat(review.rating.coerceIn(1, 5))
            binding.tvContent.text = review.content
            val dateOnly = review.createdAt?.take(10) ?: ""
            binding.tvMeta.text = "${review.userEmail} · $dateOnly"
        }
    }
}
