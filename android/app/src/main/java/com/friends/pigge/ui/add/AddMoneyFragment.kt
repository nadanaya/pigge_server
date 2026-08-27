package com.friends.pigge.ui.add

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast

// import androidx.compose.ui.semantics.text // 잘못된 import 문 삭제
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.friends.pigge.databinding.FragmentAddMoneyBinding
import com.friends.pigge.ui.home.HomeViewModel
import java.time.LocalDate

// 잘못된 import 문을 제거하고 안정화된 최종본
class AddMoneyFragment : Fragment() {

    private var _binding: FragmentAddMoneyBinding? = null
    private val binding get() = _binding!!

    // HomeFragment와 동일한 ViewModel 인스턴스를 공유
    private val homeViewModel: HomeViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddMoneyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        // "확인" 버튼 클릭 시 이벤트 처리
        binding.btnConfirm.setOnClickListener {
            // 버튼을 빠르게 두 번 누르면 저장 요청이 중복으로 나가는 것을 막는다.
            binding.btnConfirm.isEnabled = false

            val amountString = binding.editAmount.text.toString()
            // 카테고리 입력이 없으면 기본값으로 "입금" 사용
            val categoryString = binding.editCategory.text.toString().ifBlank { "입금" }
            val memoString = binding.etMemo.text.toString()

            // 1. 금액 유효성 검사
            if (amountString.isBlank()) {
                Toast.makeText(requireContext(), "금액을 입력하세요.", Toast.LENGTH_SHORT).show()
                binding.btnConfirm.isEnabled = true
                return@setOnClickListener
            }

            val amount = amountString.toIntOrNull()
            if (amount == null || amount <= 0) {
                Toast.makeText(requireContext(), "0보다 큰 금액을 올바르게 입력하세요.", Toast.LENGTH_SHORT).show()
                binding.btnConfirm.isEnabled = true
                return@setOnClickListener
            }

            // 2. 현재 날짜를 "YYYY-MM-DD" 형식의 문자열로 생성
            val currentDate = LocalDate.now().toString()

            // 3. ViewModel의 함수를 호출하여 서버에 저장을 요청
// AddMoneyFragment.kt 의 onViewCreated 내부

            // 'category'와 'memo'를 조합하거나, 'category'만 title로 사용
            val title = binding.editCategory.text.toString().ifBlank { "입금" }

            homeViewModel.saveTransactionToServer(
                type = "INCOME",
                amount = amount,
                title = title, // 'category'/'memo' 대신 'title' 전달
                date = LocalDate.now().toString()
            )

            // 4. 요청 후, 사용자에게 알리고 이전 화면으로 돌아감
            Toast.makeText(requireContext(), "${amount}원 입금 내역이 저장되었습니다.", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

