package com.friends.pigge.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup

import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.friends.pigge.R
import com.friends.pigge.data.TransactionLog
import com.friends.pigge.databinding.ItemTransactionBinding
import java.text.SimpleDateFormat
import java.util.*

// 1. 클릭 이벤트를 외부(Fragment)로 전달하기 위한 인터페이스를 정의합니다.
interface OnTransactionClickListener {
    fun onTransactionClick(transaction: TransactionLog)
}

// 2. 생성자에서 clickListener를 파라미터로 받도록 수정합니다.
class TransactionAdapter(private val clickListener: OnTransactionClickListener) :
    ListAdapter<TransactionLog, TransactionAdapter.ViewHolder>(DiffCallback) {

    class ViewHolder(private val binding: ItemTransactionBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(log: TransactionLog) {
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

            binding.tvTimestamp.text = sdf.format(log.date)

            // 'tvType' 뷰가 레이아웃에 없을 수 있으므로 주석 처리하거나, 실제 ID를 확인해야 합니다.
            // binding.tvType.text = log.type

            // 입금/출금에 따라 텍스트와 색상을 다르게 표시하는 로직으로 수정
            val context = binding.root.context
            if (log.type == "입금") {
                binding.tvAmount.text = "+${log.amount} 원"
                binding.tvAmount.setTextColor(ContextCompat.getColor(context, R.color.pigge_mint_dark))
                binding.tvEmoji.text = "💰"
                binding.tvEmoji.setBackgroundResource(R.drawable.bg_circle_mint)
            } else { // 출금
                binding.tvAmount.text = "-${log.amount} 원"
                binding.tvAmount.setTextColor(ContextCompat.getColor(context, R.color.pigge_coral_dark))
                binding.tvEmoji.text = "🛍️"
                binding.tvEmoji.setBackgroundResource(R.drawable.bg_circle_coral)
            }

            // 메모를 표시하는 로직 추가
            // item_transaction_binding.xml에 tvMemo라는 ID의 TextView가 있어야 합니다.
            binding.tvMemo.text = log.memo
        }
    }



    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTransactionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    // 3. onBindViewHolder에서 클릭 리스너를 설정합니다.
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val currentLog = getItem(position)
        // 각 아이템 뷰가 클릭되었을 때, 생성자에서 받은 리스너의 onTransactionClick 함수를 호출합니다.
        holder.itemView.setOnClickListener {
            clickListener.onTransactionClick(currentLog)
        }
        holder.bind(currentLog)
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<TransactionLog>() {
            override fun areItemsTheSame(oldItem: TransactionLog, newItem: TransactionLog): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: TransactionLog, newItem: TransactionLog): Boolean {
                return oldItem == newItem
            }
        }
    }
}

