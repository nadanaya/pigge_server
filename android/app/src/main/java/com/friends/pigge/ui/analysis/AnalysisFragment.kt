package com.friends.pigge.ui.analysis

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.friends.pigge.databinding.FragmentAnalysisBinding
import com.friends.pigge.network.Transaction // 실제 데이터 모델 import
import com.friends.pigge.ui.viewmodel.AnalysisViewModel

// 새로운 ViewModel과 완벽하게 호환되는 최종 수정본
class AnalysisFragment : Fragment() {

    private var _binding: FragmentAnalysisBinding? = null
    private val binding get() = _binding!!
    private val analysisViewModel: AnalysisViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAnalysisBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = requireActivity().getSharedPreferences("session", Context.MODE_PRIVATE)
        val currentUserEmail = prefs.getString("currentUserEmail", null)
        if (currentUserEmail == null) {
            parentFragmentManager.popBackStack()
            return
        }
        analysisViewModel.setCurrentUser(currentUserEmail)

        setupClickListeners()
        setupObservers()
    }

    private fun setupClickListeners() {
        // "저장" 버튼 클릭 시 ViewModel의 새 함수 호출
        binding.btnSave.setOnClickListener {
            val message = binding.etMessage.text.toString().trim()
            if (message.isNotBlank()) {
                // 1. ViewModel의 함수 이름을 최신 버전으로 수정
                analysisViewModel.saveTransactionToServer(message)
                binding.etMessage.text.clear()
            } else {
                Toast.makeText(requireContext(), "서버에 보낼 메시지를 입력해주세요.", Toast.LENGTH_SHORT).show()
            }
        }

        // "불러오기" 버튼 클릭 시 ViewModel의 새 함수 호출
        binding.btnLoad.setOnClickListener {
            // 2. ViewModel의 함수 이름을 최신 버전으로 수정
            analysisViewModel.loadTransactionsFromServer()
        }
    }

    private fun setupObservers() {
        // 일반 응답 메시지 관찰
        analysisViewModel.apiResponseText.observe(viewLifecycleOwner) { responseText ->
            // 조회 결과가 아닌 일반 응답 메시지만 여기에 표시 (예: "저장 완료!")
            if (analysisViewModel.transactions.value.isNullOrEmpty()) {
                binding.tvApiResponse.text = responseText
            }
        }

        // 3. 관찰 대상을 'analysisLogs'에서 'transactions'로 수정
        analysisViewModel.transactions.observe(viewLifecycleOwner) { transactions ->
            if (transactions.isNotEmpty()) {
                // 'log'의 타입을 실제 데이터 모델인 Transaction으로 명시
                val logsText = transactions.joinToString("\n") { transaction: Transaction ->
                    "ID: ${transaction.id}, 내용: '${transaction.memo ?: transaction.category}'"
                }
                binding.tvApiResponse.text = "서버 기록:\n$logsText"
            }
        }

        // 로딩 상태 관찰
        analysisViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}



