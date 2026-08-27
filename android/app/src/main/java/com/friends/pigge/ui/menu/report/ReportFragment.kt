package com.friends.pigge.ui.menu.report

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.friends.pigge.databinding.FragmentReportBinding
import com.friends.pigge.ui.home.ServerTransactionAdapter
import java.text.NumberFormat
import java.util.Locale

class ReportFragment : Fragment() {

    private var _binding: FragmentReportBinding? = null
    private val binding get() = _binding!!
    private val reportViewModel: ReportViewModel by viewModels()
    private val numberFormat = NumberFormat.getNumberInstance(Locale.KOREA)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReportBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val prefs = requireActivity().getSharedPreferences("session", Context.MODE_PRIVATE)
        val userEmail = prefs.getString("currentUserEmail", null)
        if (userEmail == null) {
            Toast.makeText(requireContext(), "로그인이 필요해요", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        val adapter = ServerTransactionAdapter { /* 리포트에서는 항목을 눌러도 편집으로 이동하지 않는다 */ }
        binding.rvTransactions.apply {
            this.adapter = adapter
            layoutManager = LinearLayoutManager(requireContext())
        }

        binding.tvMonth.text = reportViewModel.currentYearMonthLabel()

        reportViewModel.summary.observe(viewLifecycleOwner) { summary ->
            if (summary != null) {
                binding.tvIncome.text = "${numberFormat.format(summary.income)}원"
                binding.tvExpense.text = "${numberFormat.format(summary.expense)}원"
                binding.tvTotal.text = "${numberFormat.format(summary.total)}원"
                binding.tvComment.text = summary.comment
            }
        }

        reportViewModel.transactions.observe(viewLifecycleOwner) { transactions ->
            adapter.submitList(transactions)
        }

        reportViewModel.load(userEmail)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
