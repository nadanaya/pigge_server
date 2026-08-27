package com.friends.pigge.ui.home

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.friends.pigge.R
import com.friends.pigge.databinding.FragmentHomeBinding
import com.friends.pigge.network.Transaction
import java.text.NumberFormat
import java.util.*

// 데이터 새로고침 로직이 완벽하게 수정된 최종본
class HomeFragment : Fragment(R.layout.fragment_home) {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val homeViewModel: HomeViewModel by activityViewModels()
    private lateinit var transactionAdapter: ServerTransactionAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentHomeBinding.bind(view)

        // 사용자 정보는 한 번만 설정
        val prefs = requireActivity().getSharedPreferences("session", Context.MODE_PRIVATE)
        val currentUserEmail = prefs.getString("currentUserEmail", null)
        if (currentUserEmail == null) {
            findNavController().navigate(R.id.action_homeFragment_to_auth_graph)
            return
        }
        homeViewModel.setCurrentUser(currentUserEmail)

        // 초기 UI 설정
        setupRecyclerView()
        setupClickListeners()
        setupObservers()
    }

    // 1. 화면이 다시 보일 때마다 서버에서 데이터를 새로 불러옵니다.
    override fun onResume() {
        super.onResume()
        // ViewModel에 사용자 정보가 설정된 후에 데이터를 로드하도록 보장
        if (homeViewModel.isUserSet()) { // ViewModel에 이런 함수를 추가하면 더 좋습니다. (옵션)
            homeViewModel.loadMonthlyTransactions() // 월별 내역 리스트 로딩
            homeViewModel.loadTotalBalance() // 전체 잔액 로딩
            homeViewModel.loadMonthlySummary() // 이번 달 수입/지출 요약 로딩
        }
    }

    private fun setupRecyclerView() {
        transactionAdapter = ServerTransactionAdapter { clickedTransaction ->
            val action = HomeFragmentDirections.actionHomeFragmentToEditMemoFragment(
                transactionId = clickedTransaction.id,
                memo = clickedTransaction.title
            )
            findNavController().navigate(action)
        }
        binding.rvTransactionLog.apply {
            adapter = transactionAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    private fun setupClickListeners() {
        // ... (기존과 동일)
        binding.btnAddMoney.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_addMoneyFragment)
        }
        binding.btnWithdraw.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_withdrawFragment)
        }
        // 2. 월 변경 버튼의 클릭 리스너를 추가합니다.
        binding.btnPreviousMonth.setOnClickListener {
            homeViewModel.changeMonth(-1) // 이전 달
        }
        binding.btnNextMonth.setOnClickListener {
            homeViewModel.changeMonth(1) // 다음 달
        }
        // ...
    }

    private fun setupObservers() {
        homeViewModel.transactions.observe(viewLifecycleOwner) { serverTransactions ->
            // 2. 항상 새로운 리스트 객체를 생성하여 제출합니다.
            Log.d("HomeFragment", "Transactions Updated: ${serverTransactions.size} items")

            // .toList()를 사용하여 항상 새로운 리스트 객체를 전달하여 UI 갱신을 보장합니다.
            transactionAdapter.submitList(serverTransactions.toList())
        }
        homeViewModel.balance.observe(viewLifecycleOwner) { balanceValue ->
            val formattedBalance = NumberFormat.getNumberInstance(Locale.KOREA).format(balanceValue ?: 0)
            binding.tvBalance.text = "잔액: $formattedBalance 원"
        }

        homeViewModel.toastMessage.observe(viewLifecycleOwner) { message ->
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
        }
        homeViewModel.currentYearMonth.observe(viewLifecycleOwner) { yearMonth ->
            binding.tvCurrentMonth.text = "${yearMonth.year}년 ${yearMonth.monthValue}월"
        }
        homeViewModel.monthlySummary.observe(viewLifecycleOwner) { summary ->
            binding.tvMonthlyIncome.text = "이번 달 수입: ${summary.income}원"
            binding.tvMonthlyExpense.text = "이번 달 지출: ${summary.expense}원"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}

