package com.friends.pigge.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup

import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.friends.pigge.databinding.ItemTransactionBinding
import com.friends.pigge.network.Transaction
import java.text.NumberFormat
import java.util.*

// 오류가 모두 해결된 최종 수정본
class ServerTransactionAdapter(
    private val onItemClicked: (Transaction) -> Unit
) : ListAdapter<Transaction, ServerTransactionAdapter.TransactionViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val binding = ItemTransactionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TransactionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val current = getItem(position)
        holder.itemView.setOnClickListener {
            onItemClicked(current)
        }
        holder.bind(current)
    }

    // ServerTransactionAdapter.kt 내부의 TransactionViewHolder 클래스

    class TransactionViewHolder(private val binding: ItemTransactionBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(transaction: Transaction) { // binding의 ID를 XML 파일과 정확히 일치시킵니다.

            // 1. tv_memo 뷰에 메모 또는 카테고리 표시
            // (뷰 바인딩은 tv_memo를 tvMemo로 자동 변환)
            binding.tvMemo.text = transaction.memo ?: transaction.category

            // 2. tvTimestamp 뷰에 날짜 표시
            binding.tvTimestamp.text = transaction.date

            // 3. tv_amount 뷰에 금액 표시
            // (뷰 바인딩은 tv_amount를 tvAmount로 자동 변환)
            val formattedAmount = NumberFormat.getNumberInstance(Locale.KOREA).format(transaction.amount)
            if (transaction.type == "INCOME") {
                binding.tvAmount.text = "+ $formattedAmount 원"
                // TODO: 입금일 때 글자색 변경 로직 추가
            } else {
                binding.tvAmount.text = "- $formattedAmount 원"
                // TODO: 출금일 때 글자색 변경 로직 추가
            }
        }
    }


    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<Transaction>() {
            override fun areItemsTheSame(oldItem: Transaction, newItem: Transaction): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: Transaction, newItem: Transaction): Boolean {
                return oldItem == newItem
            }
        }
    }
}
