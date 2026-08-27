package com.friends.pigge.ui.chat

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.friends.pigge.databinding.FragmentChatBinding

/**
 * "AI 분석" 하단 탭에서 보여주는 실제 대화형 AI 채팅 화면.
 * Room에 대화 내역을 저장해 재방문 시에도 이어지고, 서버(Ollama 기반) AI가 실제 답변을 생성한다.
 */
class ChatFragment : Fragment() {

    private var _binding: FragmentChatBinding? = null
    private val binding get() = _binding!!
    private val chatViewModel: ChatViewModel by viewModels()

    private lateinit var chatAdapter: ChatAdapter
    private var greeted = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = requireActivity().getSharedPreferences("session", Context.MODE_PRIVATE)
        val userEmail = prefs.getString("currentUserEmail", null)
        if (userEmail == null) {
            Toast.makeText(requireContext(), "로그인이 필요해요", Toast.LENGTH_SHORT).show()
            binding.inputEditText.isEnabled = false
            binding.sendButton.isEnabled = false
            return
        }
        chatViewModel.setCurrentUser(userEmail)

        chatAdapter = ChatAdapter()
        binding.chatRecyclerView.apply {
            adapter = chatAdapter
            layoutManager = LinearLayoutManager(requireContext()).apply { stackFromEnd = true }
        }

        chatViewModel.messages.observe(viewLifecycleOwner) { messages ->
            if (messages.isEmpty() && !greeted) {
                greeted = true
                chatViewModel.sendGreetingIfNeeded(userEmail)
                return@observe
            }
            chatAdapter.submitList(messages) {
                if (messages.isNotEmpty()) {
                    binding.chatRecyclerView.scrollToPosition(messages.size - 1)
                }
            }
        }

        chatViewModel.isSending.observe(viewLifecycleOwner) { sending ->
            binding.sendButton.isEnabled = !sending
            binding.sendButton.text = if (sending) "..." else "전송"
            binding.inputEditText.isEnabled = !sending
        }

        binding.sendButton.setOnClickListener {
            val text = binding.inputEditText.text.toString().trim()
            if (text.isBlank()) return@setOnClickListener
            chatViewModel.sendMessage(text)
            binding.inputEditText.text.clear()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
