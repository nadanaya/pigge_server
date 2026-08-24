package com.friends.pigge.ui.chat

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.friends.pigge.R
import com.friends.pigge.databinding.ItemChatBinding
// 1. 기존 import 문을 삭제하거나 주석 처리합니다.
import com.friends.pigge.data.ChatMessage

// 2. 새로운 import 문을 추가합니다.

// ... 이하 어댑터 코드는 동일


// ... 나머지 코드는 동일 ...


class ChatAdapter : ListAdapter<ChatMessage, ChatAdapter.ChatViewHolder>(ChatDiffCallback()) {

    /**
     * ViewHolder가 이제 ViewBinding 객체를 직접 가집니다.
     */
    class ChatViewHolder(private val binding: ItemChatBinding) :
        RecyclerView.ViewHolder(binding.root) {

        // ChatMessage 데이터를 받아서 View에 실제 내용을 채우는 함수
        fun bind(chatMessage: ChatMessage) {
            binding.messageText.text = chatMessage.text

            // 이 부분이 말풍선 좌/우 정렬의 핵심입니다. (수정됨)
            // TextView를 감싸고 있는 부모 LinearLayout의 LayoutParams를 가져옵니다.
            val params = binding.root.layoutParams as RecyclerView.LayoutParams

            if (chatMessage.isUser) {
                // 사용자 메시지: 오른쪽 정렬 및 배경 설정
                (binding.messageText.layoutParams as LinearLayout.LayoutParams).gravity = android.view.Gravity.END
                binding.messageText.setBackgroundResource(R.drawable.user_chat_bubble)
            } else {
                // AI 메시지: 왼쪽 정렬 및 배경 설정
                (binding.messageText.layoutParams as LinearLayout.LayoutParams).gravity = android.view.Gravity.START
                binding.messageText.setBackgroundResource(R.drawable.ai_chat_bubble)
            }
        }
    }

    /**
     * 새로운 ViewHolder를 생성할 때 호출됩니다.
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val binding = ItemChatBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ChatViewHolder(binding)
    }

    /**
     * ViewHolder에 실제 데이터를 바인딩(연결)할 때 호출됩니다.
     */
    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}

class ChatDiffCallback : DiffUtil.ItemCallback<ChatMessage>() {
    override fun areItemsTheSame(oldItem: ChatMessage, newItem: ChatMessage): Boolean {
        return oldItem === newItem
    }

    override fun areContentsTheSame(oldItem: ChatMessage, newItem: ChatMessage): Boolean {
        return oldItem == newItem
    }
}




