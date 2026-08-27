package com.friends.pigge.ui.withdraw

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast

import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.friends.pigge.databinding.FragmentWithdrawBinding
import com.friends.pigge.ui.home.HomeViewModel
import java.time.LocalDate

// 'insert' 대신 서버 통신 함수를 사용하도록 전체 수정
class WithdrawFragment : Fragment() {

    private var _binding: FragmentWithdrawBinding? = null
    private val binding get() = _binding!!
    private val homeViewModel: HomeViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWithdrawBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        binding.btnConfirm.setOnClickListener {
            // 버튼을 빠르게 두 번 누르면 저장 요청이 중복으로 나가는 것을 막는다.
            binding.btnConfirm.isEnabled = false

            val amountString = binding.editAmount.text.toString()
            // 카테고리/메모 입력창의 ID를 실제 XML 파일에 맞게 수정해야 합니다.
            val categoryString = binding.etCategory.text.toString().ifBlank { "출금" }
            val memoString = binding.etMemo.text.toString()

            if (amountString.isBlank()) {
                Toast.makeText(requireContext(), "금액을 입력하세요", Toast.LENGTH_SHORT).show()
                binding.btnConfirm.isEnabled = true
                return@setOnClickListener
            }

            val amount = amountString.toIntOrNull() // 서버 DTO의 amount가 Int이므로 toIntOrNull 사용
            if (amount == null || amount <= 0) {
                Toast.makeText(requireContext(), "0보다 큰 금액을 올바르게 입력하세요", Toast.LENGTH_SHORT).show()
                binding.btnConfirm.isEnabled = true
                return@setOnClickListener
            }

            // 잔액 부족 체크 (ViewModel의 LiveData 값을 사용)
            val currentBalance = homeViewModel.balance.value ?: 0L
            if (currentBalance < amount) {
                Toast.makeText(requireContext(), "잔액이 부족합니다! (현재 잔액: ${currentBalance}원)", Toast.LENGTH_SHORT).show()
                binding.btnConfirm.isEnabled = true
            } else {
                // 핵심: 'insert' 대신 'saveTransactionToServer' 함수를 호출합니다.
// WithdrawFragment.kt 의 onViewCreated 내부 val title = binding.etCategory.text.toString().ifBlank { "기타" }

                // 1. 'category'와 'memo'를 조합하여 'title' 변수를 생성합니다.
                val categoryString = binding.etCategory.text.toString().ifBlank { "기타" }
                val memoString = binding.etMemo.text.toString()
                val title = if (memoString.isNotBlank()) {
                    "$categoryString - $memoString" // 메모가 있으면 "카테고리 - 메모" 형식으로 조합
                } else {
                    categoryString // 메모가 없으면 카테고리만 title로 사용
                }

                homeViewModel.saveTransactionToServer(
                    type = "EXPENSE",
                    amount = amount,
                    title = title, // 'category'/'memo' 대신 'title' 전달
                    date = LocalDate.now().toString()
                )

                Toast.makeText(requireContext(), "${amount}원 출금 완료!", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

