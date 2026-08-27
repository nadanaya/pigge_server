package com.friends.pigge.ui.menu.store

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.friends.pigge.data.entity.PurchasedItem
import com.friends.pigge.databinding.ItemStoreBinding

class StoreAdapter(
    private val onBuy: (StoreItem) -> Unit,
    private val onEquipToggle: (StoreItem) -> Unit
) : RecyclerView.Adapter<StoreAdapter.ViewHolder>() {

    private var items: List<StoreItem> = StoreCatalog.all
    private var purchased: Map<String, PurchasedItem> = emptyMap()

    fun submit(purchasedItems: List<PurchasedItem>) {
        purchased = purchasedItems.associateBy { it.itemKey }
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemStoreBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(items[position])

    override fun getItemCount(): Int = items.size

    inner class ViewHolder(private val binding: ItemStoreBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: StoreItem) {
            binding.tvEmoji.text = item.emoji
            binding.tvName.text = item.name
            binding.tvCost.text = "${item.cost}P"

            val owned = purchased[item.key]
            when {
                owned == null -> {
                    binding.btnBuy.text = "구매하기"
                    binding.btnBuy.isEnabled = true
                    binding.btnBuy.setOnClickListener { onBuy(item) }
                }
                owned.equipped -> {
                    binding.btnBuy.text = "✅ 장착중"
                    binding.btnBuy.isEnabled = true
                    binding.btnBuy.setOnClickListener { onEquipToggle(item) }
                }
                else -> {
                    binding.btnBuy.text = "장착하기"
                    binding.btnBuy.isEnabled = true
                    binding.btnBuy.setOnClickListener { onEquipToggle(item) }
                }
            }
        }
    }
}
